package com.catering.asparagus.app.ui.screens.menu

import com.catering.asparagus.app.domain.models.MenuDayItem
import org.junit.Assert.assertEquals
import org.junit.Test

class ParentMenuPricingTest {

    @Test
    fun mapParentDayItemToMenuItem_whenEatingPricePositive_usesComplexPriceInPriceG() {
        val dto = MenuDayItem(id = 1, name = "Soup", count = 1, measureId = 1)
        val item = mapParentDayItemToMenuItem(
            dto = dto,
            dishTypeId = 10,
            eatingPriceKopiykas = 12_000,
            dishTypePriceKopiykas = 5_000
        )
        assertEquals(12_000.0, item.priceG, 0.001)
        assertEquals(0.0, item.priceT, 0.001)
    }

    @Test
    fun mapParentDayItemToMenuItem_whenEatingPriceZero_usesDishTypePriceInPriceT() {
        val dto = MenuDayItem(id = 2, name = "Main", count = 1, measureId = 1)
        val item = mapParentDayItemToMenuItem(
            dto = dto,
            dishTypeId = 20,
            eatingPriceKopiykas = 0,
            dishTypePriceKopiykas = 7_500
        )
        assertEquals(0.0, item.priceG, 0.001)
        assertEquals(7_500.0, item.priceT, 0.001)
    }
}
