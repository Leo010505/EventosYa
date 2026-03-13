package com.leosaavedra.eventosya.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

sealed class AdminScreen(val title: String, val icon: ImageVector) {
    object Home : AdminScreen("Inicio", Icons.Default.Home)
    object Tickets : AdminScreen("Validar", Icons.Default.QrCodeScanner)
    object CreateEvent : AdminScreen("Crear", Icons.Default.Add)
    object Users : AdminScreen("Usuarios", Icons.Default.Group)
    object Profile : AdminScreen("Perfil", Icons.Default.Person)
}

@Composable
fun AdminNavigation(
    userRole: String, // Recibido desde MainActivity
    onLogout: () -> Unit
) {
    var currentScreen by remember { mutableStateOf<AdminScreen>(AdminScreen.Home) }

    // 1. FILTRO DE MENÚ: 'staff' no ve ni Crear Evento ni Gestión de Usuarios
    val screens = remember(userRole) {
        val role = userRole.lowercase()
        listOfNotNull(
            AdminScreen.Home,
            AdminScreen.Tickets,
            if (role == "admin") AdminScreen.CreateEvent else null,
            if (role == "admin") AdminScreen.Users else null,
            AdminScreen.Profile
        )
    }

    // 2. PROTECCIÓN DE RUTA: Redirigir al Home si un staff intenta entrar a pantallas de admin
    LaunchedEffect(currentScreen, userRole) {
        val role = userRole.lowercase()
        if (role == "staff") {
            if (currentScreen == AdminScreen.Users || currentScreen == AdminScreen.CreateEvent) {
                currentScreen = AdminScreen.Home
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTablet = this.maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isTablet) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    Spacer(Modifier.weight(1f))
                    screens.forEach { screen ->
                        NavigationRailItem(
                            selected = currentScreen == screen,
                            onClick = { currentScreen = screen },
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) }
                        )
                    }
                    Spacer(Modifier.weight(1f))
                }
            }

            Scaffold(
                bottomBar = {
                    if (!isTablet) {
                        NavigationBar {
                            screens.forEach { screen ->
                                NavigationBarItem(
                                    selected = currentScreen == screen,
                                    onClick = { currentScreen = screen },
                                    icon = { Icon(screen.icon, contentDescription = screen.title) },
                                    label = { Text(screen.title) }
                                )
                            }
                        }
                    }
                }
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    when (currentScreen) {
                        AdminScreen.Home -> AdminHomeScreen(
                            onNavigateToScanner = { currentScreen = AdminScreen.Tickets }
                        )
                        AdminScreen.Tickets -> ScannerScreen()
                        AdminScreen.CreateEvent -> {
                            if (userRole.lowercase() == "admin") {
                                CreateEventScreen()
                            } else {
                                currentScreen = AdminScreen.Home
                            }
                        }
                        AdminScreen.Users -> {
                            if (userRole.lowercase() == "admin") {
                                UserManagementScreen()
                            } else {
                                currentScreen = AdminScreen.Home
                            }
                        }
                        AdminScreen.Profile -> AdminProfileScreen(onLogout = onLogout)
                    }
                }
            }
        }
    }
}
