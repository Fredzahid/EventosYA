package com.example.eventosya.domain.repository

import com.example.eventosya.data.model.Event
import com.example.eventosya.data.model.TicketType
import kotlinx.coroutines.flow.Flow

interface EventRepository {
    fun getEvents(): Flow<List<Event>>
    suspend fun getEventById(eventId: String): Result<Event>
    fun getTicketTypes(eventId: String): Flow<List<TicketType>>
    suspend fun createEvent(event: Event): Result<Unit>
}
