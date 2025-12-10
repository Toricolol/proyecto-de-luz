package com.example.luminosidadapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.luminosidadapp.data.model.ActionHistory
import com.example.luminosidadapp.data.model.LightData
import com.example.luminosidadapp.data.repository.FirebaseRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(repository: FirebaseRepository) {
    val lightHistory by repository.getLightHistoryFlow().collectAsState(initial = emptyList())
    val actionHistory by repository.getActionHistoryFlow().collectAsState(initial = emptyList())
    
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Luminosidad", "Acciones")

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedTabIndex) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = { Text(text = title) }
                )
            }
        }
        
        when (selectedTabIndex) {
            0 -> LightHistoryList(lightHistory)
            1 -> ActionHistoryList(actionHistory)
        }
    }
}

@Composable
fun LightHistoryList(history: List<LightData>) {
    if (history.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No hay historial de luminosidad.")
        }
    } else {
        LazyColumn(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(history.reversed()) { data ->
                HistoryRow(label = "${data.value} lx", timestamp = data.timestamp)
            }
        }
    }
}

@Composable
fun ActionHistoryList(history: List<ActionHistory>) {
    if (history.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No hay historial de acciones.")
        }
    } else {
        LazyColumn(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(history.reversed()) { data ->
                HistoryRow(label = data.action, timestamp = data.timestamp)
            }
        }
    }
}

@Composable
fun HistoryRow(label: String, timestamp: Long) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = timestamp.toFormattedDate(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Helper function to format timestamp, assuming you still have it from MainScreen or similar
private fun Long.toFormattedDate(): String {
    if (this == 0L) return "N/A"
    val date = Date(this)
    val format = SimpleDateFormat("dd/MM/yy HH:mm:ss", Locale.getDefault())
    return format.format(date)
}