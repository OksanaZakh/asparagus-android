package com.catering.asparagus.app.ui.util

import java.text.NumberFormat
import java.math.BigDecimal
import java.math.RoundingMode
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
    fun formatMoneyUah(amountKopiykas: Long, currencySuffix: String): String {
        val amountUah = BigDecimal.valueOf(amountKopiykas)
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
        return "${moneyFormatter.format(amountUah)} $currencySuffix".trim()
    }

    /** Title-case first character using [displayLocale] (e.g. tableware labels). */
    fun titleCaseWord(text: String): String =
        text.replaceFirstChar { c ->
            if (c.isLowerCase()) c.titlecase(displayLocale) else c.toString()
        }
}
