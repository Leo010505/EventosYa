package com.leosaavedra.eventosya.ui.screens.client

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.leosaavedra.eventosya.data.model.Event
import com.leosaavedra.eventosya.data.model.Ticket
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class EventDetailViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    var isBuying by mutableStateOf(false)
    var purchaseSuccess by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    fun buyTicket(event: Event) {
        val userId = auth.currentUser?.uid ?: return

        // Reset de estados
        isBuying = true
        errorMessage = null

        viewModelScope.launch {
            try {
                // 1. Referencia a la sub-colección donde está el stock real
                val ticketTypeRef = db.collection("events")
                    .document(event.id)
                    .collection("ticketTypes")
                    .document("general")

                // 2. Transacción para asegurar la compra
                db.runTransaction { transaction ->
                    val snapshot = transaction.get(ticketTypeRef)

                    if (!snapshot.exists()) {
                        throw Exception("El tipo de ticket no existe en este evento")
                    }

                    val sold = snapshot.getLong("sold") ?: 0
                    val capacity = snapshot.getLong("capacity") ?: 0

                    if (sold < capacity) {
                        // Actualizamos el stock en la sub-colección
                        transaction.update(ticketTypeRef, "sold", sold + 1)

                        // 3. Creamos el ticket global para el usuario (usando tu data class Ticket)
                        val ticketId = db.collection("tickets").document().id
                        val ticketRef = db.collection("tickets").document(ticketId)

                        val ticketData = hashMapOf(
                            "id" to ticketId,
                            "eventId" to event.id,
                            "eventTitle" to event.title,
                            "userId" to userId,
                            "status" to "ACTIVE",
                            "purchaseDate" to System.currentTimeMillis(),
                            "qrCode" to ticketId // Usamos el ID del documento como contenido del QR
                        )
                        transaction.set(ticketRef, ticketData)
                    } else {
                        throw Exception("¡Entradas agotadas!")
                    }
                }.await()

                purchaseSuccess = true
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Error al procesar la compra"
                println("DEBUG COMPRA: ${e.message}")
            } finally {
                isBuying = false
            }
        }
    }
}