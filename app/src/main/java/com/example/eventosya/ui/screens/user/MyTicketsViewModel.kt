package com.example.eventosya.ui.screens.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.Event
import com.example.eventosya.data.model.Ticket
import com.example.eventosya.data.repository.EventRepositoryImpl
import com.example.eventosya.data.repository.TicketRepositoryImpl
import com.example.eventosya.domain.repository.EventRepository
import com.example.eventosya.domain.repository.TicketRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MyTicketsUiState(
    val isLoading: Boolean = false,
    val ticketsWithEvents: List<Pair<Ticket, Event?>> = emptyList(),
    val errorMessage: String? = null
)

class MyTicketsViewModel(
    private val ticketRepository: TicketRepository = TicketRepositoryImpl(),
    private val eventRepository: EventRepository = EventRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyTicketsUiState())
    val uiState = _uiState.asStateFlow()

    private val auth = FirebaseAuth.getInstance()

    init {
        loadMyTickets()
    }

    private fun loadMyTickets() {
        val userId = auth.currentUser?.uid ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Obtenemos los tickets y para cada uno buscamos su evento
            ticketRepository.getMyTickets(userId)
                .combine(eventRepository.getEvents()) { tickets, events ->
                    tickets.map { ticket ->
                        ticket to events.find { it.id == ticket.eventId }
                    }
                }
                .onEach { data ->
                    _uiState.update { it.copy(isLoading = false, ticketsWithEvents = data) }
                }
                .catch { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
                .launchIn(viewModelScope)
        }
    }

    fun getWalletSaveUrl(ticketId: String) {
        // Aquí llamaríamos a la Cloud Function para obtener el JWT firmado de Google Wallet
        // Por ahora simulamos la intención
        _uiState.update { it.copy(errorMessage = "Iniciando integración con Google Wallet...") }
    }
}
