package com.catering.asparagus.app.ui.util

import android.util.Patterns
import com.catering.asparagus.app.R

object Validator {
    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun validateEmail(email: String): UiText? {
        if (email.isBlank()) return null
        return if (!isValidEmail(email)) {
            UiText.StringResource(R.string.auth_enter_valid_email)
        } else null
    }

    fun validatePassword(password: String, minLength: Int = 8): UiText? {
        if (password.isBlank()) return null
        return if (password.length < minLength) {
            UiText.StringResource(R.string.auth_password_min_length_8)
        } else null
    }

    fun validatePhone(phone: String, minDigits: Int = 10, maxDigits: Int = 12): UiText? {
        if (phone.isBlank()) return null
        val digits = phone.filter { it.isDigit() }
        return if (digits.length !in minDigits..maxDigits) {
            UiText.StringResource(R.string.auth_phone_invalid_length)
        } else null
    }

    fun validateVerificationCode(code: String, requiredLength: Int = 6): UiText? {
        if (code.isBlank()) return null
        val digits = code.filter { it.isDigit() }
        return if (digits.length != requiredLength) {
            UiText.StringResource(R.string.auth_verification_code_invalid_length)
        } else null
    }
}
