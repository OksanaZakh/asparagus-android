package com.catering.asparagus.ui.screens.home

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import com.catering.asparagus.ui.screens.menu.MenuScreen
import com.catering.asparagus.ui.screens.profile.ProfileScreen
import com.catering.asparagus.ui.viewmodel.SessionViewModel

@Composable
fun HomeScreen() {
    val sessionViewModel: SessionViewModel = hiltViewModel()
    val sessionState by sessionViewModel.sessionState.collectAsState()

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

    var selectedTab by remember { mutableStateOf(HomeTab.Menu) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tab.icon(), contentDescription = null) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            HomeTab.Menu -> MenuScreen(padding)
            HomeTab.Management -> ManagementScreen(padding)
            HomeTab.Cart -> CartScreen(padding)
            HomeTab.Profile -> ProfileScreen(padding)
        }
    }
}

enum class HomeTab(val label: String) {
    Menu("Меню"),
    Management("Управління"),
    Cart("Кошик"),
    Profile("Профіль");

    @Composable
    fun icon(): ImageVector = when (this) {
        Menu -> Icons.Filled.RestaurantMenu
        Management -> Icons.Filled.Settings
        Cart -> Icons.Filled.ShoppingCart
        Profile -> Icons.Filled.Person
    }
}
