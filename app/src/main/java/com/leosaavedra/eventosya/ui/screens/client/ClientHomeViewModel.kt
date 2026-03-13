package com.leosaavedra.eventosya.ui.screens.client

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.leosaavedra.eventosya.data.model.Event
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ClientHomeViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    var events by mutableStateOf<List<Event>>(emptyList())
        private set

    var isLoading by mutableStateOf(true)
        private set

    init {
        fetchPublishedEvents()
    }

    private fun fetchPublishedEvents() {
        viewModelScope.launch {
            try {
                // 1. Obtenemos el snapshot de los eventos publicados
                val snapshot = db.collection("events")
                    .whereEqualTo("status", "PUBLISHED")
                    .get()
                    .await()

                // 2. MAPEAMOS cada documento manualmente para extraer su ID real
                events = snapshot.documents.mapNotNull { doc ->
                    // Convertimos el documento a objeto Event
                    val event = doc.toObject(Event::class.java)

                    // Le asignamos el ID del documento (doc.id) al objeto
                    event?.copy(id = doc.id)
                }

            } catch (e: Exception) {
                // Si hay error, podrías imprimirlo para debuguear en el Logcat
                println("Error en Firestore: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }
}