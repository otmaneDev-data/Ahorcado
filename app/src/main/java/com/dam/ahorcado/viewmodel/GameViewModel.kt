package com.dam.ahorcado.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.dam.ahorcado.data.PALABRAS_POR_DEFECTO
import com.dam.ahorcado.data.PUNTOS_POR_INTENTO
import com.dam.ahorcado.data.SCORE_INCREASE
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.data.words.animalWords
import com.dam.ahorcado.data.words.computerWords
import com.dam.ahorcado.data.words.sportWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Una palabra de la partida y si se acertó o no (para el resumen de Resultado)
data class PalabraJugada(val palabra: String, val acertada: Boolean)

// Todo lo que necesita la pantalla para dibujarse.
// Es inmutable (todo val), así que para cambiarlo uso copy()
data class GameUiState(
    val palabraOculta: String = "",
    val letrasUsadas: String = "",
    val fallos: Int = 0,
    val intentosMax: Int = 6,
    val puntuacion: Int = 0,
    val numeroPalabra: Int = 1,
    val totalPalabras: Int = PALABRAS_POR_DEFECTO,
    val palabrasJugadas: List<PalabraJugada> = listOf(),
    val letraRepetida: Boolean = false,
    val rondaTerminada: Boolean = false,
    val acertada: Boolean = false,
    val partidaTerminada: Boolean = false
)

class GameViewModel : ViewModel() {

    // _uiState solo se toca aquí dentro; la UI solo puede leer uiState
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    // La letra que escribe el jugador en el campo (como userGuess en Unscramble)
    var letra by mutableStateOf("")
        private set

    private var categoria = Category.ANIMALES
    private var palabraActual = ""
    private var palabrasUsadas: MutableSet<String> = mutableSetOf()

    // Se llama desde el botón Jugar de Inicio
    fun empezarPartida(nuevaCategoria: Category, dificultad: Difficulty, total: Int) {
        categoria = nuevaCategoria
        palabrasUsadas.clear()
        letra = ""
        _uiState.value = GameUiState(intentosMax = dificultad.intentos, totalPalabras = total)
        nuevaPalabra()
    }

    fun siguientePalabra() {
        _uiState.update { it.copy(numeroPalabra = it.numeroPalabra + 1) }
        nuevaPalabra()
    }

    fun escribirLetra(texto: String) {
        if (texto.isEmpty()) {
            letra = ""
        } else {
            // me quedo con la última letra que se ha escrito, en mayúscula
            val ultima = texto.uppercase().last()
            // solo dejo letras (la Ñ no está entre la A y la Z, por eso va aparte)
            if (ultima in 'A'..'Z' || ultima == 'Ñ') {
                letra = ultima.toString()
            }
        }
    }

    fun probarLetra() {
        val estado = _uiState.value
        // si no hay letra o la palabra ya terminó no hago nada
        if (letra.isEmpty() || estado.rondaTerminada) return

        val nueva = letra[0]
        if (nueva in estado.letrasUsadas) {
            // letra repetida: marco el error pero no cuenta como fallo
            _uiState.update { it.copy(letraRepetida = true) }
        } else {
            var fallos = estado.fallos
            if (nueva !in palabraActual) {
                fallos++
            }
            actualizarRonda(estado.letrasUsadas + nueva, fallos)
        }
        letra = ""
    }

    // La pista revela una letra que no se haya usado y cuesta un intento
    fun darPista() {
        val estado = _uiState.value
        // si solo queda un intento no dejo pedir pista, porque se perdería la palabra
        if (estado.rondaTerminada || estado.intentosMax - estado.fallos <= 1) return

        var pista = palabraActual.random()
        while (pista in estado.letrasUsadas) {
            pista = palabraActual.random()
        }
        actualizarRonda(estado.letrasUsadas + pista, estado.fallos + 1)
    }

    private fun nuevaPalabra() {
        val palabras = when (categoria) {
            Category.ANIMALES -> animalWords
            Category.INFORMATICA -> computerWords
            Category.DEPORTES -> sportWords
        }
        // elijo una al azar y repito si ya ha salido en esta partida (como usedWords)
        var palabra = palabras.random()
        while (palabra in palabrasUsadas) {
            palabra = palabras.random()
        }
        palabraActual = palabra
        palabrasUsadas.add(palabra)

        _uiState.update {
            it.copy(
                palabraOculta = ocultar("", false),
                letrasUsadas = "",
                fallos = 0,
                letraRepetida = false,
                rondaTerminada = false,
                acertada = false
            )
        }
    }

    // Se llama después de cada letra o pista: mira si se ha acertado o perdido
    // y actualiza puntuación y resumen
    private fun actualizarRonda(letras: String, fallos: Int) {
        val estado = _uiState.value

        // la palabra está acertada si todas sus letras están ya en las usadas
        var acertada = true
        for (c in palabraActual) {
            if (c !in letras) {
                acertada = false
            }
        }
        val terminada = acertada || fallos >= estado.intentosMax

        // 20 puntos + 5 por cada intento que sobra
        var puntos = 0
        if (acertada) {
            puntos = SCORE_INCREASE + PUNTOS_POR_INTENTO * (estado.intentosMax - fallos)
        }

        _uiState.update {
            it.copy(
                // si la ronda ha terminado enseño la palabra entera
                palabraOculta = ocultar(letras, terminada),
                letrasUsadas = letras,
                fallos = fallos,
                puntuacion = it.puntuacion + puntos,
                letraRepetida = false,
                rondaTerminada = terminada,
                acertada = acertada,
                partidaTerminada = terminada && it.numeroPalabra == it.totalPalabras,
                palabrasJugadas = if (terminada) {
                    it.palabrasJugadas + PalabraJugada(palabraActual, acertada)
                } else {
                    it.palabrasJugadas
                }
            )
        }
    }

    // Devuelve la palabra con _ en las letras que faltan, por ejemplo "P _ R R _"
    private fun ocultar(letras: String, mostrarTodo: Boolean): String {
        var texto = ""
        for (c in palabraActual) {
            if (mostrarTodo || c in letras) {
                texto += "$c "
            } else {
                texto += "_ "
            }
        }
        return texto.trim()
    }
}
