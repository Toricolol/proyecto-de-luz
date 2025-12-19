
package com.example.luminosidadapp

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.luminosidadapp.data.repository.FirebaseRepository
import com.example.luminosidadapp.ui.navigation.AppNavigation
import com.example.luminosidadapp.ui.theme.LuminosidadAppTheme

class MainActivity : ComponentActivity() {

    private lateinit var firebaseRepository: FirebaseRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d("MainActivity", "Iniciando aplicación...")

        try {
            firebaseRepository = FirebaseRepository()
            Log.d("MainActivity", "Firebase Repository inicializado")
        } catch (e: Exception) {
            Log.e("MainActivity", "Error al inicializar Firebase: ${e.message}")
        }

        setContent {
            LuminosidadAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Llama al nuevo sistema de navegación que controla el flujo de la app
                    AppNavigation(firebaseRepository = firebaseRepository)
                }
            }
        }
    }
}
