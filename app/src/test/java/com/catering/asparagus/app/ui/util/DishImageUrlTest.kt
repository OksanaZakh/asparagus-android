package com.catering.asparagus.app.ui.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DishImageUrlTest {

    @Test
    fun dishImageAbsoluteUrl_storagePath_returnsOriginPlusPath() {
        assertEquals(
            "https://app.asparagus-food.com/storage/obolon/dishes/01KM3SE1ER130K7BYQ58VWAR3J.png",
            dishImageAbsoluteUrl("/storage/obolon/dishes/01KM3SE1ER130K7BYQ58VWAR3J.png")
        )
    }

    @Test
    fun dishImageAbsoluteUrl_jsonEscaped_sanitizesSlashes() {
        assertEquals(
            "https://app.asparagus-food.com/storage/obolon/dishes/x.png",
            dishImageAbsoluteUrl("\\/storage\\/obolon\\/dishes\\/x.png")
        )
    }

    @Test
    fun dishImageAbsoluteUrl_relativeWithoutStorage_prefixesStorage() {
        assertEquals(
            "https://app.asparagus-food.com/storage/obolon/dishes/x.png",
            dishImageAbsoluteUrl("obolon/dishes/x.png")
        )
    }

    @Test
    fun dishImageAbsoluteUrl_nullOrBlank_returnsNull() {
        assertNull(dishImageAbsoluteUrl(null))
        assertNull(dishImageAbsoluteUrl(""))
        assertNull(dishImageAbsoluteUrl("   "))
    }
}
