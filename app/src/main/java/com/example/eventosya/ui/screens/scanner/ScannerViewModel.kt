package com.example.eventosya.ui.screens.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.Ticket
import com.example.eventosya.data.repository.TicketRepositoryImpl
import com.example.eventosya.domain.repository.TicketRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ScannerUiState(
    val isLoading: Boolean = false,
    val scannedTicket: Ticket? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ScannerViewModel(
    private val repository: TicketRepository = TicketRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState = _uiState.asStateFlow()

    fun validateTicket(code: String) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            
            val result = repository.validateTicket(code)
            
            result.onSuccess { ticket ->
                _uiState.update { 
                    it.copy(
                        isLoading = false, 
                        scannedTicket = ticket,
                        // CORRECCIÓN: Mensaje solicitado
                        successMessage = "¡Ticket comprado!"
                    ) 
                }
            }
            
            result.onFailure { error ->
                _uiState.update { 
                    it.copy(
                        isLoading = false, 
                        errorMessage = error.message ?: "Error al validar ticket"
                    ) 
                }
            }
        }
    }

    fun resetScanner() {
        _uiState.update { ScannerUiState() }
    }
}
