package com.example.luminosidadapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.luminosidadapp.data.model.ControlData
import com.example.luminosidadapp.data.model.LightData
import com.example.luminosidadapp.data.repository.FirebaseRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlScreen(repository: FirebaseRepository) {
    val lightData by repository.getLightDataFlow().collectAsState(initial = null)
    val controlData by repository.getControlDataFlow().collectAsState(initial = ControlData())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LightDataDisplay(lightData = lightData)

        ModeSelector(
            currentMode = controlData.mode,
            onModeChange = { repository.setControlMode(it) }
        )

        when (controlData.mode) {
            "MANUAL" -> ManualControl(
                controlData = controlData,
                onLedStatusChange = { repository.setLedStatus(it) },
                onColorChange = { repository.setLightColor(it) }
            )
            "AUTO" -> AutomaticControl(
                controlData = controlData,
                onThresholdChange = { repository.setThreshold(it) },
                onColorChange = { repository.setLightColor(it) }
            )
        }
    }
}

@Composable
fun LightDataDisplay(lightData: LightData?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Luminosidad Actual", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            if (lightData != null) {
                Text(
                    text = "${lightData.value} Lux",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Última actualización: ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(lightData.timestamp))}",
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                Text("Cargando datos...", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModeSelector(currentMode: String, onModeChange: (String) -> Unit) {
    val modes = listOf("MANUAL", "AUTO")
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Modo de Operación", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                modes.forEachIndexed { index, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                        onClick = { onModeChange(label) },
                        selected = currentMode == label
                    ) {
                        Text(label)
                    }
                }
            }
        }
    }
}

@Composable
fun ManualControl(controlData: ControlData, onLedStatusChange: (Boolean) -> Unit, onColorChange: (String) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Control Manual de Luz", style = MaterialTheme.typography.titleMedium)
                Switch(
                    checked = controlData.ledStatus,
                    onCheckedChange = onLedStatusChange
                )
            }
            ColorPicker(selectedColor = controlData.lightColor, onColorSelected = onColorChange)
        }
    }
}

@Composable
fun AutomaticControl(controlData: ControlData, onThresholdChange: (Float) -> Unit, onColorChange: (String) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Control Automático", style = MaterialTheme.typography.titleMedium)
            Text("Umbral de luminosidad: ${controlData.threshold.toInt()} Lux", style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = controlData.threshold,
                onValueChange = onThresholdChange,
                valueRange = 0f..1000f,
                steps = 99
            )
            Spacer(modifier = Modifier.height(8.dp))
             ColorPicker(selectedColor = controlData.lightColor, onColorSelected = onColorChange)
        }
    }
}

@Composable
fun ColorPicker(selectedColor: String, onColorSelected: (String) -> Unit) {
    val colors = listOf(
        "#FFFFFF", "#FFEB3B", "#2196F3", "#E91E63", "#4CAF50"
    )

    Column {
        Text("Color de la Luz", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            colors.forEach { colorString ->
                val color = Color(android.graphics.Color.parseColor(colorString))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(color)
                        .clickable { onColorSelected(colorString) }
                        .then(
                            if (colorString.equals(selectedColor, ignoreCase = true)) {
                                Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                            } else {
                                Modifier
                            }
                        )
                )
            }
        }
    }
}