package com.dam.ahorcado.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dam.ahorcado.R
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.PalabraJugada

// Resultado final: puntuación y lista de palabras jugadas
@Composable
fun ResultScreen(
    jugador: String,
    puntuacion: Int,
    onCompartir: () -> Unit,
    onJugarOtraVez: () -> Unit,
    modifier: Modifier = Modifier,
    gameViewModel: GameViewModel = viewModel()
) {
    // es el mismo GameViewModel que usa la partida, por eso ya tiene las palabras
    val estado by gameViewModel.uiState.collectAsState()

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.resultado_final, jugador, puntuacion),
            style = MaterialTheme.typography.titleLarge
        )
        // LazyColumn porque la lista puede ser de 5 o de 10 palabras
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(estado.palabrasJugadas) { jugada ->
                TarjetaPalabra(jugada, modifier = Modifier.padding(4.dp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onCompartir) {
                Text(stringResource(R.string.compartir))
            }
            Button(onClick = onJugarOtraVez) {
                Text(stringResource(R.string.otra_vez))
            }
        }
    }
}

// Una tarjeta por cada palabra jugada
@Composable
fun TarjetaPalabra(jugada: PalabraJugada, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp)) {
            Text(jugada.palabra)
            Spacer(modifier = Modifier.weight(1f))
            Text(stringResource(if (jugada.acertada) R.string.acertada else R.string.perdida))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ResultScreenPreview() {
    AhorcadoTheme {
        ResultScreen("Otmane", 75, {}, {})
    }
}
