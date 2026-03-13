package com.leosaavedra.eventosya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.leosaavedra.eventosya.data.model.Event

sealed class AdminHomeUiState {
    object Loading : AdminHomeUiState()
    object Empty : AdminHomeUiState()
    data class Content(
        val events: List<Event>,
        val selectedEvent: Event? = null
    ) : AdminHomeUiState()
}

class AdminHomeViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private var listenerRegistration: ListenerRegistration? = null

    var uiState by mutableStateOf<AdminHomeUiState>(AdminHomeUiState.Loading)
        private set

    init {
        startObserving()
    }

    /**
     * Inicia la observación de eventos en tiempo real.
     * Se llama en init, pero puede llamarse manualmente para refrescar.
     */
    fun startObserving() {
        // Limpiamos listener previo si existe
        listenerRegistration?.remove()
        
        uiState = AdminHomeUiState.Loading

        listenerRegistration = db.collection("events")
            .orderBy("title", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    uiState = AdminHomeUiState.Empty
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.isEmpty) {
                    val eventList = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Event::class.java)?.copy(id = doc.id)
                    }
                    uiState = AdminHomeUiState.Content(
                        events = eventList,
                        selectedEvent = eventList.firstOrNull()
                    )
                } else {
                    uiState = AdminHomeUiState.Empty
                }
            }
    }

    fun selectEvent(event: Event) {
        val currentState = uiState
        if (currentState is AdminHomeUiState.Content) {
            uiState = currentState.copy(selectedEvent = event)
        }
    }

    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
    }
}
