package com.leosaavedra.eventosya.ui.screens.admin

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class StaffViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    var scanResult by mutableStateOf<String?>(null)
    var isLoading by mutableStateOf(false)
    var uiState by mutableStateOf<ScanState>(ScanState.Idle)

    fun processTicket(ticketId: String) {
        val id = ticketId.trim()
        if (id.isEmpty() || isLoading || uiState is ScanState.Success || uiState is ScanState.Error) return
        
        isLoading = true
        viewModelScope.launch {
            try {
                val ticketDoc = db.collection("tickets").document(id).get().await()
                
                if (ticketDoc.exists()) {
                    val status = ticketDoc.getString("status")
                    val eventId = ticketDoc.getString("eventId") ?: "unknown"
                    
                    if (status == "ACTIVE") {
                        // Ticket válido, procedemos con el log y la actualización
                        saveScanLogAndMarkUsed(id, eventId)
                    } else {
                        uiState = ScanState.Error("Este ticket ya fue usado")
                        isLoading = false
                    }
                } else {
                    uiState = ScanState.Error("Ticket no encontrado")
                    isLoading = false
                }
            } catch (e: Exception) {
                uiState = ScanState.Error("Error: ${e.message}")
                isLoading = false
            }
        }
    }

    private suspend fun saveScanLogAndMarkUsed(ticketId: String, eventId: String) {
        val currentUser = auth.currentUser
        val staffId = currentUser?.uid ?: "unknown"
        
        try {
            // Obtenemos el nombre del staff desde Firestore
            val userDoc = db.collection("users").document(staffId).get().await()
            val staffName = userDoc.getString("name") ?: currentUser?.email ?: "Staff"

            val batch = db.batch()

            // 1. Marcar ticket como usado
            val ticketRef = db.collection("tickets").document(ticketId)
            batch.update(ticketRef, mapOf(
                "status" to "USED",
                "usedAt" to FieldValue.serverTimestamp()
            ))

            // 2. Crear log de escaneo
            val logRef = db.collection("scan_logs").document()
            batch.set(logRef, mapOf(
                "ticketId" to ticketId,
                "staffId" to staffId,
                "staffName" to staffName,
                "eventId" to eventId,
                "timestamp" to FieldValue.serverTimestamp()
            ))

            batch.commit().await()
            uiState = ScanState.Success("¡Ingreso Autorizado!")
        } catch (e: Exception) {
            uiState = ScanState.Error("Error al procesar: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    fun resetScanner() {
        uiState = ScanState.Idle
        scanResult = null
        isLoading = false
    }
}

sealed class ScanState {
    object Idle : ScanState()
    data class Success(val message: String) : ScanState()
    data class Error(val message: String) : ScanState()
}
