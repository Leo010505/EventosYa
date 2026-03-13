package com.leosaavedra.eventosya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore

// 1. Modelo para el reporte de ventas (Sustituye a TicketOrder)
data class EventSales(
    val eventId: String,
    val eventTitle: String,
    val sold: Int,
    val capacity: Int,
    val price: Double
) {
    // Calculamos el porcentaje de llenado (0.0 a 1.0) para la barra de progreso
    val progress: Float = if (capacity > 0) sold.toFloat() / capacity else 0f
    val revenue: Double = sold * price
}

// 2. Estados de la Pantalla actualizados
sealed class AdminTicketsUiState {
    object Loading : AdminTicketsUiState()
    object Empty : AdminTicketsUiState()
    data class Content(val salesReport: List<EventSales>) : AdminTicketsUiState()
}

class AdminTicketsViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    var uiState by mutableStateOf<AdminTicketsUiState>(AdminTicketsUiState.Loading)
        private set

    init {
        loadSalesData()
    }

    fun loadSalesData() {
        uiState = AdminTicketsUiState.Loading

        // Escuchamos la colección de eventos
        db.collection("events").addSnapshotListener { eventsSnapshot, error ->
            if (error != null || eventsSnapshot == null || eventsSnapshot.isEmpty) {
                uiState = AdminTicketsUiState.Empty
                return@addSnapshotListener
            }

            val salesList = mutableListOf<EventSales>()
            var eventsCount = 0
            val totalEvents = eventsSnapshot.size()

            eventsSnapshot.documents.forEach { eventDoc ->
                val eventId = eventDoc.id
                val title = eventDoc.getString("title") ?: "Evento sin nombre"

                // Entramos a la sub-colección que creamos en el paso anterior
                eventDoc.reference.collection("ticketTypes").document("general")
                    .addSnapshotListener { ticketDoc, _ ->
                        if (ticketDoc != null && ticketDoc.exists()) {
                            val sale = EventSales(
                                eventId = eventId,
                                eventTitle = title,
                                sold = ticketDoc.getLong("sold")?.toInt() ?: 0,
                                capacity = ticketDoc.getLong("capacity")?.toInt() ?: 0,
                                price = ticketDoc.getDouble("price") ?: 0.0
                            )

                            // Actualizamos la lista de forma segura
                            salesList.removeAll { it.eventId == eventId }
                            salesList.add(sale)
                        }

                        eventsCount++
                        // Cuando terminamos de procesar todos los eventos, actualizamos la UI
                        if (eventsCount >= totalEvents) {
                            uiState = if (salesList.isEmpty()) AdminTicketsUiState.Empty
                            else AdminTicketsUiState.Content(salesList.toList())
                        }
                    }
            }
        }
    }
}
