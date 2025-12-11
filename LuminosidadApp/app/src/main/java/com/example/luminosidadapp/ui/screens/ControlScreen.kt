
package com.example.luminosidadapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.luminosidadapp.data.repository.FirebaseRepository

@Composable
fun ControlScreen(firebaseRepository: FirebaseRepository, navController: NavController) {
    var intensity by remember { mutableStateOf(0.5f) }
    var isRedOn by remember { mutableStateOf(false) }
    var isGreenOn by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Intensidad de la Luz", style = MaterialTheme.typography.headlineSmall)
        Slider(
            value = intensity,
            onValueChange = {
                intensity = it
                // firebaseRepository.updateIntensity(it) // This will be the call to firebase
            },
            modifier = Modifier.fillMaxWidth()
        )
        Text(text = "${(intensity * 100).toInt()}%")

        Spacer(modifier = Modifier.height(32.dp))

        Text("Control de Luces", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        // Red Light Switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Luz Roja")
            Switch(
                checked = isRedOn,
                onCheckedChange = {
                    isRedOn = it
                    // firebaseRepository.setRedLed(it)
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Green Light Switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Luz Verde")
            Switch(
                checked = isGreenOn,
                onCheckedChange = {
                    isGreenOn = it
                    // firebaseRepository.setGreenLed(it)
                }
            )
        }


        Spacer(modifier = Modifier.height(32.dp))

        // This will show the current ambient light level from the sensor/arduino
        // Make sure your FirebaseRepository has a getAmbientLight() method that returns a Flow<Int>
        val ambientLight by firebaseRepository.getAmbientLight().collectAsState(initial = 0)
        Text("Luz Ambiental", style = MaterialTheme.typography.headlineSmall)
        Text("$ambientLight lux", style = MaterialTheme.typography.headlineMedium)
    }
}
