package com.catering.asparagus.app.ui.screens.menu

import com.catering.asparagus.app.domain.models.MenuDay
import com.catering.asparagus.app.domain.models.MenuDayEating
import com.catering.asparagus.app.domain.models.MenuSchoolAdminData
import com.catering.asparagus.app.domain.models.MenuSchoolAdminEating

/**
 * Admin school menu: pick age group and menu type before the calendar/meals UI when the API exposes multiple options.
 */
enum class AdminMenuSetupPhase {
    /** User must choose an age group from [com.catering.asparagus.app.domain.models.MenuSchoolAdminData.ageGroups]. */
    PICK_AGE,

    /** User must choose a menu type from [com.catering.asparagus.app.domain.models.MenuSchoolAdminData.menuTypes]. */
    PICK_MENU_TYPE,

    /** Selections are fixed; show dates and meal tabs. */
    READY
}

fun initialAdminSetupPhase(ageGroupCount: Int, menuTypeCount: Int): AdminMenuSetupPhase =
    when {
        ageGroupCount > 1 -> AdminMenuSetupPhase.PICK_AGE
        menuTypeCount > 1 -> AdminMenuSetupPhase.PICK_MENU_TYPE
        else -> AdminMenuSetupPhase.READY
    }

fun phaseAfterAgeSelected(menuTypeCount: Int): AdminMenuSetupPhase =
    if (menuTypeCount > 1) AdminMenuSetupPhase.PICK_MENU_TYPE else AdminMenuSetupPhase.READY

/**
 * (menu_type_id, age_group_id) pairs that actually appear under [MenuSchoolAdminData.days] with dishes
 * or optional tableware on the meal (so the admin can still order packaging-only rows when the API sends them).
 * Top-level [MenuSchoolAdminData.ageGroups] / [MenuSchoolAdminData.menuTypes] may list more ids than the week payload.
 */
fun computePopulatedAdminMenuPairs(data: MenuSchoolAdminData): Set<Pair<Int, Int>> {
    val pairs = mutableSetOf<Pair<Int, Int>>()
    for (day in data.days) {
        for (eating in day.eatings) {
            for (mt in eating.menuTypes) {
                val hasTableware = mt.tableware.isNotEmpty()
                for (ag in mt.ageGroups) {
                    val hasDishes = ag.dishTypes.any { dt -> dt.items.isNotEmpty() }
                    if (hasDishes || hasTableware) {
                        pairs.add(mt.menuTypeId to ag.ageGroupId)
                    }
                }
            }
        }
    }
    return pairs
}

private fun MenuSchoolAdminEating.hasMenuPayload(): Boolean =
    menuTypes.any { mt ->
        mt.tableware.isNotEmpty() ||
            mt.ageGroups.any { ag -> ag.dishTypes.any { dt -> dt.items.isNotEmpty() } }
    }

/** [MenuParentsDishGroup.id] values (= `eating_id`) that appear in [MenuSchoolAdminData.days] with dishes or tableware. */
fun eatingIdsWithSchoolMenuPayload(data: MenuSchoolAdminData): Set<Int> =
    data.days.asSequence()
        .flatMap { it.eatings.asSequence() }
        .filter { it.hasMenuPayload() }
        .map { it.eatingId }
        .toSet()

private fun MenuDayEating.hasMenuPayload(): Boolean =
    dishTypes.any { dt -> dt.items.isNotEmpty() }

/** Eating ids that appear in the parent menu week with at least one dish item. */
fun eatingIdsWithParentsMenuPayload(days: List<MenuDay>): Set<Int> =
    days.asSequence()
        .flatMap { it.eatings.asSequence() }
        .filter { it.hasMenuPayload() }
        .map { it.eatingId }
        .toSet()
