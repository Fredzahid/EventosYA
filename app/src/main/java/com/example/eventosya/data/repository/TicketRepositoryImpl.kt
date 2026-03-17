package com.example.eventosya.data.repository

import com.example.eventosya.data.model.Ticket
import com.example.eventosya.domain.repository.TicketRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class TicketRepositoryImpl(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : TicketRepository {

    override fun getMyTickets(userId: String): Flow<List<Ticket>> = callbackFlow {
        val subscription = db.collection("tickets")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val tickets = snapshot?.toObjects(Ticket::class.java) ?: emptyList()
                trySend(tickets)
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun validateTicket(code: String): Result<Ticket> {
        return try {
            val query = db.collection("tickets")
                .whereEqualTo("code", code)
                .get()
                .await()

            if (query.isEmpty) {
                return Result.failure(Exception("Ticket no encontrado"))
            }

            val doc = query.documents.first()
            val ticket = doc.toObject(Ticket::class.java)!!

            if (ticket.status == "USED") {
                return Result.failure(Exception("Este ticket ya ha sido utilizado"))
            }

            db.collection("tickets").document(doc.id)
                .update(
                    "status", "USED",
                    "usedAt", com.google.firebase.Timestamp.now()
                ).await()

            Result.success(ticket.copy(status = "USED"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTicketForEvent(eventId: String, userId: String): Result<Ticket?> = try {
        val query = db.collection("tickets")
            .whereEqualTo("eventId", eventId)
            .whereEqualTo("userId", userId)
            .get()
            .await()
        
        val ticket = query.documents.firstOrNull()?.toObject(Ticket::class.java)
        Result.success(ticket)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
