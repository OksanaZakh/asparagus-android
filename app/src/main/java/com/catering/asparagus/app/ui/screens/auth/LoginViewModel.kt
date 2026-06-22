package com.catering.asparagus.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.R
import com.catering.asparagus.app.data.remote.ApiException
import com.catering.asparagus.app.domain.models.LoginRequest
import com.catering.asparagus.app.domain.usecases.GetProfileUseCase
import com.catering.asparagus.app.domain.usecases.GetSchoolInfoUseCase
import com.catering.asparagus.app.domain.usecases.LoginUseCase
import com.catering.asparagus.app.ui.util.UiText
import com.catering.asparagus.app.ui.util.Validator
import com.catering.asparagus.app.ui.util.shouldNavigateToEmailVerificationFromLogin
import com.catering.asparagus.app.ui.util.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: UiText? = null,
    val emailError: UiText? = null,
    val passwordError: UiText? = null,
    val showEmailVerification: Boolean = false
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val getSchoolInfoUseCase: GetSchoolInfoUseCase,
    private val getProfileUseCase: GetProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null) }
    }

    fun onLoginClick(onLoggedIn: () -> Unit) {
        val state = _uiState.value
        val emailError = Validator.validateEmail(state.email)
        val passwordError = Validator.validatePassword(state.password)

        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            loginUseCase(LoginRequest(email = state.email, password = state.password))
                .onSuccess {
                    getSchoolInfoUseCase()
                        .onSuccess {
                            getProfileUseCase()
                            _uiState.update { it.copy(isLoading = false) }
                            onLoggedIn()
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
                .onFailure { error ->
                    if (error.shouldNavigateToEmailVerificationFromLogin()) {
                        _uiState.update { it.copy(isLoading = false, showEmailVerification = true) }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = if (error is ApiException && error.status == HttpStatusCode.Unauthorized) {
                                    UiText.StringResource(R.string.auth_error_invalid_credentials)
                                } else {
                                    error.toUiText()
                                }
                            )
                        }
                    }
                }
        }
    }

    fun onClearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onEmailVerificationShown() {
        _uiState.update { it.copy(showEmailVerification = false) }
    }
}
