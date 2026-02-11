package com.catering.asparagus.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catering.asparagus.R
import com.catering.asparagus.ui.components.AuthPasswordField
import com.catering.asparagus.ui.components.AuthTextField
import com.catering.asparagus.ui.components.PrivacyAgreementView
import com.catering.asparagus.ui.theme.AsparagusTheme
import com.catering.asparagus.ui.viewmodel.auth.RegistrationUiState
import com.catering.asparagus.ui.viewmodel.auth.RegistrationViewModel

@Composable
fun RegistrationScreen(
    onBack: () -> Unit,
    onVerify: (String) -> Unit,
    viewModel: RegistrationViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.showVerification) {
        if (state.showVerification) {
            onVerify(state.email)
            viewModel.onVerificationShown()
        }
    }

    RegistrationContent(
        state = state,
        onNameChange = viewModel::onNameChange,
        onSurnameChange = viewModel::onSurnameChange,
        onPatronymicChange = viewModel::onPatronymicChange,
        onEmailChange = viewModel::onEmailChange,
        onPhoneChange = viewModel::onPhoneChange,
        onPasswordChange = viewModel::onPasswordChange,
        onCodeChange = viewModel::onCodeChange,
        onPrivacyAgreementChange = viewModel::onPrivacyAgreementChange,
        onRegisterClick = viewModel::onRegisterClick,
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegistrationContent(
    state: RegistrationUiState,
    onNameChange: (String) -> Unit,
    onSurnameChange: (String) -> Unit,
    onPatronymicChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onCodeChange: (String) -> Unit,
    onPrivacyAgreementChange: (Boolean) -> Unit,
    onRegisterClick: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.auth_registration)) },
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
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Name
            AuthTextField(
                value = state.name,
                onValueChange = onNameChange,
                label = stringResource(R.string.auth_name)
            )

            // Surname
            AuthTextField(
                value = state.surname,
                onValueChange = onSurnameChange,
                label = stringResource(R.string.auth_surname)
            )

            // Patronymic
            AuthTextField(
                value = state.patronymic,
                onValueChange = onPatronymicChange,
                label = stringResource(R.string.auth_patronymic)
            )

            // Email
            AuthTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = stringResource(R.string.auth_email),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = state.emailError != null,
                errorMessage = state.emailError?.asString()
            )

            // Phone
            AuthTextField(
                value = state.phone,
                onValueChange = onPhoneChange,
                label = stringResource(R.string.auth_phone),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = state.phoneError != null,
                errorMessage = state.phoneError?.asString()
            )

            // Password
            AuthPasswordField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.auth_password),
                isError = state.passwordError != null,
                errorMessage = state.passwordError?.asString()
            )

            // Code
            AuthTextField(
                value = state.code,
                onValueChange = onCodeChange,
                label = stringResource(R.string.auth_school_code)
            )

            // Privacy Agreement
            PrivacyAgreementView(
                isAgreed = state.privacyAgreed,
                onToggle = onPrivacyAgreementChange,
                rulesUrl = stringResource(R.string.auth_privacy_rules_url),
                policyUrl = stringResource(R.string.auth_privacy_policy_url)
            )

            // Error Message
            state.errorMessage?.let { errorMessage ->
                Text(
                    text = errorMessage.asString(),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Register Button
            Button(
                onClick = onRegisterClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = state.privacyAgreed && !state.isLoading
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(stringResource(R.string.auth_create_account))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegistrationScreenPreview() {
    AsparagusTheme {
        RegistrationContent(
            state = RegistrationUiState(),
            onNameChange = {},
            onSurnameChange = {},
            onPatronymicChange = {},
            onEmailChange = {},
            onPhoneChange = {},
            onPasswordChange = {},
            onCodeChange = {},
            onPrivacyAgreementChange = {},
            onRegisterClick = {},
            onBack = {}
        )
    }
}
