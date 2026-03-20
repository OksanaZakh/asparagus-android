package com.catering.asparagus.ui.screens.menu

import org.junit.Assert.assertEquals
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
}
