package com.catering.asparagus.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.domain.models.VerifyRequest
import com.catering.asparagus.app.domain.usecases.VerifyEmailUseCase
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

data class EmailVerificationUiState(
    val verificationCode: String = "",
    val isLoading: Boolean = false,
    val errorMessage: UiText? = null,
    val verificationCodeError: UiText? = null
)

@HiltViewModel
class EmailVerificationViewModel @Inject constructor(
    private val verifyEmailUseCase: VerifyEmailUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(EmailVerificationUiState())
    val uiState: StateFlow<EmailVerificationUiState> = _uiState.asStateFlow()

    fun onVerificationCodeChange(code: String) {
        _uiState.update { it.copy(verificationCode = code, verificationCodeError = null) }
    }

    fun onVerifyClick(email: String, onSuccess: () -> Unit) {
        val state = _uiState.value
        val error = Validator.validateVerificationCode(state.verificationCode)

        if (error != null) {
            _uiState.update { it.copy(verificationCodeError = error) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val request = VerifyRequest(email = email, code = state.verificationCode)
            verifyEmailUseCase(request)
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
