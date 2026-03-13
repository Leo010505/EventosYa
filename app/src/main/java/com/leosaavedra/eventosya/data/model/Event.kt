package com.leosaavedra.eventosya.data.model

data class Event(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val venueName: String = "",
    val startAt: String = "",
    val status: String = "PUBLISHED"
)
