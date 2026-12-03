package com.devwolf.downloader

import android.content.Context
import android.media.MediaMetadataRetriever
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class MediaProbeInfo(
    val formatName: String,
    val videoCodec: String?,
    val audioCodec: String?,
    val pixFmt: String?,
    val width: Int,
    val height: Int,
    val durationSeconds: Double?,
)

/**
 * FFmpeg/FFprobe helpers shared by the download pipeline and the engine status screen:
 * locating the bundled binaries, probing media (argument lists only, never a shell) and
 * guessing MIME types. The old WhatsApp Status Mode transcode/segment pipeline was removed
 * together with its UI in rc.14.
 */
object StatusModeProcessor {

    fun findFfmpegBinary(context: Context): File? {
        val nativeDir = File(context.applicationInfo.nativeLibraryDir)
        val candidates = listOf(
            File(nativeDir, "libffmpeg.so"),
            File(context.filesDir, "youtubedl-android/packages/ffmpeg/usr/bin/ffmpeg"),
            File(context.noBackupFilesDir, "youtubedl-android/packages/ffmpeg/usr/bin/ffmpeg"),
        )
        return candidates.firstOrNull { it.exists() && it.canExecute() }
            ?: candidates.firstOrNull { it.exists() }
    }

    fun findFfprobeBinary(context: Context): File? {
        val nativeDir = File(context.applicationInfo.nativeLibraryDir)
        val candidates = listOf(
            File(nativeDir, "libffprobe.so"),
            File(context.filesDir, "youtubedl-android/packages/ffmpeg/usr/bin/ffprobe"),
            File(context.noBackupFilesDir, "youtubedl-android/packages/ffmpeg/usr/bin/ffprobe"),
        )
        return candidates.firstOrNull { it.exists() && it.canExecute() }
            ?: candidates.firstOrNull { it.exists() }
    }

    fun buildEnv(context: Context): Map<String, String> {
        val nativeDir = context.applicationInfo.nativeLibraryDir
        val ffmpegLibDir = File(context.filesDir, "youtubedl-android/packages/ffmpeg/usr/lib").absolutePath
        val noBackupLibDir = File(context.noBackupFilesDir, "youtubedl-android/packages/ffmpeg/usr/lib").absolutePath
        val existing = System.getenv("LD_LIBRARY_PATH").orEmpty()
        val combined = listOf(nativeDir, ffmpegLibDir, noBackupLibDir, existing)
            .filter { it.isNotBlank() }
            .joinToString(":")
        return mapOf("LD_LIBRARY_PATH" to combined)
    }

    fun probe(context: Context, inputFile: File): MediaProbeInfo? {
        var ffprobe = findFfprobeBinary(context)
        if (ffprobe == null) {
            LocalEngineManager.ensureFfmpegInitialized(context)
            ffprobe = findFfprobeBinary(context)
        }
        ffprobe ?: return null
        val cmd = listOf(
            ffprobe.absolutePath,
            "-v", "quiet",
            "-print_format", "json",
            "-show_format",
            "-show_streams",
            inputFile.absolutePath,
        )
        val output = runProcessCapture(cmd, buildEnv(context), 30) ?: return null
        return parseProbeJson(output)
    }

    /**
     * Lightweight duration probe via Android MediaMetadataRetriever so jobs with Status Mode OFF
     * never initialize FFmpeg/FFprobe at all.
     */
    fun probeDurationLightweight(inputFile: File): Double? {
        val mmr = MediaMetadataRetriever()
        return try {
            mmr.setDataSource(inputFile.absolutePath)
            val ms = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
            ms?.takeIf { it > 0L }?.let { it / 1000.0 }
        } catch (_: Throwable) {
            null
        } finally {
            try { mmr.release() } catch (_: Throwable) {}
        }
    }

    fun parseProbeJson(jsonText: String): MediaProbeInfo? {
        return try {
            val root = JSONObject(jsonText)
            val formatObj = root.optJSONObject("format")
            val formatName = formatObj?.optString("format_name", "") ?: ""
            val duration = formatObj?.optString("duration")?.toDoubleOrNull()
            val streams = root.optJSONArray("streams")
            var videoCodec: String? = null
            var audioCodec: String? = null
            var pixFmt: String? = null
            var width = 0
            var height = 0
            if (streams != null) {
                for (i in 0 until streams.length()) {
                    val s = streams.optJSONObject(i) ?: continue
                    when (s.optString("codec_type")) {
                        "video" -> if (videoCodec == null) {
                            videoCodec = s.optString("codec_name").takeIf { it.isNotBlank() }
                            pixFmt = s.optString("pix_fmt").takeIf { it.isNotBlank() }
                            width = s.optInt("width", 0)
                            height = s.optInt("height", 0)
                        }
                        "audio" -> if (audioCodec == null) {
                            audioCodec = s.optString("codec_name").takeIf { it.isNotBlank() }
                        }
                    }
                }
            }
            MediaProbeInfo(
                formatName = formatName,
                videoCodec = videoCodec,
                audioCodec = audioCodec,
                pixFmt = pixFmt,
                width = width,
                height = height,
                durationSeconds = duration,
            )
        } catch (_: Exception) {
            null
        }
    }

    fun guessMimeType(fileName: String): String {
        return when (fileName.substringAfterLast('.', "").lowercase()) {
            "mp4", "m4v" -> "video/mp4"
            "webm" -> "video/webm"
            "mkv" -> "video/x-matroska"
            "mov" -> "video/quicktime"
            "mp3" -> "audio/mpeg"
            "m4a" -> "audio/mp4"
            "opus", "ogg" -> "audio/ogg"
            "wav" -> "audio/wav"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            else -> "application/octet-stream"
        }
    }

    private fun runProcessCapture(cmd: List<String>, env: Map<String, String>, timeoutSec: Long): String? {
        return try {
            val pb = ProcessBuilder(cmd)
            pb.environment().putAll(env)
            val proc = pb.start()
            val out = proc.inputStream.bufferedReader().readText()
            if (!proc.waitFor(timeoutSec, TimeUnit.SECONDS)) {
                proc.destroyForcibly()
                return null
            }
            if (proc.exitValue() == 0) out else null
        } catch (_: Exception) {
            null
        }
    }
}
