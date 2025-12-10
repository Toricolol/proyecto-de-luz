package com.example.luminosidadapp.data.repository

import android.util.Log
import com.example.luminosidadapp.data.model.ActionHistory
import com.example.luminosidadapp.data.model.ControlData
import com.example.luminosidadapp.data.model.LightData
import com.example.luminosidadapp.data.model.Schedule
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.UUID

class FirebaseRepository {

    // Inicializa la instancia de Firebase Database con la URL específica de tu proyecto.
    private val database = FirebaseDatabase.getInstance("https://luminosidadapp-default-rtdb.firebaseio.com/")

    // Referencias a los nodos principales en la base de datos de Firebase.
    private val lightDataRef = database.getReference("lightData")
    private val controlRef = database.getReference("control")
    private val schedulesRef = database.getReference("schedules")
    private val lightHistoryRef = database.getReference("lightHistory")
    private val actionHistoryRef = database.getReference("actionHistory")

    // --- FLujos de Datos (Lectura en Tiempo Real) ---

    fun getLightDataFlow(): Flow<LightData> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lightData = snapshot.getValue(LightData::class.java) ?: LightData()
                trySend(lightData) // Envía los datos al flujo
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseRepo", "Error al leer lightData: ", error.toException())
                close(error.toException()) // Cierra el flujo en caso de error
            }
        }
        lightDataRef.addValueEventListener(listener)
        awaitClose { lightDataRef.removeEventListener(listener) } // Limpia el listener al cerrar el flujo
    }

    fun getControlDataFlow(): Flow<ControlData> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val controlData = snapshot.getValue(ControlData::class.java) ?: ControlData()
                trySend(controlData)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseRepo", "Error al leer controlData: ", error.toException())
                close(error.toException())
            }
        }
        controlRef.addValueEventListener(listener)
        awaitClose { controlRef.removeEventListener(listener) }
    }

    fun getSchedulesFlow(): Flow<List<Schedule>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val schedules = snapshot.children.mapNotNull { it.getValue(Schedule::class.java) }
                trySend(schedules)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseRepo", "Error al leer horarios: ", error.toException())
                close(error.toException())
            }
        }
        schedulesRef.addValueEventListener(listener)
        awaitClose { schedulesRef.removeEventListener(listener) }
    }
    
    fun getLightHistoryFlow(): Flow<List<LightData>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val history = snapshot.children.mapNotNull { it.getValue(LightData::class.java) }
                trySend(history)
            }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        lightHistoryRef.limitToLast(100).addValueEventListener(listener)
        awaitClose { lightHistoryRef.removeEventListener(listener) }
    }

    fun getActionHistoryFlow(): Flow<List<ActionHistory>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val history = snapshot.children.mapNotNull { it.getValue(ActionHistory::class.java) }
                trySend(history)
            }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        actionHistoryRef.limitToLast(100).addValueEventListener(listener)
        awaitClose { actionHistoryRef.removeEventListener(listener) }
    }


    // --- Funciones de Escritura ---

    fun setLedStatus(isOn: Boolean) {
        controlRef.child("isLedOn").setValue(isOn)
        logAction(if (isOn) "Luz encendida manualmente" else "Luz apagada manualmente")
    }

    fun setThreshold(threshold: Int) {
        controlRef.child("threshold").setValue(threshold)
        logAction("Umbral de luz cambiado a: $threshold lx")
    }

    fun setControlMode(mode: String) {
        controlRef.child("mode").setValue(mode)
        logAction("Modo cambiado a: ${mode.replaceFirstChar { it.titlecase() }}")
    }

    fun setLightColor(color: String) {
        controlRef.child("lightColor").setValue(color)
        logAction("Color de luz cambiado a: $color")
    }
    
    fun addSchedule(schedule: Schedule) {
        schedulesRef.child(schedule.id).setValue(schedule)
        logAction("Horario añadido/actualizado: ${schedule.action} a las ${schedule.hour}:${schedule.minute}")
    }

    fun deleteSchedule(scheduleId: String) {
        schedulesRef.child(scheduleId).removeValue()
        logAction("Horario eliminado")
    }
    
    private fun logAction(actionDescription: String) {
        val id = actionHistoryRef.push().key ?: UUID.randomUUID().toString()
        val action = ActionHistory(
            id = id,
            action = actionDescription,
            timestamp = System.currentTimeMillis()
        )
        actionHistoryRef.child(id).setValue(action)
    }
}