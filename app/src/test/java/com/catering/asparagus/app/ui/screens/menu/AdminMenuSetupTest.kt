package com.catering.asparagus.app.ui.screens.menu

import com.catering.asparagus.app.domain.models.MenuParentsAgeGroup
import com.catering.asparagus.app.domain.models.MenuParentsMenuType
import com.catering.asparagus.app.domain.models.MenuSchoolAdminAgeGroup
import com.catering.asparagus.app.domain.models.MenuSchoolAdminData
import com.catering.asparagus.app.domain.models.MenuSchoolAdminDay
import com.catering.asparagus.app.domain.models.MenuSchoolAdminDishType
import com.catering.asparagus.app.domain.models.MenuSchoolAdminEating
import com.catering.asparagus.app.domain.models.MenuSchoolAdminItem
import com.catering.asparagus.app.domain.models.MenuParentsDishGroup
import com.catering.asparagus.app.domain.models.MenuSchoolAdminMenuType
import com.catering.asparagus.app.domain.models.MenuSchoolAdminTableware
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminMenuSetupTest {

    @Test
    fun initial_multipleAges_picksAgeFirst() {
        assertEquals(AdminMenuSetupPhase.PICK_AGE, initialAdminSetupPhase(2, 1))
        assertEquals(AdminMenuSetupPhase.PICK_AGE, initialAdminSetupPhase(3, 2))
    }

    @Test
    fun initial_singleAge_multipleMenuTypes_picksMenuType() {
        assertEquals(AdminMenuSetupPhase.PICK_MENU_TYPE, initialAdminSetupPhase(1, 2))
    }

    @Test
    fun initial_singleEach_ready() {
        assertEquals(AdminMenuSetupPhase.READY, initialAdminSetupPhase(1, 1))
        assertEquals(AdminMenuSetupPhase.READY, initialAdminSetupPhase(0, 0))
    }

    @Test
    fun afterAgeSelected_multipleMenuTypes_needsMenuType() {
        assertEquals(AdminMenuSetupPhase.PICK_MENU_TYPE, phaseAfterAgeSelected(2))
    }

    @Test
    fun afterAgeSelected_singleMenuType_ready() {
        assertEquals(AdminMenuSetupPhase.READY, phaseAfterAgeSelected(1))
    }

    @Test
    fun populatedPairs_onlyWeekPayloadWithDishes() {
        val data = MenuSchoolAdminData(
            ageGroups = listOf(
                MenuParentsAgeGroup(id = 3, name = "Школа"),
                MenuParentsAgeGroup(id = 4, name = "Дитсадок")
            ),
            menuTypes = listOf(
                MenuParentsMenuType(id = 4, name = "Основне"),
                MenuParentsMenuType(id = 5, name = "Інше")
            ),
            dishGroups = emptyList(),
            dishTypes = emptyList(),
            measures = emptyList(),
            days = listOf(
                MenuSchoolAdminDay(
                    date = "2026-05-04",
                    eatings = listOf(
                        MenuSchoolAdminEating(
                            eatingId = 6,
                            menuTypes = listOf(
                                MenuSchoolAdminMenuType(
                                    menuTypeId = 4,
                                    ageGroups = listOf(
                                        MenuSchoolAdminAgeGroup(
                                            ageGroupId = 3,
                                            dishTypes = listOf(
                                                MenuSchoolAdminDishType(
                                                    dishTypeId = 10,
                                                    items = listOf(
                                                        MenuSchoolAdminItem(id = 1, name = "Суп")
                                                    )
                                                )
                                            )
                                        ),
                                        MenuSchoolAdminAgeGroup(
                                            ageGroupId = 4,
                                            dishTypes = listOf(
                                                MenuSchoolAdminDishType(dishTypeId = 10, items = emptyList())
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )
        assertEquals(setOf(4 to 3), computePopulatedAdminMenuPairs(data))
    }

    @Test
    fun populatedPairs_includesTablewareOnlyMeal() {
        val data = MenuSchoolAdminData(
            ageGroups = listOf(MenuParentsAgeGroup(id = 3, name = "Школа")),
            menuTypes = listOf(MenuParentsMenuType(id = 4, name = "Основне")),
            dishGroups = emptyList(),
            dishTypes = emptyList(),
            measures = emptyList(),
            days = listOf(
                MenuSchoolAdminDay(
                    date = "2026-05-04",
                    eatings = listOf(
                        MenuSchoolAdminEating(
                            eatingId = 6,
                            menuTypes = listOf(
                                MenuSchoolAdminMenuType(
                                    menuTypeId = 4,
                                    ageGroups = listOf(
                                        MenuSchoolAdminAgeGroup(
                                            ageGroupId = 3,
                                            dishTypes = emptyList()
                                        )
                                    ),
                                    tableware = listOf(
                                        MenuSchoolAdminTableware(
                                            id = 1,
                                            tablewareId = 9,
                                            name = "Лоток"
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )
        assertTrue(computePopulatedAdminMenuPairs(data).contains(4 to 3))
    }

    @Test
    fun populatedPairs_emptyDays() {
        val data = MenuSchoolAdminData(
            ageGroups = listOf(MenuParentsAgeGroup(id = 3, name = "Школа")),
            menuTypes = listOf(MenuParentsMenuType(id = 4, name = "Основне")),
            dishGroups = emptyList(),
            dishTypes = emptyList(),
            measures = emptyList(),
            days = emptyList()
        )
        assertTrue(computePopulatedAdminMenuPairs(data).isEmpty())
    }

    @Test
    fun eatingIdsWithSchoolMenuPayload_skipsEmptyEatings() {
        val data = MenuSchoolAdminData(
            ageGroups = emptyList(),
            menuTypes = emptyList(),
            dishGroups = listOf(
                MenuParentsDishGroup(id = 6, name = "Сніданок"),
                MenuParentsDishGroup(id = 8, name = "Обід"),
                MenuParentsDishGroup(id = 10, name = "Вечеря")
            ),
            dishTypes = emptyList(),
            measures = emptyList(),
            days = listOf(
                MenuSchoolAdminDay(
                    date = "2026-05-04",
                    eatings = listOf(
                        MenuSchoolAdminEating(
                            eatingId = 6,
                            menuTypes = listOf(
                                MenuSchoolAdminMenuType(
                                    menuTypeId = 4,
                                    ageGroups = listOf(
                                        MenuSchoolAdminAgeGroup(
                                            ageGroupId = 3,
                                            dishTypes = listOf(
                                                MenuSchoolAdminDishType(
                                                    dishTypeId = 10,
                                                    items = listOf(
                                                        MenuSchoolAdminItem(id = 1, name = "Суп")
                                                    )
                                                )
                                            )
                                        )
                                    )
                                )
                            )
                        ),
                        MenuSchoolAdminEating(eatingId = 8, menuTypes = emptyList())
                    )
                )
            )
        )
        assertEquals(setOf(6), eatingIdsWithSchoolMenuPayload(data))
    }
}
