package com.catering.asparagus.app.domain.models

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertTrue
import org.junit.Test

class ChangePasswordSerializationTest {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Test
    fun changePasswordRequest_encodesSnakeCaseNewPassword() {
        val req = ChangePasswordRequest(password = "old", newPassword = "newsecret")
        val s = json.encodeToString(req)
        assertTrue(s.contains("\"password\":\"old\""))
        assertTrue(s.contains("\"new_password\":\"newsecret\""))
    }

    @Test
    fun changePasswordResponse_whenDataIsEmptyArray_deserializesSuccess() {
        val raw = """{"success":true,"data":[]}"""
        val r = json.decodeFromString<ChangePasswordResponse>(raw)
        assertTrue(r.success)
    }
}
