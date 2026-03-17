package com.example.eventosya.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.Event
import com.example.eventosya.domain.repository.EventRepository
import com.example.eventosya.data.repository.EventRepositoryImpl
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AdminHomeUiState(
    val isLoading: Boolean = false,
    val events: List<Event> = emptyList(),
    val selectedEvent: Event? = null,
    val errorMessage: String? = null
)

class AdminHomeViewModel(
    private val repository: EventRepository = EventRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminHomeUiState())
    val uiState: StateFlow<AdminHomeUiState> = _uiState.asStateFlow()

    init {
        observeEvents()
    }

    private fun observeEvents() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.getEvents()
                .onEach { eventList ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            events = eventList,
                            selectedEvent = it.selectedEvent ?: eventList.firstOrNull()
                        ) 
                    }
                }
                .catch { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
                .launchIn(viewModelScope)
        }
    }

    fun selectEvent(event: Event) {
        _uiState.update { it.copy(selectedEvent = event) }
    }
}
