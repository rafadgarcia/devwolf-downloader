package com.devwolf.downloader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StatusModeProcessorTest {

    @Test
    fun parsesFfprobeJsonIntoMediaInfo() {
        val json = """
            {
              "format": { "format_name": "mov,mp4,m4a,3gp,3g2,mj2", "duration": "22.5" },
              "streams": [
                { "codec_type": "video", "codec_name": "h264", "pix_fmt": "yuv420p", "width": 1080, "height": 1920 },
                { "codec_type": "audio", "codec_name": "aac" }
              ]
            }
        """.trimIndent()
        val probe = StatusModeProcessor.parseProbeJson(json)
        assertNotNull(probe)
        assertEquals("h264", probe!!.videoCodec)
        assertEquals("aac", probe.audioCodec)
        assertEquals(1080, probe.width)
        assertEquals(1920, probe.height)
        assertEquals(22.5, probe.durationSeconds!!, 0.01)
        assertNull(StatusModeProcessor.parseProbeJson("not json"))
    }

    @Test
    fun guessesMimeTypeFromExtension() {
        assertEquals("video/mp4", StatusModeProcessor.guessMimeType("clip.MP4"))
        assertTrue(StatusModeProcessor.guessMimeType("photo.jpg").startsWith("image/"))
    }

    @Test
    fun parsesYtdlpProgressHonestlyWithoutFakingIndeterminatePercent() {
        val knownTotal = DevwolfDownloadService.parseYtdlpProgressLine(
            "[download]  42.5% of   10.00MiB at    2.00MiB/s ETA 00:03",
        )
        assertNotNull(knownTotal)
        assertFalse(knownTotal!!.isIndeterminate)
        assertEquals(42.5, knownTotal.percent!!, 0.01)
        assertEquals(10_485_760L, knownTotal.totalBytes)
        assertEquals(2_097_152L, knownTotal.speedBytesPerSec)
        assertEquals(3L, knownTotal.etaSeconds)

        val unknownTotal = DevwolfDownloadService.parseYtdlpProgressLine(
            "[download]   2.00MiB at  512.00KiB/s (00:04)",
        )
        assertNotNull(unknownTotal)
        assertTrue(unknownTotal!!.isIndeterminate)
        assertNull(unknownTotal.totalBytes)
        assertNull(unknownTotal.percent)
        assertEquals(2_097_152L, unknownTotal.bytesDownloaded)
    }
}
