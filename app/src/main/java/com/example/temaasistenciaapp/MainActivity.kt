package com.example.temaasistenciaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// ----------- DATASTORE INSTANCES -----------
private val ComponentActivity.dataStore by preferencesDataStore(name = "settings_prefs")
private val THEME_KEY = booleanPreferencesKey("dark_mode_enabled")
private val NOTE_KEY = stringPreferencesKey("saved_note")

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            // Estado del tema
            var isDarkTheme by remember { mutableStateOf(false) }

            // Leer preferencia al iniciar
            LaunchedEffect(Unit) {
                isDarkTheme = readTheme()
            }

            MaterialTheme(
                colorScheme = if (isDarkTheme) darkColorScheme() else lightColorScheme()
            ) {

                // Surface para que el fondo cambie correctamente según el tema
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val scope = rememberCoroutineScope()

                    var noteInput by remember { mutableStateOf("") }
                    var savedNote by remember { mutableStateOf("") }

                    // Cargar texto guardado al iniciar
                    LaunchedEffect(Unit) {
                        savedNote = readNote()
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Top,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        // ---------- Selector de tema ----------
                        Text(
                            "Selector de Tema",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Switch(
                            checked = isDarkTheme,
                            onCheckedChange = { newValue ->
                                isDarkTheme = newValue
                                scope.launch { saveTheme(newValue) }
                            }
                        )

                        Spacer(modifier = Modifier.height(40.dp))

                        // ---------- Texto guardado ----------
                        Text(
                            "Nota guardada:",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            savedNote.ifEmpty { "(vacío)" },
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // ---------- Ingreso de nueva nota ----------
                        OutlinedTextField(
                            value = noteInput,
                            onValueChange = { noteInput = it },
                            label = { Text("Nueva nota") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                scope.launch {
                                    saveNote(noteInput)
                                    savedNote = readNote()
                                }
                            },
                            modifier = Modifier.padding(top = 16.dp)
                        ) {
                            Text("Guardar Nota")
                        }
                    }
                }
            }
        }
    }

    // ----------- SAVE THEME -----------
    private suspend fun saveTheme(isDark: Boolean) {
        dataStore.edit { prefs ->
            prefs[THEME_KEY] = isDark
        }
    }

    // ----------- READ THEME -----------
    private suspend fun readTheme(): Boolean {
        val prefs = dataStore.data.first()
        return prefs[THEME_KEY] ?: false
    }

    // ----------- SAVE NOTE -----------
    private suspend fun saveNote(text: String) {
        dataStore.edit { prefs ->
            prefs[NOTE_KEY] = text
        }
    }

    // ----------- READ NOTE -----------
    private suspend fun readNote(): String {
        val prefs = dataStore.data.first()
        return prefs[NOTE_KEY] ?: ""
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewAppScreen() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Vista previa")
                Spacer(modifier = Modifier.height(10.dp))
                Text("Tema y nota se mostrarán aquí.")
            }
        }
    }
}
