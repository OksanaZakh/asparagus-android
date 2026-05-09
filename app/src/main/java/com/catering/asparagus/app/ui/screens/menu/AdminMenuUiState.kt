package com.catering.asparagus.app.ui.screens.menu

import com.catering.asparagus.app.domain.models.DishGroup
import com.catering.asparagus.app.domain.models.DishMeasure
import com.catering.asparagus.app.domain.models.DishType
import com.catering.asparagus.app.domain.models.MenuParentsAgeGroup
import com.catering.asparagus.app.domain.models.MenuSchoolAdminData
import com.catering.asparagus.app.domain.models.MenuType
import com.catering.asparagus.app.domain.models.TablewareItem
import com.catering.asparagus.app.domain.models.UserProfile
import java.time.LocalDate
import java.time.LocalDateTime

/** UI state for the school admin menu flow (age / menu type wizard + meal grid). */
data class AdminMenuUiState(
    val userProfile: UserProfile? = null,
    val isLoading: Boolean = false,
    val schoolName: String = "",
    val selectedDate: LocalDate? = null,
    val selectedDishGroup: DishGroup? = null,
    val activeDates: List<LocalDate> = emptyList(),
    val displayDates: List<LocalDate> = emptyList(),
    val dishGroups: List<DishGroup> = emptyList(),
    /** Age groups that have at least one populated (menu_type, age_group) pair in [adminMenuData] days. */
    val adminSetupAgeGroups: List<MenuParentsAgeGroup> = emptyList(),
    /** Pairs present in loaded week payload (excludes catalog-only metadata). */
    val populatedAdminMenuPairs: Set<Pair<Int, Int>> = emptySet(),
    val menuTypes: List<MenuType> = emptyList(),
    val dishTypes: List<DishType> = emptyList(),
    val dishMeasures: List<DishMeasure> = emptyList(),
    val menuSections: List<DishTypeSection> = emptyList(),
    val isMenuLoading: Boolean = false,
    val tableware: List<TablewareItem> = emptyList(),
    val selectedTablewareIds: Set<Int> = emptySet(),
    val adminItemQuantities: Map<Int, Int> = emptyMap(),
    val adminMenuData: MenuSchoolAdminData? = null,
    val selectedAdminMenuTypeId: Int? = null,
    val selectedAdminAgeGroupId: Int? = null,
    val adminSetupPhase: AdminMenuSetupPhase = AdminMenuSetupPhase.READY,
    val currentEatingDeadline: LocalDateTime? = null,
    val isCurrentEatingOrdered: Boolean = false,
    val orderedEatingIds: Set<Int> = emptySet(),
    val adminAgeGroupPriceKopiykas: Int = 0,
    val isAdminEditingPendingOrder: Boolean = false
)
