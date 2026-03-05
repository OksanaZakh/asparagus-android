package com.catering.asparagus.ui.screens.home

import java.time.LocalDate

/**
 * One cart entry: selected dishes and tableware for a given date and meal type.
 */
data class CartEntry(
    val date: LocalDate,
    val eatingName: String,
    val dishNames: List<String>,
    val tablewareNames: List<String>,
    val totalUah: Double
)
