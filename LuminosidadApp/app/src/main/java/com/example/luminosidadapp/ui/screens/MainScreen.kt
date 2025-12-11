
package com.example.luminosidadapp.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.luminosidadapp.data.repository.FirebaseRepository

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Control : Screen("control", "Control", Icons.Outlined.Tune)
    object Automatic : Screen("automatic", "Automático", Icons.Outlined.AutoAwesome)
    object Schedules : Screen("schedules", "Horarios", Icons.Outlined.Schedule)
    object History : Screen("history", "Historial", Icons.Outlined.History)
}

private val navigationItems = listOf(
    Screen.Control,
    Screen.Automatic,
    Screen.Schedules,
    Screen.History
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(repository: FirebaseRepository) {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                navigationItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) },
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
            startDestination = Screen.Control.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Control.route) { ControlScreen(firebaseRepository = repository, navController = navController) }
            composable(Screen.Automatic.route) { AutomaticScreen(firebaseRepository = repository, navController = navController) }
            composable(Screen.Schedules.route) { SchedulesScreen(firebaseRepository = repository, navController = navController) }
            composable(Screen.History.route) { HistoryScreen(firebaseRepository = repository, navController = navController) }
        }
    }
}
