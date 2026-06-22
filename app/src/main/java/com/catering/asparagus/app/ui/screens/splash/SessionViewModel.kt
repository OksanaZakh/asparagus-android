package com.catering.asparagus.app.ui.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.domain.models.UserRole
import com.catering.asparagus.app.domain.repository.AsparagusRepository
import com.catering.asparagus.app.domain.repository.SessionState
import com.catering.asparagus.app.domain.usecases.GetProfileUseCase
import com.catering.asparagus.app.domain.usecases.GetSchoolInfoUseCase
import com.catering.asparagus.app.domain.usecases.RefreshChildOnboardingStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val asparagusRepository: AsparagusRepository,
    private val refreshChildOnboardingStatusUseCase: RefreshChildOnboardingStatusUseCase,
    private val getSchoolInfoUseCase: GetSchoolInfoUseCase,
    private val getProfileUseCase: GetProfileUseCase
) : ViewModel() {
    val sessionState: StateFlow<SessionState> = asparagusRepository.sessionFlow
        .stateIn(viewModelScope, SharingStarted.Companion.WhileSubscribed(5_000), SessionState())

    init {
        viewModelScope.launch {
            val state = asparagusRepository.sessionFlow
                .filter { it.isAuthenticated && it.role != null }
                .first()
            getSchoolInfoUseCase()
            getProfileUseCase()
            if (state.role == UserRole.parent) {
                refreshChildOnboardingStatusUseCase()
            }
        }
    }
}
