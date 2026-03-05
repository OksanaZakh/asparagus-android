package com.catering.asparagus.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.domain.models.DishGroup
import com.catering.asparagus.domain.models.DishMeasure
import com.catering.asparagus.domain.models.DishType
import com.catering.asparagus.domain.models.Eater
import com.catering.asparagus.domain.models.MenuItem
import com.catering.asparagus.domain.models.MenuType
import com.catering.asparagus.domain.models.TablewareItem
import com.catering.asparagus.domain.models.UserProfile
import com.catering.asparagus.domain.usecases.GetDishGroupsUseCase
import com.catering.asparagus.domain.usecases.GetDishMeasuresUseCase
import com.catering.asparagus.domain.usecases.GetDishTypesUseCase
import com.catering.asparagus.domain.usecases.GetEatersListUseCase
import com.catering.asparagus.domain.usecases.GetMenuDatesUseCase
import com.catering.asparagus.domain.usecases.GetMenuItemsUseCase
import com.catering.asparagus.domain.usecases.GetMenuTypesUseCase
import com.catering.asparagus.domain.usecases.GetTablewareUseCase
import com.catering.asparagus.domain.usecases.GetProfileUseCase
import com.catering.asparagus.domain.usecases.GetSchoolInfoUseCase
import com.catering.asparagus.domain.repository.AsparagusRepository
import android.util.Log
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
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
    private val asparagusRepository: AsparagusRepository,
    private val getProfileUseCase: GetProfileUseCase,
    private val getEatersListUseCase: GetEatersListUseCase,
    private val getSchoolInfoUseCase: GetSchoolInfoUseCase,
    private val getDishGroupsUseCase: GetDishGroupsUseCase,
    private val getMenuDatesUseCase: GetMenuDatesUseCase,
    private val getMenuTypesUseCase: GetMenuTypesUseCase,
    private val getDishTypesUseCase: GetDishTypesUseCase,
    private val getDishMeasuresUseCase: GetDishMeasuresUseCase,
    private val getMenuItemsUseCase: GetMenuItemsUseCase,
    private val getTablewareUseCase: GetTablewareUseCase
) : ViewModel() {

    var userProfile by mutableStateOf<UserProfile?>(null)
    var balance by mutableStateOf(250.0)
    var eaters by mutableStateOf<List<Eater>>(emptyList())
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
            
            // Fetch school info if not already present
            if (asparagusRepository.sessionFlow.value.orderPolicy == null) {
                getSchoolInfoUseCase()
            }
            
            orderPolicy = asparagusRepository.sessionFlow.value.orderPolicy
            schoolName = asparagusRepository.sessionFlow.value.schoolName.orEmpty()

            // Load dish groups
            getDishGroupsUseCase()
                .onSuccess { response ->
                    dishGroups = response.data.sortedBy { it.ord }
                    if (selectedDishGroup == null && dishGroups.isNotEmpty()) {
                        selectedDishGroup = dishGroups.first()
                    }
                }
                .onFailure { error ->
                    errorMessage = error.message
                }

            // Load menu dates
            getMenuDatesUseCase()
                .onSuccess { response ->
                    activeDates = response.data
                        .mapNotNull { runCatching { LocalDate.parse(it, dateParser) }.getOrNull() }
                        .sorted()
                    if (selectedDate == null && activeDates.isNotEmpty()) {
                        selectedDate = activeDates.first()
                    }
                }
                .onFailure { error ->
                    errorMessage = error.message
                }

            // Load reference data: menu types, dish types, measures
            getMenuTypesUseCase()
                .onSuccess { response ->
                    menuTypes = response.data
                }
                .onFailure { error -> Log.e(TAG, "menuTypes FAILED: ${error.message}") }

            getDishTypesUseCase()
                .onSuccess { response ->
                    dishTypes = response.data
                }
                .onFailure { error -> Log.e(TAG, "dishTypes FAILED: ${error.message}") }

            getDishMeasuresUseCase()
                .onSuccess { response ->
                    dishMeasures = response.data
                }
                .onFailure { error -> Log.e(TAG, "dishMeasures FAILED: ${error.message}") }

            getProfileUseCase()
                .onSuccess { response ->
                    userProfile = response.data

                }
                .onFailure { error ->
                    Log.e(TAG, "profile FAILED: ${error.message}")
                    errorMessage = error.message
                }

            // Load eaters for both admin and parent
            getEatersListUseCase()
                .onSuccess { eatersResponse ->
                    eaters = eatersResponse.data
                    // Auto-select first eater if not yet selected
                    if (selectedEater == null && eatersResponse.data.isNotEmpty()) {
                        selectedEater = eatersResponse.data.first()
                    }
                }
                .onFailure { error ->
                    errorMessage = error.message
                }

            isLoading = false
             // All data is now loaded — trigger initial menu load
            loadMenuItems()
        }
    }

    /**
     * Load menu items for the current date + menu_type + age_group + eating.
     * Requires selectedEater (for menu_type_id and age_group_id).
     */
    fun loadMenuItems() {
        val date = selectedDate ?: return
        val eater = selectedEater ?: return
        val eating = selectedDishGroup ?: return

        viewModelScope.launch {
            isMenuLoading = true
            tableware = emptyList()
            selectedTablewareIds = emptySet()
            val dateStr = date.format(dateParser)
            val menuTypeId = eater.menuTypesId
            val ageGroupId = eater.eaterGroupId
            Log.d(TAG, "loadMenuItems: GET /menu/$dateStr/$menuTypeId/$ageGroupId/${eating.id} (menu_type_id=$menuTypeId, age_group_id=$ageGroupId, eating_id=${eating.id})")

            getMenuItemsUseCase(dateStr, menuTypeId, ageGroupId, eating.id)
                .onSuccess { response ->
                    Log.d(TAG, "loadMenuItems response: success=${response.success}, data.size=${response.data.size}")
                    response.data.forEachIndexed { i, item ->
                        Log.d(TAG, "  menuItem[$i]: id=${item.id}, name=${item.name}, dish_types_id=${item.dishTypesId}, price_g=${item.priceG}, price_t=${item.priceT}")
                    }
                    val items = response.data

                    // Group by dish type
                    val grouped = items.groupBy { it.dishTypesId }
                    val dishTypesMap = dishTypes.associateBy { it.id }

                    val savedKey = "${dateStr}_${eating.id}"
                    val saved = savedSelections[savedKey]
                    menuSections = grouped.map { (typeId, typeItems) ->
                        val dishType = dishTypesMap[typeId]
                            ?: DishType(id = typeId, name = "Unknown($typeId)", ord = 0, required = 0)
                        val defaultSelected = if (typeItems.size == 1) typeItems.first().id else null
                        val restoredId = saved?.get(typeId)?.takeIf { menuId -> typeItems.any { it.id == menuId } }
                        DishTypeSection(
                            dishType = dishType,
                            items = typeItems,
                            selectedItemId = restoredId ?: defaultSelected
                        )
                    }.sortedBy { it.dishType.ord }

                    // Load tableware (packaging / serving): date, menu_type_id, eating_id (no age_group)
                    getTablewareUseCase(dateStr, menuTypeId, eating.id)
                        .onSuccess { tablewareResponse ->
                            Log.d(TAG, "loadMenuItems tableware response: success=${tablewareResponse.success}, data.size=${tablewareResponse.data.size}")
                            tablewareResponse.data.forEachIndexed { i, tw ->
                                Log.d(TAG, "  tableware[$i]: id=${tw.id}, name=${tw.name}, price_g=${tw.priceG}, price_t=${tw.priceT}")
                            }
                            tableware = tablewareResponse.data
                            selectedTablewareIds = savedTablewareSelections[savedKey]?.toSet() ?: emptySet()
                        }
                        .onFailure { e -> Log.e(TAG, "loadMenuItems tableware response FAILED: ${e.message}", e) }
                }
                .onFailure { error ->
                    val apiErr = error as? com.catering.asparagus.data.remote.ApiException
                    Log.e(TAG, "loadMenuItems response FAILED: HTTP ${apiErr?.status?.value ?: "?"}, message=${error.message}", error)
                    apiErr?.errorBody?.let { body ->
                        Log.e(TAG, "  errorBody: message=${body.message}, errors=${body.errors}, error=${body.error}")
                    }
                    menuSections = emptyList()
                    tableware = emptyList()
                    selectedTablewareIds = emptySet()
                    errorMessage = error.message
                }
            isMenuLoading = false
        }
    }

    fun toggleTableware(tablewareId: Int) {
        selectedTablewareIds = if (tablewareId in selectedTablewareIds) {
            selectedTablewareIds - tablewareId
        } else {
            selectedTablewareIds + tablewareId
        }
    }

    /** Select a dish within a dish type section (for choices) */
    fun selectDish(dishTypeId: Int, menuItemId: Int) {
        menuSections = menuSections.map { section ->
            if (section.dishType.id == dishTypeId) {
                section.copy(selectedItemId = menuItemId)
            } else {
                section
            }
        }
    }

    /** Get measure name by id */
    fun getMeasureName(measuresId: Int): String {
        return dishMeasures.find { it.id == measuresId }?.name ?: ""
    }

    /**
     * Saves current selection for (date, eating) and navigates to next:
     * next meal tab if available, otherwise next day (first tab).
     */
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

    val userName: String
        get() = userProfile?.name.orEmpty()

    val fullName: String
        get() = userProfile?.let { "${it.name} ${it.surname}" }.orEmpty()
}
