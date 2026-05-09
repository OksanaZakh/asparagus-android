package com.catering.asparagus.app.ui.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MenuScrollStripDatesTest {

    @Test
    fun menuScrollStripDates_empty_returnsEmpty() {
        assertTrue(menuScrollStripDates(emptyList()).isEmpty())
    }

    @Test
    fun menuScrollStripDates_singleDay_spansFifteenDays() {
        val d = LocalDate.of(2026, 3, 10)
        val strip = menuScrollStripDates(listOf(d))
        assertEquals(15, strip.size)
        assertEquals(d.minusDays(7), strip.first())
        assertEquals(d.plusDays(7), strip.last())
    }

    @Test
    fun menuScrollStripDates_range_coversWindowAroundFirstAndLast() {
        val a = LocalDate.of(2026, 3, 10)
        val b = LocalDate.of(2026, 3, 12)
        val strip = menuScrollStripDates(listOf(a, b))
        assertEquals(a.minusDays(7), strip.first())
        assertEquals(b.plusDays(7), strip.last())
    }
}
