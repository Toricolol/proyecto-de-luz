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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AddAlarm
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.luminosidadapp.data.model.Schedule
import com.example.luminosidadapp.data.repository.FirebaseRepository
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchedulesScreen(firebaseRepository: FirebaseRepository) {
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val startTimeState = rememberTimePickerState(initialHour = 18, initialMinute = 0, is24Hour = true)
    val endTimeState = rememberTimePickerState(initialHour = 6, initialMinute = 0, is24Hour = true)

    val schedules by firebaseRepository.getSchedulesFlow().collectAsState(initial = emptyList())

    if (showStartTimePicker) {
        TimePickerDialog(onDismiss = { showStartTimePicker = false }, state = startTimeState)
    }

    if (showEndTimePicker) {
        TimePickerDialog(onDismiss = { showEndTimePicker = false }, state = endTimeState)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Card for creating schedules
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Crear Nuevo Horario", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Hora de encendido:", style = MaterialTheme.typography.bodyLarge)
                    TextButton(onClick = { showStartTimePicker = true }) {
                        Text(String.format("%02d:%02d", startTimeState.hour, startTimeState.minute), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Hora de apagado:", style = MaterialTheme.typography.bodyLarge)
                    TextButton(onClick = { showEndTimePicker = true }) {
                        Text(String.format("%02d:%02d", endTimeState.hour, endTimeState.minute), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val startId = UUID.randomUUID().toString()
                        val startSchedule = Schedule(startId, startTimeState.hour, startTimeState.minute, "on", true)
                        firebaseRepository.addSchedule(startSchedule)

                        val endId = UUID.randomUUID().toString()
                        val endSchedule = Schedule(endId, endTimeState.hour, endTimeState.minute, "off", true)
                        firebaseRepository.addSchedule(endSchedule)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.AddAlarm, contentDescription = "Guardar")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guardar Horario")
                }
            }
        }

        // List of saved schedules
        Text("Horarios Guardados", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 16.dp))
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items = schedules, key = { it.id }) { schedule ->
                ScheduleItem(
                    schedule = schedule,
                    onDelete = { firebaseRepository.deleteSchedule(schedule.id) }
                )
            }
        }
    }
}

@Composable
fun ScheduleItem(schedule: Schedule, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.AccessTime, contentDescription = "Hora", modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = if (schedule.action == "on") "Encender Luces" else "Apagar Luces",
                        style = MaterialTheme.typography.bodyLarge, 
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = String.format("%02d:%02d", schedule.hour, schedule.minute),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = "Borrar", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(onDismiss: () -> Unit, state: androidx.compose.material3.TimePickerState) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Seleccionar Hora") },
        text = { TimePicker(state = state) },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Aceptar") }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
