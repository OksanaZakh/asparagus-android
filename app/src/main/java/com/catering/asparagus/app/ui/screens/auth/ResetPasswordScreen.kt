package com.catering.asparagus.app.ui.screens.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catering.asparagus.app.R
import com.catering.asparagus.app.ui.components.AuthPasswordField
import com.catering.asparagus.app.ui.components.AuthTextField
import com.catering.asparagus.app.ui.theme.AsparagusTheme

@Composable
fun ResetPasswordScreen(
    email: String,
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: ResetPasswordViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ResetPasswordContent(
        email = email,
        state = state,
        onCodeChange = viewModel::onCodeChange,
        onNewPasswordChange = viewModel::onNewPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onSubmit = { viewModel.onSubmit(onSuccess) },
        onClearError = viewModel::onClearError,
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResetPasswordContent(
    email: String,
    state: ResetPasswordUiState,
    onCodeChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onClearError: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.auth_reset_password_title)) },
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
        ) {
            Text(
                stringResource(R.string.auth_reset_password_description),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(email, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))

            AuthTextField(
                value = state.code,
                onValueChange = onCodeChange,
                label = stringResource(R.string.auth_reset_password_code_label),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = state.codeError != null,
                errorMessage = state.codeError?.asString()
            )
            Spacer(modifier = Modifier.height(8.dp))
            AuthPasswordField(
                value = state.newPassword,
                onValueChange = onNewPasswordChange,
                label = stringResource(R.string.change_password_new_label),
                isError = state.newPasswordError != null,
                errorMessage = state.newPasswordError?.asString()
            )
            AuthPasswordField(
                value = state.confirmPassword,
                onValueChange = onConfirmPasswordChange,
                label = stringResource(R.string.change_password_confirm_label),
                isError = state.confirmPasswordError != null,
                errorMessage = state.confirmPasswordError?.asString()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onSubmit,
                enabled = !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(stringResource(R.string.auth_reset_password_submit))
                }
            }
        }
    }

    if (state.errorMessage != null) {
        AlertDialog(
            onDismissRequest = onClearError,
            text = { Text(state.errorMessage.asString()) },
            confirmButton = {
                Button(onClick = onClearError) {
                    Text(stringResource(R.string.common_ok))
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ResetPasswordScreenPreview() {
    AsparagusTheme {
        ResetPasswordContent(
            email = "user@example.com",
            state = ResetPasswordUiState(),
            onCodeChange = {},
            onNewPasswordChange = {},
            onConfirmPasswordChange = {},
            onSubmit = {},
            onClearError = {},
            onBack = {}
        )
    }
}
