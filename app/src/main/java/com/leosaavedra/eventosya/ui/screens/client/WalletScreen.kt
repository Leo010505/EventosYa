package com.leosaavedra.eventosya.ui.screens.client

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.leosaavedra.eventosya.data.model.Ticket
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun WalletScreen(viewModel: WalletViewModel = viewModel()) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Mis Entradas",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (viewModel.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (viewModel.tickets.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Aún no tienes entradas. ¡Ve a explorar eventos!",
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(viewModel.tickets) { ticket ->
                    TicketItem(ticket)
                }
            }
        }
    }
}

@Composable
fun TicketItem(ticket: Ticket) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // --- CABECERA ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(16.dp)
            ) {
                Text(
                    text = ticket.eventTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Ticket Digital • ID: ${ticket.id.take(8)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }

            // --- CUERPO (QR) ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Limpiamos el ID y lo codificamos para la URL
                val ticketIdClean = URLEncoder.encode(ticket.id.trim(), StandardCharsets.UTF_8.toString())
                // Cambiamos a api.qrserver.com que es más estable
                val qrUrl = "https://api.qrserver.com/v1/create-qr-code/?size=500x500&data=$ticketIdClean"

                Surface(
                    modifier = Modifier.size(200.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    AsyncImage(
                        model = qrUrl,
                        contentDescription = "Código QR de acceso",
                        modifier = Modifier.padding(12.dp),
                        contentScale = ContentScale.Fit,
                        onSuccess = { println("DEBUG_QR: Cargado correctamente") },
                        onError = { error ->
                            println("DEBUG_QR: Error en carga -> ${error.result.throwable.message}")
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Etiqueta de Estado
                Surface(
                    color = if (ticket.status == "ACTIVE") Color(0xFF4CAF50) else Color.Gray,
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = if (ticket.status == "ACTIVE") "VÁLIDO" else "USADO",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 24.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Text(
                text = "Muestra este código al Staff en puerta",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
