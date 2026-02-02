package com.catering.asparagus.ui.screens.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.catering.asparagus.domain.models.Eater
import com.catering.asparagus.ui.components.WelcomeCard
import com.catering.asparagus.ui.viewmodel.MenuViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun MenuScreen(padding: PaddingValues) {
    val viewModel: MenuViewModel = hiltViewModel()
    var selectedEater by remember { mutableStateOf<Eater?>(null) }
    var showDetailed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadAll()
    }

    if (showDetailed || viewModel.isAdmin) {
        DetailedMenu(
            title = if (viewModel.isAdmin) "Вибір страв" else "Вибір страв для ${selectedEater?.name.orEmpty()}",
            viewModel = viewModel,
            onBack = { showDetailed = false },
            showBackButton = !viewModel.isAdmin
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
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
            Text("Діти", style = MaterialTheme.typography.titleMedium)
        }
        if (viewModel.eaters.isEmpty()) {
            item {
                Text("Немає доданих дітей", style = MaterialTheme.typography.bodyMedium)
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

@Composable
private fun EaterCard(
    eater: Eater,
    schoolName: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Text(text = eater.name, style = MaterialTheme.typography.titleSmall)
        Text(
            text = "Група ${eater.eaterGroupId}${if (schoolName.isNotBlank()) ", $schoolName" else ""}",
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            text = "На сьогодні замовлено: Нічого не замовлено",
            style = MaterialTheme.typography.bodySmall
        )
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
                TextButton(onClick = onBack) { Text("Назад") }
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
            text = "Тут буде список страв",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}
