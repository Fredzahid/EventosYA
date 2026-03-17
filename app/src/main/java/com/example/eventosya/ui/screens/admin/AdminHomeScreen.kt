package com.example.eventosya.ui.screens.admin

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.eventosya.data.model.Event

@Composable
fun AdminHomeScreen(viewModel: AdminHomeViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp // Umbral para List-Detail

        // 5.1 Manejo de estados con AnimatedContent
        AnimatedContent(
            targetState = uiState,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "StateTransition"
        ) { state ->
            when {
                state.isLoading -> LoadingState()
                state.events.isEmpty() -> EmptyState()
                else -> {
                    if (isExpanded) {
                        // DISEÑO PARA TABLET (Lista a la izquierda, detalle a la derecha)
                        Row(Modifier.fillMaxSize()) {
                            EventList(
                                events = state.events,
                                modifier = Modifier.weight(1f),
                                onEventClick = { viewModel.selectEvent(it) }
                            )
                            VerticalDivider()
                            EventDetailPane(
                                event = state.selectedEvent,
                                modifier = Modifier.weight(1.5f)
                            )
                        }
                    } else {
                        // DISEÑO PARA MÓVIL (Lista normal)
                        EventList(
                            events = state.events,
                            modifier = Modifier.fillMaxSize(),
                            onEventClick = { /* Navegar a detalle o mostrar BottomSheet */ }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EventList(events: List<Event>, modifier: Modifier, onEventClick: (Event) -> Unit) {
    LazyColumn(modifier = modifier.padding(8.dp)) {
        items(events) { event ->
            EventItem(event, onClick = { onEventClick(event) })
        }
    }
}

@Composable
fun EventItem(event: Event, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(8.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(text = event.title, style = MaterialTheme.typography.titleLarge)

            // 5.2 Corrección de componente visual (No interactivo)
            // Reemplazamos el Chip que engañaba al usuario por un Badge informativo
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = event.status, // Cambiado de 'category' a 'status' ya que 'category' no existe en el modelo Event
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
fun LoadingState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun EmptyState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("No hay eventos disponibles")
    }
}

@Composable
fun EventDetailPane(event: Event?, modifier: Modifier) {
    Box(modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
        if (event != null) {
            Column {
                Text(text = event.title, style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(8.dp))
                Text(text = event.description)
            }
        } else {
            Text("Selecciona un evento para ver los detalles")
        }
    }
}