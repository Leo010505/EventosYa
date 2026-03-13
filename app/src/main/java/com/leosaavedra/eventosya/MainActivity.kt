package com.leosaavedra.eventosya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leosaavedra.eventosya.data.preferences.ThemePreferences
import com.leosaavedra.eventosya.ui.screens.admin.AdminNavigation
import com.leosaavedra.eventosya.ui.screens.admin.ProfileViewModel
import com.leosaavedra.eventosya.ui.screens.client.ClientNavigation
import com.leosaavedra.eventosya.ui.screens.login.LoginScreen
import com.leosaavedra.eventosya.ui.screens.login.LoginViewModel
import com.leosaavedra.eventosya.ui.screens.register.RegisterScreen
import com.leosaavedra.eventosya.ui.theme.EventosYATheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val preferences = remember { ThemePreferences(context.applicationContext) }

            val dynamicColorEnabled by preferences.dynamicColorEnabled.collectAsState(initial = false)
            val highContrastEnabled by preferences.highContrastEnabled.collectAsState(initial = false)

            EventosYATheme(
                dynamicColor = dynamicColorEnabled,
                highContrast = highContrastEnabled
            ) {
                val loginViewModel: LoginViewModel = viewModel()
                val profileViewModel: ProfileViewModel = viewModel()

                var isLoggedIn by remember { mutableStateOf(false) }
                var showRegister by remember { mutableStateOf(false) }

                if (isLoggedIn) {
                    val role = profileViewModel.userRole.lowercase()
                    
                    when (role) {
                        "admin", "staff" -> {
                            AdminNavigation(
                                userRole = role, // Pasamos el rol para filtrar el menú
                                onLogout = {
                                    loginViewModel.resetState()
                                    profileViewModel.logout {
                                        isLoggedIn = false
                                    }
                                }
                            )
                        }
                        "cliente" -> {
                            ClientNavigation(onLogout = {
                                loginViewModel.resetState()
                                profileViewModel.logout {
                                    isLoggedIn = false
                                }
                            })
                        }
                        else -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                } else {
                    if (showRegister) {
                        RegisterScreen(
                            onRegisterSuccess = { showRegister = false },
                            onBackToLogin = { showRegister = false }
                        )
                    } else {
                        LoginScreen(
                            viewModel = loginViewModel,
                            onLoginSuccess = {
                                profileViewModel.fetchUserData()
                                isLoggedIn = true
                            },
                            onNavigateToRegister = { showRegister = true }
                        )
                    }
                }
            }
        }
    }
}
