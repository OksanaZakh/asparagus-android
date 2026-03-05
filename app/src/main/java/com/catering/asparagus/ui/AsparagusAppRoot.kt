package com.catering.asparagus.ui

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.catering.asparagus.ui.navigation.AsparagusNavGraph
import com.catering.asparagus.ui.screens.splash.SessionViewModel

@Composable
fun AsparagusAppRoot() {
    val navController = rememberNavController()
    val sessionViewModel: SessionViewModel = hiltViewModel()
    val sessionState by sessionViewModel.sessionState.collectAsState()

    Surface {
        AsparagusNavGraph(
            navController = navController,
            sessionState = sessionState
        )
    }
}
