package com.example.luminosidadapp.ui.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.luminosidadapp.data.repository.FirebaseRepository
import com.example.luminosidadapp.ui.screens.LoginScreen
import com.example.luminosidadapp.ui.screens.MainScreen
import com.example.luminosidadapp.ui.screens.RegisterScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(firebaseRepository: FirebaseRepository) {
    val navController = rememberNavController()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val startDestination = if (firebaseRepository.getCurrentUser() != null) "main" else "login"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(
                onLoginClick = { email, password ->
                    coroutineScope.launch {
                        val user = firebaseRepository.loginUser(email, password)
                        if (user != null) {
                            Toast.makeText(context, "Inicio de sesión exitoso", Toast.LENGTH_SHORT).show()
                            navController.navigate("main") { popUpTo("login") { inclusive = true } }
                        } else {
                            Toast.makeText(context, "Error: Revisa tus credenciales", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                onNavigateToRegister = { navController.navigate("register") }
            )
        }
        composable("register") {
            RegisterScreen(
                onRegisterClick = { email, password ->
                    coroutineScope.launch {
                        val user = firebaseRepository.registerUser(email, password)
                        if (user != null) {
                            Toast.makeText(context, "Cuenta creada exitosamente", Toast.LENGTH_SHORT).show()
                            navController.navigate("main") { popUpTo("login") { inclusive = true } }
                        } else {
                            Toast.makeText(context, "Error: El correo ya existe o la contraseña es muy corta (mín. 6 caracteres)", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }
        composable("main") {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Panel de Control") },
                        actions = {
                            IconButton(onClick = {
                                firebaseRepository.logoutUser()
                                navController.navigate("login") { popUpTo("main") { inclusive = true } }
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar Sesión")
                            }
                        }
                    )
                }
            ) { paddingValues ->
                Box(modifier = Modifier.padding(paddingValues)){
                    MainScreen(repository = firebaseRepository)
                }
            }
        }
    }
}
