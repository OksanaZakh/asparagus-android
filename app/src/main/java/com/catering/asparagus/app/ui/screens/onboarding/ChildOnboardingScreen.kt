package com.catering.asparagus.app.ui.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.catering.asparagus.app.R
import com.catering.asparagus.app.domain.models.MenuType
import com.catering.asparagus.app.ui.components.AuthTextField
import com.catering.asparagus.app.ui.theme.GreenPrimary
import androidx.compose.foundation.clickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildOnboardingScreen(
    onFinish: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val viewModel: ChildOnboardingViewModel = hiltViewModel()
    val isMandatoryOnboarding = onBack == null

    LaunchedEffect(isMandatoryOnboarding) {
        viewModel.loadGroups(isMandatoryOnboarding = isMandatoryOnboarding)
    }

    LaunchedEffect(viewModel.shouldFinishOnboarding, isMandatoryOnboarding) {
        if (isMandatoryOnboarding && viewModel.shouldFinishOnboarding) {
            onFinish()
        }
    }

    Scaffold(
        topBar = {
            if (onBack != null) {
                TopAppBar(
                    title = { Text("") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.common_back))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        }
    ) { padding ->
        ChildOnboardingContent(
            modifier = Modifier.padding(padding),
            name = viewModel.name,
            onNameChange = { viewModel.name = it; viewModel.validateName() },
            nameError = viewModel.nameError?.asString(),
            surname = viewModel.surname,
            onSurnameChange = { viewModel.surname = it; viewModel.validateSurname() },
            surnameError = viewModel.surnameError?.asString(),
            patronymic = viewModel.patronymic,
            onPatronymicChange = { viewModel.patronymic = it; viewModel.validatePatronymic() },
            patronymicError = viewModel.patronymicError?.asString(),
            groups = viewModel.groups,
            selectedGroupId = viewModel.selectedGroupId,
            onGroupSelected = {
                viewModel.selectedGroupId = it
                viewModel.validateGroup()
            },
            groupError = viewModel.groupError?.asString(),
            optionalMenuTypes = viewModel.optionalMenuTypes,
            selectedMenuTypeId = viewModel.selectedMenuTypeId,
            onOptionalMenuTypeClick = viewModel::onOptionalMenuTypeClick,
            isSubmitting = viewModel.isSubmitting,
            isLoading = viewModel.isLoading,
            showExistingChildrenPrompt = isMandatoryOnboarding && viewModel.existingChildrenCount > 0,
            onContinueWithExistingChildren = {
                viewModel.onContinueWithExistingChildren(onFinish)
            },
            errorMessage = viewModel.errorMessage?.asString(),
            onCreateClick = viewModel::createEater,
            showSuccessPrompt = viewModel.showSuccessPrompt,
            onSuccessDismiss = { viewModel.showSuccessPrompt = false },
            onAddAnother = {
                viewModel.resetForm()
                viewModel.showSuccessPrompt = false
            },
            onGoHome = {
                viewModel.showSuccessPrompt = false
                if (isMandatoryOnboarding) {
                    viewModel.finishMandatoryOnboarding(onFinish)
                } else {
                    onFinish()
                }
            },
            onErrorDismiss = { viewModel.errorMessage = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChildOnboardingContent(
    modifier: Modifier = Modifier,
    name: String,
    onNameChange: (String) -> Unit,
    nameError: String?,
    surname: String,
    onSurnameChange: (String) -> Unit,
    surnameError: String?,
    patronymic: String,
    onPatronymicChange: (String) -> Unit,
    patronymicError: String?,
    groups: List<com.catering.asparagus.app.domain.models.EaterGroup>,
    selectedGroupId: Int?,
    onGroupSelected: (Int) -> Unit,
    groupError: String?,
    optionalMenuTypes: List<MenuType>,
    selectedMenuTypeId: Int?,
    onOptionalMenuTypeClick: (Int) -> Unit,
    isSubmitting: Boolean,
    isLoading: Boolean,
    showExistingChildrenPrompt: Boolean,
    onContinueWithExistingChildren: () -> Unit,
    errorMessage: String?,
    onCreateClick: () -> Unit,
    showSuccessPrompt: Boolean,
    onSuccessDismiss: () -> Unit,
    onAddAnother: () -> Unit,
    onGoHome: () -> Unit,
    onErrorDismiss: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (errorMessage != null) {
            AlertDialog(
                containerColor = MaterialTheme.colorScheme.background,
                onDismissRequest = onErrorDismiss,
                confirmButton = {
                    TextButton(onClick = onErrorDismiss) {
                        Text(stringResource(R.string.common_ok))
                    }
                },
                text = { Text(errorMessage) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading && !showExistingChildrenPrompt) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(24.dp))
        }

        if (showExistingChildrenPrompt) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_existing_children_message),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onContinueWithExistingChildren) {
                        Text(stringResource(R.string.onboarding_continue))
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // Icon
        Icon(
            imageVector = Icons.Default.PersonAdd,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        // Title
        Text(
            text = stringResource(R.string.onboarding_add_child_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))

        // Description
        Text(
            text = stringResource(R.string.onboarding_add_child_description),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Info Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Surname
                AuthTextField(
                    value = surname,
                    onValueChange = onSurnameChange,
                    label = stringResource(R.string.onboarding_surname) + " *",
                    isError = surnameError != null,
                    errorMessage = surnameError,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))

                // Name
                AuthTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = stringResource(R.string.onboarding_name) + " *",
                    isError = nameError != null,
                    errorMessage = nameError,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))

                // Patronymic
                AuthTextField(
                    value = patronymic,
                    onValueChange = onPatronymicChange,
                    label = stringResource(R.string.onboarding_patronymic),
                    isError = patronymicError != null,
                    errorMessage = patronymicError,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))

                // Group Spinner
                var expanded by remember { mutableStateOf(false) }
                
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = groups.find { it.id == selectedGroupId }?.name ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.onboarding_group) + " *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        isError = groupError != null,
                        supportingText = if (groupError != null) {
                            { Text(groupError) }
                        } else null
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        containerColor = MaterialTheme.colorScheme.background
                    ) {
                        groups.forEach { group ->
                            DropdownMenuItem(
                                text = { Text(group.name) },
                                onClick = {
                                    onGroupSelected(group.id)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Menu type (optional types only; "Основне" is default when none selected)
        if (optionalMenuTypes.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_menu_type_label),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    optionalMenuTypes.forEach { menuType ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOptionalMenuTypeClick(menuType.id) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = selectedMenuTypeId == menuType.id,
                                onCheckedChange = { onOptionalMenuTypeClick(menuType.id) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = GreenPrimary,
                                    uncheckedColor = MaterialTheme.colorScheme.outline
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = menuType.name,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Create Button
        Button(
            onClick = onCreateClick,
            enabled = !isSubmitting && selectedGroupId != null && name.isNotBlank() && surname.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GreenPrimary
            )
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(stringResource(R.string.onboarding_create_button))
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showSuccessPrompt) {
        AlertDialog(
            containerColor = MaterialTheme.colorScheme.background,
            onDismissRequest = onSuccessDismiss,
            confirmButton = {
                TextButton(onClick = onAddAnother) {
                    Text(stringResource(R.string.onboarding_add_another))
                }
            },
            dismissButton = {
                TextButton(onClick = onGoHome) {
                    Text(stringResource(R.string.onboarding_go_home))
                }
            },
            title = { Text(stringResource(R.string.onboarding_success_title)) },
            text = { Text(stringResource(R.string.onboarding_success_message)) }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChildOnboardingScreenPreview() {
    com.catering.asparagus.app.ui.theme.AsparagusTheme {
        ChildOnboardingContent(
            name = "",
            onNameChange = {},
            nameError = null,
            surname = "",
            onSurnameChange = {},
            surnameError = null,
            patronymic = "",
            onPatronymicChange = {},
            patronymicError = null,
            groups = listOf(
                com.catering.asparagus.app.domain.models.EaterGroup(1, "1-A", 1, 0),
                com.catering.asparagus.app.domain.models.EaterGroup(2, "1-B", 1, 0)
            ),
            selectedGroupId = null,
            onGroupSelected = {},
            groupError = null,
            optionalMenuTypes = listOf(
                MenuType(2, "Без глютену/лактози", 0),
                MenuType(3, "Веганське", 0)
            ),
            selectedMenuTypeId = null,
            onOptionalMenuTypeClick = {},
            isSubmitting = false,
            isLoading = false,
            showExistingChildrenPrompt = false,
            onContinueWithExistingChildren = {},
            errorMessage = null,
            onCreateClick = {},
            showSuccessPrompt = false,
            onSuccessDismiss = {},
            onAddAnother = {},
            onGoHome = {},
            onErrorDismiss = {}
        )
    }
}
