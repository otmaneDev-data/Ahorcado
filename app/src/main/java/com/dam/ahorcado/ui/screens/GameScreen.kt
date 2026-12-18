package com.dam.ahorcado.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.GameViewModel

// Pantalla de la partida. No tiene lógica: pide todo al GameViewModel
@Composable
fun GameScreen(
    jugador: String,
    categoria: Category,
    dificultad: Difficulty,
    pistasActivadas: Boolean,
    mostrarCategoria: Boolean,
    onVerResultado: (Int) -> Unit,
    modifier: Modifier = Modifier,
    gameViewModel: GameViewModel = viewModel()
) {
    val estado by gameViewModel.uiState.collectAsState()
    // los intentos que quedan = los máximos menos los fallos
    val intentosRestantes = estado.intentosMax - estado.fallos

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("$jugador · ${stringResource(dificultad.nombre)}")
        if (mostrarCategoria) {
            Text(stringResource(categoria.nombre), style = MaterialTheme.typography.titleMedium)
        }
        Text(stringResource(R.string.palabra_numero, estado.numeroPalabra, estado.totalPalabras))
        Text(stringResource(R.string.puntuacion, estado.puntuacion))

        ImagenAhorcado(fallos = estado.fallos, intentosMax = estado.intentosMax)

        LinearProgressIndicator(
            progress = { intentosRestantes / estado.intentosMax.toFloat() },
            modifier = Modifier.fillMaxWidth()
        )
        Text(stringResource(R.string.intentos, intentosRestantes))

        Text(estado.palabraOculta, style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.letras_usadas, estado.letrasUsadas))

        // si la palabra ha terminado enseño el botón para seguir; si no, el campo de letras
        if (estado.rondaTerminada) {
            Text(
                text = stringResource(if (estado.acertada) R.string.acertada else R.string.perdida),
                style = MaterialTheme.typography.titleLarge
            )
            Button(
                onClick = {
                    if (estado.partidaTerminada) {
                        onVerResultado(estado.puntuacion)
                    } else {
                        gameViewModel.siguientePalabra()
                    }
                }
            ) {
                Text(
                    stringResource(
                        if (estado.partidaTerminada) R.string.ver_resultado else R.string.siguiente
                    )
                )
            }
        } else {
            CampoLetra(
                letra = gameViewModel.letra,
                repetida = estado.letraRepetida,
                onLetraCambiada = { gameViewModel.escribirLetra(it) },
                onProbar = { gameViewModel.probarLetra() }
            )
            if (pistasActivadas) {
                // Con un solo intento no se deja pedir pista
                OutlinedButton(
                    onClick = { gameViewModel.darPista() },
                    enabled = intentosRestantes > 1
                ) {
                    Text(stringResource(R.string.pista))
                }
            }
        }
    }
}

// Dibujo del ahorcado según los fallos
@Composable
fun ImagenAhorcado(fallos: Int, intentosMax: Int, modifier: Modifier = Modifier) {
    val imagenes = listOf(
        R.drawable.hangman_0, R.drawable.hangman_1, R.drawable.hangman_2,
        R.drawable.hangman_3, R.drawable.hangman_4, R.drawable.hangman_5,
        R.drawable.hangman_6, R.drawable.hangman_7, R.drawable.hangman_8
    )
    // Repartimos las 8 partes del dibujo entre los intentos de la dificultad
    val indice = fallos * 8 / intentosMax

    Image(
        painter = painterResource(imagenes[indice]),
        contentDescription = stringResource(R.string.imagen_ahorcado, fallos),
        modifier = modifier.size(180.dp)
    )
}

// Campo para escribir la letra y botón Probar (el estado viene de fuera)
@Composable
fun CampoLetra(
    letra: String,
    repetida: Boolean,
    onLetraCambiada: (String) -> Unit,
    onProbar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        OutlinedTextField(
            value = letra,
            onValueChange = onLetraCambiada,
            label = {
                Text(stringResource(if (repetida) R.string.letra_repetida else R.string.letra))
            },
            isError = repetida,
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onProbar() }),
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = onProbar) {
            Text(stringResource(R.string.probar))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GameScreenPreview() {
    AhorcadoTheme {
        GameScreen("Otmane", Category.ANIMALES, Difficulty.NORMAL, true, true, {})
    }
}
