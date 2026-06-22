package com.catering.asparagus.app.ui.screens.home

import com.catering.asparagus.app.domain.models.ParentAllOrderItem
import com.catering.asparagus.app.domain.models.ParentAllOrdersData
import com.catering.asparagus.app.domain.models.ParentAllOrdersEater

data class ParentManagementSummary(
    val eatersWithOrders: Int,
    val totalOrderItems: Int
)

data class ParentManagementOrderSubgroup(
    val title: String,
    val itemNames: List<String>
)

data class ParentManagementEaterRow(
    val eaterId: Int,
    val fullName: String,
    val subgroups: List<ParentManagementOrderSubgroup>
)

data class ParentManagementGroupSection(
    val groupId: Int,
    val title: String,
    val eaterCount: Int,
    val eaters: List<ParentManagementEaterRow>
)

data class ParentManagementContent(
    val summary: ParentManagementSummary,
    val eaterGroups: List<ParentManagementGroupSection>,
    val isEmpty: Boolean
)

fun buildParentManagementContent(
    data: ParentAllOrdersData,
    selectedEaterGroupId: Int?,
    tablewareGroupName: String,
    dishFallbackName: String,
    groupFallbackName: (Int) -> String
): ParentManagementContent {
    val ordersByEaterId = data.orders.associate { it.eaterId to it.order }
    val groupNameById = data.eaterGroups.associate { it.id to it.name }

    val eatersByGroupId = data.eaters.groupBy { it.eaterGroupId }
    val visibleGroupIds = when (selectedEaterGroupId) {
        null -> data.eaterGroups.map { it.id }.toSet()
        else -> setOf(selectedEaterGroupId)
    }

    val sections = visibleGroupIds.mapNotNull { groupId ->
        val groupEaters = eatersByGroupId[groupId].orEmpty()
        val eatersWithOrders = groupEaters.mapNotNull { eater ->
            val items = ordersByEaterId[eater.id].orEmpty()
            if (items.isEmpty()) return@mapNotNull null
            ParentManagementEaterRow(
                eaterId = eater.id,
                fullName = formatEaterFullName(eater),
                subgroups = groupOrderItems(
                    items = items,
                    tablewareGroupName = tablewareGroupName,
                    dishFallbackName = dishFallbackName
                )
            )
        }.sortedBy { it.fullName.lowercase() }

        if (eatersWithOrders.isEmpty()) return@mapNotNull null

        ParentManagementGroupSection(
            groupId = groupId,
            title = groupNameById[groupId] ?: groupFallbackName(groupId),
            eaterCount = eatersWithOrders.size,
            eaters = eatersWithOrders
        )
    }.sortedBy { it.title.lowercase() }

    val allVisibleEaters = sections.flatMap { it.eaters }
    val totalItems = allVisibleEaters.sumOf { eater ->
        eater.subgroups.sumOf { it.itemNames.size }
    }

    return ParentManagementContent(
        summary = ParentManagementSummary(
            eatersWithOrders = allVisibleEaters.size,
            totalOrderItems = totalItems
        ),
        eaterGroups = sections,
        isEmpty = sections.isEmpty()
    )
}

private fun formatEaterFullName(eater: ParentAllOrdersEater): String =
    listOf(eater.surname, eater.name, eater.patronymic)
        .filter { it.isNotBlank() }
        .joinToString(" ")

private fun groupOrderItems(
    items: List<ParentAllOrderItem>,
    tablewareGroupName: String,
    dishFallbackName: String
): List<ParentManagementOrderSubgroup> {
    val grouped = linkedMapOf<String, MutableList<String>>()
    items.forEach { item ->
        val subgroupTitle = when (item.type) {
            "tableware" -> tablewareGroupName
            "dish" -> item.dishTypeName?.takeIf { it.isNotBlank() } ?: dishFallbackName
            else -> item.dishTypeName?.takeIf { it.isNotBlank() } ?: dishFallbackName
        }
        val itemName = when (item.type) {
            "tableware" -> item.tablewareName.orEmpty()
            else -> item.dishName.orEmpty()
        }.takeIf { it.isNotBlank() } ?: return@forEach
        grouped.getOrPut(subgroupTitle) { mutableListOf() }.add(itemName)
    }
    return grouped.map { (title, names) ->
        ParentManagementOrderSubgroup(title = title, itemNames = names)
    }
}
