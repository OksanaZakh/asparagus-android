package com.catering.asparagus.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.R
import com.catering.asparagus.app.domain.models.ChangePasswordRequest
import com.catering.asparagus.app.domain.usecases.ChangePasswordUseCase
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

data class ChangePasswordUiState(
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val currentPasswordError: UiText? = null,
    val newPasswordError: UiText? = null,
    val confirmPasswordError: UiText? = null,
    val errorMessage: UiText? = null,
    val isLoading: Boolean = false,
    val showSuccessDialog: Boolean = false
)

@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val changePasswordUseCase: ChangePasswordUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChangePasswordUiState())
    val uiState: StateFlow<ChangePasswordUiState> = _uiState.asStateFlow()

    fun onCurrentPasswordChange(value: String) {
        _uiState.update {
            it.copy(currentPassword = value, currentPasswordError = null, errorMessage = null)
        }
    }

    fun onNewPasswordChange(value: String) {
        _uiState.update {
            it.copy(newPassword = value, newPasswordError = null, errorMessage = null)
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update {
            it.copy(confirmPassword = value, confirmPasswordError = null, errorMessage = null)
        }
    }

    fun onSubmitClick() {
        val state = _uiState.value
        if (!validate(state)) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val request = ChangePasswordRequest(
                password = state.currentPassword,
                newPassword = state.newPassword
            )
            changePasswordUseCase(request)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            showSuccessDialog = true,
                            currentPassword = "",
                            newPassword = "",
                            confirmPassword = ""
                        )
                    }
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

    fun onClearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onSuccessDialogDismiss() {
        _uiState.update { it.copy(showSuccessDialog = false) }
    }

    private fun validate(state: ChangePasswordUiState): Boolean {
        var ok = true
        var currentErr: UiText? = null
        var newErr: UiText? = null
        var confirmErr: UiText? = null

        if (state.currentPassword.isBlank()) {
            currentErr = UiText.StringResource(R.string.change_password_enter_current)
            ok = false
        }
        if (state.newPassword.isBlank()) {
            newErr = UiText.StringResource(R.string.change_password_enter_new)
            ok = false
        } else {
            Validator.validatePassword(state.newPassword)?.let {
                newErr = it
                ok = false
            }
        }
        if (state.confirmPassword.isBlank()) {
            confirmErr = UiText.StringResource(R.string.change_password_enter_confirm)
            ok = false
        } else if (state.newPassword != state.confirmPassword) {
            confirmErr = UiText.StringResource(R.string.change_password_mismatch)
            ok = false
        }

        if (!ok) {
            _uiState.update {
                it.copy(
                    currentPasswordError = currentErr,
                    newPasswordError = newErr,
                    confirmPasswordError = confirmErr
                )
            }
        }
        return ok
    }
}
