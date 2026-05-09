package com.catering.asparagus.app.ui.screens.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Interface for auth screens that can be satisfied by AuthViewModel or PreviewAuthState.
 */
interface LoginScreenState {
    var email: String
    var password: String
    var emailError: String?
    var passwordError: String?
    var errorMessage: String?
    var isLoading: Boolean
    fun validateEmail()
    fun validatePassword()
    val hasValidationErrors: Boolean
    fun login(onSuccess: () -> Unit)
    fun clearError()
}

interface RegistrationScreenState {
    var name: String
    var surname: String
    var patronymic: String
    var email: String
    var phone: String
    var password: String
    var code: String
    var emailError: String?
    var phoneError: String?
    var passwordError: String?
    var errorMessage: String?
    var isLoading: Boolean
    var showVerification: Boolean
    fun validateEmail()
    fun validatePassword()
    fun validatePhone()
    val hasValidationErrors: Boolean
    fun register()
}

interface EmailVerificationScreenState {
    var verificationCode: String
    var verificationCodeError: String?
    var isLoading: Boolean
    var errorMessage: String?
    fun validateVerificationCode()
    fun verifyEmail(email: String, onSuccess: () -> Unit)
}

/**
 * Fake auth state for Compose previews.
 */
class PreviewAuthState : LoginScreenState, RegistrationScreenState, EmailVerificationScreenState {
    override var email by mutableStateOf("user@example.com")
    override var password by mutableStateOf("")
    override var name by mutableStateOf("Іван")
    override var surname by mutableStateOf("Петренко")
    override var patronymic by mutableStateOf("Олексійович")
    override var phone by mutableStateOf("+380501234567")
    override var code by mutableStateOf("")
    override var verificationCode by mutableStateOf("")

    override var isLoading by mutableStateOf(false)
    override var errorMessage by mutableStateOf<String?>(null)
    var registrationEmail by mutableStateOf("")
    override var showVerification by mutableStateOf(false)

    override var emailError by mutableStateOf<String?>(null)
    override var passwordError by mutableStateOf<String?>(null)
    override var phoneError by mutableStateOf<String?>(null)
    override var verificationCodeError by mutableStateOf<String?>(null)

    override val hasValidationErrors: Boolean
        get() = emailError != null || passwordError != null || phoneError != null || verificationCodeError != null

    override fun validateEmail() {}
    override fun validatePassword() {}
    override fun validatePhone() {}
    override fun validateVerificationCode() {}
    override fun login(onSuccess: () -> Unit) {}
    override fun register() {}
    override fun verifyEmail(email: String, onSuccess: () -> Unit) {}
    override fun clearError() {
        errorMessage = null
    }
}
