package com.catering.asparagus.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.domain.models.StatOrdersData
import com.catering.asparagus.app.domain.usecases.GetStatOrdersUseCase
import com.catering.asparagus.app.ui.util.UiText
import com.catering.asparagus.app.ui.util.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ManagementPeriodPreset {
    PreviousWeek,
    Month,
    Quarter,
    Year,
    Custom
}

data class ManagementUiState(
    val isLoading: Boolean = false,
    val errorMessage: UiText? = null,
    val startDate: LocalDate = LocalDate.now().minusWeeks(1),
    val endDate: LocalDate = LocalDate.now(),
    val selectedAgeGroupId: Int? = null,
    val selectedMenuTypeId: Int? = null,
    val periodPreset: ManagementPeriodPreset = ManagementPeriodPreset.PreviousWeek,
    val statsData: StatOrdersData? = null,
    val showChart: Boolean = false,
    val expandedEatingIds: Set<Int> = emptySet()
)

@HiltViewModel
class ManagementViewModel @Inject constructor(
    private val getStatOrdersUseCase: GetStatOrdersUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManagementUiState())
    val uiState: StateFlow<ManagementUiState> = _uiState.asStateFlow()

    init {
        loadStats()
    }

    fun onRefresh() = loadStats()

    fun onToggleChart() {
        _uiState.value = _uiState.value.copy(showChart = !_uiState.value.showChart)
    }

    fun onAgeGroupSelected(ageGroupId: Int?) {
        _uiState.value = _uiState.value.copy(selectedAgeGroupId = ageGroupId)
    }

    fun onMenuTypeSelected(menuTypeId: Int?) {
        _uiState.value = _uiState.value.copy(selectedMenuTypeId = menuTypeId)
    }

    fun onToggleEating(eatingId: Int) {
        val current = _uiState.value.expandedEatingIds
        _uiState.value = _uiState.value.copy(
            expandedEatingIds = if (current.contains(eatingId)) {
                current - eatingId
            } else {
                current + eatingId
            }
        )
    }

    fun onPresetSelected(preset: ManagementPeriodPreset) {
        val now = LocalDate.now()
        val (startDate, endDate) = when (preset) {
            ManagementPeriodPreset.PreviousWeek -> now.minusWeeks(1) to now
            ManagementPeriodPreset.Month -> now.withDayOfMonth(1) to now
            ManagementPeriodPreset.Quarter -> {
                val quarterStartMonth = ((now.monthValue - 1) / 3) * 3 + 1
                now.withMonth(quarterStartMonth).withDayOfMonth(1) to now
            }
            ManagementPeriodPreset.Year -> now.withDayOfYear(1) to now
            ManagementPeriodPreset.Custom -> _uiState.value.startDate to _uiState.value.endDate
        }

        _uiState.value = _uiState.value.copy(
            periodPreset = preset,
            startDate = startDate,
            endDate = endDate
        )
        loadStats()
    }

    fun onDateRangeSelected(startDate: LocalDate, endDate: LocalDate) {
        val normalizedRange = if (startDate <= endDate) {
            startDate to endDate
        } else {
            endDate to startDate
        }
        _uiState.value = _uiState.value.copy(
            startDate = normalizedRange.first,
            endDate = normalizedRange.second,
            periodPreset = ManagementPeriodPreset.Custom
        )
        loadStats()
    }

    private fun loadStats() {
        viewModelScope.launch {
            val state = _uiState.value
            _uiState.value = state.copy(isLoading = true, errorMessage = null)
            getStatOrdersUseCase(
                startDate = state.startDate.toString(),
                endDate = state.endDate.toString()
            ).onSuccess { response ->
                val data = response.data
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    statsData = data,
                    expandedEatingIds = data?.eatings?.map { it.eatingId }?.toSet().orEmpty()
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = error.toUiText()
                )
            }
        }
    }
}
