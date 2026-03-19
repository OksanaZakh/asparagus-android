package com.catering.asparagus.ui.screens.home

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
import com.catering.asparagus.R
import com.catering.asparagus.ui.screens.menu.MenuScreen
import com.catering.asparagus.ui.screens.profile.ProfileScreen
import com.catering.asparagus.ui.screens.splash.SessionViewModel

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onAddChild: () -> Unit,
    onEditChild: (Int) -> Unit,
    onInvoicesClick: () -> Unit,
    onServiceActsClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onContactUsClick: () -> Unit
) {
    val sessionViewModel: SessionViewModel = hiltViewModel()
    val sessionState by sessionViewModel.sessionState.collectAsState()
    val context = LocalContext.current

    val tabs = remember(sessionState.isAdmin) {
        buildList {
            add(HomeTab.Menu)
            if (sessionState.isAdmin) {
                add(HomeTab.Management)
            }
            add(HomeTab.Cart)
            add(HomeTab.Profile)
        }
    }

    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.Menu) }
    var cartEntries by remember { mutableStateOf(listOf<CartEntry>()) }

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
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.surface, // Remove indicator background or make it subtle
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            HomeTab.Menu -> MenuScreen(
                padding = padding,
                onAddChild = onAddChild,
                cartEntries = cartEntries,
                onAddToCart = { cartEntries = cartEntries + it },
                onTopUpBalance = onTopUpBalance
            )
            HomeTab.Management -> ManagementScreen(padding)
            HomeTab.Cart -> CartScreen(
                padding = padding,
                cartEntries = cartEntries,
                onClearCart = { cartEntries = emptyList() },
                onRemoveEntry = { lineId -> cartEntries = cartEntries.filter { it.lineId != lineId } },
                onTopUpBalance = onTopUpBalance
            )
            HomeTab.Profile -> ProfileScreen(
                padding,
                onAddChild,
                onEditChild,
                onInvoicesClick,
                onServiceActsClick,
                onMessagesClick,
                onContactUsClick,
                onTopUpBalance = onTopUpBalance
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
