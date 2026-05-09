package com.catering.asparagus.app.ui.screens.profile

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.catering.asparagus.app.R
import com.catering.asparagus.app.domain.models.EaterGroup
import com.catering.asparagus.app.domain.models.MenuType
import com.catering.asparagus.app.domain.models.UpdateEaterRequest
import com.catering.asparagus.app.domain.models.isInstitutionStaffEater
import com.catering.asparagus.app.domain.usecases.DeleteEaterUseCase
import com.catering.asparagus.app.domain.usecases.GetEaterGroupsUseCase
import com.catering.asparagus.app.domain.usecases.GetEatersListUseCase
import com.catering.asparagus.app.domain.usecases.GetMenuTypesUseCase
import com.catering.asparagus.app.domain.usecases.UpdateEaterUseCase
import com.catering.asparagus.app.ui.navigation.EditChild
import com.catering.asparagus.app.ui.util.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditChildViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getEatersListUseCase: GetEatersListUseCase,
    private val getEaterGroupsUseCase: GetEaterGroupsUseCase,
    private val getMenuTypesUseCase: GetMenuTypesUseCase,
    private val updateEaterUseCase: UpdateEaterUseCase,
    private val deleteEaterUseCase: DeleteEaterUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val childId: Int = savedStateHandle.toRoute<EditChild>().childId

    private val defaultMenuTypeName: String
        get() = context.getString(R.string.edit_child_default_menu_type_name)

    var name by mutableStateOf("")
    var surname by mutableStateOf("")
    var patronymic by mutableStateOf("")
    var selectedGroupId by mutableStateOf<Int?>(null)

    var selectedMenuTypeId by mutableStateOf<Int?>(null)

    var groups by mutableStateOf<List<EaterGroup>>(emptyList())
    var menuTypes by mutableStateOf<List<MenuType>>(emptyList())
    val optionalMenuTypes: List<MenuType>
        get() = menuTypes.filter { it.name != defaultMenuTypeName }
    val defaultMenuTypeId: Int?
        get() = menuTypes.find { it.name == defaultMenuTypeName }?.id
    var isLoading by mutableStateOf(false)
    var isSubmitting by mutableStateOf(false)
    var isDeleting by mutableStateOf(false)
    var isStaffEater by mutableStateOf(false)
    var errorMessage by mutableStateOf<UiText?>(null)

    // Validation states
    var nameError by mutableStateOf<UiText?>(null)
    var surnameError by mutableStateOf<UiText?>(null)
    var patronymicError by mutableStateOf<UiText?>(null)
    var groupError by mutableStateOf<UiText?>(null)

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            var allEaterGroups: List<EaterGroup> = emptyList()
            getEaterGroupsUseCase()
                .onSuccess { response ->
                    allEaterGroups = response.data
                    groups = response.data.filter { it.staff == 0 }
                }
                .onFailure {
                    errorMessage = UiText.StringResource(R.string.edit_child_error_load_groups)
                }

            getMenuTypesUseCase()
                .onSuccess { response -> menuTypes = response.data }
                .onFailure { }

            getEatersListUseCase()
                .onSuccess { response ->
                    val eater = response.data.find { it.id == childId }
                    if (eater != null) {
                        isStaffEater = eater.isInstitutionStaffEater(allEaterGroups)
                        name = eater.name
                        surname = eater.surname
                        patronymic = eater.patronymic
                        selectedGroupId = eater.eaterGroupId
                        val defaultId = menuTypes.find { it.name == defaultMenuTypeName }?.id
                        selectedMenuTypeId = if (eater.menuTypesId == defaultId) null else eater.menuTypesId
                    } else {
                        errorMessage = UiText.StringResource(R.string.edit_child_error_child_not_found)
                    }
                }
                .onFailure {
                    errorMessage = UiText.StringResource(R.string.edit_child_error_load_data)
                }

            isLoading = false
        }
    }

    fun onOptionalMenuTypeClick(typeId: Int) {
        selectedMenuTypeId = if (selectedMenuTypeId == typeId) null else typeId
    }

    fun saveChild(onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (!validateAll()) return@launch
            isSubmitting = true
            errorMessage = null
            val groupId = selectedGroupId ?: return@launch.also { isSubmitting = false }
            val menuTypesId = selectedMenuTypeId ?: defaultMenuTypeId ?: 1
            val request = UpdateEaterRequest(
                name = name.trim(),
                surname = surname.trim(),
                patronymic = patronymic.trim(),
                eaterGroupId = groupId,
                menuTypesId = menuTypesId
            )
            updateEaterUseCase(childId, request)
                .onSuccess { onSuccess() }
                .onFailure {
                    errorMessage = it.message?.let { UiText.DynamicString(it) }
                        ?: UiText.StringResource(R.string.edit_child_error_save_failed)
                }
            isSubmitting = false
        }
    }

    fun deleteChild(onSuccess: () -> Unit) {
        if (isStaffEater) return
        viewModelScope.launch {
            isDeleting = true
            errorMessage = null
            deleteEaterUseCase(childId)
                .onSuccess { onSuccess() }
                .onFailure {
                    errorMessage = it.message?.let { UiText.DynamicString(it) }
                        ?: UiText.StringResource(R.string.edit_child_error_delete_failed)
                }
            isDeleting = false
        }
    }

    fun validateName() {
        nameError = if (name.isBlank()) UiText.StringResource(R.string.edit_child_enter_name_error) else null
    }

    fun validateSurname() {
        surnameError = if (surname.isBlank()) UiText.StringResource(R.string.edit_child_enter_surname_error) else null
    }

    fun validatePatronymic() {
        patronymicError = null
    }

    fun validateGroup() {
        if (isStaffEater) {
            groupError = null
            return
        }
        groupError = if (selectedGroupId == null) UiText.StringResource(R.string.edit_child_select_group_error) else null
    }

    fun validateAll(): Boolean {
        validateName()
        validateSurname()
        validatePatronymic()
        validateGroup()
        return nameError == null && surnameError == null && groupError == null
    }
}
