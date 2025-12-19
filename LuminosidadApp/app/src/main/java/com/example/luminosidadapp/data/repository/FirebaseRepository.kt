package com.example.luminosidadapp.data.repository

import android.util.Log
import com.example.luminosidadapp.data.model.ActionHistory
import com.example.luminosidadapp.data.model.ControlData
import com.example.luminosidadapp.data.model.LightData
import com.example.luminosidadapp.data.model.Schedule
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirebaseRepository {

    private val database = FirebaseDatabase.getInstance("https://luminosidadapp-default-rtdb.firebaseio.com/")
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val lightDataRef = database.getReference("lightData")
    private val controlRef = database.getReference("control")
    private val schedulesRef = database.getReference("schedules")
    private val actionHistoryRef = database.getReference("actionHistory")

    // --- Funciones de Autenticación ---

    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    suspend fun loginUser(email: String, password: String): FirebaseUser? {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "Error al iniciar sesión", e)
            null
        }
    }

    suspend fun registerUser(email: String, password: String): FirebaseUser? {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "Error al registrar usuario", e)
            null
        }
    }

    fun logoutUser() {
        auth.signOut()
    }

    // --- Flujos de Datos ---

    fun getLightDataFlow(): Flow<LightData> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lightData = snapshot.getValue(LightData::class.java) ?: LightData()
                trySend(lightData)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseRepo", "Error al leer lightData: ", error.toException())
                close(error.toException())
            }
        }
        lightDataRef.addValueEventListener(listener)
        awaitClose { lightDataRef.removeEventListener(listener) }
    }

    fun getAmbientLight(): Flow<Int> {
        return getLightDataFlow().map { it.value }
    }

    fun getControlDataFlow(): Flow<ControlData> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    val defaultData = ControlData()
                    controlRef.setValue(defaultData) 
                    trySend(defaultData)
                    return
                }
                val controlData = ControlData(
                    isRedLedOn = snapshot.child("isRedLedOn").getValue(Boolean::class.java) ?: false,
                    isGreenLedOn = snapshot.child("isGreenLedOn").getValue(Boolean::class.java) ?: false,
                    intensity = (snapshot.child("intensity").value as? Number)?.toFloat() ?: 0.5f,
                    threshold = (snapshot.child("threshold").value as? Number)?.toInt() ?: 500,
                    mode = snapshot.child("mode").getValue(String::class.java) ?: "manual"
                )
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
                val schedulesList = snapshot.children.mapNotNull { it.getValue(Schedule::class.java) }
                trySend(schedulesList)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseRepo", "Error al leer horarios: ", error.toException())
                close(error.toException())
            }
        }
        schedulesRef.addValueEventListener(listener)
        awaitClose { schedulesRef.removeEventListener(listener) }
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

    fun setRedLedStatus(isOn: Boolean) {
        controlRef.child("isRedLedOn").setValue(isOn)
        logAction(if (isOn) "Luz Roja encendida" else "Luz Roja apagada")
    }

    fun setGreenLedStatus(isOn: Boolean) {
        controlRef.child("isGreenLedOn").setValue(isOn)
        logAction(if (isOn) "Luz Verde encendida" else "Luz Verde apagada")
    }

    fun setIntensity(intensity: Float) {
        controlRef.child("intensity").setValue(intensity)
        logAction("Intensidad cambiada a: ${(intensity * 100).toInt()}%")
    }

    fun setControlMode(mode: String) {
        controlRef.child("mode").setValue(mode)
        logAction("Modo cambiado a: ${mode.replaceFirstChar { it.titlecase() }}")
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
        val user = getCurrentUser()?.email ?: "Sistema"
        val id = actionHistoryRef.push().key ?: UUID.randomUUID().toString()
        val action = ActionHistory(
            id = id,
            action = "$actionDescription (por $user)",
            timestamp = System.currentTimeMillis()
        )
        actionHistoryRef.child(id).setValue(action)
    }
}