package com.catering.asparagus.app.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.*
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.catering.asparagus.app.R
import com.catering.asparagus.app.domain.models.EaterGroup
import com.catering.asparagus.app.domain.models.MenuType
import com.catering.asparagus.app.ui.theme.AsparagusTheme
import com.catering.asparagus.app.ui.theme.GreenPrimary
import com.catering.asparagus.app.ui.util.UiText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditChildScreen(
    onBack: () -> Unit,
    onSaveSuccess: () -> Unit
) {
    val viewModel: EditChildViewModel = hiltViewModel()

    var showDeleteConfirm by remember { mutableStateOf(false) }
    EditChildContent(
        isLoading = viewModel.isLoading,
        isSubmitting = viewModel.isSubmitting,
        isDeleting = viewModel.isDeleting,
        isStaffEater = viewModel.isStaffEater,
        name = viewModel.name,
        surname = viewModel.surname,
        patronymic = viewModel.patronymic,
        groups = viewModel.groups,
        selectedGroupId = viewModel.selectedGroupId,
        optionalMenuTypes = viewModel.optionalMenuTypes,
        selectedMenuTypeId = viewModel.selectedMenuTypeId,
        onOptionalMenuTypeClick = viewModel::onOptionalMenuTypeClick,
        errorMessage = viewModel.errorMessage,
        showDeleteConfirm = showDeleteConfirm,
        onBack = onBack,
        onSave = { viewModel.saveChild(onSaveSuccess) },
        onDeleteClick = { showDeleteConfirm = true },
        onDeleteConfirm = {
            showDeleteConfirm = false
            viewModel.deleteChild(onSaveSuccess)
        },
        onDeleteDismiss = { showDeleteConfirm = false },
        onGroupSelected = {
            viewModel.selectedGroupId = it
            viewModel.validateGroup()
        },
        onNameChange = { viewModel.name = it; viewModel.validateName() },
        onSurnameChange = { viewModel.surname = it; viewModel.validateSurname() },
        onPatronymicChange = { viewModel.patronymic = it; viewModel.validatePatronymic() },
        onErrorDismiss = { viewModel.errorMessage = null }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditChildContent(
    isLoading: Boolean,
    isSubmitting: Boolean,
    isDeleting: Boolean,
    isStaffEater: Boolean,
    name: String,
    surname: String,
    patronymic: String,
    groups: List<EaterGroup>,
    selectedGroupId: Int?,
    optionalMenuTypes: List<MenuType>,
    selectedMenuTypeId: Int?,
    onOptionalMenuTypeClick: (Int) -> Unit,
    errorMessage: UiText?,
    showDeleteConfirm: Boolean,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onDeleteClick: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit,
    onGroupSelected: (Int) -> Unit,
    onNameChange: (String) -> Unit,
    onSurnameChange: (String) -> Unit,
    onPatronymicChange: (String) -> Unit,
    onErrorDismiss: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.common_edit),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back),
                            tint = Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color(0xFFF5F5F5)
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                // Card for Child Info
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = surname,
                            onValueChange = onSurnameChange,
                            label = { Text(stringResource(R.string.onboarding_surname)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = onNameChange,
                            label = { Text(stringResource(R.string.onboarding_name)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = patronymic,
                            onValueChange = onPatronymicChange,
                            label = { Text(stringResource(R.string.onboarding_patronymic)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        if (!isStaffEater) {
                            // Group Spinner (Editable)
                            var expanded by remember { mutableStateOf(false) }
                            val selectedGroupName = groups.find { it.id == selectedGroupId }?.name ?: ""

                            Box {
                                SelectorRow(
                                    label = stringResource(R.string.onboarding_group),
                                    value = selectedGroupName,
                                    onClick = { expanded = true }
                                )

                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false },
                                    modifier = Modifier.background(Color.White)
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
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            optionalMenuTypes.forEach { menuType ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOptionalMenuTypeClick(menuType.id) }
                                        .padding(vertical = 4.dp),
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

                // Save Button
                Button(
                    onClick = onSave,
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GreenPrimary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(stringResource(R.string.common_save))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (!isStaffEater) {
                    Text(
                        modifier = Modifier.clickable { onDeleteClick() },
                        text = stringResource(R.string.common_delete),
                    )
                }
            }
        }
    }
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = onDeleteDismiss,
            title = { Text(stringResource(R.string.edit_child_delete_confirm_title)) },
            text = { Text(stringResource(R.string.edit_child_delete_confirm_message)) },
            confirmButton = {
                TextButton(onClick = onDeleteConfirm) {
                    Text(
                        stringResource(R.string.common_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDeleteDismiss) {
                    Text(stringResource(R.string.common_cancel), color = GreenPrimary)
                }
            }
        )
    }
    errorMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = onErrorDismiss,
            confirmButton = {
                TextButton(onClick = onErrorDismiss) {
                    Text(stringResource(R.string.common_ok))
                }
            },
            text = { Text(msg.asString()) }
        )
    }
}

@Composable
private fun InfoRow(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SelectorRow(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.UnfoldMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditChildScreenPreview() {
    AsparagusTheme {
        EditChildContent(
            isLoading = false,
            isSubmitting = false,
            isDeleting = false,
            isStaffEater = false,
            name = "Anna",
            surname = "Zaharchenko",
            patronymic = "Dmytrivna",
            groups = listOf(
                EaterGroup(1, "1-A", 1, 0),
                EaterGroup(2, "1-B", 1, 0)
            ),
            selectedGroupId = 2,
            optionalMenuTypes = listOf(
                MenuType(2, "Без глютену/лактози", 0),
                MenuType(3, "Веганське", 0)
            ),
            selectedMenuTypeId = 2,
            onOptionalMenuTypeClick = {},
            errorMessage = null,
            showDeleteConfirm = false,
            onBack = {},
            onSave = {},
            onDeleteClick = {},
            onDeleteConfirm = {},
            onDeleteDismiss = {},
            onGroupSelected = {},
            onNameChange = {},
            onSurnameChange = {},
            onPatronymicChange = {},
            onErrorDismiss = {}
        )
    }
}
