package com.leosaavedra.eventosya.ui.screens.client

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leosaavedra.eventosya.data.model.Event

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientHomeScreen(
    onEventClick: (Event) -> Unit, // <--- 1. Recibimos la función de navegación
    viewModel: ClientHomeViewModel = viewModel()
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Eventos Disponibles") })
        }
    ) { padding ->
        if (viewModel.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(viewModel.events) { event ->
                    // 2. Pasamos el evento a la tarjeta
                    EventCard(
                        event = event,
                        onClick = { onEventClick(event) } // <--- 3. Ejecutamos la navegación
                    )
                }
            }
        }
    }
}

@Composable
fun EventCard(
    event: Event,
    onClick: () -> Unit // <--- 4. La tarjeta ahora sabe que puede recibir un clic
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = event.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = event.venueName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Fecha: ${event.startAt}",
                style = MaterialTheme.typography.labelMedium
            )
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onClick, // <--- 5. Conectamos el botón con la acción
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Ver Entradas")
            }
        }
    }
}