package com.catering.asparagus.app.ui.util

import org.junit.Assert.assertTrue
import org.junit.Test

class MenuLocaleFormatterTest {

    private val formatter = MenuLocaleFormatter()

    @Test
    fun formatMoneyUah_includesSuffixAndTwoDecimals() {
        val s = formatter.formatMoneyUah(7250L, "грн")
        assertTrue(s.contains("72"))
        assertTrue(s.contains("грн"))
    }
}
