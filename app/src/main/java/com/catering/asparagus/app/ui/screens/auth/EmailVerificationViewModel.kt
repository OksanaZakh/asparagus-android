package com.catering.asparagus.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.R
import com.catering.asparagus.app.domain.models.ResendCodeRequest
import com.catering.asparagus.app.domain.models.VerifyRequest
import com.catering.asparagus.app.domain.usecases.ResendVerificationCodeUseCase
import com.catering.asparagus.app.domain.usecases.VerifyEmailUseCase
import com.catering.asparagus.app.ui.util.UiText
import com.catering.asparagus.app.ui.util.Validator
import com.catering.asparagus.app.ui.util.isAlreadyVerifiedAccountError
import com.catering.asparagus.app.ui.util.toResendVerificationUiText
import com.catering.asparagus.app.ui.util.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EmailVerificationUiState(
    val verificationCode: String = "",
    val isLoading: Boolean = false,
    val isResending: Boolean = false,
    val resendCooldownSeconds: Int = 0,
    val errorMessage: UiText? = null,
    val resendMessage: UiText? = null,
    val verificationCodeError: UiText? = null,
    val isResendBlocked: Boolean = false
)

@HiltViewModel
class EmailVerificationViewModel @Inject constructor(
    private val verifyEmailUseCase: VerifyEmailUseCase,
    private val resendVerificationCodeUseCase: ResendVerificationCodeUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(EmailVerificationUiState())
    val uiState: StateFlow<EmailVerificationUiState> = _uiState.asStateFlow()

    private var resendCooldownJob: Job? = null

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

    fun onCheckDuplicateRegistrationStatus(email: String) {
        val state = _uiState.value
        if (state.isResending || state.isLoading || state.isResendBlocked) return

        viewModelScope.launch {
            _uiState.update { it.copy(isResending = true, errorMessage = null, resendMessage = null) }
            handleResendResult(resendVerificationCodeUseCase(ResendCodeRequest(email = email)))
        }
    }

    fun onResendCodeClick(email: String) {
        val state = _uiState.value
        if (state.isResending || state.resendCooldownSeconds > 0 || state.isLoading || state.isResendBlocked) return

        viewModelScope.launch {
            _uiState.update { it.copy(isResending = true, errorMessage = null, resendMessage = null) }
            handleResendResult(resendVerificationCodeUseCase(ResendCodeRequest(email = email)))
        }
    }

    private fun handleResendResult(result: Result<Unit>) {
        result
            .onSuccess {
                _uiState.update {
                    it.copy(
                        isResending = false,
                        resendMessage = UiText.StringResource(R.string.auth_resend_verification_code_sent)
                    )
                }
                startResendCooldown(RESEND_COOLDOWN_SECONDS)
            }
            .onFailure { error ->
                val alreadyVerified = error.isAlreadyVerifiedAccountError()
                _uiState.update {
                    it.copy(
                        isResending = false,
                        isResendBlocked = alreadyVerified,
                        errorMessage = error.toResendVerificationUiText()
                    )
                }
            }
    }

    private fun startResendCooldown(seconds: Int) {
        resendCooldownJob?.cancel()
        resendCooldownJob = viewModelScope.launch {
            for (remaining in seconds downTo 1) {
                _uiState.update { it.copy(resendCooldownSeconds = remaining) }
                delay(ONE_SECOND_MS)
            }
            _uiState.update { it.copy(resendCooldownSeconds = 0) }
        }
    }

    override fun onCleared() {
        resendCooldownJob?.cancel()
        super.onCleared()
    }

    private companion object {
        const val RESEND_COOLDOWN_SECONDS = 30
        const val ONE_SECOND_MS = 1_000L
    }
}
