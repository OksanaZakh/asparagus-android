package com.catering.asparagus.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.R
import com.catering.asparagus.app.domain.models.DishGroup
import com.catering.asparagus.app.domain.models.ParentAllOrdersData
import com.catering.asparagus.app.domain.usecases.GetDishGroupsUseCase
import com.catering.asparagus.app.domain.usecases.GetParentAllOrdersUseCase
import com.catering.asparagus.app.ui.util.UiText
import com.catering.asparagus.app.ui.util.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ParentManagementUiState(
    val isLoading: Boolean = false,
    val errorMessage: UiText? = null,
    val selectedDate: LocalDate = LocalDate.now(),
    val dishGroups: List<DishGroup> = emptyList(),
    val selectedEatingId: Int? = null,
    val selectedEaterGroupId: Int? = null,
    val ordersData: ParentAllOrdersData? = null,
    val content: ParentManagementContent? = null,
    val expandedGroupIds: Set<Int> = emptySet(),
    val eaterGroupFilterOptions: List<Pair<Int, String>> = emptyList()
)

@HiltViewModel
class ParentManagementViewModel @Inject constructor(
    private val getParentAllOrdersUseCase: GetParentAllOrdersUseCase,
    private val getDishGroupsUseCase: GetDishGroupsUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(ParentManagementUiState())
    val uiState: StateFlow<ParentManagementUiState> = _uiState.asStateFlow()

    init {
        loadDishGroups()
    }

    fun onRefresh() {
        val eatingId = _uiState.value.selectedEatingId ?: return
        loadOrders(_uiState.value.selectedDate, eatingId)
    }

    fun onDateSelected(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date) }
        val eatingId = _uiState.value.selectedEatingId ?: return
        loadOrders(date, eatingId)
    }

    fun onEatingSelected(eatingId: Int) {
        if (_uiState.value.selectedEatingId == eatingId) return
        _uiState.update { it.copy(selectedEatingId = eatingId) }
        loadOrders(_uiState.value.selectedDate, eatingId)
    }

    fun onEaterGroupSelected(groupId: Int?) {
        _uiState.update { state ->
            val content = state.ordersData?.let { data ->
                buildContent(data, groupId)
            }
            state.copy(
                selectedEaterGroupId = groupId,
                content = content
            )
        }
    }

    fun onToggleGroup(groupId: Int) {
        val current = _uiState.value.expandedGroupIds
        _uiState.update {
            it.copy(
                expandedGroupIds = if (current.contains(groupId)) {
                    current - groupId
                } else {
                    current + groupId
                }
            )
        }
    }

    private fun loadDishGroups() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            getDishGroupsUseCase()
                .onSuccess { response ->
                    val groups = response.data.sortedBy { it.ord }
                    val firstEatingId = groups.firstOrNull()?.id
                    _uiState.update {
                        it.copy(
                            dishGroups = groups,
                            selectedEatingId = firstEatingId
                        )
                    }
                    if (firstEatingId != null) {
                        loadOrders(_uiState.value.selectedDate, firstEatingId)
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.toUiText())
                    }
                }
        }
    }

    private fun loadOrders(date: LocalDate, eatingId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            getParentAllOrdersUseCase(date.toString(), eatingId)
                .onSuccess { response ->
                    val data = response.data ?: return@onSuccess
                    val filterOptions = data.eaterGroups.map { it.id to it.name }
                    val content = buildContent(data, _uiState.value.selectedEaterGroupId)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            ordersData = data,
                            eaterGroupFilterOptions = filterOptions,
                            content = content,
                            expandedGroupIds = content.eaterGroups.map { section -> section.groupId }.toSet()
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.toUiText())
                    }
                }
        }
    }

    private fun buildContent(
        data: ParentAllOrdersData,
        selectedEaterGroupId: Int?
    ): ParentManagementContent = buildParentManagementContent(
        data = data,
        selectedEaterGroupId = selectedEaterGroupId,
        tablewareGroupName = context.getString(R.string.parent_management_tableware_group),
        dishFallbackName = context.getString(R.string.parent_management_dish_fallback),
        groupFallbackName = { groupId ->
            context.getString(R.string.parent_management_group_fallback, groupId)
        }
    )
}
