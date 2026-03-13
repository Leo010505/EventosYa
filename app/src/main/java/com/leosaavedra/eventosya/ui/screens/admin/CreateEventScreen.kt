package com.leosaavedra.eventosya.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CreateEventScreen(
    viewModel: CreateEventViewModel = viewModel()
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Publicar Evento",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.align(Alignment.Start)
        )

        // --- DATOS BÁSICOS ---
        OutlinedTextField(
            value = viewModel.title,
            onValueChange = { viewModel.title = it },
            label = { Text("Nombre del Evento") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = viewModel.venueName,
            onValueChange = { viewModel.venueName = it },
            label = { Text("Lugar / Venue") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = viewModel.date,
            onValueChange = { viewModel.date = it },
            label = { Text("Fecha y Hora") },
            placeholder = { Text("Ej: 20 de Mayo, 20:00") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = viewModel.description,
            onValueChange = { viewModel.description = it },
            label = { Text("Descripción del Evento") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        // --- SECCIÓN DE TICKETS (NUEVO) ---
        Text(
            text = "Información de Entradas",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Campo Precio
            OutlinedTextField(
                value = viewModel.ticketPrice,
                onValueChange = { viewModel.ticketPrice = it },
                label = { Text("Precio (S/)") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            // Campo Capacidad
            OutlinedTextField(
                value = viewModel.ticketCapacity,
                onValueChange = { viewModel.ticketCapacity = it },
                label = { Text("Capacidad") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mensaje de Feedback
        if (viewModel.message.isNotEmpty()) {
            val isError = !viewModel.message.contains("éxito")
            Text(
                text = viewModel.message,
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // BOTÓN DE PUBLICAR
        Button(
            onClick = {
                viewModel.saveEvent {
                    // Aquí puedes poner un Toast o navegar al inicio
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !viewModel.isSaving
        ) {
            if (viewModel.isSaving) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Text("Publicar Evento y Tickets")
            }
        }
    }
}
