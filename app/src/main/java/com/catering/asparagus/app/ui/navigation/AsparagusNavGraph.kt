package com.catering.asparagus.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavDestination.Companion.hasRoute
import kotlinx.coroutines.delay
import androidx.navigation.toRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.catering.asparagus.app.domain.models.UserRole
import com.catering.asparagus.app.domain.repository.SessionState
import com.catering.asparagus.app.ui.screens.auth.EmailVerificationScreen
import com.catering.asparagus.app.ui.screens.auth.ForgotPasswordScreen
import com.catering.asparagus.app.ui.screens.auth.LoginScreen
import com.catering.asparagus.app.ui.screens.auth.RegistrationScreen
import com.catering.asparagus.app.ui.screens.auth.ResetPasswordScreen
import com.catering.asparagus.app.ui.screens.home.HomeScreen
import com.catering.asparagus.app.ui.screens.onboarding.ChildOnboardingScreen
import com.catering.asparagus.app.ui.screens.splash.SplashScreen
import com.catering.asparagus.app.ui.screens.profile.InvoicesScreen
import com.catering.asparagus.app.ui.screens.profile.MenuDocumentsScreen
import com.catering.asparagus.app.ui.screens.profile.ServiceActsScreen
import com.catering.asparagus.app.ui.screens.profile.TransactionHistoryScreen

import com.catering.asparagus.app.ui.screens.profile.ChangePasswordScreen
import com.catering.asparagus.app.ui.screens.profile.ContactUsScreen
import com.catering.asparagus.app.ui.screens.profile.MessagesScreen

@Composable
fun AsparagusNavGraph(
    navController: NavHostController,
    sessionState: SessionState
) {

    val navigateBasedOnSession = { state: SessionState ->
        val destination: Any = when {
            !state.isAuthenticated -> Login
            // If parent but onboarding status is unknown, wait (stay on Login/Loading)
            state.role == UserRole.parent && state.needsChildOnboarding == null -> Login
            state.role == UserRole.parent && state.needsChildOnboarding == true -> Onboarding
            else -> Home
        }
        
        // Don't navigate if user is in the middle of auth flow (Register, Verify, Forgot)
        // We check the destination using the hierarchy to avoid reflection if possible, 
        // but for now we check if the current destination matches the serialized route patterns
        // or simply use the fact that we are in a specific flow.
        
        val currentDestination = navController.currentDestination
        
        val isInAuthFlow = currentDestination?.hasRoute<Register>() == true ||
                           currentDestination?.hasRoute<Verify>() == true ||
                           currentDestination?.hasRoute<Forgot>() == true ||
                           currentDestination?.hasRoute<ResetPassword>() == true
        
        // Only navigate if we're not already on the target destination and not in auth flow
        val isAtDestination = when (destination) {
            is Login -> currentDestination?.hasRoute<Login>() == true
            is Onboarding -> currentDestination?.hasRoute<Onboarding>() == true
            is Home -> currentDestination?.hasRoute<Home>() == true ||
                       currentDestination?.hasRoute<AddChild>() == true ||
                       currentDestination?.hasRoute<EditChild>() == true ||
                       currentDestination?.hasRoute<TransactionHistory>() == true ||
                       currentDestination?.hasRoute<MenuDocuments>() == true ||
                       currentDestination?.hasRoute<Invoices>() == true ||
                       currentDestination?.hasRoute<ServiceActs>() == true ||
                       currentDestination?.hasRoute<Messages>() == true ||
                       currentDestination?.hasRoute<ContactUs>() == true ||
                       currentDestination?.hasRoute<ChangePassword>() == true
            else -> false
        }

        if (!isInAuthFlow && !isAtDestination) {
            navController.navigate(destination) {
                // Clear the entire nav graph back stack (not only Splash). After Splash → Login,
                // startDestinationId is no longer on the stack, so popUpTo(Splash) would not pop Login
                // and Back from Home would incorrectly return to Login.
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    // On Splash: wait for session to be read from storage, then navigate. Otherwise navigate when session changes.
    LaunchedEffect(sessionState.isAuthenticated, sessionState.userRole, sessionState.needsChildOnboarding) {
        val onSplash = navController.currentDestination?.hasRoute<Splash>() == true
        if (onSplash) {
            delay(500)
        }
        navigateBasedOnSession(sessionState)
    }

    NavHost(navController = navController, startDestination = Splash) {
        composable<Splash> {
            SplashScreen()
        }
        composable<Login> {
            LoginScreen(
                onRegister = { navController.navigate(Register) },
                onForgotPassword = { navController.navigate(Forgot) },
                onLoggedIn = {
                    // Do nothing here, navigation is handled by LaunchedEffect observing sessionState
                },
                onVerifyEmail = { email ->
                    navController.navigate(Verify(email = email))
                }
            )
        }
        composable<Register> {
            RegistrationScreen(
                onBack = { navController.popBackStack() },
                onVerify = { email, checkRegistrationStatus ->
                    navController.navigate(
                        Verify(email = email, checkRegistrationStatus = checkRegistrationStatus)
                    )
                }
            )
        }
        composable<Verify> { backStackEntry ->
            val verify: Verify = backStackEntry.toRoute()
            EmailVerificationScreen(
                email = verify.email,
                checkRegistrationStatus = verify.checkRegistrationStatus,
                onBack = { navController.popBackStack() },
                onSuccess = {
                    navController.navigate(Login) {
                        popUpTo<Login> { inclusive = true }
                    }
                }
            )
        }
        composable<Forgot> {
            ForgotPasswordScreen(
                onBack = { navController.popBackStack() },
                onCodeSent = { email -> navController.navigate(ResetPassword(email = email)) }
            )
        }
        composable<ResetPassword> { backStackEntry ->
            val route: ResetPassword = backStackEntry.toRoute()
            ResetPasswordScreen(
                email = route.email,
                onBack = { navController.popBackStack() },
                onSuccess = {
                    navController.navigate(Login) {
                        popUpTo<Login> { inclusive = true }
                    }
                }
            )
        }
        composable<Onboarding> {
            ChildOnboardingScreen(
                onFinish = {
                    navController.navigate(Home) {
                        popUpTo<Onboarding> { inclusive = true }
                    }
                }
            )
        }
        composable<Home> {
            HomeScreen(
                onAddChild = { navController.navigate(AddChild) },
                onEditChild = { childId -> navController.navigate(EditChild(childId)) },
                onTransactionHistoryClick = { navController.navigate(TransactionHistory) },
                onMenuDocumentsClick = { navController.navigate(MenuDocuments) },
                onInvoicesClick = { navController.navigate(Invoices) },
                onServiceActsClick = { navController.navigate(ServiceActs) },
                onMessagesClick = { navController.navigate(Messages) },
                onContactUsClick = { navController.navigate(ContactUs) },
                onChangePasswordClick = { navController.navigate(ChangePassword) }
            )
        }
        composable<TransactionHistory> {
            TransactionHistoryScreen(onBack = { navController.popBackStack() })
        }
        composable<MenuDocuments> {
            MenuDocumentsScreen(onBack = { navController.popBackStack() })
        }
        composable<Invoices> {
            InvoicesScreen(onBack = { navController.popBackStack() })
        }
        composable<ServiceActs> {
            ServiceActsScreen(onBack = { navController.popBackStack() })
        }
        composable<Messages> {
            MessagesScreen(onBack = { navController.popBackStack() })
        }
        composable<ContactUs> {
            ContactUsScreen(onBack = { navController.popBackStack() })
        }
        composable<ChangePassword> {
            ChangePasswordScreen(onBack = { navController.popBackStack() })
        }
        composable<AddChild> {
            ChildOnboardingScreen(
                onFinish = {
                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        composable<EditChild> {
            com.catering.asparagus.app.ui.screens.profile.EditChildScreen(
                onBack = { navController.popBackStack() },
                onSaveSuccess = { navController.popBackStack() }
            )
        }
    }
}
