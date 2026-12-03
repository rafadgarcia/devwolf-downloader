package com.devwolf.downloader

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.Build
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer

/** Rebuilds the MP4 container used by X animations without decoding their tracks. */
internal object TwitterVideoRemuxer {
    fun remuxIfNeeded(source: File): File {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P || !source.extension.equals("mp4", true)) return source
        val needsRemux = RandomAccessFile(source, "r").use {
            if (it.length() < 16) return@use false
            val boxSize = it.readInt()
            boxSize >= 16 && boxSize.toLong() <= it.length() &&
                it.readInt() == 0x66747970 && it.readInt() == 0x69736f35 // ftyp, iso5
        }
        if (!needsRemux) return source

        val destination = File.createTempFile("x-remux-", ".mp4", source.parentFile)
        var complete = false
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(source.absolutePath)
            val tracks = (0 until extractor.trackCount).map(extractor::getTrackFormat)
            val videoIndex = tracks.indexOfFirst { it.getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true }
            if (videoIndex < 0) return source
            if (tracks.any {
                    val mime = it.getString(MediaFormat.KEY_MIME).orEmpty()
                    !mime.startsWith("video/") && !mime.startsWith("audio/")
                }) return source

            val muxer = MediaMuxer(destination.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            try {
                val outputTracks = tracks.map(muxer::addTrack)
                val video = tracks[videoIndex]
                if (video.containsKey(MediaFormat.KEY_ROTATION)) {
                    muxer.setOrientationHint(video.getInteger(MediaFormat.KEY_ROTATION))
                }
                outputTracks.indices.forEach(extractor::selectTrack)
                muxer.start()
                var buffer = ByteBuffer.allocateDirect(64 * 1024)
                val info = MediaCodec.BufferInfo()
                var wroteVideo = false
                while (extractor.sampleTrackIndex >= 0) {
                    if (Thread.currentThread().isInterrupted) throw InterruptedException()
                    val track = extractor.sampleTrackIndex
                    val size = extractor.sampleSize
                    check(size in 1..16_777_216L) { "Amostra MP4 inválida" }
                    if (size > buffer.capacity()) buffer = ByteBuffer.allocateDirect(size.toInt())
                    buffer.clear()
                    check(extractor.readSampleData(buffer, 0).toLong() == size) { "Amostra MP4 incompleta" }
                    val sampleFlags = extractor.sampleFlags
                    check(sampleFlags and (MediaExtractor.SAMPLE_FLAG_ENCRYPTED or MediaExtractor.SAMPLE_FLAG_PARTIAL_FRAME) == 0) {
                        "Amostra MP4 não pode ser copiada diretamente"
                    }
                    val flags = if (sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC != 0) {
                        MediaCodec.BUFFER_FLAG_KEY_FRAME
                    } else {
                        0
                    }
                    info.set(0, size.toInt(), extractor.sampleTime, flags)
                    muxer.writeSampleData(outputTracks[track], buffer, info)
                    if (track == videoIndex) wroteVideo = true
                    extractor.advance()
                }
                check(wroteVideo) { "Nenhum quadro de vídeo encontrado" }
                muxer.stop()
            } finally {
                muxer.release()
            }
            complete = true
            return destination
        } catch (error: InterruptedException) {
            throw error
        } catch (_: Exception) {
            return source
        } finally {
            try {
                extractor.release()
            } finally {
                if (!complete) destination.delete()
            }
        }
    }
}
