package com.levi.keepclose.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.levi.keepclose.ui.data.ApiClient

@Composable
fun App() {
    val api = remember { ApiClient() }
    var status by remember { mutableStateOf("Verificando...") }

    LaunchedEffect(Unit) {
        status = if (api.isOnline()) "online" else "offline"
    }

    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(status, style = MaterialTheme.typography.headlineMedium)
            }
        }
    }
}