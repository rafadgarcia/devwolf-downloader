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

internal fun createWhatsAppStatusThumbnail(context: Context, uri: Uri, mimeType: String): Bitmap? {
    val resolver = context.contentResolver
    val targetSize = Point(480, 480)
    val documentThumbnail = runCatching {
        DocumentsContract.getDocumentThumbnail(resolver, uri, targetSize, null)
    }.getOrNull()
    if (documentThumbnail != null) return scaleStatusThumbnail(documentThumbnail)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val providerThumbnail = runCatching {
            resolver.loadThumbnail(uri, Size(targetSize.x, targetSize.y), null)
        }.getOrNull()
        if (providerThumbnail != null) return scaleStatusThumbnail(providerThumbnail)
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
            ?.let(::scaleStatusThumbnail)
    }

    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, uri)
        retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            ?.let(::scaleStatusThumbnail)
    } catch (_: Throwable) {
        null
    } finally {
        runCatching { retriever.release() }
    }
}

private fun scaleStatusThumbnail(bitmap: Bitmap): Bitmap {
    val maxDimension = 480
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
