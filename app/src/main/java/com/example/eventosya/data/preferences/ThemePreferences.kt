package com.example.eventosya.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extensión para inicializar el DataStore
private val Context.dataStore by preferencesDataStore(name = "theme_settings")

class ThemePreferences(private val context: Context) {

    companion object {
        // Claves para identificar los ajustes en la memoria
        val DYNAMIC_COLOR_ENABLED = booleanPreferencesKey("dynamic_color_enabled")
        val HIGH_CONTRAST_ENABLED = booleanPreferencesKey("high_contrast_enabled")
    }

    // --- LECTURA REACTIVA (Flow) ---

    // Si no existe valor guardado, por defecto usamos 'true' para color dinámico
    val dynamicColorEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[DYNAMIC_COLOR_ENABLED] ?: true
    }

    val highContrastEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[HIGH_CONTRAST_ENABLED] ?: false
    }

    // --- FUNCIONES DE ESCRITURA (suspend) ---

    suspend fun setDynamicColor(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[DYNAMIC_COLOR_ENABLED] = enabled
        }
    }

    suspend fun setHighContrast(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[HIGH_CONTRAST_ENABLED] = enabled
        }
    }
}