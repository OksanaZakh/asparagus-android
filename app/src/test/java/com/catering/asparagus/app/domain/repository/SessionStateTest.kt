package com.catering.asparagus.app.domain.repository

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionStateTest {

    @Test
    fun showsManagementTab_adminRole_isTrue() {
        val state = SessionState(userRole = "admin", viewOrders = false)
        assertTrue(state.showsManagementTab)
    }

    @Test
    fun showsManagementTab_parentWithViewOrders_isTrue() {
        val state = SessionState(userRole = "parent", viewOrders = true)
        assertTrue(state.showsManagementTab)
    }

    @Test
    fun showsManagementTab_parentWithoutViewOrders_isFalse() {
        val state = SessionState(userRole = "parent", viewOrders = false)
        assertFalse(state.showsManagementTab)
    }
}
