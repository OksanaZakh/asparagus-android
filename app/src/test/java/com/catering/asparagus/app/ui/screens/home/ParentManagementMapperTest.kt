package com.catering.asparagus.app.ui.screens.home

import com.catering.asparagus.app.domain.models.ParentAllOrderItem
import com.catering.asparagus.app.domain.models.ParentAllOrdersData
import com.catering.asparagus.app.domain.models.ParentAllOrdersEater
import com.catering.asparagus.app.domain.models.ParentAllOrdersEaterGroup
import com.catering.asparagus.app.domain.models.ParentAllOrdersEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ParentManagementMapperTest {

    @Test
    fun buildParentManagementContent_withoutGroupFilter_aggregatesSummaryAndSections() {
        val data = sampleData()

        val content = buildParentManagementContent(
            data = data,
            selectedEaterGroupId = null,
            tablewareGroupName = TABLEWARE,
            dishFallbackName = DISH_FALLBACK,
            groupFallbackName = { "Group $it" }
        )

        assertEquals(2, content.summary.eatersWithOrders)
        assertEquals(3, content.summary.totalOrderItems)
        assertEquals(2, content.eaterGroups.size)
        val groupB = content.eaterGroups.first { it.groupId == 3 }
        assertEquals("11-Б", groupB.title)
        assertEquals(1, groupB.eaterCount)
        assertEquals("Васин Женя Петрович", groupB.eaters.first().fullName)
    }

    @Test
    fun buildParentManagementContent_withGroupFilter_limitsVisibleEaters() {
        val data = sampleData()

        val content = buildParentManagementContent(
            data = data,
            selectedEaterGroupId = 3,
            tablewareGroupName = TABLEWARE,
            dishFallbackName = DISH_FALLBACK,
            groupFallbackName = { "Group $it" }
        )

        assertEquals(1, content.summary.eatersWithOrders)
        assertEquals(2, content.summary.totalOrderItems)
        assertEquals(1, content.eaterGroups.size)
        assertEquals(3, content.eaterGroups.first().groupId)
    }

    @Test
    fun buildParentManagementContent_groupsTablewareAndDishTypes() {
        val data = sampleData()

        val eater = buildParentManagementContent(
            data = data,
            selectedEaterGroupId = 3,
            tablewareGroupName = TABLEWARE,
            dishFallbackName = DISH_FALLBACK,
            groupFallbackName = { "Group $it" }
        ).eaterGroups.first().eaters.first()

        assertEquals(2, eater.subgroups.size)
        assertEquals("Напій", eater.subgroups[0].title)
        assertEquals(listOf("Какао з молоком"), eater.subgroups[0].itemNames)
        assertEquals(TABLEWARE, eater.subgroups[1].title)
        assertEquals(listOf("виделка"), eater.subgroups[1].itemNames)
    }

    @Test
    fun buildParentManagementContent_whenNoOrders_isEmpty() {
        val data = ParentAllOrdersData(
            eaters = listOf(
                ParentAllOrdersEater(
                    id = 1,
                    name = "Женя",
                    surname = "Васин",
                    patronymic = "Петрович",
                    eaterGroupId = 3
                )
            ),
            eaterGroups = listOf(ParentAllOrdersEaterGroup(id = 3, name = "11-Б")),
            orders = emptyList()
        )

        val content = buildParentManagementContent(
            data = data,
            selectedEaterGroupId = null,
            tablewareGroupName = TABLEWARE,
            dishFallbackName = DISH_FALLBACK,
            groupFallbackName = { "Group $it" }
        )

        assertTrue(content.isEmpty)
        assertEquals(0, content.summary.eatersWithOrders)
        assertEquals(0, content.summary.totalOrderItems)
    }

    private fun sampleData(): ParentAllOrdersData = ParentAllOrdersData(
        eaters = listOf(
            ParentAllOrdersEater(
                id = 1,
                name = "Женя",
                surname = "Васин",
                patronymic = "Петрович",
                eaterGroupId = 3
            ),
            ParentAllOrdersEater(
                id = 2,
                name = "Іван",
                surname = "Коваль",
                patronymic = "",
                eaterGroupId = 4
            )
        ),
        eaterGroups = listOf(
            ParentAllOrdersEaterGroup(id = 3, name = "11-Б"),
            ParentAllOrdersEaterGroup(id = 4, name = "10-А")
        ),
        orders = listOf(
            ParentAllOrdersEntry(
                eaterId = 1,
                order = listOf(
                    ParentAllOrderItem(
                        type = "dish",
                        dishTypeName = "Напій",
                        dishName = "Какао з молоком"
                    ),
                    ParentAllOrderItem(
                        type = "tableware",
                        tablewareName = "виделка"
                    )
                )
            ),
            ParentAllOrdersEntry(
                eaterId = 2,
                order = listOf(
                    ParentAllOrderItem(
                        type = "dish",
                        dishTypeName = "Суп",
                        dishName = "Борщ"
                    )
                )
            )
        )
    )

    companion object {
        private const val TABLEWARE = "Прибори та упаковка"
        private const val DISH_FALLBACK = "Страви"
    }
}
