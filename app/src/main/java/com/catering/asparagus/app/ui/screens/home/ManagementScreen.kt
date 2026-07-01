package com.catering.asparagus.app.ui.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catering.asparagus.app.R
import com.catering.asparagus.app.ui.theme.AsparagusTheme
import com.catering.asparagus.app.ui.theme.LightBackground
import com.catering.asparagus.app.ui.util.HtmlPrintManager
import com.catering.asparagus.app.ui.util.HtmlShareCallbacks
import android.widget.Toast
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.min

private val ManagementPrimaryGreen = Color(0xFF2D7A32)
private val ManagementChipActiveBg = Color(0xFFDDF3DD)
private val ManagementSectionHeaderAccent = Color(0xFFA24D4D)

private enum class ManagementExportStatus {
    Preparing,
    Saving,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagementScreen(
    padding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val viewModel: ManagementViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var exportStatus by remember { mutableStateOf<ManagementExportStatus?>(null) }
    val data = uiState.statsData
    val content = remember(data, uiState.selectedAgeGroupId, uiState.selectedMenuTypeId) {
        data?.let {
            buildManagementContent(
                data = it,
                selectedAgeGroupId = uiState.selectedAgeGroupId,
                selectedMenuTypeId = uiState.selectedMenuTypeId
            )
        }
    }

    val preparingMessage = stringResource(R.string.management_export_preparing)
    val savingMessage = stringResource(R.string.management_export_saving)
    val exportFailedMessage = stringResource(R.string.management_print_failed)
    val ordersUnitLabel = stringResource(R.string.management_orders_unit_pieces)
    val noOrdersInSectionLabel = stringResource(R.string.management_no_orders_in_section)

    fun exportAndShare(html: String, jobName: String) {
        exportStatus = ManagementExportStatus.Preparing
        HtmlPrintManager.shareHtmlDocument(
            context = context,
            html = html,
            fileName = jobName,
            subject = jobName,
            callbacks = HtmlShareCallbacks(
                onSaving = { exportStatus = ManagementExportStatus.Saving },
                onReady = { exportStatus = null },
                onFailed = {
                    exportStatus = null
                    Toast.makeText(context, exportFailedMessage, Toast.LENGTH_LONG).show()
                },
            ),
        )
    }

    var selectingStartDate by remember { mutableStateOf(true) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = androidx.compose.material3.rememberDatePickerState(
        initialSelectedDateMillis = uiState.startDate.toEpochDay() * 24L * 60L * 60L * 1000L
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
                        if (selectingStartDate) {
                            viewModel.onDateRangeSelected(selectedDate, uiState.endDate)
                        } else {
                            viewModel.onDateRangeSelected(uiState.startDate, selectedDate)
                        }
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
                        text = stringResource(R.string.management_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            val printableContent = content
                            if (printableContent == null || printableContent.summary.totalOrdered == 0) {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.management_print_no_data),
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@IconButton
                            }
                            val periodLabel = context.getString(
                                R.string.management_period_range,
                                uiState.startDate.format(displayDateFormatter()),
                                uiState.endDate.format(displayDateFormatter()),
                            )
                            val document = buildManagementPrintDocument(
                                title = context.getString(R.string.management_title),
                                periodLabel = periodLabel,
                                totalOrdersLabel = context.getString(
                                    R.string.management_print_total_orders,
                                    printableContent.summary.totalOrdered,
                                ),
                                totalCostLabel = context.getString(
                                    R.string.management_print_total_cost,
                                    formatMoney(printableContent.summary.totalPriceCents),
                                ),
                                content = printableContent,
                                ordersUnitLabel = ordersUnitLabel,
                                noOrdersInSectionLabel = noOrdersInSectionLabel,
                            )
                            val jobName = context.getString(
                                R.string.management_print_job_name,
                                periodLabel,
                            )
                            exportAndShare(buildManagementPrintHtml(document), jobName)
                        },
                        enabled = !uiState.isLoading && exportStatus == null,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(
                                R.string.management_export_print_content_description
                            ),
                            tint = ManagementPrimaryGreen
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
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.management_period_range,
                                    uiState.startDate.format(displayDateFormatter()),
                                    uiState.endDate.format(displayDateFormatter())
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = stringResource(R.string.management_chart_content_description),
                                tint = ManagementPrimaryGreen
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ManagementFilterChip(
                                text = stringResource(R.string.management_period_from),
                                selected = false,
                                onClick = {
                                    selectingStartDate = true
                                    showDatePicker = true
                                }
                            )
                            ManagementFilterChip(
                                text = stringResource(R.string.management_period_to),
                                selected = false,
                                onClick = {
                                    selectingStartDate = false
                                    showDatePicker = true
                                }
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ManagementPeriodPreset.values().forEach { preset ->
                        val label = when (preset) {
                            ManagementPeriodPreset.PreviousWeek -> stringResource(R.string.management_period_previous_week)
                            ManagementPeriodPreset.Month -> stringResource(R.string.management_period_month)
                            ManagementPeriodPreset.Quarter -> stringResource(R.string.management_period_quarter)
                            ManagementPeriodPreset.Year -> stringResource(R.string.management_period_year)
                            ManagementPeriodPreset.Custom -> stringResource(R.string.management_period_custom)
                        }
                        ManagementFilterChip(
                            text = label,
                            selected = uiState.periodPreset == preset,
                            onClick = { viewModel.onPresetSelected(preset) }
                        )
                    }
                }
            }

            item {
                data?.let { stats ->
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ManagementFilterChip(
                            text = stringResource(R.string.management_filter_all_age),
                            selected = uiState.selectedAgeGroupId == null,
                            onClick = { viewModel.onAgeGroupSelected(null) }
                        )
                        stats.ageGroups.forEach { ageGroup ->
                            ManagementFilterChip(
                                text = ageGroup.name,
                                selected = uiState.selectedAgeGroupId == ageGroup.id,
                                onClick = { viewModel.onAgeGroupSelected(ageGroup.id) }
                            )
                        }
                    }
                }
            }

            item {
                data?.let { stats ->
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ManagementFilterChip(
                            text = stringResource(R.string.management_filter_all_menu_types),
                            selected = uiState.selectedMenuTypeId == null,
                            onClick = { viewModel.onMenuTypeSelected(null) }
                        )
                        stats.menuTypes.forEach { menuType ->
                            ManagementFilterChip(
                                text = menuType.name,
                                selected = uiState.selectedMenuTypeId == menuType.id,
                                onClick = { viewModel.onMenuTypeSelected(menuType.id) }
                            )
                        }
                    }
                }
            }

            if (uiState.isLoading) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = ManagementPrimaryGreen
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
                                colors = ButtonDefaults.buttonColors(containerColor = ManagementPrimaryGreen)
                            ) {
                                Text(stringResource(R.string.management_retry))
                            }
                        }
                    }
                }
            }

            content?.let { statsContent ->
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SummaryCard(
                            modifier = Modifier.weight(1f),
                            title = stringResource(R.string.management_total_orders),
                            value = statsContent.summary.totalOrdered.toString()
                        )
                        SummaryCard(
                            modifier = Modifier.weight(1f),
                            title = stringResource(R.string.management_total_cost),
                            value = formatMoney(statsContent.summary.totalPriceCents)
                        )
                    }
                }

                item {
                    Button(
                        onClick = viewModel::onToggleChart,
                        colors = ButtonDefaults.buttonColors(containerColor = ManagementPrimaryGreen)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PieChart,
                            contentDescription = stringResource(R.string.management_chart_content_description)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (uiState.showChart) {
                                stringResource(R.string.management_hide_chart)
                            } else {
                                stringResource(R.string.management_show_chart)
                            }
                        )
                    }
                }

                if (uiState.showChart) {
                    item {
                        DonutChartCard(slices = statsContent.chartSlices)
                    }
                }

                items(statsContent.sections, key = { it.eatingId }) { section ->
                    EatingSectionCard(
                        section = section,
                        expanded = uiState.expandedEatingIds.contains(section.eatingId),
                        onToggle = { viewModel.onToggleEating(section.eatingId) }
                    )
                }
            }
        }
        }

        exportStatus?.let { status ->
            ManagementExportStatusOverlay(
                message = when (status) {
                    ManagementExportStatus.Preparing -> preparingMessage
                    ManagementExportStatus.Saving -> savingMessage
                }
            )
        }
    }
}

@Composable
private fun ManagementExportStatusOverlay(
    message: String,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f)),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularProgressIndicator(color = ManagementPrimaryGreen)
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun ManagementFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ManagementChipActiveBg else Color.White,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) ManagementPrimaryGreen else MaterialTheme.colorScheme.outlineVariant
        ),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) ManagementPrimaryGreen else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SummaryCard(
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
private fun EatingSectionCard(
    section: ManagementEatingSection,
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
                .alpha(if (section.isDimmed) 0.45f else 1f)
                .padding(10.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = ManagementPrimaryGreen,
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
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = stringResource(
                            R.string.management_section_stats,
                            section.orderedTotal,
                            formatMoney(section.priceTotalCents)
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }

            if (expanded) {
                if (section.dayBreakdown.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    section.dayBreakdown.forEach { day ->
                        Text(
                            text = day.dateLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(
                                R.string.management_day_stats,
                                day.orderedTotal,
                                formatMoney(day.priceTotalCents),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 6.dp),
                        )
                        if (day.groups.isEmpty()) {
                            Text(
                                text = stringResource(R.string.management_no_orders_in_section),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 8.dp),
                            )
                        } else {
                            ManagementDishGroupsList(groups = day.groups)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                } else if (section.groups.isEmpty()) {
                    Text(
                        text = stringResource(R.string.management_no_orders_in_section),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    ManagementDishGroupsList(groups = section.groups)
                }
            }
        }
    }
}

@Composable
private fun ManagementDishGroupsList(
    groups: List<ManagementDishTypeGroup>,
) {
    groups.forEach { group ->
        Text(
            text = group.dishTypeName,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = ManagementSectionHeaderAccent
        )
        Spacer(modifier = Modifier.height(6.dp))
        group.items.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MenuTypeColorMarker(menuTypeId = row.menuTypeId)
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = row.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    if (row.portionOutput.isNotBlank()) {
                        Text(
                            text = row.portionOutput,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = stringResource(
                        R.string.management_item_ordered_value,
                        row.ordered,
                        stringResource(R.string.management_orders_unit_pieces)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun MenuTypeColorMarker(menuTypeId: Int) {
    val color = when (menuTypeId) {
        1 -> Color(0xFF43A047)
        2 -> Color(0xFF26C6DA)
        3 -> Color(0xFF9CCC65)
        else -> MaterialTheme.colorScheme.outline
    }
    Box(
        modifier = Modifier
            .size(10.dp)
            .background(color = color, shape = CircleShape)
    )
}

@Composable
private fun DonutChartCard(slices: List<ManagementChartSlice>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            if (slices.isEmpty()) {
                Text(
                    text = stringResource(R.string.management_no_chart_data),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                return@Column
            }

            val total = slices.sumOf { it.ordered }.toFloat()
            val chartColors = listOf(
                ManagementPrimaryGreen,
                Color(0xFF4FC3F7),
                Color(0xFFFFB74D),
                Color(0xFFBA68C8),
                Color(0xFFA1887F)
            )

            Box(
                modifier = Modifier
                    .size(180.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    var startAngle = -90f
                    slices.forEachIndexed { index, slice ->
                        val sweep = if (total == 0f) 0f else (slice.ordered / total) * 360f
                        drawArc(
                            color = chartColors[index % chartColors.size],
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = true,
                            size = Size(size.width, size.height)
                        )
                        startAngle += sweep
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            slices.forEachIndexed { index, slice ->
                val percent = if (total == 0f) 0f else (slice.ordered / total) * 100f
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(chartColors[index % chartColors.size], CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = slice.title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = stringResource(
                            R.string.management_chart_row,
                            min(100f, percent),
                            slice.ordered
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

private fun displayDateFormatter(): DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

private fun formatMoney(cents: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("uk", "UA"))
    formatter.maximumFractionDigits = 2
    return formatter.format(cents / 100.0)
}

@Preview(showBackground = true)
@Composable
fun ManagementScreenPreview() {
    AsparagusTheme {
        ManagementScreen(PaddingValues(0.dp))
    }
}
