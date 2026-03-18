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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.catering.asparagus.domain.models.Eater
import com.catering.asparagus.domain.models.MenuItem
import com.catering.asparagus.domain.models.TablewareItem
import com.catering.asparagus.ui.screens.home.CartEntry
import com.catering.asparagus.ui.components.WelcomeCard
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
    onAddChild: () -> Unit,
    onAddToCart: (CartEntry) -> Unit = {}
) {
    val viewModel: MenuViewModel = hiltViewModel()
    var selectedEater by remember { mutableStateOf<Eater?>(null) }
    var showDetailed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadAll()
    }

    if (showDetailed || viewModel.isAdmin) {
        DetailedMenu(
            title = if (viewModel.isAdmin) stringResource(R.string.menu_meal_selection) else stringResource(
                R.string.menu_meal_selection
            ) + " " + stringResource(R.string.menu_selection_for) + " ${selectedEater?.name.orEmpty()}",
            viewModel = viewModel,
            onBack = { showDetailed = false },
            showBackButton = !viewModel.isAdmin,
            padding = padding,
            onAddToCart = onAddToCart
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
                    Icon(
                        Icons.Default.Add,
                        contentDescription = stringResource(R.string.menu_add_child)
                    )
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
                    Text(
                        stringResource(R.string.menu_children_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            if (viewModel.isParent) {
                if (viewModel.eaters.isEmpty()) {
                    item {
                        Text(
                            stringResource(R.string.menu_no_children),
                            style = MaterialTheme.typography.bodyMedium
                        )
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
    val isInactive = !eater.active
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .then(if (isInactive) Modifier.alpha(0.85f) else Modifier),
        colors = CardDefaults.cardColors(containerColor = Color.White),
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
                    .background(
                        if (isInactive) MaterialTheme.colorScheme.surfaceVariant
                        else MaterialTheme.colorScheme.primary,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = eater.name.firstOrNull()?.toString()?.uppercase() ?: "",
                    color = if (isInactive) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = eater.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (isInactive) {
                        Text(
                            text = "— ${stringResource(R.string.menu_eater_inactive)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailedMenu(
    title: String,
    viewModel: MenuViewModel,
    onBack: () -> Unit,
    showBackButton: Boolean,
    padding: PaddingValues,
    onAddToCart: (CartEntry) -> Unit = {}
) {
    val ukLocale = remember { Locale("uk", "UA") }
    val bottomPadding = padding.calculateBottomPadding()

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

    // Load menu once: parent by eater, admin in loadAll()
    val selectedEater = viewModel.selectedEater
    LaunchedEffect(selectedEater) {
        if (viewModel.isParent && selectedEater != null) {
            viewModel.loadMenuParents(selectedEater.id)
        }
    }

    // When date or meal tab changes: refresh from cached menu data (no extra request)
    val selectedDate = viewModel.selectedDate
    val selectedDishGroup = viewModel.selectedDishGroup
    LaunchedEffect(selectedDate, selectedDishGroup) {
        if (viewModel.parentsMenuData != null) {
            viewModel.refreshCurrentSelection()
        }
    }

    val selectedDishes = remember(viewModel.menuSections) {
        viewModel.menuSections.mapNotNull { section ->
            section.items.find { it.id == section.selectedItemId } ?: section.items.singleOrNull()
        }
    }
    val totalDishesKopiykas = remember(selectedDishes) {
        if (selectedDishes.any { it.priceG > 0 }) selectedDishes.firstOrNull()?.priceG ?: 0.0
        else selectedDishes.sumOf { it.priceT }
    }
    val totalTablewareKopiykas = remember(viewModel.tableware, viewModel.selectedTablewareIds) {
        viewModel.tableware
            .filter { it.id in viewModel.selectedTablewareIds }
            .sumOf { if (it.priceG > 0) it.priceG else it.priceT }
    }
    val totalSumUah = (totalDishesKopiykas + totalTablewareKopiykas) / 100.0
    val selectedCount = selectedDishes.size
    val canConfirm = remember(viewModel.menuSections) {
        viewModel.menuSections.all { it.selectedItemId != null }
    }

    val isEaterInactive = viewModel.selectedEater?.active == false

    fun addCurrentToCartAndGoNext() {
        val date = viewModel.selectedDate ?: return
        val eating = viewModel.selectedDishGroup ?: return
        val dishNames = selectedDishes.map { it.name }
        val tablewareNames = viewModel.tableware
            .filter { it.id in viewModel.selectedTablewareIds }
            .map { it.name.replaceFirstChar { c -> if (c.isLowerCase()) c.titlecase(Locale.getDefault()) else c.toString() } }
        onAddToCart(
            CartEntry(
                date = date,
                eatingName = eating.name,
                dishNames = dishNames,
                tablewareNames = tablewareNames,
                totalUah = totalSumUah
            )
        )
        viewModel.confirmSelectionAndGoNext()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (showBackButton) {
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
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        bottomBar = {
            if (viewModel.menuSections.isNotEmpty() && !isEaterInactive) {
                Box(modifier = Modifier.padding(bottom = bottomPadding / 2)) {
                    OrderSummaryBar(
                        totalAmount = totalSumUah,
                        selectedItemsCount = selectedCount,
                        canConfirm = canConfirm,
                        onConfirm = { addCurrentToCartAndGoNext() },
                        onSkip = { addCurrentToCartAndGoNext() }
                    )
                }
            }
        },
        containerColor = Color(0xFFF5F5F5)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isEaterInactive) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shadowElevation = 0.dp
                ) {
                    Text(
                        text = stringResource(R.string.menu_ordering_disabled_inactive),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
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
                    selectedTabIndex = viewModel.dishGroups.indexOf(viewModel.selectedDishGroup)
                        .coerceAtLeast(0),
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
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            top = 12.dp,
                            end = 16.dp,
                            bottom = 12.dp + bottomPadding
                        ),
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
                                val isSelectable = section.items.size > 1 && !isEaterInactive
                                val isSelected = section.selectedItemId == menuItem.id
                                val measureDisplay = menuItem.weight?.takeIf { it.isNotBlank() }
                                    ?: "${menuItem.cnt} ${viewModel.getMeasureName(menuItem.measuresId)}".trim()
                                DishCard(
                                    menuItem = menuItem,
                                    measureDisplay = measureDisplay,
                                    isSelectable = isSelectable,
                                    isSelected = isSelected,
                                    isPricePerComplex = viewModel.isPricePerComplex,
                                    onClick = {
                                        if (isSelectable) {
                                            viewModel.selectDish(section.dishType.id, menuItem.id)
                                        }
                                    }
                                )
                            }
                        }
                        if (viewModel.tableware.isNotEmpty()) {
                            item(key = "tableware_header") {
                                Text(
                                    text = stringResource(R.string.menu_tableware_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                            items(
                                items = viewModel.tableware,
                                key = { "tableware_${it.id}" }
                            ) { tablewareItem ->
                                TablewareCard(
                                    tablewareItem = tablewareItem,
                                    isSelected = tablewareItem.id in viewModel.selectedTablewareIds,
                                    onClick = { if (!isEaterInactive) viewModel.toggleTableware(tablewareItem.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Order summary bar (bottom) ---

@Composable
private fun OrderSummaryBar(
    totalAmount: Double,
    selectedItemsCount: Int,
    canConfirm: Boolean,
    onConfirm: () -> Unit,
    onSkip: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        shadowElevation = 12.dp,
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .navigationBarsPadding(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = stringResource(R.string.menu_order_summary_selected, selectedItemsCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "%.2f ${stringResource(R.string.menu_currency)}".format(totalAmount),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = onSkip,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.menu_next_button))
                }
                Button(
                    onClick = onConfirm,
                    enabled = canConfirm,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text(stringResource(R.string.menu_select_button))
                }
            }
        }
    }
}

// --- Tableware (packaging) card ---

@Composable
private fun TablewareCard(
    tablewareItem: TablewareItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val priceText = when {
        tablewareItem.priceG > 0 -> "%.2f ${stringResource(R.string.menu_currency)}".format(
            tablewareItem.priceG / 100
        )

        tablewareItem.priceT > 0 -> "%.2f ${stringResource(R.string.menu_currency)}".format(
            tablewareItem.priceT / 100
        )

        else -> stringResource(R.string.menu_tableware_included)
    }
    val borderColor =
        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val containerColor =
        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.04f) else Color.White
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 2.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tablewareItem.name.replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(
                        Locale.getDefault()
                    ) else it.toString()
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = priceText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                RadioButton(
                    selected = isSelected,
                    onClick = null
                )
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
    measureDisplay: String,
    isSelectable: Boolean,
    isSelected: Boolean,
    isPricePerComplex: Boolean,
    onClick: () -> Unit
) {
    val borderColor =
        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val containerColor =
        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.04f) else Color.White
    val displayPrice = if (menuItem.priceG > 0) menuItem.priceG else menuItem.priceT

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isSelectable) Modifier
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { onClick() }
                else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 2.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(80.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text("\uD83C\uDF72", style = MaterialTheme.typography.headlineMedium)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = menuItem.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (measureDisplay.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = measureDisplay,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (!menuItem.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = menuItem.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
                if (!isPricePerComplex) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "%.2f ${stringResource(R.string.menu_currency)}".format(displayPrice / 100),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (isSelectable) {
                RadioButton(
                    selected = isSelected,
                    onClick = null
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
                eater = Eater(1, "Anna", "Doe", "J", 3, 1, true),
                schoolName = "Ліцей Ольгинський",
                onClick = {}
            )
        }
    }
}
