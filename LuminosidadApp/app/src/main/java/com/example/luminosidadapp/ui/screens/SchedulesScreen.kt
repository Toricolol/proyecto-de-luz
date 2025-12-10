package com.example.luminosidadapp.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.luminosidadapp.data.model.Schedule
import com.example.luminosidadapp.data.repository.FirebaseRepository
import java.util.Calendar
import java.util.UUID

@Composable
fun SchedulesScreen(repository: FirebaseRepository) {
    val schedules by repository.getSchedulesFlow().collectAsState(initial = emptyList())
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Añadir Horario")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Horarios Programados", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))

            if (schedules.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay horarios programados.")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(schedules.sortedBy { it.hour * 60 + it.minute }, key = { it.id }) { schedule ->
                        ScheduleItem(
                            schedule = schedule,
                            onDelete = { repository.deleteSchedule(schedule.id) },
                            onToggle = { updatedSchedule -> repository.addSchedule(updatedSchedule) } // addSchedule también actualiza
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddScheduleDialog(
            onDismiss = { showDialog = false },
            onConfirm = { hour, minute, action ->
                val newSchedule = Schedule(
                    id = UUID.randomUUID().toString(),
                    hour = hour,
                    minute = minute,
                    action = action,
                    isEnabled = true
                )
                repository.addSchedule(newSchedule)
                showDialog = false
            }
        )
    }
}

@Composable
fun ScheduleItem(
    schedule: Schedule,
    onDelete: () -> Unit,
    onToggle: (Schedule) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = String.format("%02d:%02d", schedule.hour, schedule.minute),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = if (schedule.action == "ON") "Encender" else "Apagar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (schedule.action == "ON") Color(0xFF34C759) else MaterialTheme.colorScheme.error
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = schedule.isEnabled,
                    onCheckedChange = { isChecked ->
                        onToggle(schedule.copy(isEnabled = isChecked))
                    }
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar Horario", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScheduleDialog(
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int, action: String) -> Unit
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    var hour by remember { mutableIntStateOf(calendar.get(Calendar.HOUR_OF_DAY)) }
    var minute by remember { mutableIntStateOf(calendar.get(Calendar.MINUTE)) }
    var action by remember { mutableStateOf("ON") } // "ON" or "OFF"

    val timePickerDialog = TimePickerDialog(
        context,
        { _, selectedHour, selectedMinute ->
            hour = selectedHour
            minute = selectedMinute
        },
        hour,
        minute,
        true // Formato 24h
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir Horario") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { timePickerDialog.show() }) {
                    Text(String.format("Seleccionar Hora: %02d:%02d", hour, minute))
                }
                Spacer(modifier = Modifier.height(16.dp))
                SingleChoiceSegmentedButtonRow {
                    SegmentedButton(
                        shape = RoundedCornerShape(50),
                        onClick = { action = "ON" },
                        selected = action == "ON"
                    ) {
                        Text("Encender")
                    }
                    SegmentedButton(
                        shape = RoundedCornerShape(50),
                        onClick = { action = "OFF" },
                        selected = action == "OFF"
                    ) {
                        Text("Apagar")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(hour, minute, action) }) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
