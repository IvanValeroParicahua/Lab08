package com.example.temaasistenciaapp.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Crear instancia de DataStore
val Context.appDataStore by preferencesDataStore(name = "app_preferences")

class DataStoreManager(private val context: Context) {

    companion object {
        private val USER_NOTE_KEY = stringPreferencesKey("user_note")
    }

    // Guardar cadena
    suspend fun saveNote(text: String) {
        context.appDataStore.edit { prefs ->
            prefs[USER_NOTE_KEY] = text
        }
    }

    // Leer cadena
    val note: Flow<String> = context.appDataStore.data.map { prefs ->
        prefs[USER_NOTE_KEY] ?: ""
    }
}
