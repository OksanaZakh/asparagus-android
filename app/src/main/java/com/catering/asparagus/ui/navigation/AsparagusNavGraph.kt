package com.catering.asparagus.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.catering.asparagus.domain.repository.SessionState
import com.catering.asparagus.ui.screens.auth.EmailVerificationScreen
import com.catering.asparagus.ui.screens.auth.ForgotPasswordScreen
import com.catering.asparagus.ui.screens.auth.LoginScreen
import com.catering.asparagus.ui.screens.auth.RegistrationScreen
import com.catering.asparagus.ui.screens.home.HomeScreen
import com.catering.asparagus.ui.screens.onboarding.ChildOnboardingScreen
import com.catering.asparagus.ui.viewmodel.AuthViewModel

@Composable
fun AsparagusNavGraph(
    navController: NavHostController,
    sessionState: SessionState
) {
    // Centralized navigation helper based on session state
    val navigateBasedOnSession = { state: SessionState ->
        val destination = when {
            !state.isAuthenticated -> Routes.Login
            state.orderPolicy == "parent" && state.needsChildOnboarding == true -> Routes.Onboarding
            else -> Routes.Home
        }
        val currentDestination = navController.currentDestination?.route
        
        // Don't navigate if user is in the middle of auth flow (Register, Verify, Forgot)
        val isInAuthFlow = currentDestination == Routes.Register || 
                           currentDestination == Routes.Verify || 
                           currentDestination == Routes.Forgot
        
        // Only navigate if we're not already on the target destination and not in auth flow
        if (!isInAuthFlow && currentDestination != destination) {
            navController.navigate(destination) {
                // Clear the whole stack
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
            }
        }
    }

    // Navigate programmatically when sessionState changes
    // Only navigate when authentication status changes significantly
    LaunchedEffect(sessionState.isAuthenticated, sessionState.orderPolicy, sessionState.needsChildOnboarding) {
        navigateBasedOnSession(sessionState)
    }

    NavHost(navController = navController, startDestination = Routes.Login) {
        composable(Routes.Login) {
            val viewModel: AuthViewModel = hiltViewModel()
            LoginScreen(
                viewModel = viewModel,
                onRegister = { navController.navigate(Routes.Register) },
                onForgotPassword = { navController.navigate(Routes.Forgot) },
                onLoggedIn = {
                    // Use centralized navigation logic based on current sessionState
                    navigateBasedOnSession(sessionState)
                }
            )
        }
        composable(Routes.Register) {
            val viewModel: AuthViewModel = hiltViewModel()
            RegistrationScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onVerify = { navController.navigate(Routes.Verify) }
            )
        }
        composable(Routes.Verify) {
            val viewModel: AuthViewModel = hiltViewModel()
            EmailVerificationScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onSuccess = {
                    navController.navigate(Routes.Login) {
                        popUpTo(Routes.Login) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.Forgot) {
            ForgotPasswordScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.Onboarding) {
            ChildOnboardingScreen(
                onFinish = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Onboarding) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.Home) {
            HomeScreen()
        }
    }
}
