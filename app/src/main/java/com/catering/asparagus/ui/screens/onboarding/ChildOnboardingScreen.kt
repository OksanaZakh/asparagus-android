package com.catering.asparagus.ui.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.catering.asparagus.ui.viewmodel.ChildOnboardingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildOnboardingScreen(
    onFinish: () -> Unit
) {
    val viewModel: ChildOnboardingViewModel = hiltViewModel()

    LaunchedEffect(Unit) {
        viewModel.loadGroups()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Онбордінг") })

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Text("Додайте дитину", style = MaterialTheme.typography.titleMedium)
            Text(
                "Щоб продовжити, потрібно додати дані дитини.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = viewModel.name,
                onValueChange = { viewModel.name = it; viewModel.validateName() },
                label = { Text("Ім'я") },
                placeholder = { Text("Введіть ім'я") },
                isError = viewModel.nameError != null,
                supportingText = { viewModel.nameError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = viewModel.surname,
                onValueChange = { viewModel.surname = it; viewModel.validateSurname() },
                label = { Text("Прізвище") },
                placeholder = { Text("Введіть прізвище") },
                isError = viewModel.surnameError != null,
                supportingText = { viewModel.surnameError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = viewModel.patronymic,
                onValueChange = { viewModel.patronymic = it },
                label = { Text("По батькові (необов'язково)") },
                placeholder = { Text("Введіть по батькові") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = viewModel.groups.firstOrNull { it.id == viewModel.selectedGroupId }?.name.orEmpty(),
                onValueChange = {},
                label = { Text("Група") },
                readOnly = true,
                isError = viewModel.groupError != null,
                supportingText = { viewModel.groupError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (viewModel.groups.isNotEmpty()) {
                Column {
                    viewModel.groups.forEach { group ->
                        TextButton(onClick = {
                            viewModel.selectedGroupId = group.id
                            viewModel.validateGroup()
                        }) {
                            Text(group.name)
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Без глютену/ без лактози")
                Switch(checked = viewModel.bgl, onCheckedChange = { viewModel.bgl = it })
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { viewModel.createEater() },
                enabled = !viewModel.isSubmitting && viewModel.selectedGroupId != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (viewModel.isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Створити")
                }
            }

            viewModel.errorMessage?.let {
                Spacer(modifier = Modifier.height(12.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (viewModel.showSuccessPrompt) {
        AlertDialog(
            onDismissRequest = { viewModel.showSuccessPrompt = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetForm()
                    viewModel.showSuccessPrompt = false
                }) {
                    Text("Додати ще")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.showSuccessPrompt = false
                    onFinish()
                }) {
                    Text("На головну")
                }
            },
            title = { Text("Дитину створено") },
            text = { Text("Бажаєте додати ще одну дитину?") }
        )
    }
}
