package com.catering.asparagus.app.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catering.asparagus.app.R
import com.catering.asparagus.app.ui.theme.AsparagusTheme
import com.catering.asparagus.app.ui.util.HtmlPrintManager
import com.catering.asparagus.app.ui.util.HtmlShareCallbacks
import com.catering.asparagus.app.ui.theme.LightBackground
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ParentManagementPrimaryGreen = Color(0xFF2D7A32)
private val ParentManagementChipActiveBg = Color(0xFFDDF3DD)
private val ParentManagementSubgroupAccent = Color(0xFFA24D4D)

private enum class ParentExportStatus {
    Preparing,
    Saving,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentManagementScreen(
    padding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val viewModel: ParentManagementViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val content = uiState.content
    val context = LocalContext.current
    var exportStatus by remember { mutableStateOf<ParentExportStatus?>(null) }

    val preparingMessage = stringResource(R.string.parent_management_export_preparing)
    val savingMessage = stringResource(R.string.parent_management_export_saving)
    val exportFailedMessage = stringResource(R.string.parent_management_print_failed)

    fun exportAndShare(html: String, jobName: String) {
        exportStatus = ParentExportStatus.Preparing
        HtmlPrintManager.shareHtmlDocument(
            context = context,
            html = html,
            fileName = jobName,
            subject = jobName,
            callbacks = HtmlShareCallbacks(
                onSaving = { exportStatus = ParentExportStatus.Saving },
                onReady = { exportStatus = null },
                onFailed = {
                    exportStatus = null
                    Toast.makeText(context, exportFailedMessage, Toast.LENGTH_LONG).show()
                },
            ),
        )
    }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = androidx.compose.material3.rememberDatePickerState(
        initialSelectedDateMillis = uiState.selectedDate.toEpochDay() * 24L * 60L * 60L * 1000L
    )

    if (showDatePicker) {
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                Button(onClick = {
                    val selectedMillis = datePickerState.selectedDateMillis
                    if (selectedMillis != null) {
                        val selectedDate = Instant.ofEpochMilli(selectedMillis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                        viewModel.onDateSelected(selectedDate)
                    }
                    showDatePicker = false
                }) {
                    Text(text = stringResource(R.string.common_ok))
                }
            },
            dismissButton = {
                Button(onClick = { showDatePicker = false }) {
                    Text(text = stringResource(R.string.common_cancel))
                }
            }
        ) {
            androidx.compose.material3.DatePicker(state = datePickerState)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = padding.calculateBottomPadding()),
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = LightBackground,
            topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.parent_management_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            val printableContent = content
                            if (printableContent == null || printableContent.isEmpty) {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.parent_management_print_no_data),
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@IconButton
                            }
                            val mealName = uiState.dishGroups
                                .firstOrNull { it.id == uiState.selectedEatingId }
                                ?.name
                                .orEmpty()
                            val dateLabel = uiState.selectedDate.format(parentDisplayDateFormatter())
                            val document = buildParentOrdersPrintDocument(
                                dateLabel = dateLabel,
                                mealName = mealName,
                                eatersCountLabel = context.getString(
                                    R.string.parent_management_print_eaters_count,
                                    printableContent.summary.eatersWithOrders
                                ),
                                itemsCountLabel = context.getString(
                                    R.string.parent_management_print_items_count,
                                    printableContent.summary.totalOrderItems
                                ),
                                content = printableContent,
                            )
                            val jobName = context.getString(
                                R.string.parent_management_print_job_name,
                                dateLabel,
                                mealName
                            )
                            val html = buildParentOrdersPrintHtml(document)
                            exportAndShare(html, jobName)
                        },
                        enabled = !uiState.isLoading && exportStatus == null,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(
                                R.string.parent_management_export_print_content_description
                            ),
                            tint = ParentManagementPrimaryGreen
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    start = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                    end = innerPadding.calculateEndPadding(LayoutDirection.Ltr)
                ),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 0.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePicker = true }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = uiState.selectedDate.format(parentDisplayDateFormatter()),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = stringResource(R.string.management_chart_content_description),
                            tint = ParentManagementPrimaryGreen
                        )
                    }
                }
            }

            if (uiState.dishGroups.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.dishGroups.forEach { group ->
                            ParentManagementFilterChip(
                                text = group.name,
                                selected = uiState.selectedEatingId == group.id,
                                onClick = { viewModel.onEatingSelected(group.id) }
                            )
                        }
                    }
                }
            }

            if (uiState.eaterGroupFilterOptions.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ParentManagementFilterChip(
                            text = stringResource(R.string.parent_management_filter_all_groups),
                            selected = uiState.selectedEaterGroupId == null,
                            onClick = { viewModel.onEaterGroupSelected(null) }
                        )
                        uiState.eaterGroupFilterOptions.forEach { (groupId, name) ->
                            ParentManagementFilterChip(
                                text = name,
                                selected = uiState.selectedEaterGroupId == groupId,
                                onClick = { viewModel.onEaterGroupSelected(groupId) }
                            )
                        }
                    }
                }
            }

            if (uiState.isLoading) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = ParentManagementPrimaryGreen
                    )
                }
            }

            uiState.errorMessage?.let { error ->
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = error.asString(),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = viewModel::onRefresh,
                                colors = ButtonDefaults.buttonColors(containerColor = ParentManagementPrimaryGreen)
                            ) {
                                Text(stringResource(R.string.management_retry))
                            }
                        }
                    }
                }
            }

            content?.let { managementContent ->
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ParentSummaryCard(
                            modifier = Modifier.weight(1f),
                            title = stringResource(R.string.parent_management_total_eaters),
                            value = managementContent.summary.eatersWithOrders.toString()
                        )
                        ParentSummaryCard(
                            modifier = Modifier.weight(1f),
                            title = stringResource(R.string.parent_management_total_items),
                            value = managementContent.summary.totalOrderItems.toString()
                        )
                    }
                }

                if (managementContent.isEmpty) {
                    item {
                        Text(
                            text = stringResource(R.string.parent_management_no_orders),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(managementContent.eaterGroups, key = { it.groupId }) { section ->
                        ParentEaterGroupSectionCard(
                            section = section,
                            expanded = uiState.expandedGroupIds.contains(section.groupId),
                            onToggle = { viewModel.onToggleGroup(section.groupId) }
                        )
                    }
                }
            }
        }
        }

        exportStatus?.let { status ->
            ParentExportStatusOverlay(
                message = when (status) {
                    ParentExportStatus.Preparing -> preparingMessage
                    ParentExportStatus.Saving -> savingMessage
                },
            )
        }
    }
}

@Composable
private fun ParentManagementFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ParentManagementChipActiveBg else Color.White,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) ParentManagementPrimaryGreen else MaterialTheme.colorScheme.outlineVariant
        ),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) ParentManagementPrimaryGreen else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ParentSummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ParentEaterGroupSectionCard(
    section: ParentManagementGroupSection,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = ParentManagementPrimaryGreen,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onToggle)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ArrowDropDown else Icons.Default.ArrowRight,
                        contentDescription = stringResource(R.string.management_toggle_section_content_description),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = section.title.uppercase(Locale.getDefault()),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = section.eaterCount.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                section.eaters.forEach { eater ->
                    Text(
                        text = eater.fullName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    eater.subgroups.forEach { subgroup ->
                        Text(
                            text = subgroup.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = ParentManagementSubgroupAccent
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        subgroup.itemNames.forEach { itemName ->
                            Text(
                                text = stringResource(R.string.cart_list_bullet, itemName),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

private fun parentDisplayDateFormatter(): DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

@Composable
private fun ParentExportStatusOverlay(
    message: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .clickable(enabled = false, onClick = {}),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(36.dp),
                    color = ParentManagementPrimaryGreen,
                    strokeWidth = 3.dp,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ParentManagementScreenPreview() {
    AsparagusTheme {
        ParentManagementScreen(PaddingValues(0.dp))
    }
}
