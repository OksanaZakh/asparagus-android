package com.catering.asparagus.ui.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Central place for menu/cart display locale and date formatting (tests can substitute a fake).
 */
@Singleton
class MenuLocaleFormatter @Inject constructor() {

    val displayLocale: Locale = Locale.forLanguageTag("uk-UA")

    private val dayMonthFormatter: DateTimeFormatter by lazy {
        DateTimeFormatter.ofPattern("d MMM", displayLocale)
    }

    private val moneyFormatter: NumberFormat by lazy {
        NumberFormat.getNumberInstance(displayLocale).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
    }

    fun formatCartDateLine(date: LocalDate): String = date.format(dayMonthFormatter)

    /** @param currencySuffix localized currency label (e.g. from `menu_currency` string resource). */
    fun formatMoneyUah(amount: Double, currencySuffix: String): String =
        "${moneyFormatter.format(amount)} $currencySuffix".trim()

    /** Title-case first character using [displayLocale] (e.g. tableware labels). */
    fun titleCaseWord(text: String): String =
        text.replaceFirstChar { c ->
            if (c.isLowerCase()) c.titlecase(displayLocale) else c.toString()
        }
}
