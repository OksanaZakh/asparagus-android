package com.catering.asparagus.ui.util

import android.util.Patterns

object Validator {
    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun validateEmail(email: String): String? {
        if (email.isBlank()) return null
        return if (!isValidEmail(email)) "Будь ласка, введіть коректний email" else null
    }

    fun validatePassword(password: String, minLength: Int = 8): String? {
        if (password.isBlank()) return null
        return if (password.length < minLength) "Пароль повинен містити мінімум 8 символів" else null
    }

    fun validatePhone(phone: String, minDigits: Int = 10, maxDigits: Int = 12): String? {
        if (phone.isBlank()) return null
        val digits = phone.filter { it.isDigit() }
        return if (digits.length !in minDigits..maxDigits) {
            "Телефон повинен містити від 10 до 12 цифр"
        } else null
    }

    fun validateVerificationCode(code: String, requiredLength: Int = 6): String? {
        if (code.isBlank()) return null
        val digits = code.filter { it.isDigit() }
        return if (digits.length != requiredLength) {
            "Код повинен містити 6 цифр"
        } else null
    }
}
