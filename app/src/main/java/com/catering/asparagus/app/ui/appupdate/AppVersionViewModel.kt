package com.catering.asparagus.app.ui.appupdate

import androidx.lifecycle.ViewModel
import com.catering.asparagus.app.lifecycle.AppVersionChecker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class AppVersionViewModel @Inject constructor(
    checker: AppVersionChecker
) : ViewModel() {
    val uiState: StateFlow<AppUpdateUiState> = checker.status
}
