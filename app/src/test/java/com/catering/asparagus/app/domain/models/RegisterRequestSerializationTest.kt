package com.catering.asparagus.app.domain.models

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertTrue
import org.junit.Test

class RegisterRequestSerializationTest {

    @Test
    fun registerRequest_whenIsStaffOne_encodesIsStaffField() {
        val req = RegisterRequest(
            name = "a",
            surname = "b",
            patronymic = "c",
            phone = "1234567890",
            code = "school",
            isStaff = 1,
            email = "u@example.com",
            password = "secret123"
        )
        val json = Json.encodeToString(req)
        assertTrue(json.contains("\"is_staff\":1"))
    }

    @Test
    fun registerRequest_whenIsStaffZero_encodesIsStaffField() {
        val req = RegisterRequest(
            name = "a",
            surname = "b",
            patronymic = "c",
            phone = "1234567890",
            code = "school",
            isStaff = 0,
            email = "u@example.com",
            password = "secret123"
        )
        val json = Json.encodeToString(req)
        assertTrue(json.contains("\"is_staff\":0"))
    }
}
