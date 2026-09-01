package com.catering.asparagus.app.ui.screens.menu

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.R
import com.catering.asparagus.app.domain.models.DishGroup
import com.catering.asparagus.app.domain.models.DishMeasure
import com.catering.asparagus.app.domain.models.DishType
import com.catering.asparagus.app.domain.models.MenuSchoolAdminData
import com.catering.asparagus.app.domain.models.MenuType
import com.catering.asparagus.app.domain.models.TablewareItem
import com.catering.asparagus.app.domain.models.isServingSelectable
import com.catering.asparagus.app.domain.repository.AsparagusRepository
import com.catering.asparagus.app.domain.usecases.GetMenuSchoolAdminUseCase
import com.catering.asparagus.app.domain.usecases.GetProfileUseCase
import com.catering.asparagus.app.domain.usecases.GetSchoolInfoUseCase
import com.catering.asparagus.app.ui.screens.home.CartEntry
import com.catering.asparagus.app.ui.screens.home.CartRepository
import com.catering.asparagus.app.ui.util.MenuLocaleFormatter
import com.catering.asparagus.app.ui.util.menuScrollStripDates
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToLong
import javax.inject.Inject

private const val TAG = "AdminMenuViewModel"

/** School admin cart lines are not tied to an eater. */
private const val ADMIN_CART_EATER_ID = 0

@HiltViewModel
class AdminMenuViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val asparagusRepository: AsparagusRepository,
    private val getProfileUseCase: GetProfileUseCase,
    private val getSchoolInfoUseCase: GetSchoolInfoUseCase,
    private val getMenuSchoolAdminUseCase: GetMenuSchoolAdminUseCase,
    private val cartRepository: CartRepository,
    private val menuLocaleFormatter: MenuLocaleFormatter
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminMenuUiState())
    val uiState: StateFlow<AdminMenuUiState> = _uiState.asStateFlow()

    private val _uiEvents = MutableSharedFlow<MenuUiEvent>(
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.SUSPEND
    )
    val uiEvents: SharedFlow<MenuUiEvent> = _uiEvents.asSharedFlow()

    val cartEntries: StateFlow<List<CartEntry>> = cartRepository.entries

    val menuDisplayLocale: Locale get() = menuLocaleFormatter.displayLocale

    private val dateParser = DateTimeFormatter.ISO_LOCAL_DATE

    val adminCanShowBackFromMenu: Boolean
        get() {
            val data = _uiState.value.adminMenuData ?: return false
            if (_uiState.value.adminSetupPhase != AdminMenuSetupPhase.READY) return false
            val pairs = computePopulatedAdminMenuPairs(data)
            val ageN = data.ageGroups.count { ag -> pairs.any { it.second == ag.id } }
            val menuN = data.menuTypes.count { mt -> pairs.any { it.first == mt.id } }
            return initialAdminSetupPhase(ageN, menuN) != AdminMenuSetupPhase.READY
        }

    val isDeadlinePassed: Boolean
        get() = _uiState.value.currentEatingDeadline?.let { LocalDateTime.now().isAfter(it) } ?: false

    val canModifyOrder: Boolean
        get() = !isDeadlinePassed

    /** Quantities / tableware when deadline OK and (meal not ordered yet, or user confirmed editing a pending order). */
    fun canEditAdminMenuContents(): Boolean {
        val s = _uiState.value
        return canModifyOrder &&
            (!s.isCurrentEatingOrdered || s.isAdminEditingPendingOrder)
    }

    val isPricePerComplex: Boolean
        get() {
            if (_uiState.value.adminAgeGroupPriceKopiykas > 0) return true
            val allItems = _uiState.value.menuSections.flatMap { it.items }
            if (allItems.isEmpty()) return false
            val firstPriceG = allItems.first().priceG
            return firstPriceG > 0 && allItems.all { it.priceG == firstPriceG }
        }

    fun formatMoneyUah(amountKopiykas: Long): String =
        menuLocaleFormatter.formatMoneyUah(amountKopiykas, context.getString(R.string.menu_currency))

    private fun emitSnackbarMessage(message: String) {
        viewModelScope.launch {
            _uiEvents.emit(MenuUiEvent.ShowSnackbar(message))
        }
    }

    private fun emitMenuSnack(message: String?) {
        emitSnackbarMessage(message ?: context.getString(R.string.common_unknown_error))
    }

    fun onSelectedDate(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date) }
    }

    fun onSelectedDishGroup(group: DishGroup) {
        _uiState.update { it.copy(selectedDishGroup = group) }
    }

    fun loadAll() {
        viewModelScope.launch {
            if (_uiState.value.isLoading) return@launch
            _uiState.update {
                it.copy(
                    isLoading = true,
                    adminMenuData = null,
                    adminSetupAgeGroups = emptyList(),
                    populatedAdminMenuPairs = emptySet()
                )
            }

            if (asparagusRepository.sessionFlow.value.schoolName.isNullOrBlank()) {
                getSchoolInfoUseCase()
            }

            val session = asparagusRepository.sessionFlow.value
            _uiState.update { it.copy(schoolName = session.schoolName.orEmpty()) }

            getProfileUseCase()
                .onSuccess { response ->
                    val profile = response.data ?: return@onSuccess
                    _uiState.update { it.copy(userProfile = profile) }
                }
                .onFailure { error ->
                    Log.e(TAG, "profile FAILED: ${error.message}")
                    emitMenuSnack(error.message)
                }

            val adminResult = getMenuSchoolAdminUseCase()
            if (adminResult.isSuccess) {
                val response = adminResult.getOrNull()!!
                response.data?.let { adminData ->
                    _uiState.update { it.copy(adminMenuData = adminData) }
                    applyAdminSelectionFromLoadedData(
                        data = adminData,
                        keepSelectionWithPendingWork = true
                    )
                    applyAdminMenuData()
                    applyMenuSectionsForCurrentSelection()
                }
            } else {
                val error = adminResult.exceptionOrNull()
                Log.e(TAG, "loadMenuSchoolAdmin FAILED: ${error?.message}", error as? Exception)
                emitMenuSnack(error?.message)
                _uiState.update {
                    it.copy(
                        menuSections = emptyList(),
                        tableware = emptyList(),
                        adminSetupPhase = AdminMenuSetupPhase.READY,
                        adminAgeGroupPriceKopiykas = 0,
                        adminSetupAgeGroups = emptyList(),
                        populatedAdminMenuPairs = emptySet()
                    )
                }
            }

            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun refreshCurrentSelection() {
        if (_uiState.value.adminMenuData == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(isMenuLoading = true) }
            applyMenuSectionsForCurrentSelection()
            _uiState.update { it.copy(isMenuLoading = false) }
        }
    }

    private fun applyAdminMenuData() {
        val data = _uiState.value.adminMenuData ?: return
        val activeDates = data.days
            .mapNotNull { runCatching { LocalDate.parse(it.date, dateParser) }.getOrNull() }
            .sorted()
        _uiState.update { state ->
            var selDate = state.selectedDate
            if (selDate == null && activeDates.isNotEmpty()) selDate = activeDates.first()
            val eatingIdsWithPayload = eatingIdsWithSchoolMenuPayload(data)
            val dishGroups = data.dishGroups
                .filter { it.id in eatingIdsWithPayload }
                .mapIndexed { index, g ->
                    DishGroup(id = g.id, name = g.name, ord = index)
                }
            var selGroup = state.selectedDishGroup
            if (selGroup != null && dishGroups.none { it.id == selGroup.id }) selGroup = null
            if (selGroup == null && dishGroups.isNotEmpty()) selGroup = dishGroups.first()
            val dishTypes = data.dishTypes.mapIndexed { index, t ->
                DishType(id = t.id, name = t.name, ord = index, required = 0)
            }
            val dishMeasures = data.measures.map { DishMeasure(id = it.id, name = it.name) }
            val pairs = computePopulatedAdminMenuPairs(data)
            val filteredMetaMenuTypes = data.menuTypes.filter { mt -> pairs.any { it.first == mt.id } }
            val menuTypes = filteredMetaMenuTypes.mapIndexed { index, m ->
                MenuType(id = m.id, name = m.name, ord = index)
            }
            val adminSetupAgeGroups = data.ageGroups.filter { ag -> pairs.any { it.second == ag.id } }
            state.copy(
                activeDates = activeDates,
                displayDates = menuScrollStripDates(activeDates),
                selectedDate = selDate,
                dishGroups = dishGroups,
                selectedDishGroup = selGroup,
                dishTypes = dishTypes,
                dishMeasures = dishMeasures,
                menuTypes = menuTypes,
                populatedAdminMenuPairs = pairs,
                adminSetupAgeGroups = adminSetupAgeGroups
            )
        }
    }

    private fun applyAdminSelectionFromLoadedData(
        data: MenuSchoolAdminData,
        /**
         * Reload path only: stay on the meal the admin was working on while it still has a cart
         * line or an order placed on the backend, so those states are visible on return. Once that
         * date / meal is clear again, the default picker flow restarts. The menu back button passes
         * false — there the admin asked for the picker.
         */
        keepSelectionWithPendingWork: Boolean = false,
    ) {
        val pairs = computePopulatedAdminMenuPairs(data)
        if (keepSelectionWithPendingWork && adminSelectionHasPendingWork(data, pairs)) {
            _uiState.update { it.copy(adminSetupPhase = AdminMenuSetupPhase.READY) }
            return
        }
        val selectableAges = data.ageGroups.filter { ag -> pairs.any { it.second == ag.id } }
        val selectableMenuTypes = data.menuTypes.filter { mt -> pairs.any { it.first == mt.id } }
        val ageCount = selectableAges.size
        val menuTypeCount = selectableMenuTypes.size
        val phase = initialAdminSetupPhase(ageCount, menuTypeCount)
        val ageId = if (ageCount <= 1) selectableAges.firstOrNull()?.id else null
        val menuTypeId = if (menuTypeCount <= 1) {
            when {
                ageId != null ->
                    selectableMenuTypes.firstOrNull { pairs.contains(it.id to ageId) }?.id
                else -> selectableMenuTypes.firstOrNull()?.id
            }
        } else {
            null
        }
        _uiState.update {
            it.copy(
                adminSetupPhase = phase,
                selectedAdminAgeGroupId = ageId,
                selectedAdminMenuTypeId = menuTypeId
            )
        }
    }

    fun selectAdminAgeGroup(ageGroupId: Int) {
        _uiState.update { state ->
            val data = state.adminMenuData
            val pairs = data?.let(::computePopulatedAdminMenuPairs) ?: emptySet()
            val menuTypeIdsForAge = pairs.filter { it.second == ageGroupId }.map { it.first }.toSet()
            val newPhase = phaseAfterAgeSelected(menuTypeIdsForAge.size)
            val newMenuTypeId =
                if (newPhase == AdminMenuSetupPhase.READY) {
                    state.menuTypes.firstOrNull { it.id in menuTypeIdsForAge }?.id
                        ?: state.menuTypes.firstOrNull()?.id
                } else {
                    state.selectedAdminMenuTypeId
                }
            state.copy(
                selectedAdminAgeGroupId = ageGroupId,
                adminSetupPhase = newPhase,
                selectedAdminMenuTypeId = newMenuTypeId
            )
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isMenuLoading = true) }
            applyMenuSectionsForCurrentSelection()
            _uiState.update { it.copy(isMenuLoading = false) }
        }
    }

    fun selectAdminMenuType(menuTypeId: Int) {
        _uiState.update {
            it.copy(selectedAdminMenuTypeId = menuTypeId, adminSetupPhase = AdminMenuSetupPhase.READY)
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isMenuLoading = true) }
            applyMenuSectionsForCurrentSelection()
            _uiState.update { it.copy(isMenuLoading = false) }
        }
    }

    fun adminSetupBack() {
        val data = _uiState.value.adminMenuData ?: return
        if (_uiState.value.adminSetupPhase != AdminMenuSetupPhase.PICK_MENU_TYPE) return
        if (_uiState.value.adminSetupAgeGroups.size <= 1) return
        _uiState.update { state ->
            state.copy(
                adminSetupPhase = AdminMenuSetupPhase.PICK_AGE,
                selectedAdminAgeGroupId = null,
                selectedAdminMenuTypeId =
                    if (state.menuTypes.size <= 1) state.menuTypes.firstOrNull()?.id else null
            )
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isMenuLoading = true) }
            applyMenuSectionsForCurrentSelection()
            _uiState.update { it.copy(isMenuLoading = false) }
        }
    }

    fun adminBackFromMenuToSetup() {
        if (!adminCanShowBackFromMenu) return
        val data = _uiState.value.adminMenuData ?: return
        applyAdminSelectionFromLoadedData(data)
        viewModelScope.launch {
            _uiState.update { it.copy(isMenuLoading = true) }
            applyMenuSectionsForCurrentSelection()
            _uiState.update { it.copy(isMenuLoading = false) }
        }
    }

    private suspend fun applyMenuSectionsForCurrentSelection() {
        if (_uiState.value.adminSetupPhase != AdminMenuSetupPhase.READY) {
            _uiState.update {
                it.copy(
                    menuSections = emptyList(),
                    tableware = emptyList(),
                    selectedTablewareIds = emptySet(),
                    adminItemQuantities = emptyMap(),
                    isCurrentEatingOrdered = false,
                    currentEatingDeadline = null,
                    orderedEatingIds = emptySet(),
                    adminAgeGroupPriceKopiykas = 0,
                    isAdminEditingPendingOrder = false
                )
            }
            return
        }
        val data = _uiState.value.adminMenuData ?: return
        val date = _uiState.value.selectedDate ?: return
        val meal = _uiState.value.selectedDishGroup ?: return
        val dateStr = date.format(dateParser)
        val day = data.days.find { it.date == dateStr } ?: run {
            _uiState.update {
                it.copy(
                    menuSections = emptyList(),
                    tableware = emptyList(),
                    selectedTablewareIds = emptySet(),
                    adminItemQuantities = emptyMap(),
                    adminAgeGroupPriceKopiykas = 0,
                    isAdminEditingPendingOrder = false
                )
            }
            return
        }
        val dayEating = day.eatings.find { it.eatingId == meal.id } ?: run {
            _uiState.update {
                it.copy(
                    menuSections = emptyList(),
                    tableware = emptyList(),
                    selectedTablewareIds = emptySet(),
                    adminItemQuantities = emptyMap(),
                    adminAgeGroupPriceKopiykas = 0,
                    isAdminEditingPendingOrder = false
                )
            }
            return
        }
        val currentMenuType = dayEating.menuTypes.find { it.menuTypeId == _uiState.value.selectedAdminMenuTypeId }
            ?: dayEating.menuTypes.firstOrNull()
        val currentAgeGroup = currentMenuType?.ageGroups?.find { it.ageGroupId == _uiState.value.selectedAdminAgeGroupId }
            ?: currentMenuType?.ageGroups?.firstOrNull()

        if (currentMenuType == null || currentAgeGroup == null) {
            _uiState.update {
                it.copy(
                    menuSections = emptyList(),
                    tableware = emptyList(),
                    selectedTablewareIds = emptySet(),
                    adminItemQuantities = emptyMap(),
                    adminAgeGroupPriceKopiykas = 0,
                    isAdminEditingPendingOrder = false
                )
            }
            return
        }

        val isCurrentEatingOrdered =
            currentAgeGroup.dishTypes.any { dt -> dt.items.any { it.ordered != 0 } } ||
                currentMenuType.tableware.any { it.ordered != 0 }
        val currentEatingDeadline = dayEating.deadline?.let { parseMenuDeadline(it) }
        val orderedEatingIds = day.eatings
            .filter { eating ->
                eating.menuTypes.any { menuType ->
                    menuType.ageGroups.any { ageGroup ->
                        ageGroup.dishTypes.any { dt -> dt.items.any { it.ordered != 0 } }
                    } || menuType.tableware.any { it.ordered != 0 }
                }
            }
            .map { it.eatingId }
            .toSet()

        val dishTypesMap = data.dishTypes.associateBy { it.id }
        val sectionDishTypes = currentAgeGroup.dishTypes
        val mainSectionIndices = resolveMainDishSectionIndices(sectionDishTypes)
        val menuSections = sectionDishTypes.mapIndexed { index, secDto ->
            val dishTypeInfo = dishTypesMap[secDto.dishTypeId]
            val dishType = DishType(
                id = secDto.dishTypeId,
                name = dishTypeInfo?.name ?: context.getString(R.string.error_unknown_dish_type),
                ord = index,
                required = secDto.requiredDishType
            )
            val items = secDto.items.map {
                mapAdminSchoolItemToMenuItem(it, secDto.dishTypeId, secDto.price)
            }
            DishTypeSection(
                dishType = dishType,
                items = items,
                selectedItemId = null,
                countsTowardComplex = index in mainSectionIndices
            )
        }.sortedBy { it.dishType.ord }

        val availableIds = menuSections.flatMap { section -> section.items.map { it.id } }.toSet()
        val quantitiesFromApi = buildMap<Int, Int> {
            sectionDishTypes.forEach { sec ->
                sec.items.forEach { item ->
                    put(item.id, item.ordered.coerceAtLeast(0))
                }
            }
        }
        val adminItemQuantities = availableIds.associateWith { id -> quantitiesFromApi[id] ?: 0 }

        val tableware = currentMenuType.tableware.map { tw ->
            TablewareItem(
                id = tw.id,
                name = tw.name,
                priceG = 0.0,
                priceT = 0.0,
                includedInPrice = tw.includedInPrice == 1
            )
        }
        val selectedTablewareIds = currentMenuType.tableware
            .filter { it.ordered != 0 }
            .map { it.id }
            .toSet()

        _uiState.update {
            it.copy(
                selectedAdminMenuTypeId = currentMenuType.menuTypeId,
                selectedAdminAgeGroupId = currentAgeGroup.ageGroupId,
                isCurrentEatingOrdered = isCurrentEatingOrdered,
                currentEatingDeadline = currentEatingDeadline,
                orderedEatingIds = orderedEatingIds,
                menuSections = menuSections,
                adminItemQuantities = adminItemQuantities,
                tableware = tableware,
                selectedTablewareIds = selectedTablewareIds,
                adminAgeGroupPriceKopiykas = currentAgeGroup.price,
                isAdminEditingPendingOrder = false
            )
        }
    }

    fun toggleTableware(tablewareId: Int) {
        if (!canModifyOrder) return
        val s = _uiState.value
        if (s.isCurrentEatingOrdered && !s.isAdminEditingPendingOrder) return
        val tw = _uiState.value.tableware.find { it.id == tablewareId } ?: return
        if (!tw.isServingSelectable()) return
        _uiState.update { state ->
            val next = if (tablewareId in state.selectedTablewareIds) {
                state.selectedTablewareIds - tablewareId
            } else {
                state.selectedTablewareIds + tablewareId
            }
            state.copy(selectedTablewareIds = next)
        }
    }

    fun getAdminItemQuantity(itemId: Int): Int = _uiState.value.adminItemQuantities[itemId] ?: 0

    fun increaseAdminItemQuantity(itemId: Int) {
        if (!canModifyOrder) return
        val s = _uiState.value
        if (s.isCurrentEatingOrdered && !s.isAdminEditingPendingOrder) return
        val current = s.adminItemQuantities[itemId] ?: 0
        if (s.adminAgeGroupPriceKopiykas == 0) {
            val section = s.menuSections.find { sec -> sec.items.any { it.id == itemId } } ?: return
            if (section.dishType.required != 1) {
                val n = adminPerDishHeadcountN(s.menuSections, ::getAdminItemQuantity)
                val currentTotal = section.items.sumOf { getAdminItemQuantity(it.id) }
                if (currentTotal + 1 > n) return
            }
        }
        _uiState.update { state ->
            state.copy(
                adminItemQuantities = state.adminItemQuantities.toMutableMap().apply {
                    put(itemId, current + 1)
                }
            )
        }
    }

    fun decreaseAdminItemQuantity(itemId: Int) {
        if (!canModifyOrder) return
        val s = _uiState.value
        if (s.isCurrentEatingOrdered && !s.isAdminEditingPendingOrder) return
        val current = _uiState.value.adminItemQuantities[itemId] ?: 0
        val next = (current - 1).coerceAtLeast(0)
        _uiState.update { state ->
            state.copy(
                adminItemQuantities = state.adminItemQuantities.toMutableMap().apply {
                    put(itemId, next)
                }
            )
        }
    }

    /**
     * Direct manual input from the dish quantity field. Applies the same guards and per-dish
     * headcount cap as [increaseAdminItemQuantity], clamping instead of rejecting the input.
     */
    fun setAdminItemQuantity(itemId: Int, quantity: Int) {
        if (!canModifyOrder) return
        val s = _uiState.value
        if (s.isCurrentEatingOrdered && !s.isAdminEditingPendingOrder) return
        var next = quantity.coerceAtLeast(0)
        if (s.adminAgeGroupPriceKopiykas == 0) {
            val section = s.menuSections.find { sec -> sec.items.any { it.id == itemId } } ?: return
            if (section.dishType.required != 1) {
                val n = adminPerDishHeadcountN(s.menuSections, ::getAdminItemQuantity)
                val otherItemsTotal = section.items
                    .filter { it.id != itemId }
                    .sumOf { getAdminItemQuantity(it.id) }
                next = next.coerceAtMost((n - otherItemsTotal).coerceAtLeast(0))
            }
        }
        if (next == (s.adminItemQuantities[itemId] ?: 0)) return
        _uiState.update { state ->
            state.copy(
                adminItemQuantities = state.adminItemQuantities.toMutableMap().apply {
                    put(itemId, next)
                }
            )
        }
    }

    fun getMeasureName(measuresId: Int): String {
        return _uiState.value.dishMeasures.find { it.id == measuresId }?.name ?: ""
    }

    // --- Admin cart line ---

    fun adminTotalOrderKopiykas(): Long {
        val s = _uiState.value
        val dishKopiykas = computeAdminMenuDishTotalKopiykas(
            ageGroupPriceKopiykas = s.adminAgeGroupPriceKopiykas,
            menuSections = s.menuSections,
            getQuantity = ::getAdminItemQuantity
        )
        val tablewareKopiykas = s.tableware
            .filter { it.id in s.selectedTablewareIds }
            .sumOf { tw -> if (tw.priceG > 0) tw.priceG.toKopiykas() else tw.priceT.toKopiykas() }
        return dishKopiykas + tablewareKopiykas
    }

    fun adminSelectedItemsCount(): Int {
        val s = _uiState.value
        return s.menuSections.sumOf { section ->
            section.items.sumOf { getAdminItemQuantity(it.id).coerceAtLeast(0) }
        }
    }

    fun adminCanConfirmSelection(): Boolean {
        val s = _uiState.value
        // In order-correction mode an all-zero selection is a valid submission: it cancels
        // the existing order. Outside edit mode at least one portion must be selected.
        if (s.isAdminEditingPendingOrder) return true
        return s.adminItemQuantities.values.sum() > 0
    }

    /**
     * Portion balance for placing a school-admin order, in both complex (age-group) and per-dish
     * pricing: N = max portions among required sections; every required section must total exactly N;
     * each optional section totals at most N (optional sections at 0 are allowed). No required
     * dish types → no portion balance rules.
     *
     * Note: complex pricing must NOT require optional sections to match the required total — leaving
     * an optional group (e.g. Хліб) at 0 while required groups are balanced is a valid order.
     */
    fun adminDishPortionsValidForOrder(): Boolean {
        val s = _uiState.value
        return adminDishPortionsValidPerDishPolicy(s.menuSections, ::getAdminItemQuantity)
    }

    /**
     * True when this date / meal / menu type / age group already has a line in the cart — the same
     * combination [buildAdminCartEntry] writes, so a second identical line cannot be added.
     */
    fun isCurrentAdminMealInCart(): Boolean {
        val s = _uiState.value
        val data = s.adminMenuData ?: return false
        val date = s.selectedDate ?: return false
        val eating = s.selectedDishGroup ?: return false
        return adminMealInCart(
            data = data,
            date = date,
            eatingId = eating.id,
            menuTypeId = s.selectedAdminMenuTypeId,
            ageGroupId = s.selectedAdminAgeGroupId
        )
    }

    private fun adminMealInCart(
        data: MenuSchoolAdminData,
        date: LocalDate,
        eatingId: Int,
        menuTypeId: Int?,
        ageGroupId: Int?
    ): Boolean {
        val menuTypeLabel = data.menuTypes
            .find { it.id == menuTypeId }?.name?.takeIf { it.isNotBlank() }
        val ageGroupLabel = data.ageGroups
            .find { it.id == ageGroupId }?.name?.takeIf { it.isNotBlank() }
        return cartRepository.snapshot().any { entry ->
            entry.eaterId == ADMIN_CART_EATER_ID &&
                entry.date == date &&
                entry.eatingId == eatingId &&
                entry.adminMenuTypeLabel == menuTypeLabel &&
                entry.adminAgeGroupLabel == ageGroupLabel
        }
    }

    /**
     * Ordered flag for one date / meal / menu type / age group read straight from loaded data, so a
     * selection can be judged before [applyMenuSectionsForCurrentSelection] has run for it.
     */
    private fun adminSelectionOrdered(
        data: MenuSchoolAdminData,
        date: LocalDate,
        eatingId: Int,
        menuTypeId: Int,
        ageGroupId: Int
    ): Boolean {
        val day = data.days.find { it.date == date.format(dateParser) } ?: return false
        val eating = day.eatings.find { it.eatingId == eatingId } ?: return false
        val menuType = eating.menuTypes.find { it.menuTypeId == menuTypeId } ?: return false
        val ageGroup = menuType.ageGroups.find { it.ageGroupId == ageGroupId } ?: return false
        return ageGroup.dishTypes.any { dt -> dt.items.any { it.ordered != 0 } } ||
            menuType.tableware.any { it.ordered != 0 }
    }

    /** True when the current selection still has a cart line or a placed order behind it. */
    private fun adminSelectionHasPendingWork(
        data: MenuSchoolAdminData,
        pairs: Set<Pair<Int, Int>>
    ): Boolean {
        val s = _uiState.value
        val ageGroupId = s.selectedAdminAgeGroupId ?: return false
        val menuTypeId = s.selectedAdminMenuTypeId ?: return false
        if (!pairs.contains(menuTypeId to ageGroupId)) return false
        val date = s.selectedDate ?: return false
        val eatingId = s.selectedDishGroup?.id ?: return false
        return adminMealInCart(data, date, eatingId, menuTypeId, ageGroupId) ||
            adminSelectionOrdered(data, date, eatingId, menuTypeId, ageGroupId)
    }

    fun canPlaceAdminOrder(): Boolean {
        val s = _uiState.value
        return canModifyOrder && adminCanConfirmSelection() &&
            (!s.isCurrentEatingOrdered || s.isAdminEditingPendingOrder) &&
            !isCurrentAdminMealInCart()
    }

    /** After user confirms the dialog — unlock counters; quantities stay as loaded from API. */
    fun confirmAdminModifyPendingOrder() {
        _uiState.update { it.copy(isAdminEditingPendingOrder = true) }
    }

    fun onAddAdminLineToCart(): Boolean {
        if (!canPlaceAdminOrder()) return false
        if (!adminDishPortionsValidForOrder()) return false
        val entry = buildAdminCartEntry() ?: return false
        cartRepository.add(entry)
        emitSnackbarMessage(context.getString(R.string.cart_added_success))
        return true
    }

    private fun buildAdminCartEntry(): CartEntry? {
        val s = _uiState.value
        val date = s.selectedDate ?: return null
        val eating = s.selectedDishGroup ?: return null
        val dishLines = mutableListOf<String>()
        val dishPointIds = mutableListOf<Int>()
        s.menuSections.forEach { section ->
            section.items.forEach { item ->
                val q = getAdminItemQuantity(item.id)
                if (q > 0) {
                    dishLines += if (q > 1) "${item.name} x$q" else item.name
                    repeat(q) { dishPointIds += item.id }
                }
            }
        }
        val dishKopiykas = computeAdminMenuDishTotalKopiykas(
            ageGroupPriceKopiykas = s.adminAgeGroupPriceKopiykas,
            menuSections = s.menuSections,
            getQuantity = ::getAdminItemQuantity
        )
        val tablewareKopiykas = s.tableware
            .filter { it.id in s.selectedTablewareIds }
            .sumOf { tw -> if (tw.priceG > 0) tw.priceG.toKopiykas() else tw.priceT.toKopiykas() }
        val lineTotalKopiykas = dishKopiykas + tablewareKopiykas
        val tablewareNames = s.tableware
            .filter { it.id in s.selectedTablewareIds }
            .map { menuLocaleFormatter.titleCaseWord(it.name) }
        val menuPointIds = dishPointIds + s.selectedTablewareIds.toList()
        val schoolOrderItems = buildAdminSchoolOrderItems(
            menuSections = s.menuSections,
            tableware = s.tableware,
            selectedTablewareIds = s.selectedTablewareIds,
            getQuantity = ::getAdminItemQuantity
        )
        val eaterName = s.schoolName.ifBlank { context.getString(R.string.cart_admin_group_title) }
        val menuTypeLabel = s.menuTypes.find { it.id == s.selectedAdminMenuTypeId }?.name
            ?.takeIf { it.isNotBlank() }
        val ageGroupLabel = s.adminMenuData?.ageGroups
            ?.find { it.id == s.selectedAdminAgeGroupId }?.name
            ?.takeIf { it.isNotBlank() }
        return CartEntry(
            eaterId = ADMIN_CART_EATER_ID,
            eaterName = eaterName,
            eatingId = eating.id,
            date = date,
            eatingName = eating.name,
            dishNames = dishLines,
            tablewareNames = tablewareNames,
            totalKopiykas = lineTotalKopiykas,
            menuPointIds = menuPointIds,
            schoolOrderItems = schoolOrderItems,
            adminMenuTypeLabel = menuTypeLabel,
            adminAgeGroupLabel = ageGroupLabel
        )
    }
}

private fun Double.toKopiykas(): Long = roundToLong()
