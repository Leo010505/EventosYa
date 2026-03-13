package com.leosaavedra.eventosya.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leosaavedra.eventosya.data.preferences.ThemePreferences
import kotlinx.coroutines.launch

@Composable
fun AdminProfileScreen(
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember { ThemePreferences(context.applicationContext) }

    val dynamicColorEnabled by preferences.dynamicColorEnabled.collectAsState(initial = false)
    val highContrastEnabled by preferences.highContrastEnabled.collectAsState(initial = false)

    if (viewModel.isLoading) {
        // Pantalla de carga mientras obtenemos tus datos de Firestore
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Mi Perfil",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Avatar Visual con la inicial de tu nombre
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = viewModel.userName.take(1).uppercase(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Info de Usuario
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Nombre", style = MaterialTheme.typography.labelMedium)
                    Text(text = viewModel.userName, style = MaterialTheme.typography.bodyLarge)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = "Email", style = MaterialTheme.typography.labelMedium)
                    Text(text = viewModel.userEmail, style = MaterialTheme.typography.bodyLarge)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = "Rol de Acceso", style = MaterialTheme.typography.labelMedium)
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            text = viewModel.userRole.uppercase(),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Personalización",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.Start)
            )

            // Toggles de Tema
            ListItem(
                headlineContent = { Text("Color Dinámico") },
                supportingContent = { Text("Material You (Android 12+)") },
                trailingContent = {
                    Switch(
                        checked = dynamicColorEnabled,
                        onCheckedChange = { enabled ->
                            scope.launch { preferences.setDynamicColorEnabled(enabled) }
                        }
                    )
                }
            )

            ListItem(
                headlineContent = { Text("Alto Contraste") },
                trailingContent = {
                    Switch(
                        checked = highContrastEnabled,
                        onCheckedChange = { enabled ->
                            scope.launch { preferences.setHighContrastEnabled(enabled) }
                        }
                    )
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            // Botón de Salida
            Button(
                onClick = { viewModel.logout { onLogout() } },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Cerrar Sesión")
            }
        }
    }
}
