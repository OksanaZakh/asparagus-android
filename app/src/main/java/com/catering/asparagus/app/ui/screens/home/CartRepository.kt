package com.catering.asparagus.app.ui.screens.home

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.cartDataStore by preferencesDataStore(name = "cart_store")

/**
 * Cart for the current session, persisted to disk so entries survive app close and
 * configuration changes.
 */
@Singleton
class CartRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val scope: CoroutineScope,
    private val json: Json
) {

    private object Keys {
        val ENTRIES = stringPreferencesKey("cart_entries")
    }

    private val _entries = MutableStateFlow<List<CartEntry>>(emptyList())
    val entries: StateFlow<List<CartEntry>> = _entries.asStateFlow()

    init {
        scope.launch {
            val stored = context.cartDataStore.data.first()[Keys.ENTRIES] ?: return@launch
            _entries.value = runCatching { json.decodeFromString<List<CartEntry>>(stored) }
                .getOrDefault(emptyList())
        }
    }

    fun snapshot(): List<CartEntry> = _entries.value

    fun add(entry: CartEntry) {
        _entries.update { it + entry }
        persist()
    }

    fun clear() {
        _entries.value = emptyList()
        persist()
    }

    fun remove(lineId: String) {
        _entries.update { list -> list.filter { it.lineId != lineId } }
        persist()
    }

    fun hasMealLine(eaterId: Int, date: LocalDate, eatingId: Int): Boolean =
        _entries.value.any { it.eaterId == eaterId && it.date == date && it.eatingId == eatingId }

    private fun persist() {
        val toStore = _entries.value
        scope.launch {
            context.cartDataStore.edit { prefs ->
                prefs[Keys.ENTRIES] = json.encodeToString(toStore)
            }
        }
    }
}
