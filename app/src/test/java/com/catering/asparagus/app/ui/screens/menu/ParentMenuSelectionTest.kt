package com.catering.asparagus.app.ui.screens.menu

import com.catering.asparagus.app.domain.models.DishType
import com.catering.asparagus.app.domain.models.MenuItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ParentMenuSelectionTest {

    private fun item(id: Int, dishTypeId: Int) = MenuItem(
        id = id,
        name = "n",
        description = null,
        dishTypesId = dishTypeId,
        measuresId = 1,
        cnt = 1,
        priceG = 0.0,
        priceT = 100.0,
        imgUrl = null,
        weight = null
    )

    @Test
    fun isParentMealSelectionComplete_whenOptionalSectionUnselected_returnsTrue() {
        val sections = listOf(
            DishTypeSection(
                dishType = DishType(1, "Обовязкова", 0, 1),
                items = listOf(item(1, 1)),
                selectedItemId = 1
            ),
            DishTypeSection(
                dishType = DishType(2, "Необовязкова", 1, 0),
                items = listOf(item(2, 2), item(3, 2)),
                selectedItemId = null
            )
        )
        assertTrue(isParentMealSelectionComplete(sections))
    }

    @Test
    fun isParentMealSelectionComplete_whenRequiredSectionUnselected_returnsFalse() {
        val sections = listOf(
            DishTypeSection(
                dishType = DishType(1, "Обовязкова", 0, 1),
                items = listOf(item(1, 1), item(4, 1)),
                selectedItemId = null
            )
        )
        assertFalse(isParentMealSelectionComplete(sections))
    }

    @Test
    fun selectedParentMenuItems_skipsOptionalWithoutSelection() {
        val sections = listOf(
            DishTypeSection(
                dishType = DishType(1, "A", 0, 1),
                items = listOf(item(1, 1)),
                selectedItemId = 1
            ),
            DishTypeSection(
                dishType = DishType(2, "B", 1, 0),
                items = listOf(item(2, 2)),
                selectedItemId = null
            )
        )
        val selected = selectedParentMenuItems(sections)
        assertEquals(1, selected.size)
        assertEquals(1, selected.first().id)
    }
}
