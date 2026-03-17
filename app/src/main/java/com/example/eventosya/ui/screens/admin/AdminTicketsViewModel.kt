package com.example.eventosya.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.Ticket
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.launch

data class AdminTicketsUiState(
    val isLoading: Boolean = false,
    val tickets: List<Ticket> = emptyList(),
    val errorMessage: String? = null
)

class AdminTicketsViewModel : ViewModel() {
    private val firestore = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(AdminTicketsUiState())
    val uiState: StateFlow<AdminTicketsUiState> = _uiState.asStateFlow()

    init {
        observeTickets()
    }

    private fun observeTickets() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            callbackFlow {
                val subscription = firestore.collection("tickets")
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            close(error)
                            return@addSnapshotListener
                        }
                        val ticketsList = snapshot?.toObjects(Ticket::class.java) ?: emptyList()
                        trySend(ticketsList)
                    }
                awaitClose { subscription.remove() }
            }
            .catch { error ->
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
            }
            .collect { ticketsList ->
                _uiState.update { it.copy(isLoading = false, tickets = ticketsList) }
            }
        }
    }
}
