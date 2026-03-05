package com.catering.asparagus.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.catering.asparagus.domain.models.EaterGroup
import com.catering.asparagus.domain.models.MenuType
import com.catering.asparagus.domain.models.UpdateEaterRequest
import com.catering.asparagus.domain.usecases.DeleteEaterUseCase
import com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase
import com.catering.asparagus.domain.usecases.GetEatersListUseCase
import com.catering.asparagus.domain.usecases.GetMenuTypesUseCase
import com.catering.asparagus.domain.usecases.UpdateEaterUseCase
import com.catering.asparagus.ui.navigation.EditChild
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val DEFAULT_MENU_TYPE_NAME = "Основне"

@HiltViewModel
class EditChildViewModel @Inject constructor(
    private val getEatersListUseCase: GetEatersListUseCase,
    private val getEaterGroupsUseCase: GetEaterGroupsUseCase,
    private val getMenuTypesUseCase: GetMenuTypesUseCase,
    private val updateEaterUseCase: UpdateEaterUseCase,
    private val deleteEaterUseCase: DeleteEaterUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val childId: Int = savedStateHandle.toRoute<EditChild>().childId

    var name by mutableStateOf("")
    var surname by mutableStateOf("")
    var patronymic by mutableStateOf("")
    var selectedGroupId by mutableStateOf<Int?>(null)
    /** Selected optional menu type id; null = use default (Основне). */
    var selectedMenuTypeId by mutableStateOf<Int?>(null)

    var groups by mutableStateOf<List<EaterGroup>>(emptyList())
    var menuTypes by mutableStateOf<List<MenuType>>(emptyList())
    val optionalMenuTypes: List<MenuType>
        get() = menuTypes.filter { it.name != DEFAULT_MENU_TYPE_NAME }
    val defaultMenuTypeId: Int?
        get() = menuTypes.find { it.name == DEFAULT_MENU_TYPE_NAME }?.id
    var isLoading by mutableStateOf(false)
    var isSubmitting by mutableStateOf(false)
    var isDeleting by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    // Validation states
    var nameError by mutableStateOf<String?>(null)
    var surnameError by mutableStateOf<String?>(null)
    var patronymicError by mutableStateOf<String?>(null)
    var groupError by mutableStateOf<String?>(null)

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            // Load groups
            getEaterGroupsUseCase()
                .onSuccess { response ->
                    groups = response.data.filter { it.staff == 0 }
                }
                .onFailure {
                    errorMessage = "Не вдалося завантажити групи"
                }

            getMenuTypesUseCase()
                .onSuccess { response -> menuTypes = response.data }
                .onFailure { }

            getEatersListUseCase()
                .onSuccess { response ->
                    val eater = response.data.find { it.id == childId }
                    if (eater != null) {
                        name = eater.name
                        surname = eater.surname
                        patronymic = eater.patronymic.orEmpty()
                        selectedGroupId = eater.eaterGroupId
                        val defaultId = menuTypes.find { it.name == DEFAULT_MENU_TYPE_NAME }?.id
                        selectedMenuTypeId = if (eater.menuTypesId == defaultId) null else eater.menuTypesId
                    } else {
                        errorMessage = "Дитину не знайдено"
                    }
                }
                .onFailure {
                    errorMessage = "Не вдалося завантажити дані дитини"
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
                .onFailure { errorMessage = it.message ?: "Не вдалося зберегти зміни" }
            isSubmitting = false
        }
    }

    fun deleteChild(onSuccess: () -> Unit) {
        viewModelScope.launch {
            isDeleting = true
            errorMessage = null
            deleteEaterUseCase(childId)
                .onSuccess { onSuccess() }
                .onFailure { errorMessage = it.message ?: "Не вдалося видалити дитину" }
            isDeleting = false
        }
    }

    fun validateName() {
        nameError = if (name.isBlank()) "Будь ласка, введіть ім'я" else null
    }

    fun validateSurname() {
        surnameError = if (surname.isBlank()) "Будь ласка, введіть прізвище" else null
    }

    fun validatePatronymic() {
        // По батькові не обов'язкове при редагуванні
        patronymicError = null
    }

    fun validateGroup() {
        groupError = if (selectedGroupId == null) "Будь ласка, оберіть групу" else null
    }

    fun validateAll(): Boolean {
        validateName()
        validateSurname()
        validatePatronymic()
        validateGroup()
        return nameError == null && surnameError == null && groupError == null
    }
}
