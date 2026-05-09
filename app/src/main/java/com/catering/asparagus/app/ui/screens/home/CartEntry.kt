package com.catering.asparagus.app.ui.screens.home

import java.time.LocalDate
import java.util.UUID

/**
 * One cart line: selected dishes and tableware for a given date and meal type.
 * [lineId] must be unique for each line in the cart (LazyColumn keys).
 */
data class CartEntry(
    val eaterId: Int,
    val eaterName: String,
    /** Dish group / meal slot id (e.g. breakfast, lunch) — for duplicate checks */
    val eatingId: Int,
    val date: LocalDate,
    val eatingName: String,
    val dishNames: List<String>,
    val tablewareNames: List<String>,
    val totalKopiykas: Long,
    val menuPointIds: List<Int>,
    val adminMenuTypeLabel: String? = null,
    val adminAgeGroupLabel: String? = null,
    val lineId: String = UUID.randomUUID().toString()
)
