package com.example.gitexplorer.data

import org.junit.Assert.assertEquals
import org.junit.Test

class RepoItemTest {

    @Test
    fun `formatCompactCount shortens thousands and millions`() {
        assertEquals("42", formatCompactCount(42))
        assertEquals("1.5k", formatCompactCount(1540))
        assertEquals("2.3M", formatCompactCount(2_340_000))
    }
}
