package com.example.temaasistenciaapp

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun ThemeSelectorScreen(
    isDark: Boolean,
    onThemeChange: (Boolean) -> Unit,
    saveTheme: suspend (Boolean) -> Unit,
    readTheme: suspend () -> Boolean
) {
    val scope = rememberCoroutineScope()

    var currentTheme by remember { mutableStateOf(isDark) }

    // Cargar preferencia al iniciar
    LaunchedEffect(Unit) {
        currentTheme = readTheme()
        onThemeChange(currentTheme)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                "Configuración de Tema",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "Selecciona el tema que prefieras. El modo oscuro puede ayudar a los adultos mayores a reducir la fatiga visual.",
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Modo oscuro")
                Spacer(modifier = Modifier.width(16.dp))
                Switch(
                    checked = currentTheme,
                    onCheckedChange = {
                        currentTheme = it
                        onThemeChange(it)
                    }
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    scope.launch {
                        saveTheme(currentTheme)
                    }
                }
            ) {
                Text("Guardar preferencia")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewThemeSelector() {
    MaterialTheme {
        ThemeSelectorScreen(
            isDark = false,
            onThemeChange = {},
            saveTheme = {},
            readTheme = { false }
        )
    }
}
