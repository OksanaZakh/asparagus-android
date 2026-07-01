package com.catering.asparagus.app.ui.screens.home

import com.catering.asparagus.app.domain.models.StatOrdersData
import com.catering.asparagus.app.domain.models.StatOrdersDishType
import com.catering.asparagus.app.domain.models.StatOrdersEating
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private fun resolveMainDishTypeIndices(dishTypes: List<StatOrdersDishType>): Set<Int> {
    val n = dishTypes.size
    if (n == 0) return emptySet()
    if (dishTypes.any { it.isMain != 0 }) {
        return dishTypes.indices.filter { dishTypes[it].isMain != 0 }.toSet()
    }
    if (n >= 2) return setOf(1)
    return setOf(0)
}

private fun mainSectionsOrderedSum(dishTypes: List<StatOrdersDishType>): Int {
    val mainIdx = resolveMainDishTypeIndices(dishTypes)
    var sum = 0
    dishTypes.forEachIndexed { idx, dishType ->
        if (idx !in mainIdx) return@forEachIndexed
        dishType.items.forEach { item ->
            if (item.ordered > 0) sum += item.ordered
        }
    }
    return sum
}

data class ManagementSummary(
    val totalOrdered: Int,
    val totalPriceCents: Long
)

data class ManagementDishRow(
    val id: Int,
    val name: String,
    val ordered: Int,
    val portionOutput: String,
    val menuTypeId: Int
)

data class ManagementDishTypeGroup(
    val dishTypeName: String,
    val items: List<ManagementDishRow>
)

data class ManagementDayBreakdown(
    val date: String,
    val dateLabel: String,
    val orderedTotal: Int,
    val priceTotalCents: Long,
    val groups: List<ManagementDishTypeGroup>,
)

data class ManagementEatingSection(
    val eatingId: Int,
    val title: String,
    val orderedTotal: Int,
    val priceTotalCents: Long,
    val groups: List<ManagementDishTypeGroup>,
    val dayBreakdown: List<ManagementDayBreakdown> = emptyList(),
    val isDimmed: Boolean
)

data class ManagementChartSlice(
    val eatingId: Int,
    val title: String,
    val ordered: Int
)

data class ManagementContent(
    val summary: ManagementSummary,
    val sections: List<ManagementEatingSection>,
    val chartSlices: List<ManagementChartSlice>,
    val isMultiDay: Boolean = false,
)

private data class EatingSectionDetails(
    val groups: List<ManagementDishTypeGroup>,
    val orderedTotal: Int,
    val priceTotalCents: Long,
)

private val managementDateLabelFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

fun formatManagementDateLabel(isoDate: String): String = runCatching {
    LocalDate.parse(isoDate).format(managementDateLabelFormatter)
}.getOrDefault(isoDate)

fun isMultiDayManagementPeriod(data: StatOrdersData): Boolean =
    data.startDate != data.endDate && data.days.isNotEmpty()

fun buildManagementContent(
    data: StatOrdersData,
    selectedAgeGroupId: Int?,
    selectedMenuTypeId: Int?
): ManagementContent {
    val selectedAgeGroup = data.ageGroups.firstOrNull { it.id == selectedAgeGroupId }
    val dishGroupNameById = data.dishGroups.associate { it.id to it.name }
    val dishTypeNameById = data.dishTypes.associate { it.id to it.name }
    val menuTypeNameById = data.menuTypes.associate { it.id to it.name }
    val measureNameById = data.measures.associate { it.id to it.name }
    val multiDay = isMultiDayManagementPeriod(data)

    val sections = data.eatings.map { eating ->
        val aggregated = buildEatingSectionDetails(
            eating = eating,
            dishTypeNameById = dishTypeNameById,
            menuTypeNameById = menuTypeNameById,
            measureNameById = measureNameById,
            selectedAgeGroupId = selectedAgeGroupId,
            selectedMenuTypeId = selectedMenuTypeId,
        )

        val dayBreakdown = if (multiDay) {
            data.days.map { day ->
                val dayEating = day.eatings.firstOrNull { it.eatingId == eating.eatingId }
                    ?: StatOrdersEating(eatingId = eating.eatingId)
                val dayDetails = buildEatingSectionDetails(
                    eating = dayEating,
                    dishTypeNameById = dishTypeNameById,
                    menuTypeNameById = menuTypeNameById,
                    measureNameById = measureNameById,
                    selectedAgeGroupId = selectedAgeGroupId,
                    selectedMenuTypeId = selectedMenuTypeId,
                )
                ManagementDayBreakdown(
                    date = day.date,
                    dateLabel = formatManagementDateLabel(day.date),
                    orderedTotal = dayDetails.orderedTotal,
                    priceTotalCents = dayDetails.priceTotalCents,
                    groups = dayDetails.groups,
                )
            }
        } else {
            emptyList()
        }

        val title = dishGroupNameById[eating.eatingId] ?: "Прийом ${eating.eatingId}"
        val isDimmed = selectedAgeGroup?.staff == 0 || aggregated.orderedTotal == 0

        ManagementEatingSection(
            eatingId = eating.eatingId,
            title = title,
            orderedTotal = aggregated.orderedTotal,
            priceTotalCents = aggregated.priceTotalCents,
            groups = if (multiDay) emptyList() else aggregated.groups,
            dayBreakdown = dayBreakdown,
            isDimmed = isDimmed,
        )
    }

    val totalOrdered = sections.sumOf { it.orderedTotal }
    val totalPriceCents = sections.sumOf { it.priceTotalCents }
    val chartSlices = sections
        .filter { it.orderedTotal > 0 }
        .map { ManagementChartSlice(it.eatingId, it.title, it.orderedTotal) }

    return ManagementContent(
        summary = ManagementSummary(totalOrdered = totalOrdered, totalPriceCents = totalPriceCents),
        sections = sections,
        chartSlices = chartSlices,
        isMultiDay = multiDay,
    )
}

private fun buildEatingSectionDetails(
    eating: StatOrdersEating,
    dishTypeNameById: Map<Int, String>,
    menuTypeNameById: Map<Int, String>,
    measureNameById: Map<Int, String>,
    selectedAgeGroupId: Int?,
    selectedMenuTypeId: Int?,
): EatingSectionDetails {
    val groupedRows = linkedMapOf<Pair<Int, Int>, MutableMap<Int, ManagementDishRow>>()
    var orderedTotal = 0
    var priceTotalCents = 0L

    eating.menuTypes
        .asSequence()
        .filter { selectedMenuTypeId == null || it.menuTypeId == selectedMenuTypeId }
        .forEach { menuType ->
            menuType.ageGroups
                .asSequence()
                .filter { selectedAgeGroupId == null || it.ageGroupId == selectedAgeGroupId }
                .forEach { ageGroup ->
                    ageGroup.dishTypes.forEach { dishType ->
                        val bucketKey = dishType.dishTypeId to menuType.menuTypeId
                        val bucket = groupedRows.getOrPut(bucketKey) { linkedMapOf() }
                        dishType.items.forEach { item ->
                            if (item.ordered <= 0) return@forEach
                            orderedTotal += item.ordered
                            val existing = bucket[item.id]
                            if (existing == null) {
                                bucket[item.id] = ManagementDishRow(
                                    id = item.id,
                                    name = item.name,
                                    ordered = item.ordered,
                                    portionOutput = if (item.count > 0) {
                                        "${item.count} ${measureNameById[item.measureId] ?: "шт"}"
                                    } else {
                                        ""
                                    },
                                    menuTypeId = menuType.menuTypeId
                                )
                            } else {
                                bucket[item.id] = existing.copy(ordered = existing.ordered + item.ordered)
                            }
                        }
                    }
                    if (ageGroup.price > 0) {
                        priceTotalCents += ageGroup.price.toLong() * mainSectionsOrderedSum(ageGroup.dishTypes)
                    } else {
                        ageGroup.dishTypes.forEach { dishType ->
                            val unitPrice = dishType.price.toLong()
                            if (unitPrice <= 0L) return@forEach
                            dishType.items.forEach { item ->
                                if (item.ordered > 0) {
                                    priceTotalCents += unitPrice * item.ordered
                                }
                            }
                        }
                    }
                }
        }

    val groups = groupedRows.map { (key, itemsMap) ->
        val dishTypeName = dishTypeNameById[key.first] ?: key.first.toString()
        val menuTypeName = menuTypeNameById[key.second] ?: key.second.toString()
        ManagementDishTypeGroup(
            dishTypeName = "$dishTypeName • $menuTypeName",
            items = itemsMap.values.sortedByDescending { it.ordered }
        )
    }

    return EatingSectionDetails(
        groups = groups,
        orderedTotal = orderedTotal,
        priceTotalCents = priceTotalCents,
    )
}
