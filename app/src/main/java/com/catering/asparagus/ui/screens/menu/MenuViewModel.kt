package com.catering.asparagus.ui.screens.menu

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.R
import com.catering.asparagus.domain.models.DishGroup
import com.catering.asparagus.domain.models.DishMeasure
import com.catering.asparagus.domain.models.DishType
import com.catering.asparagus.domain.models.Eater
import com.catering.asparagus.domain.models.EaterGroup
import com.catering.asparagus.domain.models.MenuItem
import com.catering.asparagus.domain.models.MenuDayItem
import com.catering.asparagus.domain.models.MenuParentsData
import com.catering.asparagus.domain.models.MenuSchoolAdminData
import com.catering.asparagus.domain.models.MenuSchoolAdminItem
import com.catering.asparagus.domain.models.MenuType
import com.catering.asparagus.domain.models.ParentsCancelOrderItem
import com.catering.asparagus.domain.models.ParentsCancelOrderRequest
import com.catering.asparagus.domain.models.TablewareItem
import com.catering.asparagus.domain.models.UserProfile
import com.catering.asparagus.domain.repository.AsparagusRepository
import com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase
import com.catering.asparagus.domain.usecases.GetEatersListUseCase
import com.catering.asparagus.domain.usecases.GetMenuSchoolAdminUseCase
import com.catering.asparagus.domain.usecases.CancelParentsOrderUseCase
import com.catering.asparagus.domain.usecases.GetMenuParentsUseCase
import com.catering.asparagus.domain.usecases.GetParentsBalanceUseCase
import com.catering.asparagus.domain.usecases.GetProfileUseCase
import com.catering.asparagus.domain.usecases.GetSchoolInfoUseCase
import com.catering.asparagus.domain.usecases.GetTablewareUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import javax.inject.Inject

private const val TAG = "MenuViewModel"

/**
 * Groups menu items by their dish type, with selection support.
 * When a dish type has multiple items, user can choose one.
 */
data class DishTypeSection(
    val dishType: DishType,
    val items: List<MenuItem>,
    val selectedItemId: Int? = null
)

@HiltViewModel
class MenuViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val asparagusRepository: AsparagusRepository,
    private val getProfileUseCase: GetProfileUseCase,
    private val getEatersListUseCase: GetEatersListUseCase,
    private val getEaterGroupsUseCase: GetEaterGroupsUseCase,
    private val getSchoolInfoUseCase: GetSchoolInfoUseCase,
    private val getMenuSchoolAdminUseCase: GetMenuSchoolAdminUseCase,
    private val getMenuParentsUseCase: GetMenuParentsUseCase,
    private val getTablewareUseCase: GetTablewareUseCase,
    private val getParentsBalanceUseCase: GetParentsBalanceUseCase,
    private val cancelParentsOrderUseCase: CancelParentsOrderUseCase
) : ViewModel() {

    var userProfile by mutableStateOf<UserProfile?>(null)
    var balance by mutableStateOf(0.0)
    var eaters by mutableStateOf<List<Eater>>(emptyList())
    /** Eater groups from GET /school/eater-groups (names for cards). */
    var eaterGroups by mutableStateOf<List<EaterGroup>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var orderPolicy by mutableStateOf<String?>(null)
    var schoolName by mutableStateOf("")

    var selectedDate by mutableStateOf<LocalDate?>(null)
    var selectedDishGroup by mutableStateOf<DishGroup?>(null)

    /** Currently selected eater (for parent flow) */
    var selectedEater by mutableStateOf<Eater?>(null)

    /** Dates that have active menus (from the API) */
    var activeDates by mutableStateOf<List<LocalDate>>(emptyList())
        private set

    /** Dish groups loaded from the API, sorted by ord */
    var dishGroups by mutableStateOf<List<DishGroup>>(emptyList())
        private set

    /** Menu types (Основне, Веганське, ...) */
    var menuTypes by mutableStateOf<List<MenuType>>(emptyList())
        private set

    /** Dish types (Основна, Перша, Салат, ...) */
    var dishTypes by mutableStateOf<List<DishType>>(emptyList())
        private set

    /** Dish measures (г, мл, шт) */
    var dishMeasures by mutableStateOf<List<DishMeasure>>(emptyList())
        private set

    /** Current menu items grouped by dish type */
    var menuSections by mutableStateOf<List<DishTypeSection>>(emptyList())
        private set

    /** Whether menu items are currently loading */
    var isMenuLoading by mutableStateOf(false)
        private set

    /** Cancelling order via parents-cancel + reload */
    var isCancellingOrder by mutableStateOf(false)
        private set

    /** Tableware (packaging / serving) for current date/eater/eating */
    var tableware by mutableStateOf<List<TablewareItem>>(emptyList())
        private set

    /** Saved selections per (date, eatingId): dishTypeId -> menuItemId */
    private var savedSelections = mutableMapOf<String, MutableMap<Int, Int>>()

    /** Saved tableware selection per (date, eatingId): set of tableware item ids */
    private var savedTablewareSelections = mutableMapOf<String, MutableSet<Int>>()

    /** Currently selected tableware ids for current date+eating (for UI) */
    var selectedTablewareIds by mutableStateOf(setOf<Int>())
        private set

    /** Per-item quantity for admin flow (unlimited same dish orders). */
    var adminItemQuantities by mutableStateOf<Map<Int, Int>>(emptyMap())
        private set

    /** Cached response from GET /api/v2/menu/parents/{eater_id} (parent flow). When set, menu is derived from this. */
    var parentsMenuData by mutableStateOf<MenuParentsData?>(null)
        private set
    /** Cached response from GET /api/v2/menu/school (admin flow). */
    var adminMenuData by mutableStateOf<MenuSchoolAdminData?>(null)
        private set
    /** Current menu type for admin school menu. */
    var selectedAdminMenuTypeId by mutableStateOf<Int?>(null)
        private set
    /** Current age group for admin school menu. */
    var selectedAdminAgeGroupId by mutableStateOf<Int?>(null)
        private set

    /**
     * Admin must pick age group / menu type when the school exposes more than one option.
     * [AdminMenuSetupPhase.READY] means the calendar and meal tabs are shown.
     */
    var adminSetupPhase by mutableStateOf(AdminMenuSetupPhase.READY)
        private set

    /**
     * When [adminSetupPhase] is [AdminMenuSetupPhase.READY], admin can return to the age/menu-type wizard
     * if the school exposes more than one age group or menu type.
     */
    val adminCanShowBackFromMenu: Boolean
        get() {
            if (!isAdmin) return false
            val data = adminMenuData ?: return false
            if (adminSetupPhase != AdminMenuSetupPhase.READY) return false
            return initialAdminSetupPhase(data.ageGroups.size, data.menuTypes.size) != AdminMenuSetupPhase.READY
        }

    /** Parsed deadline for the currently selected eating */
    var currentEatingDeadline by mutableStateOf<LocalDateTime?>(null)
        private set

    /** Whether the current eating has at least one ordered item */
    var isCurrentEatingOrdered by mutableStateOf(false)
        private set

    /** Set of eating IDs that have at least one ordered item for the current date */
    var orderedEatingIds by mutableStateOf(setOf<Int>())
        private set

    val isDeadlinePassed: Boolean
        get() = currentEatingDeadline?.let { LocalDateTime.now().isAfter(it) } ?: false

    val canModifyOrder: Boolean
        get() = !isDeadlinePassed && selectedEater?.active != false

    private val dateParser = DateTimeFormatter.ISO_LOCAL_DATE // yyyy-MM-dd

    /** True when all items in current menu have the same price_g > 0 (price per complex). */
    val isPricePerComplex: Boolean
        get() {
            val allItems = menuSections.flatMap { it.items }
            if (allItems.isEmpty()) return false
            val firstPriceG = allItems.first().priceG
            return firstPriceG > 0 && allItems.all { it.priceG == firstPriceG }
        }

    val isAdmin: Boolean
        get() = asparagusRepository.sessionFlow.value.orderPolicy == "admin"

    val isParent: Boolean
        get() = asparagusRepository.sessionFlow.value.orderPolicy == "parent"

    fun loadAll() {
        viewModelScope.launch {
            if (isLoading) return@launch
            isLoading = true
            errorMessage = null
            parentsMenuData = null
            adminMenuData = null

            if (asparagusRepository.sessionFlow.value.orderPolicy == null) {
                getSchoolInfoUseCase()
            }

            orderPolicy = asparagusRepository.sessionFlow.value.orderPolicy
            schoolName = asparagusRepository.sessionFlow.value.schoolName.orEmpty()

            getProfileUseCase()
                .onSuccess { response ->
                    userProfile = response.data
                }
                .onFailure { error ->
                    Log.e(TAG, "profile FAILED: ${error.message}")
                    errorMessage = error.message
                }

            getEatersListUseCase()
                .onSuccess { eatersResponse ->
                    eaters = eatersResponse.data
                    if (selectedEater == null && eatersResponse.data.isNotEmpty()) {
                        selectedEater = eatersResponse.data.first()
                    }
                }
                .onFailure { error ->
                    errorMessage = error.message
                }

            if (orderPolicy == "parent") {
                getEaterGroupsUseCase()
                    .onSuccess { response ->
                        if (response.success) {
                            eaterGroups = response.data
                        }
                    }
                    .onFailure { error ->
                        Log.e(TAG, "getEaterGroups FAILED: ${error.message}")
                    }
                getParentsBalanceUseCase()
                    .onSuccess { response ->
                        balance = response.data.balance / 100.0
                    }
                    .onFailure { error ->
                        Log.e(TAG, "getParentsBalance FAILED: ${error.message}")
                    }
            }

            // Admin flow: single request from /api/v2/menu/school
            if (orderPolicy == "admin") {
                val adminResult = getMenuSchoolAdminUseCase()
                if (adminResult.isSuccess) {
                    val response = adminResult.getOrNull()!!
                    adminMenuData = response.data
                    applyAdminSelectionFromLoadedData(response.data)
                    applyAdminMenuData()
                    applyMenuSectionsForCurrentSelection()
                } else {
                    val error = adminResult.exceptionOrNull()
                    Log.e(TAG, "loadMenuSchoolAdmin FAILED: ${error?.message}", error as? Exception)
                    errorMessage = error?.message
                    menuSections = emptyList()
                    tableware = emptyList()
                    adminSetupPhase = AdminMenuSetupPhase.READY
                }
            }

            isLoading = false
        }
    }

    /**
     * Single request for parent menu: GET /api/v2/menu/parents/{eater_id}.
     * Fills activeDates, dishGroups, menuSections (and tableware for current selection).
     */
    fun loadMenuParents(eaterId: Int) {
        viewModelScope.launch {
            isMenuLoading = true
            errorMessage = null
            getMenuParentsUseCase(eaterId)
                .onSuccess { response ->
                    parentsMenuData = response.data
                    schoolName = response.data.eater.schoolName.ifBlank { schoolName }
                    applyParentsMenuData()
                    applyMenuSectionsForCurrentSelection()
                }
                .onFailure { error ->
                    Log.e(TAG, "loadMenuParents FAILED: ${error.message}", error as? Exception)
                    errorMessage = error.message
                    menuSections = emptyList()
                    tableware = emptyList()
                }
            isMenuLoading = false
        }
    }

    private fun applyParentsMenuData() {
        val data = parentsMenuData ?: return
        activeDates = data.days
            .mapNotNull { runCatching { LocalDate.parse(it.date, dateParser) }.getOrNull() }
            .sorted()
        if (selectedDate == null && activeDates.isNotEmpty()) {
            selectedDate = activeDates.first()
        }
        dishGroups = data.dishGroups.mapIndexed { index, g ->
            DishGroup(id = g.id, name = g.name, ord = index)
        }
        if (selectedDishGroup == null && dishGroups.isNotEmpty()) {
            selectedDishGroup = dishGroups.first()
        }
        dishTypes = data.dishTypes.mapIndexed { index, t ->
            DishType(id = t.id, name = t.name, ord = index, required = t.required)
        }
        dishMeasures = data.measures.map { DishMeasure(id = it.id, name = it.name) }
        menuTypes = data.menuTypes.mapIndexed { index, m ->
            MenuType(id = m.id, name = m.name, ord = index)
        }
    }

    /**
     * Derives menuSections (and loads tableware) from [parentsMenuData] for current [selectedDate] and [selectedDishGroup].
     */
    fun refreshCurrentSelection() {
        if (parentsMenuData == null && adminMenuData == null) return
        viewModelScope.launch {
            isMenuLoading = true
            applyMenuSectionsForCurrentSelection()
            isMenuLoading = false
        }
    }

    private suspend fun applyMenuSectionsForCurrentSelection() {
        if (isAdmin && adminMenuData != null) {
            applyAdminMenuSectionsForCurrentSelection()
            return
        }
        val data = parentsMenuData ?: return
        val date = selectedDate ?: return
        val meal = selectedDishGroup ?: return
        val dateStr = date.format(dateParser)
        val day = data.days.find { it.date == dateStr } ?: run {
            menuSections = emptyList()
            tableware = emptyList()
            selectedTablewareIds = emptySet()
            adminItemQuantities = emptyMap()
            return
        }
        val dayEating = day.eatings.find { it.eatingId == meal.id } ?: run {
            menuSections = emptyList()
            tableware = emptyList()
            selectedTablewareIds = emptySet()
            adminItemQuantities = emptyMap()
            return
        }
        isCurrentEatingOrdered = dayEating.dishTypes.any { dt -> dt.items.any { it.ordered } }
        currentEatingDeadline = dayEating.deadline?.let { parseDeadline(it) }

        orderedEatingIds = day.eatings
            .filter { eating -> eating.dishTypes.any { dt -> dt.items.any { it.ordered } } }
            .map { it.eatingId }
            .toSet()

        val dishTypesMap = data.dishTypes.associateBy { it.id }
        val savedKey = "${dateStr}_${meal.id}"
        val saved = savedSelections[savedKey]
        val eatingPriceKopiykas = dayEating.price
        menuSections = dayEating.dishTypes.mapIndexed { index, secDto ->
            val dishTypeInfo = dishTypesMap[secDto.dishTypeId]
            val dishType = DishType(
                id = secDto.dishTypeId,
                name = dishTypeInfo?.name ?: context.getString(R.string.error_unknown_dish_type),
                ord = index,
                required = dishTypeInfo?.required ?: 0
            )
            val items = secDto.items.map { toMenuItem(it, secDto.dishTypeId, eatingPriceKopiykas) }
            val defaultSelected = if (items.size == 1) items.first().id else null
            val fromOrdered = secDto.items.find { it.ordered }?.id
            val restoredId = saved?.get(secDto.dishTypeId)?.takeIf { id -> items.any { it.id == id } }
            val selectedId = restoredId ?: fromOrdered ?: defaultSelected
            DishTypeSection(dishType = dishType, items = items, selectedItemId = selectedId)
        }.sortedBy { it.dishType.ord }
        if (isAdmin) {
            val availableIds = menuSections.flatMap { section -> section.items.map { it.id } }.toSet()
            adminItemQuantities = adminItemQuantities
                .filterKeys { it in availableIds }
                .toMutableMap()
                .apply {
                    availableIds.forEach { id -> putIfAbsent(id, 0) }
                }
        } else {
            adminItemQuantities = emptyMap()
        }
        tableware = emptyList()
        selectedTablewareIds = emptySet()
        getTablewareUseCase(dateStr, data.eater.menuTypeId, meal.id)
            .onSuccess { tablewareResponse ->
                tableware = tablewareResponse.data
                selectedTablewareIds = savedTablewareSelections[savedKey]?.toSet() ?: emptySet()
            }
            .onFailure { e -> Log.e(TAG, "getTableware FAILED: ${e.message}", e as? Exception) }
    }

    private fun applyAdminMenuData() {
        val data = adminMenuData ?: return
        activeDates = data.days
            .mapNotNull { runCatching { LocalDate.parse(it.date, dateParser) }.getOrNull() }
            .sorted()
        if (selectedDate == null && activeDates.isNotEmpty()) {
            selectedDate = activeDates.first()
        }
        dishGroups = data.dishGroups.mapIndexed { index, g ->
            DishGroup(id = g.id, name = g.name, ord = index)
        }
        if (selectedDishGroup == null && dishGroups.isNotEmpty()) {
            selectedDishGroup = dishGroups.first()
        }
        dishTypes = data.dishTypes.mapIndexed { index, t ->
            DishType(id = t.id, name = t.name, ord = index, required = t.required)
        }
        dishMeasures = data.measures.map { DishMeasure(id = it.id, name = it.name) }
        menuTypes = data.menuTypes.mapIndexed { index, m ->
            MenuType(id = m.id, name = m.name, ord = index)
        }
    }

    private fun applyAdminSelectionFromLoadedData(data: MenuSchoolAdminData) {
        val ageCount = data.ageGroups.size
        val menuTypeCount = data.menuTypes.size
        adminSetupPhase = initialAdminSetupPhase(ageCount, menuTypeCount)
        selectedAdminAgeGroupId = if (ageCount <= 1) data.ageGroups.firstOrNull()?.id else null
        selectedAdminMenuTypeId = if (menuTypeCount <= 1) data.menuTypes.firstOrNull()?.id else null
    }

    fun selectAdminAgeGroup(ageGroupId: Int) {
        if (!isAdmin) return
        selectedAdminAgeGroupId = ageGroupId
        val menuTypeCount = adminMenuData?.menuTypes?.size ?: 0
        adminSetupPhase = phaseAfterAgeSelected(menuTypeCount)
        if (adminSetupPhase == AdminMenuSetupPhase.READY) {
            selectedAdminMenuTypeId = adminMenuData?.menuTypes?.firstOrNull()?.id
        }
        viewModelScope.launch {
            isMenuLoading = true
            applyMenuSectionsForCurrentSelection()
            isMenuLoading = false
        }
    }

    fun selectAdminMenuType(menuTypeId: Int) {
        if (!isAdmin) return
        selectedAdminMenuTypeId = menuTypeId
        adminSetupPhase = AdminMenuSetupPhase.READY
        viewModelScope.launch {
            isMenuLoading = true
            applyMenuSectionsForCurrentSelection()
            isMenuLoading = false
        }
    }

    /**
     * From menu-type step back to age step when multiple age groups exist.
     */
    fun adminSetupBack() {
        if (!isAdmin) return
        val data = adminMenuData ?: return
        if (adminSetupPhase != AdminMenuSetupPhase.PICK_MENU_TYPE) return
        if (data.ageGroups.size <= 1) return
        adminSetupPhase = AdminMenuSetupPhase.PICK_AGE
        selectedAdminAgeGroupId = null
        selectedAdminMenuTypeId =
            if (data.menuTypes.size <= 1) data.menuTypes.firstOrNull()?.id else null
        viewModelScope.launch {
            isMenuLoading = true
            applyMenuSectionsForCurrentSelection()
            isMenuLoading = false
        }
    }

    /** From the menu grid back to age / menu-type selection (same state as after loading school menu). */
    fun adminBackFromMenuToSetup() {
        if (!isAdmin || !adminCanShowBackFromMenu) return
        val data = adminMenuData ?: return
        applyAdminSelectionFromLoadedData(data)
        viewModelScope.launch {
            isMenuLoading = true
            applyMenuSectionsForCurrentSelection()
            isMenuLoading = false
        }
    }

    private suspend fun applyAdminMenuSectionsForCurrentSelection() {
        if (adminSetupPhase != AdminMenuSetupPhase.READY) {
            menuSections = emptyList()
            tableware = emptyList()
            selectedTablewareIds = emptySet()
            adminItemQuantities = emptyMap()
            isCurrentEatingOrdered = false
            currentEatingDeadline = null
            orderedEatingIds = emptySet()
            return
        }
        val data = adminMenuData ?: return
        val date = selectedDate ?: return
        val meal = selectedDishGroup ?: return
        val dateStr = date.format(dateParser)
        val day = data.days.find { it.date == dateStr } ?: run {
            menuSections = emptyList()
            tableware = emptyList()
            selectedTablewareIds = emptySet()
            adminItemQuantities = emptyMap()
            return
        }
        val dayEating = day.eatings.find { it.eatingId == meal.id } ?: run {
            menuSections = emptyList()
            tableware = emptyList()
            selectedTablewareIds = emptySet()
            adminItemQuantities = emptyMap()
            return
        }
        val currentMenuType = dayEating.menuTypes.find { it.menuTypeId == selectedAdminMenuTypeId }
            ?: dayEating.menuTypes.firstOrNull()
        val currentAgeGroup = currentMenuType?.ageGroups?.find { it.ageGroupId == selectedAdminAgeGroupId }
            ?: currentMenuType?.ageGroups?.firstOrNull()

        if (currentMenuType == null || currentAgeGroup == null) {
            menuSections = emptyList()
            tableware = emptyList()
            selectedTablewareIds = emptySet()
            adminItemQuantities = emptyMap()
            return
        }
        selectedAdminMenuTypeId = currentMenuType.menuTypeId
        selectedAdminAgeGroupId = currentAgeGroup.ageGroupId

        isCurrentEatingOrdered = currentAgeGroup.dishTypes.any { dt -> dt.items.any { it.ordered == 1 } }
        currentEatingDeadline = dayEating.deadline?.let { parseDeadline(it) }
        orderedEatingIds = day.eatings
            .filter { eating ->
                eating.menuTypes.any { menuType ->
                    menuType.ageGroups.any { ageGroup ->
                        ageGroup.dishTypes.any { dt -> dt.items.any { it.ordered == 1 } }
                    }
                }
            }
            .map { it.eatingId }
            .toSet()

        val dishTypesMap = data.dishTypes.associateBy { it.id }
        val sectionDishTypes = currentAgeGroup.dishTypes
        menuSections = sectionDishTypes.mapIndexed { index, secDto ->
            val dishTypeInfo = dishTypesMap[secDto.dishTypeId]
            val dishType = DishType(
                id = secDto.dishTypeId,
                name = dishTypeInfo?.name ?: context.getString(R.string.error_unknown_dish_type),
                ord = index,
                required = dishTypeInfo?.required ?: 0
            )
            val items = secDto.items.map { toAdminMenuItem(it, secDto.dishTypeId, secDto.price) }
            DishTypeSection(dishType = dishType, items = items, selectedItemId = null)
        }.sortedBy { it.dishType.ord }

        val availableIds = menuSections.flatMap { section -> section.items.map { it.id } }.toSet()
        adminItemQuantities = adminItemQuantities
            .filterKeys { it in availableIds }
            .toMutableMap()
            .apply { availableIds.forEach { id -> putIfAbsent(id, 0) } }

        tableware = currentMenuType.tableware.map { tw ->
            TablewareItem(id = tw.id, name = tw.name, priceG = 0.0, priceT = 0.0)
        }
        selectedTablewareIds = currentMenuType.tableware
            .filter { it.ordered == 1 }
            .map { it.id }
            .toSet()
    }

    private fun toMenuItem(dto: MenuDayItem, dishTypeId: Int, eatingPriceKopiykas: Int): MenuItem = MenuItem(
        id = dto.id,
        name = dto.name,
        description = dto.description.takeIf { it.isNotBlank() },
        dishTypesId = dishTypeId,
        measuresId = dto.measureId,
        cnt = dto.count.coerceAtLeast(1),
        priceG = eatingPriceKopiykas.toDouble(),
        priceT = 0.0,
        imgUrl = dto.imgUrl,
        weight = null
    )

    private fun toAdminMenuItem(dto: MenuSchoolAdminItem, dishTypeId: Int, dishTypePriceKopiykas: Int): MenuItem =
        MenuItem(
            id = dto.id,
            name = dto.name,
            description = dto.description.takeIf { it.isNotBlank() },
            dishTypesId = dishTypeId,
            measuresId = dto.measureId,
            cnt = dto.count.coerceAtLeast(1),
            priceG = 0.0,
            priceT = dishTypePriceKopiykas.toDouble(),
            imgUrl = dto.imgUrl,
            weight = null
        )

    fun toggleTableware(tablewareId: Int) {
        selectedTablewareIds = if (tablewareId in selectedTablewareIds) {
            selectedTablewareIds - tablewareId
        } else {
            selectedTablewareIds + tablewareId
        }
    }

    fun selectDish(dishTypeId: Int, menuItemId: Int) {
        menuSections = menuSections.map { section ->
            if (section.dishType.id == dishTypeId) {
                section.copy(selectedItemId = menuItemId)
            } else {
                section
            }
        }
    }

    fun getAdminItemQuantity(itemId: Int): Int = adminItemQuantities[itemId] ?: 0

    fun increaseAdminItemQuantity(itemId: Int) {
        if (!isAdmin || !canModifyOrder) return
        val current = adminItemQuantities[itemId] ?: 0
        adminItemQuantities = adminItemQuantities.toMutableMap().apply {
            put(itemId, current + 1)
        }
    }

    fun decreaseAdminItemQuantity(itemId: Int) {
        if (!isAdmin || !canModifyOrder) return
        val current = adminItemQuantities[itemId] ?: 0
        val next = (current - 1).coerceAtLeast(0)
        adminItemQuantities = adminItemQuantities.toMutableMap().apply {
            put(itemId, next)
        }
    }

    fun getMeasureName(measuresId: Int): String {
        return dishMeasures.find { it.id == measuresId }?.name ?: ""
    }

    /**
     * Keeps current dish/tableware picks so after cancel+reload the same lines stay selected for editing.
     */
    private fun persistCurrentSelectionsToSaved() {
        val date = selectedDate ?: return
        val eating = selectedDishGroup ?: return
        val dateStr = date.format(dateParser)
        val key = "${dateStr}_${eating.id}"
        val selection = menuSections.mapNotNull { section ->
            section.selectedItemId?.let { section.dishType.id to it }
        }.toMap().toMutableMap()
        savedSelections[key] = selection
        savedTablewareSelections[key] = selectedTablewareIds.toMutableSet()
    }

    /**
     * Parent flow: cancel order for current date + eating (deadline must not have passed — enforced by UI).
     * Reloads menu so [isCurrentEatingOrdered] updates and user can add to cart again.
     */
    fun cancelCurrentMealOrder(onFinished: (Result<Unit>) -> Unit) {
        val eaterId = selectedEater?.id
        val date = selectedDate
        val eating = selectedDishGroup
        if (eaterId == null || date == null || eating == null) {
            onFinished(Result.failure(IllegalStateException(context.getString(R.string.common_unknown_error))))
            return
        }
        if (!isParent) {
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
            isCancellingOrder = true
            errorMessage = null
            cancelParentsOrderUseCase(request)
                .onSuccess {
                    getMenuParentsUseCase(eaterId)
                        .onSuccess { response ->
                            parentsMenuData = response.data
                            schoolName = response.data.eater.schoolName.ifBlank { schoolName }
                            applyParentsMenuData()
                            applyMenuSectionsForCurrentSelection()
                            getParentsBalanceUseCase()
                                .onSuccess { b -> balance = b.data.balance / 100.0 }
                            isCancellingOrder = false
                            onFinished(Result.success(Unit))
                        }
                        .onFailure { e ->
                            Log.e(TAG, "reload after cancel FAILED: ${e.message}", e as? Exception)
                            isCancellingOrder = false
                            errorMessage = e.message
                            onFinished(Result.failure(e))
                        }
                }
                .onFailure { e ->
                    Log.e(TAG, "parentsCancelOrder FAILED: ${e.message}", e as? Exception)
                    isCancellingOrder = false
                    errorMessage = e.message
                    onFinished(Result.failure(e))
                }
        }
    }

    fun confirmSelectionAndGoNext() {
        val date = selectedDate ?: return
        val eating = selectedDishGroup ?: return
        val dateStr = date.format(dateParser)
        val key = "${dateStr}_${eating.id}"
        val selection = menuSections.mapNotNull { section ->
            section.selectedItemId?.let { section.dishType.id to it }
        }.toMap().toMutableMap()
        savedSelections[key] = selection
        savedTablewareSelections[key] = selectedTablewareIds.toMutableSet()

        val tabIndex = dishGroups.indexOf(eating)
        if (tabIndex in 0 until dishGroups.lastIndex) {
            selectedDishGroup = dishGroups[tabIndex + 1]
        } else {
            val dateIndex = activeDates.indexOf(date)
            if (dateIndex in 0 until activeDates.lastIndex) {
                selectedDate = activeDates[dateIndex + 1]
                selectedDishGroup = dishGroups.firstOrNull()
            }
        }
    }

    private fun parseDeadline(raw: String): LocalDateTime? {
        val formats = listOf(
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        )
        for (fmt in formats) {
            try {
                return LocalDateTime.parse(raw, fmt)
            } catch (_: DateTimeParseException) { /* try next */ }
        }
        Log.w(TAG, "Could not parse deadline: $raw")
        return null
    }

    fun groupName(eaterGroupId: Int): String =
        eaterGroups.firstOrNull { it.id == eaterGroupId }?.name.orEmpty()

    val userName: String
        get() = userProfile?.name.orEmpty()

    val fullName: String
        get() = userProfile?.let { "${it.name} ${it.surname}" }.orEmpty()
}
