package com.example.luminosidadapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.luminosidadapp.R
import com.example.luminosidadapp.data.model.ControlData
import com.example.luminosidadapp.data.repository.FirebaseRepository

@Composable
fun ControlScreen(firebaseRepository: FirebaseRepository) {
    val controlData by firebaseRepository.getControlDataFlow().collectAsState(initial = ControlData())
    val isAutoMode = controlData.mode == "auto"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Card for Mode Switch
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Settings, contentDescription = "Modo", modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Modo de Operación", style = MaterialTheme.typography.titleLarge)
                        Text(
                            if (isAutoMode) "Automático" else "Manual",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Switch(
                    checked = isAutoMode,
                    onCheckedChange = { 
                        val newMode = if (it) "auto" else "manual"
                        firebaseRepository.setControlMode(newMode) 
                    }
                )
            }
        }

        // Card for Light Switches
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Control Manual de Luces", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lightbulb, contentDescription = "Luz Roja", tint = Color(0xFFF44336))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Luz Roja", style = MaterialTheme.typography.bodyLarge)
                    }
                    Switch(
                        checked = controlData.isRedLedOn,
                        onCheckedChange = { firebaseRepository.setRedLedStatus(it) },
                        enabled = !isAutoMode
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lightbulb, contentDescription = "Luz Verde", tint = Color(0xFF4CAF50))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Luz Verde", style = MaterialTheme.typography.bodyLarge)
                    }
                    Switch(
                        checked = controlData.isGreenLedOn,
                        onCheckedChange = { firebaseRepository.setGreenLedStatus(it) },
                        enabled = !isAutoMode
                    )
                }
            }
        }
        
        // Card for Light Intensity
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Intensidad General", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = stringResource(R.string.intensity_percentage, (controlData.intensity * 100).toInt()),
                    modifier = Modifier.align(Alignment.End),
                    style = MaterialTheme.typography.titleMedium, 
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = controlData.intensity,
                    onValueChange = { firebaseRepository.setIntensity(it) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isAutoMode
                )
            }
        }

        // Card for Ambient Light
        val ambientLight by firebaseRepository.getAmbientLight().collectAsState(initial = 0)
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.LightMode, contentDescription = "Luz Ambiental", modifier = Modifier.size(40.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Luz Ambiental (Sensor)", style = MaterialTheme.typography.titleLarge)
                    Text("$ambientLight lux", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
