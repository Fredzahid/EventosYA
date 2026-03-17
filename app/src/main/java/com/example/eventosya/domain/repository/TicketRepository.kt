package com.example.eventosya.domain.repository

import com.example.eventosya.data.model.Ticket
import kotlinx.coroutines.flow.Flow

interface TicketRepository {
    fun getMyTickets(userId: String): Flow<List<Ticket>>
    suspend fun validateTicket(code: String): Result<Ticket>
    suspend fun getTicketForEvent(eventId: String, userId: String): Result<Ticket?>
}
