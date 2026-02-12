package com.catering.asparagus.ui.screens.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.catering.asparagus.domain.models.Eater
import com.catering.asparagus.ui.components.WelcomeCard
import com.catering.asparagus.ui.viewmodel.MenuViewModel
import androidx.compose.ui.tooling.preview.Preview
import com.catering.asparagus.ui.theme.AsparagusTheme
import androidx.compose.ui.res.stringResource
import com.catering.asparagus.R

import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun MenuScreen(
    padding: PaddingValues,
    onAddChild: () -> Unit
) {
    val viewModel: MenuViewModel = hiltViewModel()
    var selectedEater by remember { mutableStateOf<Eater?>(null) }
    var showDetailed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadAll()
    }

    if (showDetailed || viewModel.isAdmin) {
        DetailedMenu(
            title = if (viewModel.isAdmin) stringResource(R.string.menu_meal_selection) else stringResource(R.string.menu_meal_selection) + " " + stringResource(R.string.menu_selection_for) + " ${selectedEater?.name.orEmpty()}",
            viewModel = viewModel,
            onBack = { showDetailed = false },
            showBackButton = !viewModel.isAdmin
        )
        return
    }

    Scaffold(
        modifier = Modifier.padding(bottom = padding.calculateBottomPadding()),
        floatingActionButton = {
            if (viewModel.isParent) {
                FloatingActionButton(
                    onClick = onAddChild,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.menu_add_child))
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        item {
            if (viewModel.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }
        item {
            viewModel.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }
        if (viewModel.isParent && viewModel.userName.isNotBlank()) {
            item {
                WelcomeCard(
                    userName = viewModel.userName,
                    balance = viewModel.balance,
                    onTopUp = {}
                )
            }
        }
        item {
            Text(stringResource(R.string.menu_children_title), style = MaterialTheme.typography.titleMedium)
        }
        if (viewModel.eaters.isEmpty()) {
            item {
                Text(stringResource(R.string.menu_no_children), style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            items(viewModel.eaters.size) { index ->
                val eater = viewModel.eaters[index]
                EaterCard(
                    eater = eater,
                    schoolName = viewModel.schoolName,
                    onClick = {
                        selectedEater = eater
                        showDetailed = true
                    }
                )
            }
        }
    }
}
}


@Composable
private fun EaterCard(
    eater: Eater,
    schoolName: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = eater.name.firstOrNull()?.toString()?.uppercase() ?: "",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = eater.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${stringResource(R.string.menu_group_prefix)} ${eater.eaterGroupId}${if (schoolName.isNotBlank()) ", $schoolName" else ""}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${stringResource(R.string.menu_order_today_prefix)} ${stringResource(R.string.menu_order_today_none)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Chevron
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DetailedMenu(
    title: String,
    viewModel: MenuViewModel,
    onBack: () -> Unit,
    showBackButton: Boolean
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd MMMM", Locale("uk", "UA")) }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBackButton) {
                TextButton(onClick = onBack) { Text(stringResource(R.string.common_back)) }
            }
            Text(title, style = MaterialTheme.typography.titleMedium)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            viewModel.availableDates.forEach { date ->
                val isSelected = date == viewModel.selectedDate
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            MaterialTheme.shapes.medium
                        )
                        .clickable { viewModel.selectedDate = date }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = date.dayOfWeek.name.take(3),
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = date.dayOfMonth.toString(),
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            viewModel.mealTypes.forEach { type ->
                val isSelected = viewModel.selectedMealType == type
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.selectedMealType = type }
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = type,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isSelected) {
                        Divider(color = MaterialTheme.colorScheme.primary, thickness = 2.dp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "${viewModel.selectedMealType} на ${viewModel.selectedDate.format(dateFormatter)}",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.menu_dishes_placeholder),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MenuScreenPreview() {
    AsparagusTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            EaterCard(
                eater = Eater(1, "Anna", "Doe", "J", 1, 1, 3),
                schoolName = "Ліцей Ольгинський",
                onClick = {}
            )
        }
    }
}
