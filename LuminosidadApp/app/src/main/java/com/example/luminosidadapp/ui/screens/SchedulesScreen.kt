
package com.example.luminosidadapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.luminosidadapp.data.repository.FirebaseRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchedulesScreen(firebaseRepository: FirebaseRepository, navController: NavController) {

    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val startTimeState = rememberTimePickerState(initialHour = 18, initialMinute = 0, is24Hour = true)
    val endTimeState = rememberTimePickerState(initialHour = 6, initialMinute = 0, is24Hour = true)

    val formattedStartTime = remember(startTimeState.hour, startTimeState.minute) {
        String.format("%02d:%02d", startTimeState.hour, startTimeState.minute)
    }
    val formattedEndTime = remember(endTimeState.hour, endTimeState.minute) {
        String.format("%02d:%02d", endTimeState.hour, endTimeState.minute)
    }


    if (showStartTimePicker) {
        AlertDialog(
            onDismissRequest = { showStartTimePicker = false },
            title = { Text("Seleccionar hora de encendido") },
            text = {
                TimePicker(state = startTimeState)
            },
            confirmButton = {
                Button(onClick = { showStartTimePicker = false }) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                Button(onClick = { showStartTimePicker = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showEndTimePicker) {
        AlertDialog(
            onDismissRequest = { showEndTimePicker = false },
            title = { Text("Seleccionar hora de apagado") },
            text = {
                TimePicker(state = endTimeState)
            },
            confirmButton = {
                Button(onClick = { showEndTimePicker = false }) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                Button(onClick = { showEndTimePicker = false }) {
                    Text("Cancelar")
                }
            }
        )
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Programar Horarios", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(32.dp))

        // Start Time
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Hora de encendido:")
            Button(onClick = { showStartTimePicker = true }) {
                Text(text = formattedStartTime)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // End Time
         Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Hora de apagado:")
            Button(onClick = { showEndTimePicker = true }) {
                Text(text = formattedEndTime)
            }
        }


        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = {
            // firebaseRepository.saveSchedule(formattedStartTime, formattedEndTime)
        }) {
            Text("Guardar Horario")
        }
    }
}
