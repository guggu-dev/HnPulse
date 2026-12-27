package com.aquila.hnpulse

import com.aquila.hnpulse.dsa.TitleIndex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TitleIndexTest {
    private val idx = TitleIndex().apply {
        add(1, "Kotlin 2.0 released")
        add(2, "Swift concurrency deep dive")
        add(3, "Why Kotlin Multiplatform matters")
    }

    @Test fun prefixMatchesAcrossTitles() = assertEquals(setOf(1, 3), idx.search("kot"))
    @Test fun multiWordIsIntersection() = assertEquals(setOf(3), idx.search("kotlin multi"))
    @Test fun noMatchIsEmpty() = assertEquals(emptySet<Int>(), idx.search("rust"))
    @Test fun blankQueryMeansNoFilter() = assertNull(idx.search("   "))
    @Test fun caseInsensitive() = assertEquals(setOf(2), idx.search("SWIFT"))
}
