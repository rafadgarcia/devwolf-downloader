package com.devwolf.downloader

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Point
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.util.Size

/** Tamanho padrão das miniaturas da grade; a prévia em tela cheia pede até [MAX_STATUS_PREVIEW_SIZE]. */
internal const val DEFAULT_STATUS_THUMBNAIL_SIZE = 480
internal const val MAX_STATUS_PREVIEW_SIZE = 1440

internal fun createWhatsAppStatusThumbnail(
    context: Context,
    uri: Uri,
    mimeType: String,
    maxSize: Int = DEFAULT_STATUS_THUMBNAIL_SIZE,
): Bitmap? {
    val resolver = context.contentResolver
    val size = maxSize.coerceIn(240, MAX_STATUS_PREVIEW_SIZE)
    val targetSize = Point(size, size)
    val scale: (Bitmap) -> Bitmap = { scaleStatusThumbnail(it, size) }
    val documentThumbnail = runCatching {
        DocumentsContract.getDocumentThumbnail(resolver, uri, targetSize, null)
    }.getOrNull()
    if (documentThumbnail != null) return scale(documentThumbnail)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val providerThumbnail = runCatching {
            resolver.loadThumbnail(uri, Size(targetSize.x, targetSize.y), null)
        }.getOrNull()
        if (providerThumbnail != null) return scale(providerThumbnail)
    }

    if (mimeType.startsWith("image/")) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sampleSize = 1
        while (maxOf(bounds.outWidth / (sampleSize * 2), bounds.outHeight / (sampleSize * 2)) >= targetSize.x) {
            sampleSize *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?.let(scale)
    }

    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, uri)
        retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            ?.let(scale)
    } catch (_: Throwable) {
        null
    } finally {
        runCatching { retriever.release() }
    }
}

private fun scaleStatusThumbnail(bitmap: Bitmap, maxDimension: Int): Bitmap {
    val largestDimension = maxOf(bitmap.width, bitmap.height)
    if (largestDimension <= maxDimension) return bitmap
    val ratio = maxDimension.toFloat() / largestDimension
    val resized = Bitmap.createScaledBitmap(
        bitmap,
        (bitmap.width * ratio).toInt().coerceAtLeast(1),
        (bitmap.height * ratio).toInt().coerceAtLeast(1),
        true,
    )
    if (resized !== bitmap) bitmap.recycle()
    return resized
}
