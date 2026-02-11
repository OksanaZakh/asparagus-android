package com.catering.asparagus.ui.viewmodel.auth

import androidx.lifecycle.ViewModel
import com.catering.asparagus.ui.util.UiText
import com.catering.asparagus.ui.util.Validator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class ForgotPasswordUiState(
    val email: String = "",
    val emailError: UiText? = null,
    val showDialog: Boolean = false
)

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null) }
    }

    fun onSubmit() {
        val email = _uiState.value.email
        val error = Validator.validateEmail(email)
        if (error != null) {
            _uiState.update { it.copy(emailError = error) }
        } else {
            _uiState.update { it.copy(showDialog = true) }
        }
    }

    fun onDialogDismiss() {
        _uiState.update { it.copy(showDialog = false) }
    }
}
