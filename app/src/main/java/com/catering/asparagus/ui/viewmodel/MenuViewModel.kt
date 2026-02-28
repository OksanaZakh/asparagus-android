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
import com.catering.asparagus.domain.models.UserProfile
import com.catering.asparagus.domain.usecases.GetDishGroupsUseCase
import com.catering.asparagus.domain.usecases.GetDishMeasuresUseCase
import com.catering.asparagus.domain.usecases.GetDishTypesUseCase
import com.catering.asparagus.domain.usecases.GetEatersListUseCase
import com.catering.asparagus.domain.usecases.GetMenuDatesUseCase
import com.catering.asparagus.domain.usecases.GetMenuItemsUseCase
import com.catering.asparagus.domain.usecases.GetMenuTypesUseCase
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
    private val getMenuItemsUseCase: GetMenuItemsUseCase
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

    private val dateParser = DateTimeFormatter.ISO_LOCAL_DATE // yyyy-MM-dd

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
     * Load menu items for the current date + eater + eating (dish group).
     * Called when any of these selections change.
     */
    /**
     * Resolve the eater ID for menu requests.
     * For parent: uses selectedEater.
     * For admin: uses selectedEater if available, otherwise falls back to profile user ID.
     */
    private fun resolveEaterId(): Int? {
        selectedEater?.let { return it.id }
        if (isAdmin) {
            userProfile?.let { return it.id }
        }
        return null
    }

    fun loadMenuItems() {

        val date = selectedDate ?: return
        val eaterId = resolveEaterId() ?: return
        val eating = selectedDishGroup ?: return

        viewModelScope.launch {
            isMenuLoading = true
            val dateStr = date.format(dateParser)

            getMenuItemsUseCase(dateStr, eaterId, eating.id)
                .onSuccess { response ->
                    val items = response.data

                    // Group by dish type
                    val grouped = items.groupBy { it.dishTypesId }
                    val dishTypesMap = dishTypes.associateBy { it.id }

                    menuSections = grouped.map { (typeId, typeItems) ->
                        val dishType = dishTypesMap[typeId]
                            ?: DishType(id = typeId, name = "Unknown($typeId)", ord = 0, required = 0)
                        DishTypeSection(
                            dishType = dishType,
                            items = typeItems,
                            selectedItemId = if (typeItems.size == 1) typeItems.first().id else null
                        )
                    }.sortedBy { it.dishType.ord }
                }
                .onFailure { error ->
                    menuSections = emptyList()
                    errorMessage = error.message
                }
            isMenuLoading = false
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

    val userName: String
        get() = userProfile?.name.orEmpty()

    val fullName: String
        get() = userProfile?.let { "${it.name} ${it.surname}" }.orEmpty()
}
