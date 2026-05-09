package com.catering.asparagus.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.R
import com.catering.asparagus.app.domain.models.ResetPasswordRequest
import com.catering.asparagus.app.domain.usecases.ResetPasswordUseCase
import com.catering.asparagus.app.ui.util.UiText
import com.catering.asparagus.app.ui.util.Validator
import com.catering.asparagus.app.ui.util.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResetPasswordUiState(
    val code: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: UiText? = null,
    val codeError: UiText? = null,
    val newPasswordError: UiText? = null,
    val confirmPasswordError: UiText? = null
)

@HiltViewModel
class ResetPasswordViewModel @Inject constructor(
    private val resetPasswordUseCase: ResetPasswordUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResetPasswordUiState())
    val uiState: StateFlow<ResetPasswordUiState> = _uiState.asStateFlow()

    fun onCodeChange(value: String) {
        _uiState.update { it.copy(code = value, codeError = null) }
    }

    fun onNewPasswordChange(value: String) {
        _uiState.update { it.copy(newPassword = value, newPasswordError = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null) }
    }

    fun onClearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onSubmit(onSuccess: () -> Unit) {
        val state = _uiState.value
        val codeError = Validator.validateVerificationCode(state.code)
        val newPasswordError = Validator.validatePassword(state.newPassword)
        var confirmError: UiText? = null
        if (state.confirmPassword.isBlank()) {
            confirmError = UiText.StringResource(R.string.change_password_enter_confirm)
        } else if (state.newPassword != state.confirmPassword) {
            confirmError = UiText.StringResource(R.string.change_password_mismatch)
        }

        if (codeError != null || newPasswordError != null || confirmError != null) {
            _uiState.update {
                it.copy(
                    codeError = codeError,
                    newPasswordError = newPasswordError,
                    confirmPasswordError = confirmError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            resetPasswordUseCase(
                ResetPasswordRequest(
                    code = state.code.trim(),
                    newPassword = state.newPassword
                )
            )
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.toUiText()
                        )
                    }
                }
        }
    }
}
