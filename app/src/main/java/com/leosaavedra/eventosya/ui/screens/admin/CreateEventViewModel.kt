package com.leosaavedra.eventosya.ui.screens.admin

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID

class CreateEventViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    // --- ESTADOS DEL EVENTO ---
    var title by mutableStateOf("")
    var description by mutableStateOf("")
    var venueName by mutableStateOf("")
    var date by mutableStateOf("")

    // --- ESTADOS DEL TICKET (NUEVO) ---
    var ticketPrice by mutableStateOf("")
    var ticketCapacity by mutableStateOf("")

    var isSaving by mutableStateOf(false)
    var message by mutableStateOf("")

    /**
     * Guarda el evento y su tipo de ticket inicial usando un Batch.
     * Esto garantiza que ambos se creen correctamente o ninguno lo haga.
     */
    fun saveEvent(onSuccess: () -> Unit) {
        // Validación: Ahora incluimos los campos de tickets
        if (title.isEmpty() || venueName.isEmpty() || ticketPrice.isEmpty() || ticketCapacity.isEmpty()) {
            message = "Por favor, completa todos los campos"
            return
        }

        isSaving = true
        message = ""

        val eventId = UUID.randomUUID().toString()

        // 1. Mapa de datos para el Evento
        val eventData = hashMapOf(
            "title" to title,
            "description" to description,
            "venueName" to venueName,
            "startAt" to date,
            "status" to "PUBLISHED"
        )

        // 2. Mapa de datos para el Ticket (Importante para tus reglas de seguridad)
        val ticketData = hashMapOf(
            "name" to "General",
            "price" to (ticketPrice.toDoubleOrNull() ?: 0.0),
            "capacity" to (ticketCapacity.toIntOrNull() ?: 0),
            "sold" to 0, // Inicializamos en 0 para que el usuario pueda sumar +1 al comprar
            "currency" to "PEN"
        )

        // --- OPERACIÓN BATCH (BACKEND STYLE) ---
        val batch = db.batch()

        // Referencia al documento del evento
        val eventRef = db.collection("events").document(eventId)

        // Referencia a la sub-colección de tickets dentro del evento
        val ticketRef = eventRef.collection("ticketTypes").document("general")

        batch.set(eventRef, eventData)
        batch.set(ticketRef, ticketData)

        batch.commit()
            .addOnSuccessListener {
                isSaving = false
                resetFields() // Limpiamos todo el formulario
                message = "¡Evento y Tickets publicados con éxito!"
                onSuccess()
            }
            .addOnFailureListener { e ->
                isSaving = false
                message = "Error al guardar: ${e.message}"
            }
    }

    private fun resetFields() {
        title = ""
        description = ""
        venueName = ""
        date = ""
        ticketPrice = ""
        ticketCapacity = ""
    }
}