package com.catering.asparagus.app.domain.serialization

import com.catering.asparagus.app.domain.models.UserProfile
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FlexibleBooleanSerializerTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun viewOrders_decodesIntOneAsTrue() {
        val profile = decodeProfile(""" "view_orders": 1 """)
        assertEquals(true, profile.viewOrders)
        assertTrue(profile.viewOrders.isEnabledFlag())
    }

    @Test
    fun viewOrders_decodesIntZeroAsFalse() {
        val profile = decodeProfile(""" "view_orders": 0 """)
        assertEquals(false, profile.viewOrders)
        assertFalse(profile.viewOrders.isEnabledFlag())
    }

    @Test
    fun viewOrders_decodesBooleanTrue() {
        val profile = decodeProfile(""" "view_orders": true """)
        assertEquals(true, profile.viewOrders)
    }

    @Test
    fun viewOrders_decodesBooleanFalse() {
        val profile = decodeProfile(""" "view_orders": false """)
        assertEquals(false, profile.viewOrders)
    }

    @Test
    fun viewOrders_decodesNullAsNull() {
        val profile = decodeProfile(""" "view_orders": null """)
        assertNull(profile.viewOrders)
        assertFalse(profile.viewOrders.isEnabledFlag())
    }

    @Test
    fun viewOrders_missingField_defaultsToNull() {
        val profile = decodeProfile("")
        assertNull(profile.viewOrders)
    }

    private fun decodeProfile(viewOrdersField: String): UserProfile {
        val trailingComma = if (viewOrdersField.isBlank()) "" else ","
        return json.decodeFromString(
            """
            {
              "id": 1,
              "name": "Test",
              "surname": "User",
              "patronymic": "",
              "phone": "123",
              "email": "test@example.com",
              "school_id": 1$trailingComma
              $viewOrdersField
            }
            """.trimIndent()
        )
    }
}
