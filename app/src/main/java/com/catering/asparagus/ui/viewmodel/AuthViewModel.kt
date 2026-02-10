package com.catering.asparagus.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.domain.models.LoginRequest
import com.catering.asparagus.domain.models.RegisterRequest
import com.catering.asparagus.domain.models.VerifyRequest
import com.catering.asparagus.domain.usecases.GetSchoolInfoUseCase
import com.catering.asparagus.domain.usecases.LoginUseCase
import com.catering.asparagus.domain.usecases.RegisterUseCase
import com.catering.asparagus.domain.usecases.VerifyEmailUseCase
import com.catering.asparagus.ui.util.Validator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val verifyEmailUseCase: VerifyEmailUseCase,
    private val getSchoolInfoUseCase: GetSchoolInfoUseCase
) : ViewModel() {

    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var name by mutableStateOf("")
    var surname by mutableStateOf("")
    var patronymic by mutableStateOf("")
    var phone by mutableStateOf("")
    var code by mutableStateOf("")
    var verificationCode by mutableStateOf("")

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    var registrationEmail by mutableStateOf("")
    var showVerification by mutableStateOf(false)

    var emailError by mutableStateOf<String?>(null)
    var passwordError by mutableStateOf<String?>(null)
    var phoneError by mutableStateOf<String?>(null)
    var verificationCodeError by mutableStateOf<String?>(null)

    fun login(onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            
            if (email.isBlank() || password.isBlank()) {
                errorMessage = "Будь ласка, заповніть всі поля"
                isLoading = false
                return@launch
            }

            loginUseCase(LoginRequest(email = email, password = password))
                .onSuccess {
                    // After successful login, fetch school info to update session state
                    getSchoolInfoUseCase()
                        .onSuccess { onSuccess() }
                        .onFailure { error -> errorMessage = error.message }
                }
                .onFailure { error ->
                    errorMessage = error.message
                }
            
            isLoading = false
        }
    }

    fun register() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            if (!validateRegistration()) {
                isLoading = false
                return@launch
            }

            val request = RegisterRequest(
                name = name,
                surname = surname,
                patronymic = patronymic,
                phone = phone,
                code = code,
                isStaff = 0,
                email = email,
                password = password
            )
            
            registerUseCase(request)
                .onSuccess {
                    registrationEmail = email
                    showVerification = true
                }
                .onFailure { error ->
                    errorMessage = error.message
                }
            
            isLoading = false
        }
    }

    fun verifyEmail(email: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            
            if (verificationCode.isBlank()) {
                errorMessage = "Будь ласка, введіть код підтвердження"
                isLoading = false
                return@launch
            }

            val request = VerifyRequest(email = email, code = verificationCode)
            verifyEmailUseCase(request)
                .onSuccess {
                    // After successful verification, we might need to login or fetch school info
                    // For now, just trigger success callback
                    onSuccess()
                }
                .onFailure { error ->
                    errorMessage = error.message
                }
            
            isLoading = false
        }
    }

    fun validateEmail() {
        emailError = Validator.validateEmail(email)
    }

    fun validatePassword() {
        passwordError = Validator.validatePassword(password)
    }

    fun validatePhone() {
        phoneError = Validator.validatePhone(phone)
    }

    fun validateVerificationCode() {
        verificationCodeError = Validator.validateVerificationCode(verificationCode)
    }

    val hasValidationErrors: Boolean
        get() = emailError != null || passwordError != null || phoneError != null || verificationCodeError != null

    fun clearError() {
        errorMessage = null
    }

    private fun validateRegistration(): Boolean {
        if (name.isBlank()) {
            errorMessage = "Будь ласка, введіть ім'я"
            return false
        }
        if (surname.isBlank()) {
            errorMessage = "Будь ласка, введіть прізвище"
            return false
        }
        if (patronymic.isBlank()) {
            errorMessage = "Будь ласка, введіть по батькові"
            return false
        }
        if (phone.isBlank()) {
            errorMessage = "Будь ласка, введіть телефон"
            return false
        }
        val digits = phone.filter { it.isDigit() }
        if (digits.length !in 10..12) {
            errorMessage = "Телефон повинен містити від 10 до 12 цифр"
            return false
        }
        if (!Validator.isValidEmail(email)) {
            errorMessage = "Будь ласка, введіть коректний email"
            return false
        }
        if (password.length < 8) {
            errorMessage = "Пароль повинен містити мінімум 8 символів"
            return false
        }
        return true
    }
}
