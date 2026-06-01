package com.catering.asparagus.app.ui.screens.menu

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.R
import com.catering.asparagus.app.domain.models.DishGroup
import com.catering.asparagus.app.domain.models.DishMeasure
import com.catering.asparagus.app.domain.models.DishType
import com.catering.asparagus.app.domain.models.Eater
import com.catering.asparagus.app.domain.models.isInstitutionStaffEater
import com.catering.asparagus.app.domain.models.MenuItem
import com.catering.asparagus.app.domain.models.isServingSelectable
import com.catering.asparagus.app.domain.models.MenuType
import com.catering.asparagus.app.domain.models.ParentsCancelOrderItem
import com.catering.asparagus.app.domain.models.ParentsCancelOrderRequest
import com.catering.asparagus.app.domain.repository.AsparagusRepository
import com.catering.asparagus.app.domain.usecases.CancelParentsOrderUseCase
import com.catering.asparagus.app.domain.usecases.GetEaterGroupsUseCase
import com.catering.asparagus.app.domain.usecases.GetEatersListUseCase
import com.catering.asparagus.app.domain.usecases.GetMenuParentsUseCase
import com.catering.asparagus.app.domain.usecases.GetParentsBalanceUseCase
import com.catering.asparagus.app.domain.usecases.GetProfileUseCase
import com.catering.asparagus.app.domain.usecases.GetSchoolInfoUseCase
import com.catering.asparagus.app.domain.usecases.GetTablewareUseCase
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

private const val TAG = "ParentMenuViewModel"

@HiltViewModel
class ParentMenuViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val asparagusRepository: AsparagusRepository,
    private val getProfileUseCase: GetProfileUseCase,
    private val getEatersListUseCase: GetEatersListUseCase,
    private val getEaterGroupsUseCase: GetEaterGroupsUseCase,
    private val getSchoolInfoUseCase: GetSchoolInfoUseCase,
    private val getMenuParentsUseCase: GetMenuParentsUseCase,
    private val getTablewareUseCase: GetTablewareUseCase,
    private val getParentsBalanceUseCase: GetParentsBalanceUseCase,
    private val cancelParentsOrderUseCase: CancelParentsOrderUseCase,
    private val cartRepository: CartRepository,
    private val menuLocaleFormatter: MenuLocaleFormatter
) : ViewModel() {

    private val _uiState = MutableStateFlow(ParentMenuUiState())
    val uiState: StateFlow<ParentMenuUiState> = _uiState.asStateFlow()

    private val _uiEvents = MutableSharedFlow<MenuUiEvent>(
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.SUSPEND
    )
    val uiEvents: SharedFlow<MenuUiEvent> = _uiEvents.asSharedFlow()

    val cartEntries: StateFlow<List<CartEntry>> = cartRepository.entries

    val menuDisplayLocale: Locale get() = menuLocaleFormatter.displayLocale

    private var savedSelections = mutableMapOf<String, MutableMap<Int, Int>>()
    private var savedTablewareSelections = mutableMapOf<String, MutableSet<Int>>()

    private val dateParser = DateTimeFormatter.ISO_LOCAL_DATE

    val isDeadlinePassed: Boolean
        get() = _uiState.value.currentEatingDeadline?.let { LocalDateTime.now().isAfter(it) } ?: false

    val canModifyOrder: Boolean
        get() = !isDeadlinePassed && _uiState.value.selectedEater?.active != false

    val isPricePerComplex: Boolean
        get() {
            val allItems = _uiState.value.menuSections.flatMap { it.items }
            if (allItems.isEmpty()) return false
            val firstPriceG = allItems.first().priceG
            return firstPriceG > 0 && allItems.all { it.priceG == firstPriceG }
        }

    val userName: String
        get() = _uiState.value.userProfile?.name.orEmpty()

    val isInstitutionStaff: Boolean
        get() = _uiState.value.eaters.any { it.isInstitutionStaffEater(_uiState.value.eaterGroups) }

    val fullName: String
        get() = _uiState.value.userProfile?.let { "${it.name} ${it.surname}" }.orEmpty()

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

    fun onSelectedEater(eater: Eater) {
        _uiState.update { it.copy(selectedEater = eater) }
    }

    fun loadAll() {
        viewModelScope.launch {
            if (_uiState.value.isLoading) return@launch
            _uiState.update {
                it.copy(isLoading = true, parentsMenuData = null)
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

            getEaterGroupsUseCase()
                .onSuccess { response ->
                    if (response.success) {
                        _uiState.update { it.copy(eaterGroups = response.data) }
                    }
                }
                .onFailure { error ->
                    Log.e(TAG, "getEaterGroups FAILED: ${error.message}")
                }

            getEatersListUseCase()
                .onSuccess { eatersResponse ->
                    _uiState.update { state ->
                        val newEaters = eatersResponse.data
                        val newSelected = when {
                            state.selectedEater != null -> state.selectedEater
                            newEaters.isEmpty() -> null
                            else -> {
                                val staff = newEaters.firstOrNull {
                                    it.isInstitutionStaffEater(state.eaterGroups)
                                }
                                staff ?: newEaters.first()
                            }
                        }
                        state.copy(eaters = newEaters, selectedEater = newSelected)
                    }
                }
                .onFailure { error ->
                    emitMenuSnack(error.message)
                }
            getParentsBalanceUseCase()
                .onSuccess { response ->
                    val bal = response.data?.balance ?: return@onSuccess
                    _uiState.update { it.copy(balanceKopiykas = bal.toLong()) }
                }
                .onFailure { error ->
                    Log.e(TAG, "getParentsBalance FAILED: ${error.message}")
                }

            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun loadMenuParents(eaterId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMenuLoading = true) }
            getMenuParentsUseCase(eaterId)
                .onSuccess { response ->
                    val menuData = response.data ?: return@onSuccess
                    _uiState.update { state ->
                        val sn = menuData.eater.schoolName.ifBlank { state.schoolName }
                        state.copy(parentsMenuData = menuData, schoolName = sn)
                    }
                    applyParentsMenuData()
                    applyMenuSectionsForCurrentSelection()
                }
                .onFailure { error ->
                    Log.e(TAG, "loadMenuParents FAILED: ${error.message}", error as? Exception)
                    emitMenuSnack(error.message)
                    _uiState.update {
                        it.copy(
                            menuSections = emptyList(),
                            tableware = emptyList()
                        )
                    }
                }
            _uiState.update { it.copy(isMenuLoading = false) }
        }
    }

    private fun applyParentsMenuData() {
        val data = _uiState.value.parentsMenuData ?: return
        val activeDates = data.days
            .mapNotNull { runCatching { LocalDate.parse(it.date, dateParser) }.getOrNull() }
            .sorted()
        _uiState.update { state ->
            var selDate = state.selectedDate
            if (selDate == null && activeDates.isNotEmpty()) selDate = activeDates.first()
            val eatingIdsWithPayload = eatingIdsWithParentsMenuPayload(data.days)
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
            val menuTypes = data.menuTypes.mapIndexed { index, m ->
                MenuType(id = m.id, name = m.name, ord = index)
            }
            state.copy(
                activeDates = activeDates,
                displayDates = menuScrollStripDates(activeDates),
                selectedDate = selDate,
                dishGroups = dishGroups,
                selectedDishGroup = selGroup,
                dishTypes = dishTypes,
                dishMeasures = dishMeasures,
                menuTypes = menuTypes
            )
        }
    }

    fun refreshCurrentSelection() {
        if (_uiState.value.parentsMenuData == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(isMenuLoading = true) }
            applyMenuSectionsForCurrentSelection()
            _uiState.update { it.copy(isMenuLoading = false) }
        }
    }

    private suspend fun applyMenuSectionsForCurrentSelection() {
        val data = _uiState.value.parentsMenuData ?: return
        val date = _uiState.value.selectedDate ?: return
        val meal = _uiState.value.selectedDishGroup ?: return
        val dateStr = date.format(dateParser)
        val day = data.days.find { it.date == dateStr } ?: run {
            _uiState.update {
                it.copy(
                    menuSections = emptyList(),
                    tableware = emptyList(),
                    selectedTablewareIds = emptySet()
                )
            }
            return
        }
        val dayEating = day.eatings.find { it.eatingId == meal.id } ?: run {
            _uiState.update {
                it.copy(
                    menuSections = emptyList(),
                    tableware = emptyList(),
                    selectedTablewareIds = emptySet()
                )
            }
            return
        }
        val isCurrentEatingOrdered = dayEating.dishTypes.any { dt -> dt.items.any { it.ordered } }
        val currentEatingDeadline = dayEating.deadline?.let { parseMenuDeadline(it) }

        val orderedEatingIds = day.eatings
            .filter { eating -> eating.dishTypes.any { dt -> dt.items.any { it.ordered } } }
            .map { it.eatingId }
            .toSet()

        val dishTypesMap = data.dishTypes.associateBy { it.id }
        val savedKey = "${dateStr}_${meal.id}"
        val saved = savedSelections[savedKey]
        val eatingPriceKopiykas = dayEating.price
        val menuSections = dayEating.dishTypes.mapIndexed { index, secDto ->
            val dishTypeInfo = dishTypesMap[secDto.dishTypeId]
            val dishType = DishType(
                id = secDto.dishTypeId,
                name = dishTypeInfo?.name ?: context.getString(R.string.error_unknown_dish_type),
                ord = index,
                required = secDto.requiredDishType
            )
            val items = secDto.items.map {
                mapParentDayItemToMenuItem(
                    it,
                    secDto.dishTypeId,
                    eatingPriceKopiykas,
                    secDto.price
                )
            }
            val defaultSelected =
                if (items.size == 1 && secDto.requiredDishType == 1) items.first().id else null
            val fromOrdered = secDto.items.find { it.ordered }?.id
            val restoredId = saved?.get(secDto.dishTypeId)?.takeIf { id -> items.any { it.id == id } }
            val selectedId = restoredId ?: fromOrdered ?: defaultSelected
            DishTypeSection(dishType = dishType, items = items, selectedItemId = selectedId)
        }.sortedBy { it.dishType.ord }

        _uiState.update {
            it.copy(
                isCurrentEatingOrdered = isCurrentEatingOrdered,
                currentEatingDeadline = currentEatingDeadline,
                orderedEatingIds = orderedEatingIds,
                menuSections = menuSections,
                tableware = emptyList(),
                selectedTablewareIds = emptySet()
            )
        }

        getTablewareUseCase(dateStr, data.eater.menuTypeId, meal.id)
            .onSuccess { tablewareResponse ->
                _uiState.update { state ->
                    state.copy(
                        tableware = tablewareResponse.data,
                        selectedTablewareIds = savedTablewareSelections[savedKey]?.toSet() ?: emptySet()
                    )
                }
            }
            .onFailure { e -> Log.e(TAG, "getTableware FAILED: ${e.message}", e as? Exception) }
    }

    fun toggleTableware(tablewareId: Int) {
        val item = _uiState.value.tableware.find { it.id == tablewareId } ?: return
        if (!item.isServingSelectable()) return
        _uiState.update { state ->
            val next = if (tablewareId in state.selectedTablewareIds) {
                state.selectedTablewareIds - tablewareId
            } else {
                state.selectedTablewareIds + tablewareId
            }
            state.copy(selectedTablewareIds = next)
        }
    }

    fun selectDish(dishTypeId: Int, menuItemId: Int) {
        _uiState.update { state ->
            state.copy(
                menuSections = state.menuSections.map { section ->
                    if (section.dishType.id != dishTypeId) return@map section
                    val isOptional = section.dishType.required != 1
                    val nextId =
                        if (isOptional && section.selectedItemId == menuItemId) null else menuItemId
                    section.copy(selectedItemId = nextId)
                }
            )
        }
    }

    fun getMeasureName(measuresId: Int): String {
        return _uiState.value.dishMeasures.find { it.id == measuresId }?.name ?: ""
    }

    private fun persistCurrentSelectionsToSaved() {
        val date = _uiState.value.selectedDate ?: return
        val eating = _uiState.value.selectedDishGroup ?: return
        val dateStr = date.format(dateParser)
        val key = "${dateStr}_${eating.id}"
        val selection = _uiState.value.menuSections.mapNotNull { section ->
            section.selectedItemId?.let { section.dishType.id to it }
        }.toMap().toMutableMap()
        savedSelections[key] = selection
        savedTablewareSelections[key] = _uiState.value.selectedTablewareIds.toMutableSet()
    }

    fun cancelCurrentMealOrder(onFinished: (Result<Unit>) -> Unit) {
        val eaterId = _uiState.value.selectedEater?.id
        val date = _uiState.value.selectedDate
        val eating = _uiState.value.selectedDishGroup
        if (eaterId == null || date == null || eating == null) {
            onFinished(Result.failure(IllegalStateException(context.getString(R.string.common_unknown_error))))
            return
        }
        persistCurrentSelectionsToSaved()
        val dateStr = date.format(dateParser)
        val request = ParentsCancelOrderRequest(
            eaterId = eaterId,
            items = listOf(ParentsCancelOrderItem(date = dateStr, eatingId = eating.id))
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isCancellingOrder = true) }
            cancelParentsOrderUseCase(request)
                .onSuccess {
                    getMenuParentsUseCase(eaterId)
                        .onSuccess { response ->
                            val menuData = response.data ?: return@onSuccess
                            _uiState.update { state ->
                                val sn = menuData.eater.schoolName.ifBlank { state.schoolName }
                                state.copy(parentsMenuData = menuData, schoolName = sn)
                            }
                            applyParentsMenuData()
                            applyMenuSectionsForCurrentSelection()
                            getParentsBalanceUseCase()
                                .onSuccess { b ->
                                    val bal = b.data?.balance ?: return@onSuccess
                                    _uiState.update { it.copy(balanceKopiykas = bal.toLong()) }
                                }
                            _uiState.update { it.copy(isCancellingOrder = false) }
                            onFinished(Result.success(Unit))
                        }
                        .onFailure { e ->
                            Log.e(TAG, "reload after cancel FAILED: ${e.message}", e as? Exception)
                            _uiState.update { it.copy(isCancellingOrder = false) }
                            emitMenuSnack(e.message)
                            onFinished(Result.failure(e))
                        }
                }
                .onFailure { e ->
                    Log.e(TAG, "parentsCancelOrder FAILED: ${e.message}", e as? Exception)
                    _uiState.update { it.copy(isCancellingOrder = false) }
                    emitMenuSnack(e.message)
                    onFinished(Result.failure(e))
                }
        }
    }

    private fun persistCurrentSlotSelections() {
        val date = _uiState.value.selectedDate ?: return
        val eating = _uiState.value.selectedDishGroup ?: return
        val dateStr = date.format(dateParser)
        val key = "${dateStr}_${eating.id}"
        val selection = _uiState.value.menuSections.mapNotNull { section ->
            section.selectedItemId?.let { section.dishType.id to it }
        }.toMap().toMutableMap()
        savedSelections[key] = selection
        savedTablewareSelections[key] = _uiState.value.selectedTablewareIds.toMutableSet()
    }

    fun groupName(eaterGroupId: Int): String =
        _uiState.value.eaterGroups.firstOrNull { it.id == eaterGroupId }?.name.orEmpty()

    // --- Order line preview & cart (business logic stays in ViewModel, not Composable) ---

    private fun parentSelectedDishes(): List<MenuItem> =
        selectedParentMenuItems(_uiState.value.menuSections)

    fun parentTotalOrderKopiykas(): Long {
        val dishes = parentSelectedDishes()
        val totalDishesKopiykas = if (dishes.any { it.priceG > 0 }) {
            dishes.firstOrNull()?.priceG?.toKopiykas() ?: 0L
        } else {
            dishes.sumOf { if (it.priceG > 0) it.priceG.toKopiykas() else it.priceT.toKopiykas() }
        }
        val s = _uiState.value
        val tablewareKopiykas = s.tableware
            .filter { it.id in s.selectedTablewareIds }
            .sumOf { if (it.priceG > 0) it.priceG.toKopiykas() else it.priceT.toKopiykas() }
        return totalDishesKopiykas + tablewareKopiykas
    }

    fun parentSelectedDishCount(): Int = parentSelectedDishes().size

    fun parentCanConfirmSelection(): Boolean =
        isParentMealSelectionComplete(_uiState.value.menuSections)

    fun isCurrentParentMealInCart(): Boolean {
        val s = _uiState.value
        val eaterId = s.selectedEater?.id ?: return false
        val date = s.selectedDate ?: return false
        val eating = s.selectedDishGroup ?: return false
        return cartRepository.hasMealLine(eaterId, date, eating.id)
    }

    fun canPlaceParentOrder(): Boolean {
        if (_uiState.value.isCurrentEatingOrdered) return false
        if (isCurrentParentMealInCart()) return false
        return true
    }

    /**
     * Builds a cart line from current selection and adds it to [cartRepository].
     * Does not change the selected date/meal tab (user stays on the same screen).
     * @return false if nothing was added (validation failed).
     */
    fun onAddToCartClicked(): Boolean {
        if (!canPlaceParentOrder()) return false
        val entry = buildParentCartEntry() ?: return false
        cartRepository.add(entry)
        emitSnackbarMessage(context.getString(R.string.cart_added_success))
        persistCurrentSlotSelections()
        return true
    }

    private fun buildParentCartEntry(): CartEntry? {
        val s = _uiState.value
        val date = s.selectedDate ?: return null
        val eating = s.selectedDishGroup ?: return null
        val eaterId = s.selectedEater?.id ?: return null
        val dishes = parentSelectedDishes()
        val tablewareNames = s.tableware
            .filter { it.id in s.selectedTablewareIds }
            .map { menuLocaleFormatter.titleCaseWord(it.name) }
        val dishNames = dishes.map { it.name }
        val menuPointIds = dishes.map { it.id } + s.selectedTablewareIds.toList()
        return CartEntry(
            eaterId = eaterId,
            eaterName = s.selectedEater?.name.orEmpty(),
            eatingId = eating.id,
            date = date,
            eatingName = eating.name,
            dishNames = dishNames,
            tablewareNames = tablewareNames,
            totalKopiykas = parentTotalOrderKopiykas(),
            menuPointIds = menuPointIds
        )
    }
}

private fun Double.toKopiykas(): Long = roundToLong()
