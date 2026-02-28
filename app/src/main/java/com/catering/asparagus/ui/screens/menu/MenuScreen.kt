package com.catering.asparagus.ui.screens.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.catering.asparagus.domain.models.Eater
import com.catering.asparagus.domain.models.MenuItem
import com.catering.asparagus.ui.components.WelcomeCard
import com.catering.asparagus.ui.viewmodel.DishTypeSection
import com.catering.asparagus.ui.viewmodel.MenuViewModel
import androidx.compose.ui.tooling.preview.Preview
import com.catering.asparagus.ui.theme.AsparagusTheme
import androidx.compose.ui.res.stringResource
import com.catering.asparagus.R

import java.time.LocalDate
import java.time.format.TextStyle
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
            if (viewModel.isParent) {
                Text(stringResource(R.string.menu_children_title), style = MaterialTheme.typography.titleMedium)
            }
        }
        if (viewModel.isParent) {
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
                            viewModel.selectedEater = eater
                            showDetailed = true
                        }
                    )
                }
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
    val ukLocale = remember { Locale("uk", "UA") }

    // Build a range of dates for the horizontal scroller
    val activeDates = viewModel.activeDates
    val activeDateSet = remember(activeDates) { activeDates.toSet() }

    val displayDates = remember(activeDates) {
        if (activeDates.isEmpty()) emptyList()
        else {
            val first = activeDates.first().minusDays(7)
            val last = activeDates.last().plusDays(7)
            generateSequence(first) { it.plusDays(1) }
                .takeWhile { !it.isAfter(last) }
                .toList()
        }
    }

    // Scroll to the first active date when data arrives
    val dateScrollState = rememberScrollState()
    val density = LocalDensity.current

    LaunchedEffect(displayDates, activeDates) {
        if (activeDates.isNotEmpty() && displayDates.isNotEmpty()) {
            val firstActiveIndex = displayDates.indexOf(activeDates.first()).coerceAtLeast(0)
            val dateItemWidthPx = with(density) { 72.dp.toPx().toInt() }
            dateScrollState.scrollTo(firstActiveIndex * dateItemWidthPx)
        }
    }

    // Reload menu items when user changes date, tab, or eater
    val selectedDate = viewModel.selectedDate
    val selectedDishGroup = viewModel.selectedDishGroup
    val selectedEater = viewModel.selectedEater
    val userProfile = viewModel.userProfile

    LaunchedEffect(selectedDate, selectedDishGroup, selectedEater, userProfile) {
        if (selectedDate != null && selectedDishGroup != null) {
            if (selectedEater != null || userProfile != null) {
                viewModel.loadMenuItems()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Title bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBackButton) {
                TextButton(onClick = onBack) { Text(stringResource(R.string.common_back)) }
            }
            Text(title, style = MaterialTheme.typography.titleMedium)
        }

        // --- Horizontal date selector ---
        if (displayDates.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(dateScrollState)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                displayDates.forEach { date ->
                    val isActive = date in activeDateSet
                    val isSelected = date == viewModel.selectedDate
                    DateChip(
                        date = date,
                        isActive = isActive,
                        isSelected = isSelected,
                        locale = ukLocale,
                        onClick = {
                            if (isActive) {
                                viewModel.selectedDate = date
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- Dish group tabs (dynamic from API) ---
        if (viewModel.dishGroups.isNotEmpty()) {
            ScrollableTabRow(
                selectedTabIndex = viewModel.dishGroups.indexOf(viewModel.selectedDishGroup).coerceAtLeast(0),
                edgePadding = 12.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                divider = {}
            ) {
                viewModel.dishGroups.forEach { group ->
                    val isSelected = viewModel.selectedDishGroup == group
                    Tab(
                        selected = isSelected,
                        onClick = { viewModel.selectedDishGroup = group },
                        text = {
                            Text(
                                text = group.name,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }

        // --- Menu content ---
        when {
            viewModel.isMenuLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.menu_loading_dishes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            viewModel.menuSections.isEmpty() && viewModel.selectedDate != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.menu_no_dishes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    viewModel.menuSections.forEach { section ->
                        item(key = "header_${section.dishType.id}") {
                            DishTypeSectionHeader(section = section)
                        }
                        items(
                            items = section.items,
                            key = { "dish_${it.id}" }
                        ) { menuItem ->
                            val isSelectable = section.items.size > 1
                            val isSelected = section.selectedItemId == menuItem.id
                            DishCard(
                                menuItem = menuItem,
                                measureName = viewModel.getMeasureName(menuItem.measuresId),
                                isSelectable = isSelectable,
                                isSelected = isSelected,
                                onClick = {
                                    if (isSelectable) {
                                        viewModel.selectDish(section.dishType.id, menuItem.id)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- Dish type section header ---

@Composable
private fun DishTypeSectionHeader(section: DishTypeSection) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = section.dishType.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (section.dishType.required == 1) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "(${stringResource(R.string.menu_required)})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        if (section.items.size > 1) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "— ${stringResource(R.string.menu_choose_one)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// --- Individual dish card ---

@Composable
private fun DishCard(
    menuItem: MenuItem,
    measureName: String,
    isSelectable: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isSelectable -> MaterialTheme.colorScheme.outlineVariant
        else -> Color.Transparent
    }
    val containerColor = when {
        isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
        else -> MaterialTheme.colorScheme.surface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isSelectable) Modifier
                    .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                    .clickable { onClick() }
                else Modifier
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelectable) 0.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Image placeholder
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "\uD83C\uDF7D",  // plate emoji as placeholder
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Dish info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = menuItem.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${menuItem.cnt} $measureName",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!menuItem.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = menuItem.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }

            // Selection indicator
            if (isSelectable) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

// --- Date chip ---

@Composable
private fun DateChip(
    date: LocalDate,
    isActive: Boolean,
    isSelected: Boolean,
    locale: Locale,
    onClick: () -> Unit
) {
    val dayOfWeekText = remember(date, locale) {
        date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
            .replaceFirstChar { it.uppercase() }
    }

    val bgColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isActive -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        else -> Color.LightGray.copy(alpha = 0.3f)
    }
    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isActive -> MaterialTheme.colorScheme.primary
        else -> Color.Gray
    }

    Column(
        modifier = Modifier
            .width(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .then(
                if (isActive) Modifier.clickable { onClick() } else Modifier
            )
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = dayOfWeekText,
            style = MaterialTheme.typography.labelSmall,
            color = textColor
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = textColor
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
