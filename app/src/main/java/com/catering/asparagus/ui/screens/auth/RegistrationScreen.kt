package com.catering.asparagus.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.catering.asparagus.ui.components.PrivacyAgreementView
import com.catering.asparagus.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    viewModel: AuthViewModel,
    onBack: () -> Unit,
    onVerify: (String) -> Unit
) {
    var showPassword by remember { mutableStateOf(false) }
    var privacyAgreed by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.showVerification) {
        if (viewModel.showVerification) {
            onVerify(viewModel.email)
            viewModel.showVerification = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Реєстрація") },
            navigationIcon = {
                TextButton(onClick = onBack) { Text("Назад") }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            OutlinedTextField(
                value = viewModel.name,
                onValueChange = { viewModel.name = it },
                label = { Text("Ім'я") },
                placeholder = { Text("Введіть ім'я") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = viewModel.surname,
                onValueChange = { viewModel.surname = it },
                label = { Text("Прізвище") },
                placeholder = { Text("Введіть прізвище") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = viewModel.patronymic,
                onValueChange = { viewModel.patronymic = it },
                label = { Text("По батькові") },
                placeholder = { Text("Введіть по батькові") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = viewModel.phone,
                onValueChange = { viewModel.phone = it },
                label = { Text("Телефон") },
                placeholder = { Text("Введіть телефон") },
                isError = viewModel.phoneError != null,
                supportingText = { viewModel.phoneError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = viewModel.code,
                onValueChange = { viewModel.code = it },
                label = { Text("Код закладу") },
                placeholder = { Text("Введіть код закладу") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = viewModel.email,
                onValueChange = { viewModel.email = it },
                label = { Text("Email") },
                placeholder = { Text("Введіть email") },
                isError = viewModel.emailError != null,
                supportingText = { viewModel.emailError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = viewModel.password,
                onValueChange = { viewModel.password = it },
                label = { Text("Пароль") },
                placeholder = { Text("Введіть пароль") },
                isError = viewModel.passwordError != null,
                supportingText = { viewModel.passwordError?.let { Text(it) } },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { showPassword = !showPassword }) {
                        Text(if (showPassword) "Сховати" else "Показати")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
            PrivacyAgreementView(
                isAgreed = privacyAgreed,
                onToggle = { privacyAgreed = it },
                rulesUrl = "https://www.google.com",
                policyUrl = "https://www.facebook.com"
            )

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    viewModel.validateEmail()
                    viewModel.validatePassword()
                    viewModel.validatePhone()
                    if (!viewModel.hasValidationErrors && privacyAgreed) {
                        viewModel.register()
                    }
                },
                enabled = privacyAgreed && !viewModel.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Створити акаунт")
                }
            }

            viewModel.errorMessage?.let {
                Spacer(modifier = Modifier.height(12.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
