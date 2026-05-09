package com.catering.asparagus.app.ui.screens.home

import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-memory cart for the current session. Survives tab switches within [HomeScreen].
 */
@Singleton
class CartRepository @Inject constructor() {

    private val _entries = MutableStateFlow<List<CartEntry>>(emptyList())
    val entries: StateFlow<List<CartEntry>> = _entries.asStateFlow()

    fun snapshot(): List<CartEntry> = _entries.value

    fun add(entry: CartEntry) {
        _entries.update { it + entry }
    }

    fun clear() {
        _entries.value = emptyList()
    }

    fun remove(lineId: String) {
        _entries.update { list -> list.filter { it.lineId != lineId } }
    }

    fun hasMealLine(eaterId: Int, date: LocalDate, eatingId: Int): Boolean =
        _entries.value.any { it.eaterId == eaterId && it.date == date && it.eatingId == eatingId }
}
