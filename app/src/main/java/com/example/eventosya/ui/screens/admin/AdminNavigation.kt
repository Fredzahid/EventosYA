package com.example.eventosya.ui.screens.admin

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ConfirmationNumber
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

/**
 * Rutas de navegación para la sección de Administración
 */
sealed class AdminScreen(val route: String, val title: String, val icon: ImageVector) {
    object Home : AdminScreen("admin_home", "Eventos", Icons.Default.Event)
    object CreateEvent : AdminScreen("create_event", "Crear", Icons.Default.Add)
    object Tickets : AdminScreen("admin_tickets", "Tickets", Icons.Default.ConfirmationNumber)
    object Profile : AdminScreen("admin_profile", "Perfil", Icons.Default.Person)
}

@Composable
fun AdminNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    
    // Necesario para AdminProfileScreen
    val preferences = remember { ThemePreferences(context) }

    val items = listOf(
        AdminScreen.Home,
        AdminScreen.CreateEvent,
        AdminScreen.Tickets,
        AdminScreen.Profile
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
                                // Evita acumular destinos en el stack al navegar por el BottomBar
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
            startDestination = AdminScreen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Pantalla Principal: Listado de eventos
            composable(AdminScreen.Home.route) {
                AdminHomeScreen()
            }
            
            // Pantalla: Crear nuevo evento
            composable(AdminScreen.CreateEvent.route) {
                CreateEventScreen(onEventCreated = {
                    // Al crear el evento, volvemos al Home y limpiamos la pantalla de creación
                    navController.navigate(AdminScreen.Home.route) {
                        popUpTo(AdminScreen.CreateEvent.route) { inclusive = true }
                    }
                })
            }
            
            // Pantalla: Gestión de Tickets/Pedidos
            composable(AdminScreen.Tickets.route) {
                AdminTicketsScreen()
            }
            
            // Pantalla: Perfil y Ajustes (Alto contraste, etc)
            composable(AdminScreen.Profile.route) {
                AdminProfileScreen(preferences = preferences)
            }
        }
    }
}
