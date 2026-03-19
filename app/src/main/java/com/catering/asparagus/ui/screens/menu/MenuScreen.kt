package com.catering.asparagus.ui.screens.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.catering.asparagus.R
import com.catering.asparagus.domain.models.Eater
import com.catering.asparagus.ui.components.WelcomeCard
import com.catering.asparagus.ui.screens.home.CartEntry
import com.catering.asparagus.ui.theme.AsparagusTheme
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun MenuScreen(
    padding: PaddingValues,
    onAddChild: () -> Unit,
    cartEntries: List<CartEntry> = emptyList(),
    onAddToCart: (CartEntry) -> Unit = {},
    onTopUpBalance: () -> Unit = {}
) {
    val viewModel: MenuViewModel = hiltViewModel()
    var selectedEater by remember { mutableStateOf<Eater?>(null) }
    var showDetailed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadAll()
    }

    if (showDetailed || viewModel.isAdmin) {
        val title =
            if (viewModel.isAdmin) stringResource(R.string.menu_meal_selection) else stringResource(
                R.string.menu_meal_selection
            ) + " " + stringResource(R.string.menu_selection_for) + " ${selectedEater?.name.orEmpty()}"

        DetailedMenuContent(
            title = title,
            viewModel = viewModel,
            onBack = { showDetailed = false },
            showBackButton = !viewModel.isAdmin,
            padding = padding,
            cartEntries = cartEntries,
            onAddToCart = onAddToCart
        )
        return
    }

    MenuScreenContent(
        padding = padding,
        isLoading = viewModel.isLoading,
        errorMessage = viewModel.errorMessage,
        isParent = viewModel.isParent,
        userName = viewModel.userName,
        balance = viewModel.balance,
        eaters = viewModel.eaters,
        schoolName = viewModel.schoolName,
        onAddChild = onAddChild,
        onTopUpBalance = onTopUpBalance,
        groupNameProvider = viewModel::groupName,
        onEaterClick = { eater ->
            selectedEater = eater
            viewModel.selectedEater = eater
            showDetailed = true
        }
    )
}

@Composable
fun MenuScreenContent(
    padding: PaddingValues,
    isLoading: Boolean,
    errorMessage: String?,
    isParent: Boolean,
    userName: String,
    balance: Double,
    eaters: List<Eater>,
    schoolName: String,
    onAddChild: () -> Unit,
    onTopUpBalance: () -> Unit = {},
    groupNameProvider: (Int) -> String = { "" },
    onEaterClick: (Eater) -> Unit
) {
    Scaffold(
        modifier = Modifier.padding(bottom = padding.calculateBottomPadding()),
        floatingActionButton = {
            if (isParent) {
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
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    start = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                    end = innerPadding.calculateEndPadding(LayoutDirection.Ltr)
                ),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                if (isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
            item {
                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
            if (isParent && userName.isNotBlank()) {
                item {
                    WelcomeCard(
                        userName = userName,
                        balance = balance,
                        onTopUp = onTopUpBalance
                    )
                }
            }
            item {
                if (isParent) {
                    Text(
                        stringResource(R.string.menu_children_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            if (isParent) {
                if (eaters.isEmpty()) {
                    item {
                        Text(
                            stringResource(R.string.menu_no_children),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    items(eaters.size) { index ->
                        val eater = eaters[index]
                        EaterCard(
                            eater = eater,
                            groupNameFromApi = groupNameProvider(eater.eaterGroupId),
                            schoolName = schoolName,
                            onClick = { onEaterClick(eater) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailedMenuContent(
    title: String,
    viewModel: MenuViewModel,
    onBack: () -> Unit,
    showBackButton: Boolean,
    padding: PaddingValues,
    cartEntries: List<CartEntry> = emptyList(),
    onAddToCart: (CartEntry) -> Unit = {}
) {
    val ukLocale = remember { Locale("uk", "UA") }
    val bottomPadding = padding.calculateBottomPadding()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showCancelOrderDialog by remember { mutableStateOf(false) }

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
    val canModify = viewModel.canModifyOrder
    val isDeadlinePassed = viewModel.isDeadlinePassed
    val isCurrentOrdered = viewModel.isCurrentEatingOrdered
    val orderedEatingIds = viewModel.orderedEatingIds

    val eaterIdForCart = viewModel.selectedEater?.id ?: 0
    val isMealAlreadyInCart = remember(cartEntries, selectedDate, selectedDishGroup, eaterIdForCart) {
        val date = selectedDate ?: return@remember false
        val eating = selectedDishGroup ?: return@remember false
        cartEntries.any { it.eaterId == eaterIdForCart && it.date == date && it.eatingId == eating.id }
    }
    val canPlaceOrder = !isCurrentOrdered && !isMealAlreadyInCart
    val canEditOrder =
        isCurrentOrdered && canModify && viewModel.isParent && !isEaterInactive

    fun addCurrentToCartAndGoNext() {
        if (!canPlaceOrder) return
        val date = viewModel.selectedDate ?: return
        val eating = viewModel.selectedDishGroup ?: return
        val eaterId = viewModel.selectedEater?.id ?: 0
        val eaterName = viewModel.selectedEater?.name ?: "Admin"
        val dishNames = selectedDishes.map { it.name }
        val tablewareNames = viewModel.tableware
            .filter { it.id in viewModel.selectedTablewareIds }
            .map { it.name.replaceFirstChar { c -> if (c.isLowerCase()) c.titlecase(Locale.getDefault()) else c.toString() } }
        val menuPointIds = selectedDishes.map { it.id } + viewModel.selectedTablewareIds.toList()
        onAddToCart(
            CartEntry(
                eaterId = eaterId,
                eaterName = eaterName,
                eatingId = eating.id,
                date = date,
                eatingName = eating.name,
                dishNames = dishNames,
                tablewareNames = tablewareNames,
                totalUah = totalSumUah,
                menuPointIds = menuPointIds
            )
        )
        viewModel.confirmSelectionAndGoNext()
    }

    if (showCancelOrderDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!viewModel.isCancellingOrder) showCancelOrderDialog = false
            },
            title = {
                Text(text = stringResource(R.string.menu_order_cancel_confirm_title))
            },
            text = {
                Text(text = stringResource(R.string.menu_order_cancel_confirm_body))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.cancelCurrentMealOrder { result ->
                            result
                                .onSuccess {
                                    showCancelOrderDialog = false
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            message = context.getString(R.string.menu_order_cancel_success)
                                        )
                                    }
                                }
                                .onFailure { e ->
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            message = e.message
                                                ?: context.getString(R.string.common_unknown_error)
                                        )
                                    }
                                }
                        }
                    },
                    enabled = !viewModel.isCancellingOrder
                ) {
                    Text(stringResource(R.string.menu_order_cancel_confirm_primary))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCancelOrderDialog = false },
                    enabled = !viewModel.isCancellingOrder
                ) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
                        isOrdered = isCurrentOrdered,
                        canModifyOrder = canModify,
                        canPlaceOrder = canPlaceOrder,
                        isMealAlreadyInCart = isMealAlreadyInCart,
                        canEditOrder = canEditOrder,
                        isCancellingOrder = viewModel.isCancellingOrder,
                        onEditOrder = { showCancelOrderDialog = true },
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
                        val isGroupOrdered = group.id in orderedEatingIds
                        Tab(
                            selected = isSelected,
                            onClick = { viewModel.selectedDishGroup = group },
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = group.name,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                    if (isGroupOrdered) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }

            // --- Eating status banner ---
            if (viewModel.menuSections.isNotEmpty() && !isEaterInactive) {
                Spacer(modifier = Modifier.height(8.dp))
                EatingStatusBanner(
                    isOrdered = isCurrentOrdered,
                    isDeadlinePassed = isDeadlinePassed,
                    deadlineAt = viewModel.currentEatingDeadline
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
                                val isSelectable =
                                    section.items.size > 1 && !isEaterInactive && canModify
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
                                    onClick = {
                                        if (canModify) viewModel.toggleTableware(
                                            tablewareItem.id
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Previews ---

@Preview(showBackground = true)
@Composable
fun MenuScreenContentParentPreview() {
    AsparagusTheme {
        MenuScreenContent(
            padding = PaddingValues(0.dp),
            isLoading = false,
            errorMessage = null,
            isParent = true,
            userName = "Оксана",
            balance = 250.50,
            eaters = listOf(
                Eater(1, "Anna", "Doe", "J", 3, 1, true),
                Eater(2, "Ivan", "Doe", "J", 3, 1, false)
            ),
            schoolName = "Ліцей Ольгинський",
            onAddChild = {},
            groupNameProvider = { "1-А" },
            onEaterClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MenuScreenContentAdminPreview() {
    AsparagusTheme {
        MenuScreenContent(
            padding = PaddingValues(0.dp),
            isLoading = false,
            errorMessage = null,
            isParent = false,
            userName = "Admin",
            balance = 0.0,
            eaters = emptyList(),
            schoolName = "Ліцей Ольгинський",
            onAddChild = {},
            groupNameProvider = { "" },
            onEaterClick = {}
        )
    }
}