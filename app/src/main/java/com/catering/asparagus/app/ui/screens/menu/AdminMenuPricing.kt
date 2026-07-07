package com.catering.asparagus.app.ui.screens.menu

import com.catering.asparagus.app.domain.models.MenuSchoolAdminDishType
import com.catering.asparagus.app.domain.models.SchoolOrderItem
import com.catering.asparagus.app.domain.models.TablewareItem
import kotlin.math.roundToLong

/**
 * Indices of [MenuSchoolAdminDishType] rows that represent "main" dishes for complex-meal counting.
 * If the API marks none, uses the second group when there are at least two (typical: soup + main).
 */
internal fun resolveMainDishSectionIndices(sectionDishTypes: List<MenuSchoolAdminDishType>): Set<Int> {
    val marked = sectionDishTypes.mapIndexedNotNull { i, sec -> i.takeIf { sec.isMain == 1 } }.toMutableSet()
    if (marked.isEmpty() && sectionDishTypes.isNotEmpty()) {
        marked.add(if (sectionDishTypes.size > 1) 1 else 0)
    }
    return marked
}

/**
 * Total dish price in kopiykas for school admin cart/summary.
 * When [ageGroupPriceKopiykas] > 0, uses complex pricing: price × sum of quantities in sections with [DishTypeSection.countsTowardComplex].
 */
internal fun computeAdminMenuDishTotalKopiykas(
    ageGroupPriceKopiykas: Int,
    menuSections: List<DishTypeSection>,
    getQuantity: (Int) -> Int
): Long {
    if (ageGroupPriceKopiykas > 0) {
        val complexCount = menuSections
            .filter { it.countsTowardComplex }
            .sumOf { section -> section.items.sumOf { getQuantity(it.id) } }
        return ageGroupPriceKopiykas.toLong() * complexCount.toLong()
    }
    var dishKopiykas = 0L
    menuSections.forEach { section ->
        section.items.forEach { item ->
            val q = getQuantity(item.id)
            if (q > 0) {
                val unit = if (item.priceG > 0) item.priceG else item.priceT
                dishKopiykas += unit.roundToLong() * q.toLong()
            }
        }
    }
    return dishKopiykas
}

/**
 * Full school-order payload: every dish and tableware row for the slot, including count = 0.
 * Required when admin edits an existing order so the API can reconcile portion balances.
 */
internal fun buildAdminSchoolOrderItems(
    menuSections: List<DishTypeSection>,
    tableware: List<TablewareItem>,
    selectedTablewareIds: Set<Int>,
    getQuantity: (Int) -> Int
): List<SchoolOrderItem> = buildList {
    menuSections.forEach { section ->
        section.items.forEach { item ->
            add(SchoolOrderItem(menuPointId = item.id, count = getQuantity(item.id)))
        }
    }
    tableware.forEach { tw ->
        add(
            SchoolOrderItem(
                menuPointId = tw.id,
                count = if (tw.id in selectedTablewareIds) 1 else 0
            )
        )
    }
}

internal fun sectionTotalPortions(
    section: DishTypeSection,
    getQuantity: (Int) -> Int
): Int = section.items.sumOf { getQuantity(it.id).coerceAtLeast(0) }

/**
 * School admin (complex / age-group price): total portions must match across all dish-type sections.
 */
internal fun adminDishPortionsBalanced(
    menuSections: List<DishTypeSection>,
    getQuantity: (Int) -> Int
): Boolean {
    if (menuSections.size <= 1) return true
    val totals = menuSections.map { sectionTotalPortions(it, getQuantity) }
    return totals.all { it == totals.first() }
}

/**
 * Headcount N for per-dish policy: maximum of portion totals among **required** dish-type sections.
 * [Int.MAX_VALUE] if there are no required sections — optional dishes are not capped by this helper.
 */
internal fun adminPerDishHeadcountN(
    menuSections: List<DishTypeSection>,
    getQuantity: (Int) -> Int
): Int {
    val required = menuSections.filter { it.dishType.required == 1 }
    if (required.isEmpty()) return Int.MAX_VALUE
    return required.maxOf { sectionTotalPortions(it, getQuantity) }
}

/**
 * School admin (per-dish pricing, age-group meal price is zero):
 * - Let N = max total portions among **required** sections (headcount implied by the order).
 * - Every required section must total exactly N — if any mandatory section is below N, invalid.
 * - Each optional section totals at most N.
 * If there are no required dish-type rows, portions are unrestricted (any quantities).
 */
internal fun adminDishPortionsValidPerDishPolicy(
    menuSections: List<DishTypeSection>,
    getQuantity: (Int) -> Int
): Boolean {
    if (menuSections.isEmpty()) return true
    val requiredSections = menuSections.filter { it.dishType.required == 1 }
    val optionalSections = menuSections.filter { it.dishType.required != 1 }
    if (requiredSections.isEmpty()) {
        return true
    }
    val requiredTotals = requiredSections.map { sectionTotalPortions(it, getQuantity) }
    val n = requiredTotals.maxOrNull() ?: 0
    if (!requiredTotals.all { it == n }) return false
    if (!optionalSections.all { sectionTotalPortions(it, getQuantity) <= n }) return false
    return true
}
