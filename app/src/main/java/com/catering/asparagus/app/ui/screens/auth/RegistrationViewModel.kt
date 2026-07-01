package com.catering.asparagus.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.R
import com.catering.asparagus.app.domain.models.RegisterRequest
import com.catering.asparagus.app.domain.usecases.RegisterUseCase
import com.catering.asparagus.app.ui.util.UiText
import com.catering.asparagus.app.ui.util.Validator
import com.catering.asparagus.app.ui.util.shouldNavigateToEmailVerification
import com.catering.asparagus.app.ui.util.shouldRetryRegistrationAsNonStaff
import com.catering.asparagus.app.ui.util.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegistrationUiState(
    val name: String = "",
    val surname: String = "",
    val patronymic: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val code: String = "",
    val privacyAgreed: Boolean = false,
    val isInstitutionStaff: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: UiText? = null,
    val emailError: UiText? = null,
    val passwordError: UiText? = null,
    val phoneError: UiText? = null,
    val showVerification: Boolean = false,
    val pendingDuplicateVerification: Boolean = false
)

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState: StateFlow<RegistrationUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }
    fun onSurnameChange(value: String) = _uiState.update { it.copy(surname = value) }
    fun onPatronymicChange(value: String) = _uiState.update { it.copy(patronymic = value) }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, emailError = null) }
    fun onPhoneChange(value: String) = _uiState.update { it.copy(phone = value, phoneError = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, passwordError = null) }
    fun onCodeChange(value: String) = _uiState.update { it.copy(code = value) }
    fun onPrivacyAgreementChange(value: Boolean) = _uiState.update { it.copy(privacyAgreed = value) }
    fun onInstitutionStaffChange(value: Boolean) = _uiState.update { it.copy(isInstitutionStaff = value) }

    fun onRegisterClick() {
        val state = _uiState.value
        if (!validate(state)) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val request = buildRegisterRequest(state)
            val result = registerUseCase(request)
            val finalResult = if (
                result.isFailure &&
                state.isInstitutionStaff &&
                result.exceptionOrNull()?.shouldRetryRegistrationAsNonStaff() == true
            ) {
                registerUseCase(request.copy(isStaff = 0))
            } else {
                result
            }

            handleRegistrationResult(finalResult)
        }
    }

    private fun buildRegisterRequest(state: RegistrationUiState): RegisterRequest =
        RegisterRequest(
            name = state.name,
            surname = state.surname,
            patronymic = state.patronymic,
            phone = state.phone,
            code = state.code,
            isStaff = if (state.isInstitutionStaff) 1 else 0,
            email = state.email,
            password = state.password
        )

    private fun handleRegistrationResult(result: Result<*>) {
        result
            .onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        showVerification = true,
                        pendingDuplicateVerification = false
                    )
                }
            }
            .onFailure { error ->
                if (error.shouldNavigateToEmailVerification()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            showVerification = true,
                            pendingDuplicateVerification = true
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.toUiText()
                        )
                    }
                }
            }
    }

    fun onVerificationShown() {
        _uiState.update { it.copy(showVerification = false, pendingDuplicateVerification = false) }
    }

    fun onClearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun validate(state: RegistrationUiState): Boolean {
        var isValid = true
        var emailError: UiText? = null
        var passwordError: UiText? = null
        var phoneError: UiText? = null
        var errorMessage: UiText? = null

        if (state.name.isBlank()) {
            errorMessage = UiText.StringResource(R.string.auth_enter_name_error)
            isValid = false
        } else if (state.surname.isBlank()) {
            errorMessage = UiText.StringResource(R.string.auth_enter_surname_error)
            isValid = false
        } else if (state.patronymic.isBlank()) {
            errorMessage = UiText.StringResource(R.string.auth_enter_patronymic_error)
            isValid = false
        } else if (state.phone.isBlank()) {
            errorMessage = UiText.StringResource(R.string.auth_enter_phone_error)
            isValid = false
        } else {
            val digits = state.phone.filter { it.isDigit() }
            if (digits.length !in 10..12) {
                phoneError = UiText.StringResource(R.string.auth_phone_invalid_length)
                isValid = false
            }
        }

        if (isValid) {
            val emailValidation = Validator.validateEmail(state.email)
            if (emailValidation != null) {
                emailError = emailValidation
                isValid = false
            }

            val passwordValidation = Validator.validatePassword(state.password)
            if (passwordValidation != null) {
                passwordError = passwordValidation
                isValid = false
            }
        }

        _uiState.update {
            it.copy(
                emailError = emailError,
                passwordError = passwordError,
                phoneError = phoneError,
                errorMessage = errorMessage
            )
        }

        return isValid
    }
}
