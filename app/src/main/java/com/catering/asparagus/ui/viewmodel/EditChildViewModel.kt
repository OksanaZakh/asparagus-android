package com.catering.asparagus.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.catering.asparagus.domain.models.EaterGroup
import com.catering.asparagus.domain.models.UpdateEaterRequest
import com.catering.asparagus.domain.usecases.DeleteEaterUseCase
import com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase
import com.catering.asparagus.domain.usecases.GetEatersListUseCase
import com.catering.asparagus.domain.usecases.UpdateEaterUseCase
import com.catering.asparagus.ui.navigation.EditChild
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditChildViewModel @Inject constructor(
    private val getEatersListUseCase: GetEatersListUseCase,
    private val getEaterGroupsUseCase: GetEaterGroupsUseCase,
    private val updateEaterUseCase: UpdateEaterUseCase,
    private val deleteEaterUseCase: DeleteEaterUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val childId: Int = savedStateHandle.toRoute<EditChild>().childId

    var name by mutableStateOf("")
    var surname by mutableStateOf("")
    var patronymic by mutableStateOf("")
    var selectedGroupId by mutableStateOf<Int?>(null)
    var bgl by mutableStateOf(false)
    var vegan by mutableStateOf(false)

    var groups by mutableStateOf<List<EaterGroup>>(emptyList())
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

            // Load eater details
            getEatersListUseCase()
                .onSuccess { response ->
                    val eater = response.data.find { it.id == childId }
                    if (eater != null) {
                        name = eater.name
                        surname = eater.surname
                        patronymic = eater.patronymic.orEmpty()
                        selectedGroupId = eater.eaterGroupId
                        bgl = eater.menuTypesId == 1
                        vegan = eater.menuTypesId == 2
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

    fun saveChild(onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (!validateAll()) return@launch
            isSubmitting = true
            errorMessage = null
            val groupId = selectedGroupId ?: return@launch.also { isSubmitting = false }
            val menuTypesId = when {
                vegan -> 2
                bgl -> 1
                else -> 0
            }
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
        patronymicError = if (patronymic.isBlank()) "Будь ласка, введіть по-батькові" else null
    }

    fun validateGroup() {
        groupError = if (selectedGroupId == null) "Будь ласка, оберіть групу" else null
    }

    fun validateAll(): Boolean {
        validateName()
        validateSurname()
        validatePatronymic()
        validateGroup()
        return nameError == null && surnameError == null && patronymicError == null && groupError == null
    }
}
