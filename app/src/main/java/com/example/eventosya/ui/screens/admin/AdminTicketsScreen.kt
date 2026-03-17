package com.example.eventosya.ui.screens.admin

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eventosya.data.model.Ticket
import com.example.eventosya.ui.QRCodeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTicketsScreen(viewModel: AdminTicketsViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Tickets Generados") })
        }
    ) { padding ->
        AnimatedContent(
            targetState = uiState,
            modifier = Modifier.padding(padding),
            label = "TicketsStateTransition"
        ) { state ->
            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                state.tickets.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No hay tickets creados") }
                else -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(state.tickets) { ticket ->
                            TicketItem(ticket)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TicketItem(ticket: Ticket) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Ticket ID: ${ticket.id.take(8)}...", style = MaterialTheme.typography.titleMedium)
                Text("Estado: ${ticket.status}", style = MaterialTheme.typography.bodySmall)
                Text("Código: ${ticket.code}", style = MaterialTheme.typography.labelSmall)
            }
            
            val qrBitmap = remember(ticket.code) { QRCodeUtils.generateQrCode(ticket.code) }
            if (qrBitmap != null) {
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "QR Code",
                    modifier = Modifier.size(80.dp)
                )
            }
        }
    }
}
