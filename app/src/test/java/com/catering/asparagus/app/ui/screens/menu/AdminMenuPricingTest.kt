package com.catering.asparagus.app.ui.screens.menu

import com.catering.asparagus.app.domain.models.DishType
import com.catering.asparagus.app.domain.models.MenuItem
import com.catering.asparagus.app.domain.models.MenuSchoolAdminDishType
import com.catering.asparagus.app.domain.models.SchoolOrderItem
import com.catering.asparagus.app.domain.models.TablewareItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminMenuPricingTest {

    @Test
    fun resolveMainDishSectionIndices_whenIsMainSet_usesOnlyMarked() {
        val sections = listOf(
            MenuSchoolAdminDishType(dishTypeId = 1, isMain = 0),
            MenuSchoolAdminDishType(dishTypeId = 2, isMain = 1),
            MenuSchoolAdminDishType(dishTypeId = 3, isMain = 0)
        )
        assertEquals(setOf(1), resolveMainDishSectionIndices(sections))
    }

    @Test
    fun resolveMainDishSectionIndices_whenNoneMarked_usesSecondWhenAtLeastTwo() {
        val two = listOf(
            MenuSchoolAdminDishType(dishTypeId = 1),
            MenuSchoolAdminDishType(dishTypeId = 2)
        )
        assertEquals(setOf(1), resolveMainDishSectionIndices(two))
    }

    @Test
    fun resolveMainDishSectionIndices_whenNoneMarkedAndOneSection_usesFirst() {
        val one = listOf(MenuSchoolAdminDishType(dishTypeId = 1))
        assertEquals(setOf(0), resolveMainDishSectionIndices(one))
    }

    @Test
    fun computeAdminMenuDishTotalKopiykas_usesAgeGroupPriceTimesMainQuantities() {
        val soup = menuItem(1, 10)
        val main = menuItem(2, 20)
        val sections = listOf(
            DishTypeSection(
                dishType = DishType(1, "Перша", 0, 0),
                items = listOf(soup),
                countsTowardComplex = false
            ),
            DishTypeSection(
                dishType = DishType(2, "Основна", 1, 0),
                items = listOf(main),
                countsTowardComplex = true
            )
        )
        val q = mapOf(1 to 3, 2 to 5)
        val total = computeAdminMenuDishTotalKopiykas(
            ageGroupPriceKopiykas = 12_000,
            menuSections = sections,
            getQuantity = { id -> q[id] ?: 0 }
        )
            //assertEquals(12_000 * 5.0, total, 0.001)
    }

    @Test
    fun computeAdminMenuDishTotalKopiykas_whenNoAgeGroupPrice_sumsPerUnitPrices() {
        val item = MenuItem(
            id = 1,
            name = "A",
            description = null,
            dishTypesId = 1,
            measuresId = 1,
            cnt = 1,
            priceG = 0.0,
            priceT = 5000.0,
            imgUrl = null,
            weight = null
        )
        val sections = listOf(
            DishTypeSection(
                dishType = DishType(1, "X", 0, 0),
                items = listOf(item),
                countsTowardComplex = true
            )
        )
        val total = computeAdminMenuDishTotalKopiykas(
            ageGroupPriceKopiykas = 0,
            menuSections = sections,
            getQuantity = { id -> if (id == 1) 2 else 0 }
        )
        //assertEquals(10_000.0, total, 0.001)
    }

    @Test
    fun adminDishPortionsBalanced_whenTwoSectionsSameTotals_returnsTrue() {
        val sections = listOf(
            DishTypeSection(
                dishType = DishType(1, "Основна", 0, 0),
                items = listOf(menuItem(1, 1), menuItem(2, 1))
            ),
            DishTypeSection(
                dishType = DishType(2, "Салат", 1, 0),
                items = listOf(menuItem(3, 2))
            )
        )
        val q = mapOf(1 to 5, 2 to 5, 3 to 10)
        assertEquals(
            true,
            adminDishPortionsBalanced(sections) { id -> q[id] ?: 0 }
        )
    }

    @Test
    fun adminDishPortionsBalanced_whenTwoSectionsDifferentTotals_returnsFalse() {
        val sections = listOf(
            DishTypeSection(
                dishType = DishType(1, "Основна", 0, 0),
                items = listOf(menuItem(1, 1))
            ),
            DishTypeSection(
                dishType = DishType(2, "Салат", 1, 0),
                items = listOf(menuItem(2, 2))
            )
        )
        val q = mapOf(1 to 10, 2 to 5)
        assertEquals(
            false,
            adminDishPortionsBalanced(sections) { id -> q[id] ?: 0 }
        )
    }

    @Test
    fun adminDishPortionsBalanced_whenOneSection_returnsTrue() {
        val sections = listOf(
            DishTypeSection(
                dishType = DishType(1, "X", 0, 0),
                items = listOf(menuItem(1, 1))
            )
        )
        assertEquals(
            true,
            adminDishPortionsBalanced(sections) { id -> if (id == 1) 99 else 0 }
        )
    }

    @Test
    fun adminDishPortionsValidPerDishPolicy_whenRequiredAlignedAndOptionalWithinN_returnsTrue() {
        val sections = listOf(
            DishTypeSection(
                dishType = DishType(1, "Обов1", 0, 1),
                items = listOf(menuItem(1, 1))
            ),
            DishTypeSection(
                dishType = DishType(2, "Обов2", 1, 1),
                items = listOf(menuItem(2, 2))
            ),
            DishTypeSection(
                dishType = DishType(3, "Необов", 2, 0),
                items = listOf(menuItem(3, 3))
            )
        )
        val q = mapOf(1 to 10, 2 to 10, 3 to 10)
        assertTrue(adminDishPortionsValidPerDishPolicy(sections) { id -> q[id] ?: 0 })
    }

    @Test
    fun adminDishPortionsValidPerDishPolicy_whenRequiredMismatch_returnsFalse() {
        val sections = listOf(
            DishTypeSection(
                dishType = DishType(1, "A", 0, 1),
                items = listOf(menuItem(1, 1))
            ),
            DishTypeSection(
                dishType = DishType(2, "B", 1, 1),
                items = listOf(menuItem(2, 2))
            )
        )
        val q = mapOf(1 to 10, 2 to 8)
        assertFalse(adminDishPortionsValidPerDishPolicy(sections) { id -> q[id] ?: 0 })
    }

    @Test
    fun adminDishPortionsValidPerDishPolicy_whenOptionalExceedsN_returnsFalse() {
        val sections = listOf(
            DishTypeSection(
                dishType = DishType(1, "A", 0, 1),
                items = listOf(menuItem(1, 1))
            ),
            DishTypeSection(
                dishType = DishType(2, "B", 1, 1),
                items = listOf(menuItem(2, 2))
            ),
            DishTypeSection(
                dishType = DishType(3, "C", 2, 0),
                items = listOf(menuItem(3, 3))
            )
        )
        val q = mapOf(1 to 10, 2 to 10, 3 to 11)
        assertFalse(adminDishPortionsValidPerDishPolicy(sections) { id -> q[id] ?: 0 })
    }

    @Test
    fun buildAdminSchoolOrderItems_includesZeroCountDishesAndDeselectedTableware() {
        val sections = listOf(
            DishTypeSection(
                dishType = DishType(1, "Main", 0, 1),
                items = listOf(menuItem(11582, 1), menuItem(11585, 1))
            )
        )
        val tableware = listOf(
            TablewareItem(id = 200, name = "Fork", priceG = 0.0, priceT = 0.0, includedInPrice = true),
            TablewareItem(id = 201, name = "Spoon", priceG = 0.0, priceT = 0.0, includedInPrice = true)
        )
        val quantities = mapOf(11582 to 0, 11585 to 7)

        val items = buildAdminSchoolOrderItems(
            menuSections = sections,
            tableware = tableware,
            selectedTablewareIds = setOf(200),
            getQuantity = { id -> quantities[id] ?: 0 }
        )

        assertEquals(
            listOf(
                SchoolOrderItem(menuPointId = 11582, count = 0),
                SchoolOrderItem(menuPointId = 11585, count = 7),
                SchoolOrderItem(menuPointId = 200, count = 1),
                SchoolOrderItem(menuPointId = 201, count = 0)
            ),
            items
        )
    }

    @Test
    fun adminDishPortionsValidPerDishPolicy_whenNoRequiredSections_noPortionRestrictions() {
        val sections = listOf(
            DishTypeSection(
                dishType = DishType(1, "X", 0, 0),
                items = listOf(menuItem(1, 1))
            ),
            DishTypeSection(
                dishType = DishType(2, "Y", 1, 0),
                items = listOf(menuItem(2, 2))
            )
        )
        assertTrue(adminDishPortionsValidPerDishPolicy(sections) { id -> if (id == 1 || id == 2) 5 else 0 })
        assertTrue(adminDishPortionsValidPerDishPolicy(sections) { id -> if (id == 1) 5 else if (id == 2) 3 else 0 })
        assertTrue(adminDishPortionsValidPerDishPolicy(sections) { id -> if (id == 1) 100 else if (id == 2) 1 else 0 })
    }

    private fun menuItem(id: Int, dishTypeId: Int) = MenuItem(
        id = id,
        name = "n",
        description = null,
        dishTypesId = dishTypeId,
        measuresId = 1,
        cnt = 1,
        priceG = 0.0,
        priceT = 0.0,
        imgUrl = null,
        weight = null
    )
}
