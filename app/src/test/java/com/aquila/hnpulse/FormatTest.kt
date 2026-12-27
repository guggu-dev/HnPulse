package com.aquila.hnpulse

import com.aquila.hnpulse.util.hostOf
import com.aquila.hnpulse.util.timeAgo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatTest {
    @Test fun timeAgoBuckets() {
        assertEquals("just now", timeAgo(100, 130))
        assertEquals("5m ago", timeAgo(0, 300))
        assertEquals("2h ago", timeAgo(0, 7200))
        assertEquals("3d ago", timeAgo(0, 3 * 86400L))
    }
    @Test fun futureTimestampDoesNotGoNegative() = assertEquals("just now", timeAgo(500, 100))
    @Test fun hostStripsWww() = assertEquals("example.com", hostOf("https://www.example.com/a/b"))
    @Test fun hostNullSafe() = assertNull(hostOf(null))
}
