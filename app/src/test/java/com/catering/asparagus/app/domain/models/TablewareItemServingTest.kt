package com.catering.asparagus.app.domain.models

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TablewareItemServingTest {

    @Test
    fun showsIncludedInPriceLabel_whenNoPositivePrices() {
        assertTrue(TablewareItem(1, "A", 0.0, 0.0).showsIncludedInPriceLabel())
        assertFalse(TablewareItem(1, "A", 100.0, 0.0).showsIncludedInPriceLabel())
        assertFalse(TablewareItem(1, "A", 0.0, 50.0).showsIncludedInPriceLabel())
    }

    @Test
    fun isServingIncludedInMealNoRadio_whenZeroPriceOrIncludedFlag() {
        assertTrue(TablewareItem(1, "A", 0.0, 0.0).isServingIncludedInMealNoRadio())
        assertTrue(TablewareItem(1, "A", 100.0, 0.0, includedInPrice = true).isServingIncludedInMealNoRadio())
        assertFalse(TablewareItem(1, "A", 100.0, 0.0).isServingIncludedInMealNoRadio())
    }
}
