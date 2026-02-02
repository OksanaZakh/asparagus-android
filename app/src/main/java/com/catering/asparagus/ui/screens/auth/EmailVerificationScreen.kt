package com.catering.asparagus.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.catering.asparagus.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailVerificationScreen(
    viewModel: AuthViewModel,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Підтвердження email") },
            navigationIcon = { TextButton(onClick = onBack) { Text("Назад") } }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Ми надіслали код підтвердження на")
            Text(viewModel.registrationEmail, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = viewModel.verificationCode,
                onValueChange = { viewModel.verificationCode = it },
                label = { Text("Код підтвердження") },
                placeholder = { Text("Введіть код") },
                isError = viewModel.verificationCodeError != null,
                supportingText = { viewModel.verificationCodeError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    viewModel.validateVerificationCode()
                    if (viewModel.verificationCodeError == null) {
                        viewModel.verifyEmail(viewModel.registrationEmail, onSuccess)
                    }
                },
                enabled = !viewModel.isLoading && viewModel.verificationCode.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Підтвердити")
                }
            }

            viewModel.errorMessage?.let {
                Spacer(modifier = Modifier.height(12.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
