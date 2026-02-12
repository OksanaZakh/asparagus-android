package com.catering.asparagus.ui.screens.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.catering.asparagus.R
import com.catering.asparagus.ui.theme.AsparagusTheme

@Composable
fun ManagementScreen(padding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentAlignment = Alignment.Center
    ) {
        Text(stringResource(R.string.management_coming_soon))
    }
}

@Preview(showBackground = true)
@Composable
fun ManagementScreenPreview() {
    AsparagusTheme {
        ManagementScreen(PaddingValues(0.dp))
    }
}
