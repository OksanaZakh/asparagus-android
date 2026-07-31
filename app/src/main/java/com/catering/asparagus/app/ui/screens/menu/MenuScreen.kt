package com.catering.asparagus.app.ui.screens.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.catering.asparagus.app.R

import com.catering.asparagus.app.domain.models.Eater
import com.catering.asparagus.app.domain.models.isInstitutionStaffEater
import com.catering.asparagus.app.domain.models.MenuParentsAgeGroup
import com.catering.asparagus.app.domain.models.MenuType
import com.catering.asparagus.app.ui.components.WelcomeCard
import com.catering.asparagus.app.ui.theme.AsparagusTheme
@Composable
fun MenuScreen(
    padding: PaddingValues,
    isAdmin: Boolean,
    onAddChild: () -> Unit,
    onTopUpBalance: () -> Unit = {}
) {
    if (isAdmin) {
        AdminMenuRoute(padding = padding)
    } else {
        ParentMenuRoute(
            padding = padding,
            onAddChild = onAddChild,
            onTopUpBalance = onTopUpBalance
        )
    }
}

@Composable
private fun ParentMenuRoute(
    padding: PaddingValues,
    onAddChild: () -> Unit,
    onTopUpBalance: () -> Unit
) {
    val viewModel: ParentMenuViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedEater by remember { mutableStateOf<Eater?>(null) }
    var showDetailed by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val staffEater = remember(uiState.eaters, uiState.eaterGroups) {
        uiState.eaters.firstOrNull { it.isInstitutionStaffEater(uiState.eaterGroups) }
    }
    val skipChildList = viewModel.isInstitutionStaff && staffEater != null

    LaunchedEffect(Unit) {
        viewModel.loadAll()
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { ev ->
            when (ev) {
                is MenuUiEvent.ShowSnackbar -> snackbarHostState.showSnackbar(ev.message)
            }
        }
    }

    LaunchedEffect(staffEater?.id) {
        staffEater?.let { viewModel.onSelectedEater(it) }
    }

    if (skipChildList || showDetailed) {
        val title = if (skipChildList) {
            stringResource(R.string.menu_meal_selection)
        } else {
            stringResource(R.string.menu_meal_selection) + " " +
                stringResource(R.string.menu_selection_for) + " ${selectedEater?.name.orEmpty()}"
        }
        ParentDetailedMenuContent(
            title = title,
            viewModel = viewModel,
            state = uiState,
            onBack = { showDetailed = false },
            showBackButton = !skipChildList,
            padding = padding,
            snackbarHostState = snackbarHostState,
        )
        return
    }

    if (uiState.isLoading && uiState.eaters.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    MenuScreenContent(
        padding = padding,
        isLoading = uiState.isLoading,
        snackbarHostState = snackbarHostState,
        isParent = true,
        showAddChildFab = !viewModel.isInstitutionStaff,
        userName = viewModel.userName,
        balanceKopiykas = uiState.balanceKopiykas,
        formatMoneyUah = viewModel::formatMoneyUah,
        eaters = uiState.eaters,
        schoolName = uiState.schoolName,
        onAddChild = onAddChild,
        onTopUpBalance = onTopUpBalance,
        groupNameProvider = viewModel::groupName,
        onEaterClick = { eater ->
            selectedEater = eater
            viewModel.onSelectedEater(eater)
            showDetailed = true
        }
    )
}

@Composable
private fun AdminMenuRoute(
    padding: PaddingValues,
) {
    val viewModel: AdminMenuViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadAll()
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { ev ->
            when (ev) {
                is MenuUiEvent.ShowSnackbar -> snackbarHostState.showSnackbar(ev.message)
            }
        }
    }

    when {
        uiState.isLoading && uiState.adminMenuData == null -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }

        uiState.adminMenuData != null &&
            uiState.adminSetupPhase != AdminMenuSetupPhase.READY -> {
            val ageId = uiState.selectedAdminAgeGroupId
            val menuTypesForPhase = when (uiState.adminSetupPhase) {
                AdminMenuSetupPhase.PICK_MENU_TYPE ->
                    if (ageId != null) {
                        uiState.menuTypes.filter { mt ->
                            uiState.populatedAdminMenuPairs.contains(mt.id to ageId)
                        }
                    } else {
                        uiState.menuTypes
                    }
                else -> uiState.menuTypes
            }
            Box(modifier = Modifier.fillMaxSize()) {
                AdminMenuSetupContent(
                    padding = padding,
                    phase = uiState.adminSetupPhase,
                    ageGroups = uiState.adminSetupAgeGroups,
                    menuTypes = menuTypesForPhase,
                    schoolName = uiState.schoolName,
                    onAgeSelected = viewModel::selectAdminAgeGroup,
                    onMenuTypeSelected = viewModel::selectAdminMenuType,
                    onBackFromMenuType = viewModel::adminSetupBack,
                    showBackFromMenuType = uiState.adminSetupAgeGroups.size > 1
                )
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(padding)
                )
            }
        }

        else -> {
            val title = stringResource(R.string.menu_meal_selection)
            AdminDetailedMenuContent(
                title = title,
                viewModel = viewModel,
                state = uiState,
                onBack = { viewModel.adminBackFromMenuToSetup() },
                showBackButton = viewModel.adminCanShowBackFromMenu,
                padding = padding,
                snackbarHostState = snackbarHostState,
            )
        }
    }
}

@Composable
fun MenuScreenContent(
    padding: PaddingValues,
    isLoading: Boolean,
    snackbarHostState: SnackbarHostState,
    isParent: Boolean,
    showAddChildFab: Boolean = true,
    userName: String,
    balanceKopiykas: Long,
    formatMoneyUah: (Long) -> String,
    eaters: List<Eater>,
    schoolName: String,
    onAddChild: () -> Unit,
    onTopUpBalance: () -> Unit = {},
    groupNameProvider: (Int) -> String = { "" },
    onEaterClick: (Eater) -> Unit
) {
    Scaffold(
        modifier = Modifier.padding(bottom = padding.calculateBottomPadding()),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (isParent && showAddChildFab) {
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
            if (isParent && userName.isNotBlank()) {
                item {
                    WelcomeCard(
                        userName = userName,
                        schoolName = schoolName,
                        balanceText = formatMoneyUah(balanceKopiykas),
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
private fun AdminMenuSetupContent(
    modifier: Modifier = Modifier,
    padding: PaddingValues,
    phase: AdminMenuSetupPhase,
    ageGroups: List<MenuParentsAgeGroup>,
    menuTypes: List<MenuType>,
    schoolName: String,
    onAgeSelected: (Int) -> Unit,
    onMenuTypeSelected: (Int) -> Unit,
    onBackFromMenuType: () -> Unit,
    showBackFromMenuType: Boolean
) {
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = padding.calculateBottomPadding()),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = when (phase) {
                            AdminMenuSetupPhase.PICK_AGE -> stringResource(R.string.menu_admin_select_age_title)
                            AdminMenuSetupPhase.PICK_MENU_TYPE -> stringResource(R.string.menu_admin_select_menu_type_title)
                            AdminMenuSetupPhase.READY -> ""
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (phase == AdminMenuSetupPhase.PICK_MENU_TYPE && showBackFromMenuType) {
                        IconButton(
                            onClick = onBackFromMenuType,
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
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                if (schoolName.isNotBlank()) {
                    Text(
                        text = schoolName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Text(
                    text = when (phase) {
                        AdminMenuSetupPhase.PICK_AGE -> stringResource(R.string.menu_admin_select_age_subtitle)
                        AdminMenuSetupPhase.PICK_MENU_TYPE -> stringResource(R.string.menu_admin_select_menu_type_subtitle)
                        AdminMenuSetupPhase.READY -> ""
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            when (phase) {
                AdminMenuSetupPhase.PICK_AGE -> items(ageGroups, key = { it.id }) { ag ->
                    AdminMenuChoiceCard(
                        title = ag.name,
                        onClick = { onAgeSelected(ag.id) }
                    )
                }

                AdminMenuSetupPhase.PICK_MENU_TYPE -> items(menuTypes, key = { it.id }) { mt ->
                    AdminMenuChoiceCard(
                        title = mt.name,
                        onClick = { onMenuTypeSelected(mt.id) }
                    )
                }

                AdminMenuSetupPhase.READY -> {
                    /* only reachable in exhaustive when; wizard is not shown for READY */
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminMenuChoiceCard(
    title: String,
    onClick: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = stringResource(R.string.common_next),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// --- Previews ---

@Preview(showBackground = true)
@Composable
fun MenuScreenContentParentPreview() {
    val snackbarHostState = remember { SnackbarHostState() }
    AsparagusTheme {
        MenuScreenContent(
            padding = PaddingValues(0.dp),
            isLoading = false,
            snackbarHostState = snackbarHostState,
            isParent = true,
            showAddChildFab = true,
            userName = "Оксана",
            balanceKopiykas = 25050L,
            formatMoneyUah = { "${it / 100.0} грн" },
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
    val snackbarHostState = remember { SnackbarHostState() }
    AsparagusTheme {
        MenuScreenContent(
            padding = PaddingValues(0.dp),
            isLoading = false,
            snackbarHostState = snackbarHostState,
            isParent = false,
            userName = "Admin",
            balanceKopiykas = 0L,
            formatMoneyUah = { "${it / 100.0} грн" },
            eaters = emptyList(),
            schoolName = "Ліцей Ольгинський",
            onAddChild = {},
            groupNameProvider = { "" },
            onEaterClick = {}
        )
    }
}