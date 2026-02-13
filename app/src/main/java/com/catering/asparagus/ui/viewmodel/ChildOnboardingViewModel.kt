package com.catering.asparagus.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.R
import com.catering.asparagus.domain.models.EaterGroup
import com.catering.asparagus.domain.models.CreateEaterRequest
import com.catering.asparagus.domain.usecases.CreateEaterUseCase
import com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase
import com.catering.asparagus.ui.util.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChildOnboardingViewModel @Inject constructor(
    private val getEaterGroupsUseCase: GetEaterGroupsUseCase,
    private val createEaterUseCase: CreateEaterUseCase
) : ViewModel() {

    var name by mutableStateOf("")
    var surname by mutableStateOf("")
    var patronymic by mutableStateOf("")
    var selectedGroupId by mutableStateOf<Int?>(null)
    var bgl by mutableStateOf(false)
    var vegan by mutableStateOf(false)

    var groups by mutableStateOf<List<EaterGroup>>(emptyList())
    var isLoading by mutableStateOf(false)
    var isSubmitting by mutableStateOf(false)
    var errorMessage by mutableStateOf<UiText?>(null)
    var showSuccessPrompt by mutableStateOf(false)

    var nameError by mutableStateOf<UiText?>(null)
    var surnameError by mutableStateOf<UiText?>(null)
    var patronymicError by mutableStateOf<UiText?>(null)
    var groupError by mutableStateOf<UiText?>(null)

    fun loadGroups() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            
            getEaterGroupsUseCase()
                .onSuccess { response ->
                    val availableGroups = response.data.filter { it.staff == 0 }
                    groups = availableGroups
                    if (selectedGroupId == null) {
                        selectedGroupId = availableGroups.firstOrNull()?.id
                    }
                }
                .onFailure { error ->
                    errorMessage = UiText.DynamicString(error.message ?: "")
                }
            
            isLoading = false
        }
    }

    fun createEater() {
        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null
            validateAll()
            
            if (hasValidationErrors || selectedGroupId == null) {
                isSubmitting = false
                return@launch
            }

            val request = CreateEaterRequest(
                name = name,
                surname = surname,
                patronymic = patronymic,
                eaterGroupId = selectedGroupId ?: 0,
                menuTypesId = if (bgl) 1 else 0
            )
            
            createEaterUseCase(request)
                .onSuccess {
                    showSuccessPrompt = true
                    // Do NOT reset form here. Wait for user decision.
                }
                .onFailure { error ->
                    errorMessage = UiText.StringResource(R.string.onboarding_error_message)
                }
            
            isSubmitting = false
        }
    }

    fun resetForm() {
        name = ""
        surname = ""
        patronymic = ""
        bgl = false
        vegan = false
        nameError = null
        surnameError = null
        patronymicError = null
        groupError = null
    }

    fun onBglChange(value: Boolean) {
        bgl = value
    }

    fun onVeganChange(value: Boolean) {
        vegan = value
    }

    fun validateName() {
        nameError = if (name.isBlank()) UiText.StringResource(R.string.onboarding_enter_name_error) else null
    }

    fun validateSurname() {
        surnameError = if (surname.isBlank()) UiText.StringResource(R.string.onboarding_enter_surname_error) else null
    }

    fun validatePatronymic() {
        // Patronymic is optional in some contexts but here it seems required based on previous code
        // Previous code: patronymicError = if (patronymic.isBlank()) "Будь ласка, введіть по-батькові" else null
        patronymicError = if (patronymic.isBlank()) UiText.StringResource(R.string.onboarding_enter_patronymic_error) else null
    }

    fun validateGroup() {
        groupError = if (selectedGroupId == null) UiText.StringResource(R.string.onboarding_select_group_error) else null
    }

    fun validateAll() {
        validateName()
        validateSurname()
        validatePatronymic()
        validateGroup()
    }

    val hasValidationErrors: Boolean
        get() = nameError != null || surnameError != null || patronymicError != null || groupError != null
}
