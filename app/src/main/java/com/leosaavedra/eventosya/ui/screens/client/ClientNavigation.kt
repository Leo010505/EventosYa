package com.leosaavedra.eventosya.ui.screens.client

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.leosaavedra.eventosya.data.model.Event
import com.leosaavedra.eventosya.ui.screens.admin.AdminProfileScreen

@Composable
fun ClientNavigation(onLogout: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }

    // Estado para controlar si estamos viendo el detalle de un evento
    var selectedEvent by remember { mutableStateOf<Event?>(null) }

    // LÓGICA DE NAVEGACIÓN: Si hay un evento seleccionado, mostramos su pantalla de detalle
    if (selectedEvent != null) {
        EventDetailScreen(
            event = selectedEvent!!,
            onBack = { selectedEvent = null } // Al volver, limpiamos la selección
        )
    } else {
        // Si no hay evento seleccionado, mostramos la interfaz con el BottomBar
        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        label = { Text("Eventos") },
                        icon = { Icon(Icons.Default.DateRange, contentDescription = "Eventos") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        label = { Text("Mis Tickets") },
                        icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Mis Tickets") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        label = { Text("Perfil") },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") }
                    )
                }
            }
        ) { padding ->
            Surface(modifier = Modifier.padding(padding)) {
                when (selectedTab) {
                    // 1. Lista de eventos para explorar
                    0 -> ClientHomeScreen(onEventClick = { event ->
                        selectedEvent = event
                    })

                    // 2. Wallet con los tickets reales de Firebase
                    1 -> WalletScreen()

                    // 3. Tu perfil (reutilizando la lógica de AdminProfileScreen)
                    2 -> AdminProfileScreen(onLogout = onLogout)
                }
            }
        }
    }
}