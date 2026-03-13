package com.leosaavedra.eventosya.ui.screens.admin

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTicketsScreen(viewModel: AdminTicketsViewModel = viewModel()) {
    val uiState = viewModel.uiState

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Reporte de Ventas") }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AnimatedContent(
                targetState = uiState,
                transitionSpec = {
                    (fadeIn() + scaleIn()).togetherWith(fadeOut() + scaleOut())
                },
                label = "tickets_transition"
            ) { state ->
                when (state) {
                    is AdminTicketsUiState.Loading -> LoadingTickets()
                    is AdminTicketsUiState.Empty -> EmptyTickets()
                    is AdminTicketsUiState.Content -> SalesList(salesReport = state.salesReport)
                }
            }
        }
    }
}

@Composable
fun SalesList(salesReport: List<EventSales>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Resumen por Evento",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        items(salesReport) { sale ->
            EventSaleCard(sale = sale)
        }
    }
}

@Composable
fun EventSaleCard(sale: EventSales) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = sale.eventTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Asistentes: ${sale.sold} / ${sale.capacity}",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "${(sale.progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { sale.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp),
                color = if (sale.progress > 0.9f) Color.Red else MaterialTheme.colorScheme.primary,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Tipo de Entrada", style = MaterialTheme.typography.labelMedium)
                    // Lógica para evento GRATIS
                    if (sale.price > 0) {
                        Text(
                            text = "S/ ${"%.2f".format(sale.price)}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    } else {
                        Text(
                            text = "GRATIS",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF4CAF50), // Verde esmeralda
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Total Recaudado", style = MaterialTheme.typography.labelMedium)
                    Text(
                        text = "S/ ${"%.2f".format(sale.revenue)}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (sale.price > 0) MaterialTheme.colorScheme.secondary else Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun LoadingTickets() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Cargando reporte de ventas...")
    }
}

@Composable
fun EmptyTickets() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Aún no hay eventos configurados.")
    }
}
