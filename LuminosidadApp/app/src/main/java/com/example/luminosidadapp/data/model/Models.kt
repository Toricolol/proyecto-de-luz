package com.example.luminosidadapp.data.model

import com.google.firebase.database.IgnoreExtraProperties

// Representa una única lectura del sensor de luz
@IgnoreExtraProperties
data class LightData(
    val value: Int = 0,       // Valor de luminosidad
    val timestamp: Long = 0L  // Marca de tiempo de la lectura
)

// Contiene todos los ajustes de control actuales
@IgnoreExtraProperties
data class ControlData(
    val isRedLedOn: Boolean = false,    // Estado del LED rojo
    val isGreenLedOn: Boolean = false,  // Estado del LED verde
    val intensity: Float = 0.5f,        // Intensidad de las luces (0.0 a 1.0)
    val threshold: Int = 500,           // Umbral para el modo automático
    val mode: String = "manual"       // "manual" o "auto"
)

// Representa un horario programado
@IgnoreExtraProperties
data class Schedule(
    val id: String = "",
    val hour: Int = 0,
    val minute: Int = 0,
    val action: String = "on", // "on" o "off"
    val isEnabled: Boolean = true
)

// Representa una acción realizada por el usuario para el historial
@IgnoreExtraProperties
data class ActionHistory(
    val id: String = "",
    val action: String = "",
    val timestamp: Long = 0L
)
