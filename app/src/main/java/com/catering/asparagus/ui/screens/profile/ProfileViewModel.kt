package com.catering.asparagus.ui.screens.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.catering.asparagus.R
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.domain.models.Eater
import com.catering.asparagus.domain.models.EaterGroup
import com.catering.asparagus.domain.models.isInstitutionStaffEater
import com.catering.asparagus.domain.models.UserProfile
import com.catering.asparagus.domain.repository.AsparagusRepository
import com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase
import com.catering.asparagus.domain.usecases.GetEatersListUseCase
import com.catering.asparagus.domain.usecases.GetParentsBalanceUseCase
import com.catering.asparagus.domain.usecases.GetProfileUseCase
import com.catering.asparagus.domain.usecases.LogoutUseCase
import com.catering.asparagus.domain.usecases.UnregisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val asparagusRepository: AsparagusRepository,
    private val getProfileUseCase: GetProfileUseCase,
    private val getEatersListUseCase: GetEatersListUseCase,
    private val getEaterGroupsUseCase: GetEaterGroupsUseCase,
    private val getParentsBalanceUseCase: GetParentsBalanceUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val unregisterUseCase: UnregisterUseCase
) : ViewModel() {

    var userProfile by mutableStateOf<UserProfile?>(null)
    var balanceUah by mutableStateOf(0.0)
    var eaters by mutableStateOf<List<Eater>>(emptyList())
    var groups by mutableStateOf<List<EaterGroup>>(emptyList())
    var isLoading by mutableStateOf(false)
    var isLogoutLoading by mutableStateOf(false)
    var isUnregisterLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var unreadMessagesCount by mutableStateOf(2)

    val isAdmin: Boolean
        get() = asparagusRepository.sessionFlow.value.orderPolicy == "admin"

    val isInstitutionStaff: Boolean
        get() = eaters.any { it.isInstitutionStaffEater() }

    private val isParent: Boolean
        get() = asparagusRepository.sessionFlow.value.orderPolicy == "parent"

    val transactions: List<Transaction>
        get() = listOf(
            Transaction(
                titleResId = R.string.profile_balance_top_up,
                date = LocalDateTime.of(2026, 1, 21, 14, 46),
                amount = 500.0
            ),
            Transaction(
                titleResId = R.string.profile_order_payment,
                date = LocalDateTime.of(2026, 1, 24, 14, 46),
                amount = -120.0
            )
        )

    fun loadProfile() {
        viewModelScope.launch {
            if (isLoading) return@launch
            isLoading = true
            errorMessage = null

            getProfileUseCase()
                .onSuccess { response ->
                    userProfile = response.data

                    launch {
                        getEatersListUseCase()
                            .onSuccess { eatersResponse -> eaters = eatersResponse.data }
                            .onFailure { error -> errorMessage = error.message }
                    }
                    launch {
                        getEaterGroupsUseCase()
                            .onSuccess { groupsResponse -> groups = groupsResponse.data }
                            .onFailure { error -> errorMessage = error.message }
                    }
                    if (isParent) {
                        launch {
                            getParentsBalanceUseCase()
                                .onSuccess { response ->
                                    balanceUah = response.data.balance / 100.0
                                }
                        }
                    }
                }
                .onFailure { error ->
                    errorMessage = error.message
                }

            isLoading = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            if (isLogoutLoading) return@launch
            isLogoutLoading = true
            errorMessage = null
            logoutUseCase()
                .onFailure { error -> errorMessage = error.message }
            isLogoutLoading = false
        }
    }

    fun unregister() {
        viewModelScope.launch {
            if (isUnregisterLoading) return@launch
            isUnregisterLoading = true
            errorMessage = null
            unregisterUseCase()
                .onFailure { error -> errorMessage = error.message }
            isUnregisterLoading = false
        }
    }

    fun groupName(groupId: Int): String {
        return groups.firstOrNull { it.id == groupId }?.name.orEmpty()
    }
}

data class Transaction(
    @androidx.annotation.StringRes val titleResId: Int,
    val date: LocalDateTime,
    val amount: Double
)
