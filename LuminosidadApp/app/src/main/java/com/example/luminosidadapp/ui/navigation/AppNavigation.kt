
package com.example.luminosidadapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.luminosidadapp.data.repository.FirebaseRepository
import com.example.luminosidadapp.ui.screens.ControlScreen
import com.example.luminosidadapp.ui.screens.HistoryScreen
import com.example.luminosidadapp.ui.screens.AutomaticScreen

@Composable
fun AppNavigation(firebaseRepository: FirebaseRepository) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "control") {
        composable("control") { ControlScreen(firebaseRepository, navController) }
        composable("history") { HistoryScreen(firebaseRepository, navController) }
        composable("automatic") { AutomaticScreen(firebaseRepository, navController) }
    }
}
