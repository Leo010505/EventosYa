package com.leosaavedra.eventosya.ui.screens.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.credentials.Credential
import androidx.credentials.CustomCredential
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * 4.1 El estado de la UI mejorado para Leo Saavedra
 */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isLoginSuccess: Boolean = false,
    val userRole: String? = null // Para almacenar el rol (Admin/Staff/Usuario)
)

/**
 * 4.2 La clase LoginViewModel
 */
class LoginViewModel : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun onEmailChange(email: String) {
        uiState = uiState.copy(email = email, emailError = null, errorMessage = null)
    }

    fun onPasswordChange(password: String) {
        uiState = uiState.copy(password = password, passwordError = null, errorMessage = null)
    }

    /**
     * Limpia el estado del login.
     * Esencial para que al cerrar sesión no se dispare el autologin.
     */
    fun resetState() {
        uiState = LoginUiState()
    }

    // --- 1.2 Validar antes de hacer sign-in ---
    fun loginWithEmail() {
        val email = uiState.email.trim()
        val password = uiState.password

        var hasError = false
        var emailError: String? = null
        var passwordError: String? = null

        if (email.isBlank()) {
            emailError = "El correo no puede estar vacío"
            hasError = true
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError = "Formato de correo inválido"
            hasError = true
        }

        if (password.isBlank()) {
            passwordError = "La contraseña no puede estar vacía"
            hasError = true
        }

        if (hasError) {
            uiState = uiState.copy(emailError = emailError, passwordError = passwordError)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, emailError = null, passwordError = null)
            try {
                // 1. Autenticar en Firebase Auth
                val result = auth.signInWithEmailAndPassword(email, password).await()

                // 2. Obtener el rol real de Firestore (Paso 6 de tu guía)
                fetchUserRoleAndFinish(result.user?.uid)

            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Error al iniciar sesión"
                )
            }
        }
    }

    // --- 1.3 Recuperar contraseña ---
    fun sendPasswordReset() {
        val email = uiState.email.trim()
        if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            uiState = uiState.copy(emailError = "Ingresa un correo válido para recuperar la contraseña")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, infoMessage = null)
            try {
                auth.sendPasswordResetEmail(email).await()
                uiState = uiState.copy(
                    isLoading = false,
                    infoMessage = "Se ha enviado un correo para restablecer tu contraseña"
                )
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Error al enviar correo de recuperación"
                )
            }
        }
    }

    // --- Google Sign-In con Credential Manager ---
    fun handleGoogleSignInResult(credential: Credential) {
        if (credential is CustomCredential &&
            credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {

            try {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken
                firebaseAuthWithGoogle(idToken)
            } catch (e: Exception) {
                uiState = uiState.copy(errorMessage = "Error al procesar la cuenta de Google")
            }
        } else {
            uiState = uiState.copy(errorMessage = "Credencial de Google no válida")
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
                val result = auth.signInWithCredential(firebaseCredential).await()

                // Obtener rol después de login con Google
                fetchUserRoleAndFinish(result.user?.uid)

            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Error con Google Sign-In"
                )
            }
        }
    }

    /**
     * Función clave: Lee el rol de Firestore antes de dar el "OK" final
     * Esto asegura que las Reglas de Seguridad (isOwner/isAdmin) se cumplan.
     */
    private suspend fun fetchUserRoleAndFinish(uid: String?) {
        if (uid == null) throw Exception("Usuario no encontrado")

        val document = db.collection("users").document(uid).get().await()
        val role = document.getString("role") ?: "Usuario"

        uiState = uiState.copy(
            isLoading = false,
            isLoginSuccess = true,
            userRole = role
        )
    }

    fun onGoogleSignInError(error: String) {
        uiState = uiState.copy(errorMessage = error)
    }
}
