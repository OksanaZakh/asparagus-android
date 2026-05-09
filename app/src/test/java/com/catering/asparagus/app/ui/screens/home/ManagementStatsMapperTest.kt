package com.catering.asparagus.app.ui.screens.home

import com.catering.asparagus.app.domain.models.MenuParentsAgeGroup
import com.catering.asparagus.app.domain.models.MenuParentsDishGroup
import com.catering.asparagus.app.domain.models.MenuParentsDishType
import com.catering.asparagus.app.domain.models.MenuParentsMeasure
import com.catering.asparagus.app.domain.models.MenuParentsMenuType
import com.catering.asparagus.app.domain.models.StatOrdersAgeGroup
import com.catering.asparagus.app.domain.models.StatOrdersData
import com.catering.asparagus.app.domain.models.StatOrdersDishType
import com.catering.asparagus.app.domain.models.StatOrdersEating
import com.catering.asparagus.app.domain.models.StatOrdersItem
import com.catering.asparagus.app.domain.models.StatOrdersMenuType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ManagementStatsMapperTest {

    @Test
    fun buildManagementContent_withoutFilters_aggregatesSummaryAndSections() {
        val data = fakeStatOrdersData()

        val content = buildManagementContent(
            data = data,
            selectedAgeGroupId = null,
            selectedMenuTypeId = null
        )

        assertEquals(5, content.summary.totalOrdered)
        // 2000 kop × 3 orders + 1500 kop × 2 orders
        assertEquals(9_000L, content.summary.totalPriceCents)
        assertEquals(1, content.sections.size)
        assertEquals(5, content.sections.first().orderedTotal)
        assertEquals(9_000L, content.sections.first().priceTotalCents)
    }

    @Test
    fun buildManagementContent_staffZeroAgeGroup_marksSectionDimmed() {
        val data = fakeStatOrdersData()

        val content = buildManagementContent(
            data = data,
            selectedAgeGroupId = 2,
            selectedMenuTypeId = null
        )

        assertTrue(content.sections.first().isDimmed)
    }

    @Test
    fun buildManagementContent_complexPrice_usesAgeGroupPriceTimesMainPortions() {
        val data = StatOrdersData(
            startDate = "2026-01-01",
            endDate = "2026-01-31",
            ageGroups = listOf(MenuParentsAgeGroup(id = 1, name = "Школа", staff = 1)),
            menuTypes = listOf(MenuParentsMenuType(id = 1, name = "Основне")),
            dishGroups = listOf(MenuParentsDishGroup(id = 1, name = "Сніданок")),
            dishTypes = listOf(
                MenuParentsDishType(id = 1, name = "Основна"),
                MenuParentsDishType(id = 2, name = "Салат")
            ),
            measures = listOf(MenuParentsMeasure(id = 1, name = "г")),
            eatings = listOf(
                StatOrdersEating(
                    eatingId = 1,
                    menuTypes = listOf(
                        StatOrdersMenuType(
                            menuTypeId = 1,
                            ageGroups = listOf(
                                StatOrdersAgeGroup(
                                    ageGroupId = 1,
                                    price = 12_000,
                                    dishTypes = listOf(
                                        StatOrdersDishType(
                                            dishTypeId = 1,
                                            requiredDishType = 1,
                                            isMain = 1,
                                            items = listOf(
                                                StatOrdersItem(
                                                    id = 10,
                                                    name = "Боул",
                                                    count = 100,
                                                    measureId = 1,
                                                    ordered = 4
                                                )
                                            ),
                                            price = 0
                                        ),
                                        StatOrdersDishType(
                                            dishTypeId = 2,
                                            requiredDishType = 1,
                                            isMain = 0,
                                            items = listOf(
                                                StatOrdersItem(
                                                    id = 11,
                                                    name = "Салат",
                                                    count = 50,
                                                    measureId = 1,
                                                    ordered = 4
                                                )
                                            ),
                                            price = 0
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )

        val content = buildManagementContent(
            data = data,
            selectedAgeGroupId = null,
            selectedMenuTypeId = null
        )

        assertEquals(8, content.summary.totalOrdered)
        assertEquals(48_000L, content.summary.totalPriceCents)
    }

    private fun fakeStatOrdersData(): StatOrdersData {
        return StatOrdersData(
            startDate = "2026-01-01",
            endDate = "2026-01-31",
            ageGroups = listOf(
                MenuParentsAgeGroup(id = 1, name = "Школа", staff = 1),
                MenuParentsAgeGroup(id = 2, name = "Дитсадок", staff = 0)
            ),
            menuTypes = listOf(MenuParentsMenuType(id = 1, name = "Основне")),
            dishGroups = listOf(MenuParentsDishGroup(id = 1, name = "Сніданок")),
            dishTypes = listOf(
                MenuParentsDishType(id = 1, name = "Основна"),
                MenuParentsDishType(id = 5, name = "Напій")
            ),
            measures = listOf(
                MenuParentsMeasure(id = 1, name = "шт")
            ),
            eatings = listOf(
                StatOrdersEating(
                    eatingId = 1,
                    menuTypes = listOf(
                        StatOrdersMenuType(
                            menuTypeId = 1,
                            ageGroups = listOf(
                                StatOrdersAgeGroup(
                                    ageGroupId = 1,
                                    dishTypes = listOf(
                                        StatOrdersDishType(
                                            dishTypeId = 1,
                                            requiredDishType = 1,
                                            items = listOf(
                                                StatOrdersItem(
                                                    id = 10,
                                                    name = "Боул",
                                                    count = 100,
                                                    measureId = 1,
                                                    ordered = 3
                                                )
                                            ),
                                            price = 2_000
                                        ),
                                        StatOrdersDishType(
                                            dishTypeId = 5,
                                            requiredDishType = 1,
                                            items = listOf(
                                                StatOrdersItem(
                                                    id = 11,
                                                    name = "Чай",
                                                    count = 100,
                                                    measureId = 1,
                                                    ordered = 2
                                                )
                                            ),
                                            price = 1_500
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )
    }
}
