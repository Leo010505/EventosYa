package com.leosaavedra.eventosya.ui.screens.admin

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ProfileViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    var userName by mutableStateOf("Cargando...")
        private set

    var userEmail by mutableStateOf("")
        private set

    var userRole by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(true)
        private set

    init {
        fetchUserData()
    }

    // 1. Convertimos fetchUserData en una función pública para poder llamarla desde fuera
    fun fetchUserData() {
        val currentUser = auth.currentUser
        val uid = currentUser?.uid ?: run {
            userName = "No identificado"
            userRole = ""
            isLoading = false
            return
        }

        // Actualizamos el email actual de la sesión
        userEmail = currentUser.email ?: "Sin email"
        isLoading = true

        viewModelScope.launch {
            try {
                val document = db.collection("users").document(uid).get().await()

                if (document.exists()) {
                    userName = document.getString("name") ?: "Usuario"
                    userRole = document.getString("role") ?: "cliente"
                } else {
                    userName = "Nuevo Usuario"
                    userRole = "cliente"
                }
            } catch (e: Exception) {
                userName = "Error de conexión"
                userRole = ""
            } finally {
                isLoading = false
            }
        }
    }

    fun logout(onLogoutSuccess: () -> Unit) {
        auth.signOut()
        // 2. Limpiamos los datos al salir para que el siguiente no vea lo anterior
        userName = ""
        userRole = ""
        onLogoutSuccess()
    }
}