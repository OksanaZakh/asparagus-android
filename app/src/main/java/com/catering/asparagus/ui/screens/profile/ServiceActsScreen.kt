package com.catering.asparagus.ui.screens.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.catering.asparagus.R

@Composable
fun ServiceActsScreen(onBack: () -> Unit) {
    val documents = listOf(
        DocumentItem("#ACT-001", "15 Jan 2026"),
        DocumentItem("#ACT-002", "22 Jan 2026"),
        DocumentItem("#ACT-003", "29 Jan 2026")
    )
    
    DocumentListScreen(
        title = stringResource(R.string.profile_acts),
        documents = documents,
        onBack = onBack
    )
}
