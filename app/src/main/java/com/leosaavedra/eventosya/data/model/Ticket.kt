package com.leosaavedra.eventosya.data.model

data class Ticket(
    val id: String = "",           // El ID único del ticket en Firebase
    val eventId: String = "",      // Para saber a qué evento pertenece
    val eventTitle: String = "",   // Para mostrar el nombre en el Wallet sin volver a consultar
    val userId: String = "",       // El dueño del ticket
    val status: String = "ACTIVE", // ACTIVE (Vigente) o USED (Ya escaneado)
    val purchaseDate: Long = System.currentTimeMillis(),
    val qrCode: String = ""        // El contenido del QR (normalmente el ID del ticket)
)