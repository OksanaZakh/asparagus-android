package com.catering.asparagus.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
    val startDestination = remember { mutableStateOf(Routes.Login) }

    LaunchedEffect(sessionState) {
        startDestination.value = when {
            !sessionState.isAuthenticated -> Routes.Login
            sessionState.orderPolicy == "parent" && sessionState.needsChildOnboarding == true -> Routes.Onboarding
            else -> Routes.Home
        }
    }

    NavHost(navController = navController, startDestination = startDestination.value) {
        composable(Routes.Login) {
            val viewModel: AuthViewModel = hiltViewModel()
            LoginScreen(
                viewModel = viewModel,
                onRegister = { navController.navigate(Routes.Register) },
                onForgotPassword = { navController.navigate(Routes.Forgot) },
                onLoggedIn = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Login) { inclusive = true }
                    }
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
