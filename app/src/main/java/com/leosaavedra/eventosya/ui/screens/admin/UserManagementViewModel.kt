package com.leosaavedra.eventosya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.leosaavedra.eventosya.data.model.User

class UserManagementViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    var users by mutableStateOf<List<User>>(emptyList())
        private set

    var isLoading by mutableStateOf(true)
        private set

    init {
        observeUsers()
    }

    private fun observeUsers() {
        db.collection("users").addSnapshotListener { snapshot, error ->
            if (error != null) {
                isLoading = false
                return@addSnapshotListener
            }

            if (snapshot != null) {
                users = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(User::class.java)?.copy(uid = doc.id)
                }
            }
            isLoading = false
        }
    }

    fun toggleStaffRole(userId: String, currentRole: String) {
        if (currentRole == "admin") return // Seguridad: No tocar admins

        val newRole = if (currentRole == "staff") "client" else "staff"
        
        db.collection("users").document(userId)
            .update("role", newRole)
    }
}
