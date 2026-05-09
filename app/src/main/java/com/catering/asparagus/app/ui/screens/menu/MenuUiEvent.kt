package com.catering.asparagus.app.ui.screens.menu

/** One-off UI events (snackbar, toast). Prefer over persisting the same message in [UiState] to avoid replay after rotation. */
sealed interface MenuUiEvent {
    data class ShowSnackbar(val message: String) : MenuUiEvent
}
