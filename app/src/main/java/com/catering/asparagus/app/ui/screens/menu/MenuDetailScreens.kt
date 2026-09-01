package com.catering.asparagus.app.ui.screens.menu

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.catering.asparagus.app.R
import com.catering.asparagus.app.domain.models.DishGroup
import com.catering.asparagus.app.domain.models.TablewareItem
import com.catering.asparagus.app.domain.models.isServingSelectable
import java.time.LocalDate
import java.time.LocalDateTime
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentDetailedMenuContent(
    title: String,
    viewModel: ParentMenuViewModel,
    state: ParentMenuUiState,
    onBack: () -> Unit,
    showBackButton: Boolean,
    padding: PaddingValues,
    snackbarHostState: SnackbarHostState,
) {
    val cartEntries by viewModel.cartEntries.collectAsStateWithLifecycle()
    val ukLocale = viewModel.menuDisplayLocale
    val bottomPadding = padding.calculateBottomPadding()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showCancelOrderDialog by remember { mutableStateOf(false) }
    var enlargedDishImage by remember { mutableStateOf<EnlargedDishImage?>(null) }

    val activeDates = state.activeDates
    val activeDateSet = remember(activeDates) { activeDates.toSet() }
    val displayDates = state.displayDates

    val dateScrollState = rememberScrollState()
    val density = LocalDensity.current

    LaunchedEffect(displayDates, activeDates) {
        if (activeDates.isNotEmpty() && displayDates.isNotEmpty()) {
            val firstActiveIndex = displayDates.indexOf(activeDates.first()).coerceAtLeast(0)
            val dateItemWidthPx = with(density) { 72.dp.toPx().toInt() }
            dateScrollState.scrollTo(firstActiveIndex * dateItemWidthPx)
        }
    }

    val selectedEater = state.selectedEater
    LaunchedEffect(selectedEater) {
        if (selectedEater != null) {
            viewModel.loadMenuParents(selectedEater.id)
        }
    }

    val selectedDate = state.selectedDate
    val selectedDishGroup = state.selectedDishGroup
    LaunchedEffect(selectedDate, selectedDishGroup) {
        if (state.parentsMenuData != null) {
            viewModel.refreshCurrentSelection()
        }
    }

    val totalSumKopiykas = remember(state.menuSections, state.tableware, state.selectedTablewareIds) {
        viewModel.parentTotalOrderKopiykas()
    }
    val selectedCount = remember(state.menuSections) { viewModel.parentSelectedDishCount() }
    val canConfirm = remember(state.menuSections) { viewModel.parentCanConfirmSelection() }

    val isEaterInactive = state.selectedEater?.active == false
    val canModify = viewModel.canModifyOrder
    val isDeadlinePassed = viewModel.isDeadlinePassed
    val isCurrentOrdered = state.isCurrentEatingOrdered
    val orderedEatingIds = state.orderedEatingIds

    val isMealAlreadyInCart = remember(cartEntries, state.selectedDate, state.selectedDishGroup, state.selectedEater?.id) {
        viewModel.isCurrentParentMealInCart()
    }
    val canPlaceOrder = remember(cartEntries, state.isCurrentEatingOrdered, state.selectedDate, state.selectedDishGroup, state.selectedEater?.id) {
        viewModel.canPlaceParentOrder()
    }
    val canEditOrder = isCurrentOrdered && canModify && !isEaterInactive

    val onParentAddToCart: () -> Unit = {
        viewModel.onAddToCartClicked()
    }

    if (showCancelOrderDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!state.isCancellingOrder) showCancelOrderDialog = false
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
                            result.onSuccess {
                                showCancelOrderDialog = false
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = context.getString(R.string.menu_order_cancel_success)
                                    )
                                }
                            }
                        }
                    },
                    enabled = !state.isCancellingOrder
                ) {
                    Text(stringResource(R.string.menu_order_cancel_confirm_primary))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCancelOrderDialog = false },
                    enabled = !state.isCancellingOrder
                ) {
                    Text(stringResource(R.string.menu_order_cancel_confirm_dismiss))
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MenuMealScaffold(
            title = { Text(text = title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) },
            showBackButton = showBackButton,
            onBack = onBack,
            snackbarHostState = snackbarHostState,
            bottomBar = {
                if (state.menuSections.isNotEmpty() && !isEaterInactive) {
                    Box(modifier = Modifier.padding(bottom = bottomPadding / 2).padding(bottom = 4.dp)) {
                        OrderSummaryBar(
                            totalAmountText = viewModel.formatMoneyUah(totalSumKopiykas),
                            selectedItemsCount = selectedCount,
                            canConfirm = canConfirm,
                            isOrdered = isCurrentOrdered,
                            canModifyOrder = canModify,
                            canPlaceOrder = canPlaceOrder,
                            isMealAlreadyInCart = isMealAlreadyInCart,
                            canEditOrder = canEditOrder,
                            isCancellingOrder = state.isCancellingOrder,
                            onEditOrder = { showCancelOrderDialog = true },
                            onConfirm = onParentAddToCart,
                            onSkip = onParentAddToCart
                        )
                    }
                }
            }
        ) { innerPadding ->
            MenuMealBody(
                innerPadding = innerPadding,
                bottomPadding = bottomPadding,
                displayDates = displayDates,
                activeDateSet = activeDateSet,
                ukLocale = ukLocale,
                dateScrollState = dateScrollState,
                selectedDate = state.selectedDate,
                onDateSelected = viewModel::onSelectedDate,
                dishGroups = state.dishGroups,
                selectedDishGroup = state.selectedDishGroup,
                onDishGroupSelected = viewModel::onSelectedDishGroup,
                orderedEatingIds = orderedEatingIds,
                isEaterInactive = isEaterInactive,
                isCurrentOrdered = isCurrentOrdered,
                isDeadlinePassed = isDeadlinePassed,
                deadlineAt = state.currentEatingDeadline,
                isMenuLoading = state.isMenuLoading,
                menuSections = state.menuSections,
                selectedDateForEmpty = state.selectedDate,
                tableware = state.tableware,
                selectedTablewareIds = state.selectedTablewareIds,
                isAdmin = false,
                canModify = canModify,
                parentVm = viewModel,
                adminVm = null,
                formatMoneyUah = viewModel::formatMoneyUah,
                adminMenuControlsEnabled = true,
                adminItemQuantities = emptyMap(),
                onDishImageClick = { imgUrl, dishName ->
                    enlargedDishImage = EnlargedDishImage(imgUrl = imgUrl, dishName = dishName)
                },
            )
        }

        DishImagePreviewOverlay(
            enlargedImage = enlargedDishImage,
            onDismiss = { enlargedDishImage = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDetailedMenuContent(
    title: String,
    viewModel: AdminMenuViewModel,
    state: AdminMenuUiState,
    onBack: () -> Unit,
    showBackButton: Boolean,
    padding: PaddingValues,
    snackbarHostState: SnackbarHostState,
) {
    val ukLocale = viewModel.menuDisplayLocale
    val cartEntries by viewModel.cartEntries.collectAsStateWithLifecycle()
    // The window is edge-to-edge, so the IME overlaps instead of resizing it: the whole screen is
    // lifted with imePadding() below, and the host bottom bar it hides stops reserving space.
    val imeBottomInset = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val bottomPadding = (padding.calculateBottomPadding() - imeBottomInset).coerceAtLeast(0.dp)
    val focusManager = LocalFocusManager.current
    var showModifyOrderDialog by remember { mutableStateOf(false) }
    var showPortionMismatchDialog by remember { mutableStateOf(false) }
    var enlargedDishImage by remember { mutableStateOf<EnlargedDishImage?>(null) }

    val activeDates = state.activeDates
    val activeDateSet = remember(activeDates) { activeDates.toSet() }
    val displayDates = state.displayDates

    val dateScrollState = rememberScrollState()
    val density = LocalDensity.current

    LaunchedEffect(displayDates, activeDates) {
        if (activeDates.isNotEmpty() && displayDates.isNotEmpty()) {
            val firstActiveIndex = displayDates.indexOf(activeDates.first()).coerceAtLeast(0)
            val dateItemWidthPx = with(density) { 72.dp.toPx().toInt() }
            dateScrollState.scrollTo(firstActiveIndex * dateItemWidthPx)
        }
    }

    val selectedDate = state.selectedDate
    val selectedDishGroup = state.selectedDishGroup
    LaunchedEffect(selectedDate, selectedDishGroup) {
        if (state.adminMenuData != null) {
            viewModel.refreshCurrentSelection()
        }
    }

    val totalSumKopiykas = remember(
        state.menuSections,
        state.tableware,
        state.selectedTablewareIds,
        state.adminItemQuantities,
        state.adminAgeGroupPriceKopiykas
    ) {
        viewModel.adminTotalOrderKopiykas()
    }
    val selectedCount = remember(state.menuSections, state.adminItemQuantities) {
        viewModel.adminSelectedItemsCount()
    }
    val canConfirm = remember(state.adminItemQuantities, state.isAdminEditingPendingOrder) {
        viewModel.adminCanConfirmSelection()
    }

    val isEaterInactive = false
    val canModify = viewModel.canModifyOrder
    val isDeadlinePassed = viewModel.isDeadlinePassed
    val isCurrentOrdered = state.isCurrentEatingOrdered
    val orderedEatingIds = state.orderedEatingIds

    val canPlaceOrder = remember(
        cartEntries,
        state.menuSections,
        state.tableware,
        state.selectedTablewareIds,
        state.adminItemQuantities,
        state.isCurrentEatingOrdered,
        state.isAdminEditingPendingOrder
    ) {
        viewModel.canPlaceAdminOrder()
    }
    val canEditOrder = isCurrentOrdered && canModify && !state.isAdminEditingPendingOrder
    val isMealAlreadyInCart = remember(
        cartEntries,
        state.selectedDate,
        state.selectedDishGroup,
        state.selectedAdminMenuTypeId,
        state.selectedAdminAgeGroupId
    ) {
        viewModel.isCurrentAdminMealInCart()
    }

    val onAddAdminCart: () -> Unit = {
        // Commit any in-progress manual quantity input and dismiss the keyboard first.
        focusManager.clearFocus()
        if (viewModel.canPlaceAdminOrder()) {
            if (!viewModel.adminDishPortionsValidForOrder()) {
                showPortionMismatchDialog = true
            } else {
                viewModel.onAddAdminLineToCart()
            }
        }
    }

    if (showModifyOrderDialog) {
        AlertDialog(
            onDismissRequest = { showModifyOrderDialog = false },
            title = null,
            text = {
                Text(text = stringResource(R.string.menu_admin_order_modify_confirm_message))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.confirmAdminModifyPendingOrder()
                        showModifyOrderDialog = false
                    },
                    enabled = canModify
                ) {
                    Text(stringResource(R.string.menu_admin_order_modify_confirm_yes))
                }
            },
            dismissButton = {
                TextButton(onClick = { showModifyOrderDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }

    if (showPortionMismatchDialog) {
        AlertDialog(
            onDismissRequest = { showPortionMismatchDialog = false },
            title = {
                Text(text = stringResource(R.string.menu_admin_portion_mismatch_title))
            },
            text = {
                Text(
                    text = stringResource(
                        if (state.adminAgeGroupPriceKopiykas > 0) {
                            R.string.menu_admin_portion_mismatch_message
                        } else {
                            R.string.menu_admin_portion_per_dish_mismatch_message
                        }
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = { showPortionMismatchDialog = false }) {
                    Text(stringResource(R.string.menu_admin_portion_mismatch_confirm))
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            }
    ) {
        MenuMealScaffold(
        title = {
            if (state.adminSetupPhase == AdminMenuSetupPhase.READY) {
                val ageName = state.adminMenuData?.ageGroups
                    ?.find { it.id == state.selectedAdminAgeGroupId }?.name.orEmpty()
                val menuTypeName = state.menuTypes
                    .find { it.id == state.selectedAdminMenuTypeId }?.name.orEmpty()
                if (ageName.isNotBlank() || menuTypeName.isNotBlank()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (ageName.isNotBlank()) {
                            Text(
                                text = ageName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (ageName.isNotBlank() && menuTypeName.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                        if (menuTypeName.isNotBlank()) {
                            Text(
                                text = menuTypeName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        showBackButton = showBackButton,
        onBack = onBack,
        snackbarHostState = snackbarHostState,
        bottomBar = {
            if (state.menuSections.isNotEmpty()) {
                Box(modifier = Modifier.padding(bottom = bottomPadding / 2).padding(bottom = 4.dp)) {
                    OrderSummaryBar(
                        totalAmountText = viewModel.formatMoneyUah(totalSumKopiykas),
                        selectedItemsCount = selectedCount,
                        canConfirm = canConfirm,
                        isOrdered = isCurrentOrdered && !state.isAdminEditingPendingOrder,
                        canModifyOrder = canModify,
                        canPlaceOrder = canPlaceOrder,
                        isMealAlreadyInCart = isMealAlreadyInCart,
                        canEditOrder = canEditOrder,
                        showChangeOrderLabelWhenOrdered = true,
                        isCancellingOrder = false,
                        onEditOrder = { showModifyOrderDialog = true },
                        onConfirm = onAddAdminCart,
                        onSkip = onAddAdminCart
                    )
                }
            }
        }
    ) { innerPadding ->
        MenuMealBody(
            innerPadding = innerPadding,
            bottomPadding = bottomPadding,
            displayDates = displayDates,
            activeDateSet = activeDateSet,
            ukLocale = ukLocale,
            dateScrollState = dateScrollState,
            selectedDate = state.selectedDate,
            onDateSelected = viewModel::onSelectedDate,
            dishGroups = state.dishGroups,
            selectedDishGroup = state.selectedDishGroup,
            onDishGroupSelected = viewModel::onSelectedDishGroup,
            orderedEatingIds = orderedEatingIds,
            isEaterInactive = isEaterInactive,
            isCurrentOrdered = isCurrentOrdered,
            isDeadlinePassed = isDeadlinePassed,
            deadlineAt = state.currentEatingDeadline,
            isMenuLoading = state.isMenuLoading,
            menuSections = state.menuSections,
            selectedDateForEmpty = state.selectedDate,
            tableware = state.tableware,
            selectedTablewareIds = state.selectedTablewareIds,
            isAdmin = true,
            canModify = canModify,
            parentVm = null,
            adminVm = viewModel,
            formatMoneyUah = viewModel::formatMoneyUah,
            adminMenuControlsEnabled = canModify && (!isCurrentOrdered || state.isAdminEditingPendingOrder),
            adminItemQuantities = state.adminItemQuantities,
            onDishImageClick = { imgUrl, dishName ->
                enlargedDishImage = EnlargedDishImage(imgUrl = imgUrl, dishName = dishName)
            },
        )
    }

        DishImagePreviewOverlay(
            enlargedImage = enlargedDishImage,
            onDismiss = { enlargedDishImage = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MenuMealScaffold(
    title: @Composable () -> Unit,
    showBackButton: Boolean,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
    bottomBar: @Composable () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = title,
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
        bottomBar = bottomBar,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        content(innerPadding)
    }
}

@Composable
private fun MenuDateHorizontalSelector(
    displayDates: List<LocalDate>,
    activeDateSet: Set<LocalDate>,
    selectedDate: LocalDate?,
    ukLocale: Locale,
    dateScrollState: ScrollState,
    onDateSelected: (LocalDate) -> Unit,
) {
    if (displayDates.isEmpty()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(dateScrollState)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        displayDates.forEach { date ->
            val isActive = date in activeDateSet
            val isSelected = date == selectedDate
            DateChip(
                date = date,
                isActive = isActive,
                isSelected = isSelected,
                locale = ukLocale,
                onClick = {
                    if (isActive) {
                        onDateSelected(date)
                    }
                }
            )
        }
    }
}

@Composable
private fun DishGroupTabsRow(
    dishGroups: List<DishGroup>,
    selectedDishGroup: DishGroup?,
    orderedEatingIds: Set<Int>,
    onDishGroupSelected: (DishGroup) -> Unit,
) {
    if (dishGroups.isEmpty()) return
    ScrollableTabRow(
        selectedTabIndex = dishGroups.indexOf(selectedDishGroup).coerceAtLeast(0),
        edgePadding = 12.dp,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary,
        divider = {}
    ) {
        dishGroups.forEach { group ->
            val isSelected = selectedDishGroup == group
            val isGroupOrdered = group.id in orderedEatingIds
            Tab(
                selected = isSelected,
                onClick = { onDishGroupSelected(group) },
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

@Composable
private fun MenuMealBody(
    innerPadding: PaddingValues,
    bottomPadding: Dp,
    displayDates: List<LocalDate>,
    activeDateSet: Set<LocalDate>,
    ukLocale: Locale,
    dateScrollState: ScrollState,
    selectedDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    dishGroups: List<DishGroup>,
    selectedDishGroup: DishGroup?,
    onDishGroupSelected: (DishGroup) -> Unit,
    orderedEatingIds: Set<Int>,
    isEaterInactive: Boolean,
    isCurrentOrdered: Boolean,
    isDeadlinePassed: Boolean,
    deadlineAt: LocalDateTime?,
    isMenuLoading: Boolean,
    menuSections: List<DishTypeSection>,
    selectedDateForEmpty: LocalDate?,
    tableware: List<TablewareItem>,
    selectedTablewareIds: Set<Int>,
    isAdmin: Boolean,
    canModify: Boolean,
    parentVm: ParentMenuViewModel?,
    adminVm: AdminMenuViewModel?,
    formatMoneyUah: (Long) -> String,
    /** School admin: enable +/- and tableware when deadline OK and meal not yet cancelled for edit. */
    adminMenuControlsEnabled: Boolean = true,
    /** Passed from [AdminMenuUiState.adminItemQuantities] so +/- updates recompose the dish list. */
    adminItemQuantities: Map<Int, Int> = emptyMap(),
    onDishImageClick: ((imgUrl: String?, dishName: String) -> Unit)? = null,
) {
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
        MenuDateHorizontalSelector(
            displayDates = displayDates,
            activeDateSet = activeDateSet,
            selectedDate = selectedDate,
            ukLocale = ukLocale,
            dateScrollState = dateScrollState,
            onDateSelected = onDateSelected
        )

        Spacer(modifier = Modifier.height(12.dp))

        DishGroupTabsRow(
            dishGroups = dishGroups,
            selectedDishGroup = selectedDishGroup,
            orderedEatingIds = orderedEatingIds,
            onDishGroupSelected = onDishGroupSelected
        )

        if (menuSections.isNotEmpty() && !isEaterInactive) {
            Spacer(modifier = Modifier.height(8.dp))
            EatingStatusBanner(
                isOrdered = isCurrentOrdered,
                isDeadlinePassed = isDeadlinePassed,
                deadlineAt = deadlineAt
            )
        }

        when {
            isMenuLoading -> {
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

            menuSections.isEmpty() && selectedDateForEmpty != null -> {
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
                    menuSections.forEach { section ->
                        item(key = "header_${section.dishType.id}") {
                            DishTypeSectionHeader(
                                section = section,
                                showChooseOneHint = !isAdmin
                            )
                        }
                        items(
                            items = section.items,
                            key = { "dish_${it.id}" }
                        ) { menuItem ->
                            val sectionOptional = section.dishType.required != 1
                            val isSelectable = !isEaterInactive && canModify && !isAdmin &&
                                (section.items.size > 1 ||
                                    (sectionOptional && section.items.size == 1))
                            val isSelected = section.selectedItemId == menuItem.id
                            val measureDisplay = menuItem.weight?.takeIf { it.isNotBlank() }
                                ?: "${menuItem.cnt} ${measureName(parentVm, adminVm, menuItem.measuresId)}".trim()
                            val pricePerCx = pricePerComplex(parentVm, adminVm)
                            val displayPriceKop =
                                if (menuItem.priceG > 0) menuItem.priceG.toLong() else menuItem.priceT.toLong()
                            val dishPriceText =
                                if (isAdmin && displayPriceKop <= 0) ""
                                else formatMoneyUah(displayPriceKop)
                            DishCard(
                                menuItem = menuItem,
                                measureDisplay = measureDisplay,
                                isSelectable = isSelectable,
                                isSelected = isSelected,
                                isPricePerComplex = pricePerCx,
                                dishPriceText = dishPriceText,
                                adminQuantity = if (isAdmin) {
                                    adminItemQuantities[menuItem.id] ?: 0
                                } else {
                                    null
                                },
                                adminQuantityControlsEnabled = !isAdmin || adminMenuControlsEnabled,
                                onIncreaseAdminQuantity = {
                                    adminVm?.increaseAdminItemQuantity(menuItem.id)
                                },
                                onDecreaseAdminQuantity = {
                                    adminVm?.decreaseAdminItemQuantity(menuItem.id)
                                },
                                onAdminQuantityChange = { quantity ->
                                    adminVm?.setAdminItemQuantity(menuItem.id, quantity)
                                },
                                onClick = {
                                    if (isSelectable) {
                                        parentVm?.selectDish(section.dishType.id, menuItem.id)
                                    }
                                },
                                onDishImageClick = onDishImageClick?.let { callback ->
                                    {
                                        callback(menuItem.imgUrl, menuItem.name)
                                    }
                                },
                            )
                        }
                    }
                    if (tableware.isNotEmpty()) {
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
                            items = tableware,
                            key = { "tableware_${it.id}" }
                        ) { tablewareItem ->
                            val twPriceText = when {
                                tablewareItem.priceG > 0 -> formatMoneyUah(tablewareItem.priceG.toLong())
                                tablewareItem.priceT > 0 -> formatMoneyUah(tablewareItem.priceT.toLong())
                                else -> stringResource(R.string.menu_tableware_included)
                            }
                            val twSelectable = tablewareItem.isServingSelectable()
                            val twEnabled =
                                canModify && (!isAdmin || adminMenuControlsEnabled) && twSelectable
                            TablewareCard(
                                tablewareItem = tablewareItem,
                                isSelected = tablewareItem.id in selectedTablewareIds,
                                priceText = twPriceText,
                                showRadio = twSelectable,
                                enabled = twEnabled,
                                onClick = {
                                    when {
                                        adminVm != null -> adminVm.toggleTableware(tablewareItem.id)
                                        parentVm != null -> parentVm.toggleTableware(tablewareItem.id)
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

private fun measureName(
    parentVm: ParentMenuViewModel?,
    adminVm: AdminMenuViewModel?,
    measuresId: Int
): String = adminVm?.getMeasureName(measuresId) ?: parentVm?.getMeasureName(measuresId).orEmpty()

private fun pricePerComplex(
    parentVm: ParentMenuViewModel?,
    adminVm: AdminMenuViewModel?
): Boolean = adminVm?.isPricePerComplex ?: parentVm?.isPricePerComplex ?: false
