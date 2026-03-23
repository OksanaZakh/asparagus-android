package com.catering.asparagus.ui.screens.menu

import com.catering.asparagus.domain.models.MenuSchoolAdminDishType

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
): Double {
    if (ageGroupPriceKopiykas > 0) {
        val complexCount = menuSections
            .filter { it.countsTowardComplex }
            .sumOf { section -> section.items.sumOf { getQuantity(it.id) } }
        return ageGroupPriceKopiykas * complexCount.toDouble()
    }
    var dishKopiykas = 0.0
    menuSections.forEach { section ->
        section.items.forEach { item ->
            val q = getQuantity(item.id)
            if (q > 0) {
                val unit = if (item.priceG > 0) item.priceG else item.priceT
                dishKopiykas += unit * q
            }
        }
    }
    return dishKopiykas
}

/**
 * School admin: total portions per [DishTypeSection] (sum of item quantities in that section) must match
 * across all sections so the meal is ordered as full «complex» sets.
 */
internal fun adminDishPortionsBalanced(
    menuSections: List<DishTypeSection>,
    getQuantity: (Int) -> Int
): Boolean {
    if (menuSections.size <= 1) return true
    val totals = menuSections.map { section ->
        section.items.sumOf { getQuantity(it.id).coerceAtLeast(0) }
    }
    return totals.all { it == totals.first() }
}
