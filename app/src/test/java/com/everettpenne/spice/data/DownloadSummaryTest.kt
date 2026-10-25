package com.everettpenne.spice.data

import com.everettpenne.spice.data.model.JfItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DownloadSummaryTest {
    private fun saved(id: String, name: String) = SavedItem(JfItem(id = id, name = name), downloadId = id.hashCode().toLong(), fileName = "$id.mkv")

    @Test fun nothingGoingMeansNoNotification() {
        assertNull(DownloadSummary.of(listOf(saved("a", "Dune")), mapOf("a" to DownloadInfo(DownloadStatus.DONE, 10, 10))))
    }

    @Test fun oneItemIsNamedAndShowsItsPercent() {
        val s = DownloadSummary.of(listOf(saved("a", "Dune")), mapOf("a" to DownloadInfo(DownloadStatus.ACTIVE, 25, 100)))!!
        assertEquals("Dune", s.title)
        assertEquals("25%", s.shortText)
    }

    @Test fun severalItemsAreCountedAndTheirBytesAdded() {
        val s = DownloadSummary.of(listOf(saved("a", "Dune"), saved("b", "Arrival")),
            mapOf("a" to DownloadInfo(DownloadStatus.ACTIVE, 50, 100), "b" to DownloadInfo(DownloadStatus.ACTIVE, 0, 100)))!!
        assertEquals("Downloading 2 items", s.title)
        assertEquals(25, s.percent)
    }

    @Test fun waitingForWifiSaysSo() {
        val s = DownloadSummary.of(listOf(saved("a", "Dune")), mapOf("a" to DownloadInfo(DownloadStatus.PAUSED, 0, 0)))!!
        assertEquals("Waiting", s.shortText)
        assertEquals("Waiting for Wi-Fi", s.text)
    }
}
