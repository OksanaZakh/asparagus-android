package com.catering.asparagus.app.ui.screens.home

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import com.catering.asparagus.app.R
import com.catering.asparagus.app.ui.screens.menu.MenuScreen
import com.catering.asparagus.app.ui.screens.profile.ProfileScreen
import com.catering.asparagus.app.ui.screens.splash.SessionViewModel

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onAddChild: () -> Unit,
    onEditChild: (Int) -> Unit,
    onTransactionHistoryClick: () -> Unit,
    onMenuDocumentsClick: () -> Unit,
    onInvoicesClick: () -> Unit,
    onServiceActsClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onContactUsClick: () -> Unit,
    onChangePasswordClick: () -> Unit
) {
    val sessionViewModel: SessionViewModel = hiltViewModel()
    val sessionState by sessionViewModel.sessionState.collectAsState()
    val context = LocalContext.current

    val tabs = remember(sessionState.showsManagementTab) {
        buildList {
            add(HomeTab.Menu)
            if (sessionState.showsManagementTab) {
                add(HomeTab.Management)
            }
            add(HomeTab.Cart)
            add(HomeTab.Profile)
        }
    }

    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.Menu) }

    LaunchedEffect(tabs) {
        if (selectedTab == HomeTab.Management && HomeTab.Management !in tabs) {
            selectedTab = HomeTab.Menu
        }
    }

    val onTopUpBalance: () -> Unit = {
        val url = context.getString(R.string.balance_top_up_url).trim()
        if (url.isNotEmpty()) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        } else if (selectedTab != HomeTab.Profile) {
            selectedTab = HomeTab.Profile
        } else {
            Toast.makeText(
                context,
                context.getString(R.string.balance_top_up_no_url_toast),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Scaffold(
        bottomBar = {
            val currentDensity = LocalDensity.current
            val cappedDensity = Density(
                density = currentDensity.density,
                fontScale = currentDensity.fontScale.coerceAtMost(1.3f)
            )
            CompositionLocalProvider(LocalDensity provides cappedDensity) {
                Surface(
                    shadowElevation = 8.dp,
                    color = androidx.compose.ui.graphics.Color.White
                ) {
                    NavigationBar(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        tabs.forEach { tab ->
                            val isSelected = selectedTab == tab
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon(),
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelResId),
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.surface,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            HomeTab.Menu -> MenuScreen(
                padding = padding,
                isAdmin = sessionState.isAdmin,
                onAddChild = onAddChild,
                onTopUpBalance = onTopUpBalance
            )
            HomeTab.Management -> {
                if (sessionState.isAdmin) {
                    ManagementScreen(padding)
                } else {
                    ParentManagementScreen(padding)
                }
            }
            HomeTab.Cart -> CartScreen(
                padding = padding,
                onTopUpBalance = onTopUpBalance
            )
            HomeTab.Profile -> ProfileScreen(
                padding,
                onAddChild,
                onEditChild,
                onTransactionHistoryClick,
                onMenuDocumentsClick,
                onInvoicesClick,
                onServiceActsClick,
                onMessagesClick,
                onContactUsClick,
                onChangePasswordClick
            )
        }
    }
}

enum class HomeTab(@androidx.annotation.StringRes val labelResId: Int) {
    Menu(R.string.nav_menu),
    Management(R.string.nav_management),
    Cart(R.string.nav_cart),
    Profile(R.string.nav_profile);

    @Composable
    fun icon(): ImageVector = when (this) {
        Menu -> Icons.Filled.RestaurantMenu
        Management -> Icons.Filled.Settings
        Cart -> Icons.Filled.ShoppingCart
        Profile -> Icons.Filled.Person
    }
}
