package com.catering.asparagus.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.domain.models.Eater
import com.catering.asparagus.domain.models.UserProfile
import com.catering.asparagus.domain.usecases.GetEatersListUseCase
import com.catering.asparagus.domain.usecases.GetProfileUseCase
import com.catering.asparagus.domain.usecases.GetSchoolInfoUseCase
import com.catering.asparagus.domain.repository.AsparagusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

@HiltViewModel
class MenuViewModel @Inject constructor(
    private val asparagusRepository: AsparagusRepository,
    private val getProfileUseCase: GetProfileUseCase,
    private val getEatersListUseCase: GetEatersListUseCase,
    private val getSchoolInfoUseCase: GetSchoolInfoUseCase
) : ViewModel() {

    var userProfile by mutableStateOf<UserProfile?>(null)
    var balance by mutableStateOf(250.0)
    var eaters by mutableStateOf<List<Eater>>(emptyList())
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var orderPolicy by mutableStateOf<String?>(null)
    var schoolName by mutableStateOf("")

    var selectedDate by mutableStateOf(LocalDate.now())
    var selectedMealType by mutableStateOf("Сніданок")

    val availableDates: List<LocalDate> = run {
        val today = LocalDate.now()
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        (0..4).map { monday.plusDays(it.toLong()) }
    }

    val mealTypes = listOf("Сніданок", "Обід", "Вечеря")

    val isAdmin: Boolean
        get() = asparagusRepository.sessionFlow.value.orderPolicy == "admin"

    val isParent: Boolean
        get() = asparagusRepository.sessionFlow.value.orderPolicy == "parent"

    fun loadAll() {
        viewModelScope.launch {
            if (isLoading) return@launch
            isLoading = true
            errorMessage = null
            
            // Fetch school info if not already present
            if (asparagusRepository.sessionFlow.value.orderPolicy == null) {
                getSchoolInfoUseCase()
            }
            
            orderPolicy = asparagusRepository.sessionFlow.value.orderPolicy
            schoolName = asparagusRepository.sessionFlow.value.schoolName.orEmpty()

            getProfileUseCase()
                .onSuccess { response ->
                    userProfile = response.data
                    
                    if (isParent) {
                        getEatersListUseCase()
                            .onSuccess { eatersResponse ->
                                eaters = eatersResponse.data
                            }
                            .onFailure { error -> errorMessage = error.message }
                    } else {
                        eaters = emptyList()
                    }
                }
                .onFailure { error ->
                    errorMessage = error.message
                }
            
            isLoading = false
        }
    }

    val userName: String
        get() = userProfile?.name.orEmpty()

    val fullName: String
        get() = userProfile?.let { "${it.name} ${it.surname}" }.orEmpty()
}
