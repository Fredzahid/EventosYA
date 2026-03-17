package com.example.eventosya.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.eventosya.data.preferences.ThemePreferences
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminProfileScreen(preferences: ThemePreferences) {
    val scope = rememberCoroutineScope()
    val auth = FirebaseAuth.getInstance()

    val dynamicColorEnabled by preferences.dynamicColorEnabled.collectAsState(initial = true)
    val highContrastEnabled by preferences.highContrastEnabled.collectAsState(initial = false)

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Perfil de Administrador") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(100.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = auth.currentUser?.displayName ?: "Administrador",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = auth.currentUser?.email ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = "Rol: ADMINISTRADOR",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
            HorizontalDivider()

            Text(
                text = "Preferencias de la App",
                modifier = Modifier.padding(vertical = 16.dp).align(Alignment.Start),
                style = MaterialTheme.typography.titleMedium
            )

            SettingsToggle(
                icon = Icons.Default.Palette,
                title = "Colores Dinámicos",
                checked = dynamicColorEnabled,
                onCheckedChange = { enabled ->
                    scope.launch { preferences.setDynamicColor(enabled) }
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            // BOTÓN CERRAR SESIÓN FUNCIONAL
            Button(
                onClick = {
                    auth.signOut()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Cerrar Sesión")
            }
        }
    }
}

@Composable
fun SettingsToggle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.width(16.dp))
        Text(text = title, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
