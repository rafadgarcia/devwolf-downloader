package com.devwolf.downloader

import com.devwolf.downloader.resolvers.ResolvedMediaItem
import org.json.JSONArray
import org.json.JSONObject

internal fun buildInitialCarouselItemsArray(items: List<ResolvedMediaItem>): JSONArray {
    val arr = JSONArray()
    items.forEachIndexed { idx, item ->
        arr.put(
            JSONObject().apply {
                put("id", item.id)
                put("index", idx + 1)
                put("type", item.type.wireName)
                put("fileName", item.fileName)
                put("mimeType", item.mimeType)
                put("width", item.width ?: JSONObject.NULL)
                put("height", item.height ?: JSONObject.NULL)
                put("sizeBytes", JSONObject.NULL)
                put("bytesDownloaded", 0L)
                put("percent", JSONObject.NULL)
                put("status", "queued")
                put("mediaUri", JSONObject.NULL)
                put("displayPath", JSONObject.NULL)
                put("thumbnailDataUrl", JSONObject.NULL)
            },
        )
    }
    return arr
}

internal fun updateCarouselItemProgress(
    itemsState: JSONArray,
    itemIdx: Int,
    bytesDownloaded: Long,
    totalBytes: Long?,
    percent: Double?,
    status: String,
) {
    val obj = itemsState.optJSONObject(itemIdx) ?: return
    obj.put("bytesDownloaded", bytesDownloaded)
    if (totalBytes != null) obj.put("sizeBytes", totalBytes)
    obj.put("percent", percent ?: JSONObject.NULL)
    obj.put("status", status)
}
