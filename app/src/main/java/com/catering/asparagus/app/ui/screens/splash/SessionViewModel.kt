package com.catering.asparagus.app.ui.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.domain.repository.AsparagusRepository
import com.catering.asparagus.app.domain.repository.SessionState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SessionViewModel @Inject constructor(
    asparagusRepository: AsparagusRepository
) : ViewModel() {
    val sessionState: StateFlow<SessionState> = asparagusRepository.sessionFlow
        .stateIn(viewModelScope, SharingStarted.Companion.WhileSubscribed(5_000), SessionState())
}