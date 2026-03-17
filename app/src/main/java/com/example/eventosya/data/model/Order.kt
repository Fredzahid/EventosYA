package com.example.eventosya.data.model

import com.google.firebase.Timestamp

data class Order(
    val id: String = "",
    val userId: String = "",
    val eventId: String = "",
    val ticketTypeId: String = "",
    val quantity: Int = 1,
    val total: Double = 0.0,
    val currency: String = "USD",
    val status: String = "COMPLETED", // PENDING, COMPLETED, CANCELLED
    val createdAt: Timestamp? = null
)
