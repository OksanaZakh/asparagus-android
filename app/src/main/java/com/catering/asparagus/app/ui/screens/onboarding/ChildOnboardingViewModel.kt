package com.catering.asparagus.app.ui.screens.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.R
import com.catering.asparagus.app.domain.models.EaterGroup
import com.catering.asparagus.app.domain.models.MenuType
import com.catering.asparagus.app.domain.models.CreateEaterRequest
import com.catering.asparagus.app.domain.usecases.CreateEaterUseCase
import com.catering.asparagus.app.domain.usecases.GetEaterGroupsUseCase
import com.catering.asparagus.app.domain.usecases.GetEatersListUseCase
import com.catering.asparagus.app.domain.usecases.GetMenuTypesUseCase
import com.catering.asparagus.app.domain.usecases.RefreshChildOnboardingStatusUseCase
import com.catering.asparagus.app.ui.util.UiText
import com.catering.asparagus.app.ui.util.toUiText
import android.content.Context
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChildOnboardingViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getEaterGroupsUseCase: GetEaterGroupsUseCase,
    private val getMenuTypesUseCase: GetMenuTypesUseCase,
    private val getEatersListUseCase: GetEatersListUseCase,
    private val refreshChildOnboardingStatusUseCase: RefreshChildOnboardingStatusUseCase,
    private val createEaterUseCase: CreateEaterUseCase
) : ViewModel() {

    private val defaultMenuTypeName: String
        get() = context.getString(R.string.edit_child_default_menu_type_name)

    var name by mutableStateOf("")
    var surname by mutableStateOf("")
    var patronymic by mutableStateOf("")
    var selectedGroupId by mutableStateOf<Int?>(null)
    /** Selected optional menu type id; null = use default (Основне). Only one or none. */
    var selectedMenuTypeId by mutableStateOf<Int?>(null)

    var groups by mutableStateOf<List<EaterGroup>>(emptyList())
    /** All menu types from API. */
    var menuTypes by mutableStateOf<List<MenuType>>(emptyList())
    /** Menu types to show as checkboxes (all except default). */
    val optionalMenuTypes: List<MenuType>
        get() = menuTypes.filter { it.name != defaultMenuTypeName }
    /** Id of default type; used when no optional type is selected. */
    val defaultMenuTypeId: Int?
        get() = menuTypes.find { it.name == defaultMenuTypeName }?.id
    var isLoading by mutableStateOf(false)
    var isSubmitting by mutableStateOf(false)
    var errorMessage by mutableStateOf<UiText?>(null)
    var showSuccessPrompt by mutableStateOf(false)
    var existingChildrenCount by mutableStateOf(0)
    var shouldFinishOnboarding by mutableStateOf(false)

    var nameError by mutableStateOf<UiText?>(null)
    var surnameError by mutableStateOf<UiText?>(null)
    var patronymicError by mutableStateOf<UiText?>(null)
    var groupError by mutableStateOf<UiText?>(null)

    fun loadGroups(isMandatoryOnboarding: Boolean) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            if (isMandatoryOnboarding) {
                getEatersListUseCase()
                    .onSuccess { response ->
                        existingChildrenCount = response.data.size
                        if (response.data.isNotEmpty()) {
                            refreshChildOnboardingStatusUseCase()
                            shouldFinishOnboarding = true
                        }
                    }
            }

            getEaterGroupsUseCase()
                .onSuccess { response ->
                    val availableGroups = response.data.filter { it.staff == 0 }
                    groups = availableGroups
                    if (selectedGroupId == null) {
                        selectedGroupId = availableGroups.firstOrNull()?.id
                    }
                }
                .onFailure { error ->
                    errorMessage = error.toUiText()
                }

            getMenuTypesUseCase()
                .onSuccess { response ->
                    menuTypes = response.data
                }
                .onFailure { error ->
                    errorMessage = error.toUiText()
                }

            isLoading = false
        }
    }

    fun onContinueWithExistingChildren(onFinished: () -> Unit) {
        viewModelScope.launch {
            refreshChildOnboardingStatusUseCase()
            onFinished()
        }
    }

    fun finishMandatoryOnboarding(onFinished: () -> Unit) {
        viewModelScope.launch {
            refreshChildOnboardingStatusUseCase()
            onFinished()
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

            val menuTypeId = selectedMenuTypeId ?: defaultMenuTypeId ?: 1
            val request = CreateEaterRequest(
                name = name.trim(),
                surname = surname.trim(),
                patronymic = patronymic.trim(),
                eaterGroupId = selectedGroupId ?: 0,
                menuTypesId = menuTypeId
            )

            createEaterUseCase(request, updateSession = false)
                .onSuccess {
                    showSuccessPrompt = true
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
        selectedMenuTypeId = null
        nameError = null
        surnameError = null
        patronymicError = null
        groupError = null
    }

    /** Toggle optional menu type: if already selected, clear (Основне); otherwise select this one. */
    fun onOptionalMenuTypeClick(typeId: Int) {
        selectedMenuTypeId = if (selectedMenuTypeId == typeId) null else typeId
    }

    fun validateName() {
        nameError = if (name.isBlank()) UiText.StringResource(R.string.onboarding_enter_name_error) else null
    }

    fun validateSurname() {
        surnameError = if (surname.isBlank()) UiText.StringResource(R.string.onboarding_enter_surname_error) else null
    }

    fun validatePatronymic() {
        patronymicError = null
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
        get() = nameError != null || surnameError != null || groupError != null
}
