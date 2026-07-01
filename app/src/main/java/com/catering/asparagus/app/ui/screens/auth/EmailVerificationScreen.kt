package com.catering.asparagus.app.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catering.asparagus.app.R
import com.catering.asparagus.app.ui.components.AuthTextField
import com.catering.asparagus.app.ui.theme.AsparagusTheme

@Composable
fun EmailVerificationScreen(
    email: String,
    checkRegistrationStatus: Boolean = false,
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: EmailVerificationViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(email, checkRegistrationStatus) {
        if (checkRegistrationStatus) {
            viewModel.onCheckDuplicateRegistrationStatus(email)
        }
    }

    EmailVerificationContent(
        state = state,
        email = email,
        onVerificationCodeChange = viewModel::onVerificationCodeChange,
        onVerifyClick = { viewModel.onVerifyClick(email, onSuccess) },
        onResendCodeClick = { viewModel.onResendCodeClick(email) },
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EmailVerificationContent(
    state: EmailVerificationUiState,
    email: String,
    onVerificationCodeChange: (String) -> Unit,
    onVerifyClick: () -> Unit,
    onResendCodeClick: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.auth_email_verification)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.common_back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(R.string.auth_verification_code_sent))
            Text(email, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))

            AuthTextField(
                value = state.verificationCode,
                onValueChange = onVerificationCodeChange,
                label = stringResource(R.string.auth_verification_code),
                isError = state.verificationCodeError != null,
                errorMessage = state.verificationCodeError?.asString()
            )

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onVerifyClick,
                enabled = !state.isLoading && state.verificationCode.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text(stringResource(R.string.auth_confirm))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = onResendCodeClick,
                enabled = !state.isLoading &&
                    !state.isResending &&
                    !state.isResendBlocked &&
                    state.resendCooldownSeconds == 0,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isResending) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text(
                        text = if (state.resendCooldownSeconds > 0) {
                            stringResource(
                                R.string.auth_resend_verification_code_cooldown,
                                state.resendCooldownSeconds
                            )
                        } else {
                            stringResource(R.string.auth_resend_verification_code)
                        }
                    )
                }
            }

            state.resendMessage?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it.asString(), color = MaterialTheme.colorScheme.primary)
            }

            state.errorMessage?.let {
                Spacer(modifier = Modifier.height(12.dp))
                Text(it.asString(), color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EmailVerificationScreenPreview() {
    AsparagusTheme {
        EmailVerificationContent(
            state = EmailVerificationUiState(),
            email = "user@example.com",
            onVerificationCodeChange = {},
            onVerifyClick = {},
            onResendCodeClick = {},
            onBack = {}
        )
    }
}
