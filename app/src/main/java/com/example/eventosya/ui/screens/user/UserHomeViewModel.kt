package com.example.eventosya.ui.screens.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.Event
import com.example.eventosya.data.repository.EventRepositoryImpl
import com.example.eventosya.domain.repository.EventRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UserHomeUiState(
    val isLoading: Boolean = false,
    val events: List<Event> = emptyList(),
    val errorMessage: String? = null
)

class UserHomeViewModel(
    private val repository: EventRepository = EventRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserHomeUiState())
    val uiState: StateFlow<UserHomeUiState> = _uiState.asStateFlow()

    init {
        loadEvents()
    }

    private fun loadEvents() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.getEvents()
                .onEach { eventList ->
                    _uiState.update { 
                        it.copy(isLoading = false, events = eventList) 
                    }
                }
                .catch { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
                .launchIn(viewModelScope)
        }
    }
}
