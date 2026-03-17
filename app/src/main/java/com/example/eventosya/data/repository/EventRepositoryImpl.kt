package com.example.eventosya.data.repository

import com.example.eventosya.data.model.Event
import com.example.eventosya.data.model.TicketType
import com.example.eventosya.domain.repository.EventRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class EventRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : EventRepository {

    override fun getEvents(): Flow<List<Event>> = callbackFlow {
        val subscription = firestore.collection("events")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val events = snapshot?.toObjects(Event::class.java) ?: emptyList()
                trySend(events)
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun getEventById(eventId: String): Result<Event> = try {
        val snapshot = firestore.collection("events").document(eventId).get().await()
        val event = snapshot.toObject(Event::class.java) ?: throw Exception("Evento no encontrado")
        Result.success(event)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun getTicketTypes(eventId: String): Flow<List<TicketType>> = callbackFlow {
        val subscription = firestore.collection("events").document(eventId).collection("ticketTypes")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val types = snapshot?.toObjects(TicketType::class.java) ?: emptyList()
                trySend(types)
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun createEvent(event: Event): Result<Unit> = try {
        firestore.collection("events").document(event.id).set(event).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
