package com.leosaavedra.eventosya.ui.screens.register

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.leosaavedra.eventosya.data.model.User
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class RegisterViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // Estados para los campos de entrada
    var name by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    fun registerUser(onSuccess: () -> Unit) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            errorMessage = "Todos los campos son obligatorios"
            return
        }

        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            try {
                // 1. Crear el usuario en Firebase Authentication
                val authResult = auth.createUserWithEmailAndPassword(email, password).await()
                val uid = authResult.user?.uid ?: throw Exception("No se pudo obtener el UID")

                // 2. Crear el objeto de usuario usando tu Data Class User.kt
                val newUser = User(
                    uid = uid,
                    name = name,
                    email = email,
                    role = "cliente" // Rol por defecto para nuevos registros
                )

                // 3. Guardar en Firestore (Colección "users")
                db.collection("users").document(uid).set(newUser).await()

                onSuccess()
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Error desconocido al registrar"
            } finally {
                isLoading = false
            }
        }
    }
}