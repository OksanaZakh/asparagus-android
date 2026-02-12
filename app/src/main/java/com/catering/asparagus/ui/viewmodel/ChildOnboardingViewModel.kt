package com.catering.asparagus.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.domain.models.EaterGroup
import com.catering.asparagus.domain.models.CreateEaterRequest
import com.catering.asparagus.domain.usecases.CreateEaterUseCase
import com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase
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
    var errorMessage by mutableStateOf<String?>(null)
    var showSuccessPrompt by mutableStateOf(false)

    var nameError by mutableStateOf<String?>(null)
    var surnameError by mutableStateOf<String?>(null)
    var patronymicError by mutableStateOf<String?>(null)
    var groupError by mutableStateOf<String?>(null)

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
                    errorMessage = error.message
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
                }
                .onFailure { error ->
                    errorMessage = "Щось пішло не так! Будь ласка, спробуйте пізніше!"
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
        nameError = if (name.isBlank()) "Будь ласка, введіть ім'я" else null
    }

    fun validateSurname() {
        surnameError = if (surname.isBlank()) "Будь ласка, введіть прізвище" else null
    }

    fun validatePatronymic() {
        patronymicError = if (patronymic.isBlank()) "Будь ласка, введіть по-батькові" else null
    }

    fun validateGroup() {
        groupError = if (selectedGroupId == null) "Будь ласка, оберіть групу" else null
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
