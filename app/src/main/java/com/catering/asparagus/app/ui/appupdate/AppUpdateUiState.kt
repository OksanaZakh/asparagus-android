package com.catering.asparagus.app.ui.appupdate

sealed interface AppUpdateUiState {
    data object UpToDate : AppUpdateUiState
    data class ForceRequired(val requiredVersion: String) : AppUpdateUiState
}
