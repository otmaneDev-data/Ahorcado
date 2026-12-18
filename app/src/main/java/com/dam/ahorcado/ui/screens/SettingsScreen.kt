package com.dam.ahorcado.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.dam.ahorcado.viewmodel.SettingsViewModel

// Ajustes: todo se guarda en el SettingsViewModel
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val estado by settingsViewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FilaSwitch(R.string.tema_oscuro, estado.temaOscuro) { settingsViewModel.cambiarTema(it) }
        FilaSwitch(R.string.pistas, estado.pistas) { settingsViewModel.cambiarPistas(it) }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = estado.mostrarCategoria,
                onCheckedChange = { settingsViewModel.cambiarCategoria(it) }
            )
            Text(stringResource(R.string.mostrar_categoria))
        }

        Text(stringResource(R.string.palabras_por_partida))
        for (cantidad in listOf(5, 10)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = estado.palabrasPorPartida == cantidad,
                    onClick = { settingsViewModel.cambiarPalabras(cantidad) }
                )
                Text("$cantidad")
            }
        }
    }
}

// Fila con un texto y un Switch; la uso para el tema y las pistas
@Composable
fun FilaSwitch(texto: Int, activado: Boolean, onCambio: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(stringResource(texto))
        Spacer(modifier = Modifier.weight(1f))
        Switch(checked = activado, onCheckedChange = onCambio)
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    AhorcadoTheme {
        SettingsScreen()
    }
}
