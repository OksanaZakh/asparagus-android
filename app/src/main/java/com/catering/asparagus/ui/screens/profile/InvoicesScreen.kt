package com.catering.asparagus.ui.screens.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.catering.asparagus.R

@Composable
fun InvoicesScreen(onBack: () -> Unit) {
    val documents = listOf(
        DocumentItem("#INV-001", "12 Jan 2026"),
        DocumentItem("#INV-002", "19 Jan 2026"),
        DocumentItem("#INV-003", "26 Jan 2026")
    )
    
    DocumentListScreen(
        title = stringResource(R.string.profile_invoices),
        documents = documents,
        onBack = onBack
    )
}
