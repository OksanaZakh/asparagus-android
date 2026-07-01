package com.catering.asparagus.app.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catering.asparagus.app.R
import com.catering.asparagus.app.ui.components.AuthPasswordField
import com.catering.asparagus.app.ui.components.AuthTextField
import com.catering.asparagus.app.ui.components.LegalTextDialog
import com.catering.asparagus.app.ui.components.PrivacyAgreementView
import com.catering.asparagus.app.ui.theme.AsparagusTheme

@Composable
fun RegistrationScreen(
    onBack: () -> Unit,
    onVerify: (email: String, checkRegistrationStatus: Boolean) -> Unit,
    viewModel: RegistrationViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.showVerification) {
        if (state.showVerification) {
            onVerify(state.email, state.pendingDuplicateVerification)
            viewModel.onVerificationShown()
        }
    }

    var showTerms by remember { mutableStateOf(false) }
    var showPolicy by remember { mutableStateOf(false) }

    if (showTerms) {
        LegalTextDialog(
            title = stringResource(R.string.auth_terms_title),
            text = TERMS_OF_SERVICE_TEXT,
            onDismiss = { showTerms = false }
        )
    }

    if (showPolicy) {
        LegalTextDialog(
            title = stringResource(R.string.auth_policy_title),
            text = PRIVACY_POLICY_TEXT,
            onDismiss = { showPolicy = false }
        )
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
        onInstitutionStaffChange = viewModel::onInstitutionStaffChange,
        onRegisterClick = viewModel::onRegisterClick,
        onBack = onBack,
        onRulesClick = { showTerms = true },
        onPolicyClick = { showPolicy = true },
        onClearError = viewModel::onClearError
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
    onInstitutionStaffChange: (Boolean) -> Unit,
    onRegisterClick: () -> Unit,
    onBack: () -> Unit,
    onRulesClick: () -> Unit,
    onPolicyClick: () -> Unit,
    onClearError: () -> Unit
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
        val focusManager = LocalFocusManager.current

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Surname
            AuthTextField(
                value = state.surname,
                onValueChange = onSurnameChange,
                label = stringResource(R.string.auth_surname),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) })
            )

            // Name
            AuthTextField(
                value = state.name,
                onValueChange = onNameChange,
                label = stringResource(R.string.auth_name),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) })
            )

            // Patronymic
            AuthTextField(
                value = state.patronymic,
                onValueChange = onPatronymicChange,
                label = stringResource(R.string.auth_patronymic),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) })
            )

            // Email
            AuthTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = stringResource(R.string.auth_email),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }),
                isError = state.emailError != null,
                errorMessage = state.emailError?.asString()
            )

            // Phone
            AuthTextField(
                value = state.phone,
                onValueChange = onPhoneChange,
                label = stringResource(R.string.auth_phone),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }),
                isError = state.phoneError != null,
                errorMessage = state.phoneError?.asString()
            )

            // Password
            AuthPasswordField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.auth_password),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }),
                isError = state.passwordError != null,
                errorMessage = state.passwordError?.asString()
            )

            // Code
            AuthTextField(
                value = state.code,
                onValueChange = onCodeChange,
                label = stringResource(R.string.auth_school_code),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
            )

            val staffLabel = stringResource(R.string.auth_staff_member)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start =12.dp)
                    .toggleable(
                        value = state.isInstitutionStaff,
                        onValueChange = onInstitutionStaffChange,
                        role = Role.Checkbox
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = state.isInstitutionStaff,
                    onCheckedChange = null
                )
                Text(
                    text = staffLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .padding(start = 16.dp)
                        .weight(1f)
                )
            }

            // Privacy Agreement
            PrivacyAgreementView(
                isAgreed = state.privacyAgreed,
                onToggle = onPrivacyAgreementChange,
                onRulesClick = onRulesClick,
                onPolicyClick = onPolicyClick
            )

            // Error Message
            state.errorMessage?.let { errorMessage ->
                AlertDialog(
                    onDismissRequest = onClearError,
                    text = { Text(errorMessage.asString()) },
                    confirmButton = {
                        Button(onClick = onClearError) {
                            Text(stringResource(R.string.common_ok))
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Register Button
            Button(
                onClick = onRegisterClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !state.isLoading &&
                        state.privacyAgreed &&
                        state.name.isNotBlank() &&
                        state.surname.isNotBlank() &&
                        state.patronymic.isNotBlank() &&
                        state.email.isNotBlank() &&
                        state.phone.isNotBlank() &&
                        state.password.isNotBlank() &&
                        state.code.isNotBlank()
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
            onInstitutionStaffChange = {},
            onRegisterClick = {},
            onBack = {},
            onRulesClick = {},
            onPolicyClick = {},
            onClearError = {}
        )
    }
}
