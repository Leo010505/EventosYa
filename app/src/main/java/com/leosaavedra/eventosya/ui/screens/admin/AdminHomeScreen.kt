package com.leosaavedra.eventosya.ui.screens.admin

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leosaavedra.eventosya.data.model.Event

@Composable
fun AdminHomeScreen(
    viewModel: AdminHomeViewModel = viewModel(),
    dashboardViewModel: AdminDashboardViewModel = viewModel(),
    onNavigateToScanner: () -> Unit = {}
) {
    val state = viewModel.uiState

    LaunchedEffect(Unit) {
        viewModel.startObserving()
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToScanner,
                icon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null) },
                text = { Text("Validar Entrada") }
            )
        }
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val scope = this
            val isTablet = scope.maxWidth >= 840.dp

            Column(modifier = Modifier.fillMaxSize()) {
                // SECCIÓN DE EVENTOS
                Box(modifier = Modifier.weight(1f)) {
                    Crossfade(targetState = state, label = "home_content") { targetState ->
                        when (targetState) {
                            is AdminHomeUiState.Loading -> LoadingScreen()
                            is AdminHomeUiState.Empty -> EmptyScreen()
                            is AdminHomeUiState.Content -> {
                                if (isTablet) {
                                    ListDetailLayout(
                                        events = targetState.events,
                                        selectedEvent = targetState.selectedEvent,
                                        onEventClick = { viewModel.selectEvent(it) }
                                    )
                                } else {
                                    EventList(
                                        events = targetState.events,
                                        onEventClick = { viewModel.selectEvent(it) }
                                    )
                                }
                            }
                        }
                    }
                }

                // SECCIÓN DE ESCANEOS RECIENTES
                RecentScansSection(dashboardViewModel)
            }
        }
    }
}

@Composable
fun RecentScansSection(viewModel: AdminDashboardViewModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(16.dp)
    ) {
        Text(
            text = "Escaneos Recientes",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(8.dp))

        if (viewModel.isLoadingLogs) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        } else if (viewModel.recentScans.isEmpty()) {
            Text(
                text = "Esperando ingresos...",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        } else {
            viewModel.recentScans.forEach { log ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "🎟 ${log.staffName}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = log.formattedTime,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun ListDetailLayout(
    events: List<Event>,
    selectedEvent: Event?,
    onEventClick: (Event) -> Unit
) {
    Row(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            EventList(events = events, onEventClick = onEventClick)
        }
        VerticalDivider()
        Box(modifier = Modifier.weight(1.5f)) {
            EventDetailPane(event = selectedEvent)
        }
    }
}

@Composable
fun EventList(events: List<Event>, onEventClick: (Event) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Tus Eventos", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        items(events) { event ->
            Card(onClick = { onEventClick(event) }, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = event.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(text = "📍 ${event.venueName}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun EventDetailPane(event: Event?) {
    if (event == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Selecciona un evento")
        }
    } else {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Text(text = event.title, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "📍 ${event.venueName}", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = event.description, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun EmptyScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("No hay eventos registrados")
    }
}
