package com.example.eventosya.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.Event
import com.example.eventosya.data.model.Ticket
import com.example.eventosya.domain.repository.EventRepository
import com.example.eventosya.data.repository.EventRepositoryImpl
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CreateEventViewModel(
    private val repository: EventRepository = EventRepositoryImpl()
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun saveEvent(title: String, category: String, description: String, onShowMessage: (String) -> Unit) {
        if (title.isBlank() || category.isBlank() || description.isBlank()) {
            onShowMessage("Por favor, llena todos los campos")
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val eventId = UUID.randomUUID().toString()
            val newEvent = Event(
                id = eventId,
                title = title,
                description = description,
                startAt = Timestamp.now(),
                status = "UPCOMING"
            )

            val result = repository.createEvent(newEvent)
            
            if (result.isSuccess) {
                // Automáticamente creamos un Ticket de cortesía para este evento (Genera el QR)
                createAutomaticTicket(eventId)
                onShowMessage("Evento creado con éxito")
            } else {
                onShowMessage("Error: ${result.exceptionOrNull()?.localizedMessage}")
            }
            _isLoading.value = false
        }
    }

    private suspend fun createAutomaticTicket(eventId: String) {
        val firestore = FirebaseFirestore.getInstance()
        val ticketId = UUID.randomUUID().toString()
        val ticket = Ticket(
            id = ticketId,
            eventId = eventId,
            code = "QR-$eventId-$ticketId", // El código que se convertirá en QR
            status = "ISSUED"
        )
        try {
            firestore.collection("tickets").document(ticketId).set(ticket).await()
        } catch (e: Exception) {
            // Error silencioso al crear ticket
        }
    }
}
