package com.example.eventosya.ui.screens.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.Event
import com.example.eventosya.data.model.Order
import com.example.eventosya.data.model.TicketType
import com.example.eventosya.data.repository.EventRepositoryImpl
import com.example.eventosya.domain.repository.EventRepository
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class EventDetailUiState(
    val isLoading: Boolean = false,
    val event: Event? = null,
    val ticketTypes: List<TicketType> = emptyList(),
    val errorMessage: String? = null,
    val purchaseSuccess: Boolean = false
)

class EventDetailViewModel(
    private val eventId: String,
    private val repository: EventRepository = EventRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventDetailUiState())
    val uiState: StateFlow<EventDetailUiState> = _uiState.asStateFlow()

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    init {
        loadEventDetails()
    }

    private fun loadEventDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            val eventResult = repository.getEventById(eventId)
            
            eventResult.onSuccess { event ->
                _uiState.update { it.copy(event = event) }
                
                repository.getTicketTypes(eventId)
                    .onEach { types ->
                        _uiState.update { it.copy(isLoading = false, ticketTypes = types) }
                    }
                    .catch { error ->
                        _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                    }
                    .launchIn(viewModelScope)
            }.onFailure { error ->
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
            }
        }
    }

    fun purchaseTicket(ticketType: TicketType) {
        val user = auth.currentUser ?: return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                // 1. Crear la Orden
                val orderId = UUID.randomUUID().toString()
                val order = Order(
                    id = orderId,
                    userId = user.uid,
                    eventId = eventId,
                    ticketTypeId = ticketType.id,
                    total = ticketType.price,
                    createdAt = Timestamp.now()
                )
                
                // Usamos una transacción para asegurar que no se vendan más de la capacidad
                db.runTransaction { transaction ->
                    val ticketTypeRef = db.collection("events").document(eventId)
                        .collection("ticketTypes").document(ticketType.id)
                    
                    val snapshot = transaction.get(ticketTypeRef)
                    val currentSold = snapshot.getLong("sold") ?: 0
                    val capacity = snapshot.getLong("capacity") ?: 0
                    
                    if (currentSold >= capacity) {
                        throw Exception("Entradas agotadas para este tipo")
                    }
                    
                    // Actualizar contador
                    transaction.update(ticketTypeRef, "sold", currentSold + 1)
                    
                    // Guardar Orden
                    transaction.set(db.collection("orders").document(orderId), order)
                    
                    // 2. Generar el Ticket (En un sistema real esto lo haría una Cloud Function)
                    val ticketId = UUID.randomUUID().toString()
                    val ticketCode = UUID.randomUUID().toString().take(8).uppercase()
                    val ticket = mapOf(
                        "id" to ticketId,
                        "eventId" to eventId,
                        "userId" to user.uid,
                        "ticketTypeId" to ticketType.id,
                        "code" to ticketCode,
                        "status" to "ISSUED",
                        "createdAt" to Timestamp.now()
                    )
                    transaction.set(db.collection("tickets").document(ticketId), ticket)
                }.await()
                
                _uiState.update { it.copy(isLoading = false, purchaseSuccess = true) }
                
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }
}
