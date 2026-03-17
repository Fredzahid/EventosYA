package com.example.eventosya.ui.screens.user

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.eventosya.data.preferences.ThemePreferences

sealed class UserScreen(val route: String, val title: String, val icon: ImageVector) {
    object Events : UserScreen("user_events", "Eventos", Icons.Default.Event)
    object Profile : UserScreen("user_profile", "Perfil", Icons.Default.Person)
}

@Composable
fun UserNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val preferences = remember { ThemePreferences(context) }

    val items = listOf(
        UserScreen.Events,
        UserScreen.Profile
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = UserScreen.Events.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(UserScreen.Events.route) {
                UserHomeScreen()
            }
            composable(UserScreen.Profile.route) {
                UserProfileScreen(preferences = preferences)
            }
        }
    }
}
