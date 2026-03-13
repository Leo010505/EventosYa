package com.leosaavedra.eventosya.ui.screens.client

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.leosaavedra.eventosya.data.model.Ticket
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class WalletViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    var tickets by mutableStateOf<List<Ticket>>(emptyList())
        private set

    var isLoading by mutableStateOf(true)
        private set

    init {
        fetchMyTickets()
    }

    fun fetchMyTickets() {
        val userId = auth.currentUser?.uid ?: return

        viewModelScope.launch {
            try {
                val snapshot = db.collection("tickets")
                    .whereEqualTo("userId", userId)
                    .get()
                    .await()

                tickets = snapshot.toObjects(Ticket::class.java)
            } catch (e: Exception) {
                // Error handling
            } finally {
                isLoading = false
            }
        }
    }
}