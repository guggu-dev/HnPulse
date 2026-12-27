package com.aquila.hnpulse

import com.aquila.hnpulse.dsa.LruCache
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LruCacheTest {
    @Test fun evictsLeastRecentlyUsed() {
        val c = LruCache<Int, String>(2)
        c.put(1, "a"); c.put(2, "b"); c.put(3, "c")
        assertNull(c.get(1))
        assertEquals("b", c.get(2))
        assertEquals("c", c.get(3))
    }

    @Test fun getRefreshesRecency() {
        val c = LruCache<Int, String>(2)
        c.put(1, "a"); c.put(2, "b")
        c.get(1)
        c.put(3, "c")
        assertEquals("a", c.get(1))
        assertNull(c.get(2))
    }

    @Test fun putOverwritesWithoutGrowing() {
        val c = LruCache<Int, String>(2)
        c.put(1, "a"); c.put(1, "z")
        assertEquals(1, c.size)
        assertEquals("z", c.get(1))
    }

    @Test(expected = IllegalArgumentException::class) fun rejectsZeroCapacity() { LruCache<Int, Int>(0) }
}
