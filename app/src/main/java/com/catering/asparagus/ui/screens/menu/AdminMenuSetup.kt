package com.catering.asparagus.ui.screens.menu

/**
 * Admin school menu: pick age group and menu type before the calendar/meals UI when the API exposes multiple options.
 */
enum class AdminMenuSetupPhase {
    /** User must choose an age group from [com.catering.asparagus.domain.models.MenuSchoolAdminData.ageGroups]. */
    PICK_AGE,

    /** User must choose a menu type from [com.catering.asparagus.domain.models.MenuSchoolAdminData.menuTypes]. */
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
