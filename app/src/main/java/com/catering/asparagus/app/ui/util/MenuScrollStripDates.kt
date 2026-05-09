package com.catering.asparagus.app.ui.util

import java.time.LocalDate

/**
 * Dates shown in the horizontal calendar strip: [first active] − 7 days … [last active] + 7 days.
 * Pure function — easy to unit test; ViewModels attach the result to UI state.
 */
fun menuScrollStripDates(activeDates: List<LocalDate>): List<LocalDate> {
    if (activeDates.isEmpty()) return emptyList()
    val first = activeDates.first().minusDays(7)
    val last = activeDates.last().plusDays(7)
    return generateSequence(first) { it.plusDays(1) }
        .takeWhile { !it.isAfter(last) }
        .toList()
}
