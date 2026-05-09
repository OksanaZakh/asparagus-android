package com.catering.asparagus.app.ui.screens.menu

import com.catering.asparagus.app.domain.models.DishGroup
import com.catering.asparagus.app.domain.models.DishMeasure
import com.catering.asparagus.app.domain.models.DishType
import com.catering.asparagus.app.domain.models.Eater
import com.catering.asparagus.app.domain.models.EaterGroup
import com.catering.asparagus.app.domain.models.MenuParentsData
import com.catering.asparagus.app.domain.models.MenuType
import com.catering.asparagus.app.domain.models.TablewareItem
import com.catering.asparagus.app.domain.models.UserProfile
import java.time.LocalDate
import java.time.LocalDateTime

/** UI state for the parent menu flow (child selection + meal ordering). */
data class ParentMenuUiState(
    val userProfile: UserProfile? = null,
    val balanceKopiykas: Long = 0L,
    val eaters: List<Eater> = emptyList(),
    val eaterGroups: List<EaterGroup> = emptyList(),
    val isLoading: Boolean = false,
    val schoolName: String = "",
    val selectedDate: LocalDate? = null,
    val selectedDishGroup: DishGroup? = null,
    val selectedEater: Eater? = null,
    val activeDates: List<LocalDate> = emptyList(),
    /** Horizontal date strip: derived from [activeDates] in the ViewModel. */
    val displayDates: List<LocalDate> = emptyList(),
    val dishGroups: List<DishGroup> = emptyList(),
    val menuTypes: List<MenuType> = emptyList(),
    val dishTypes: List<DishType> = emptyList(),
    val dishMeasures: List<DishMeasure> = emptyList(),
    val menuSections: List<DishTypeSection> = emptyList(),
    val isMenuLoading: Boolean = false,
    val isCancellingOrder: Boolean = false,
    val tableware: List<TablewareItem> = emptyList(),
    val selectedTablewareIds: Set<Int> = emptySet(),
    val parentsMenuData: MenuParentsData? = null,
    val currentEatingDeadline: LocalDateTime? = null,
    val isCurrentEatingOrdered: Boolean = false,
    val orderedEatingIds: Set<Int> = emptySet()
)
