package com.example.eventosya.data.model

import com.google.firebase.Timestamp

data class Ticket(
    val id: String = "",
    val eventId: String = "",
    val userId: String = "",
    val ticketTypeId: String = "",
    val code: String = "", // El código QR escaneado
    val status: String = "ISSUED", // ISSUED, USED, REFUNDED
    val usedAt: Timestamp? = null,
    val walletObjectId: String? = null
)
