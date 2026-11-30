package com.devwolf.downloader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BridgeStorageTest {
    @Test
    fun permitsOnlyChildrenOfWorkOrPublicStorage() {
        val data = "/data/user/0/com.devwolf.downloader"
        val jobs = "$data/cache/jobs"
        val external = "/storage/emulated/0"
        val appExternal = "$external/Android/data/com.devwolf.downloader"

        fun allowed(path: String) =
            MediaStoreHelper.isBridgeAccessiblePath(path, data, jobs, external, appExternal)

        assertTrue(allowed("$jobs/42/video.mp4"))
        assertTrue(allowed("$external/Pictures/Devwolf Downloader/photo.jpg"))
        assertFalse(allowed(jobs))
        assertFalse(allowed(external))
        assertFalse(allowed("$jobs-other/video.mp4"))
        assertFalse(allowed("$data/shared_prefs/vault.xml"))
        assertFalse(allowed("$appExternal/files/session"))
    }

    @Test
    fun fallbackSessionsStayInMemoryAndCanBeCleared() {
        val prefs = MemorySharedPreferences()
        prefs.edit().putString("session", "value").apply()

        assertEquals("value", prefs.getString("session", null))
        assertNull(MemorySharedPreferences().getString("session", null))
        prefs.edit().clear().apply()
        assertFalse(prefs.contains("session"))
    }
}
