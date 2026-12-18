package com.dam.ahorcado.viewmodel

import androidx.lifecycle.ViewModel
import com.dam.ahorcado.data.PALABRAS_POR_DEFECTO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val temaOscuro: Boolean = false,
    val palabrasPorPartida: Int = PALABRAS_POR_DEFECTO,
    val pistas: Boolean = true,
    val mostrarCategoria: Boolean = true
)

class SettingsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun cambiarTema(valor: Boolean) = _uiState.update { it.copy(temaOscuro = valor) }
    fun cambiarPalabras(valor: Int) = _uiState.update { it.copy(palabrasPorPartida = valor) }
    fun cambiarPistas(valor: Boolean) = _uiState.update { it.copy(pistas = valor) }
    fun cambiarCategoria(valor: Boolean) = _uiState.update { it.copy(mostrarCategoria = valor) }
}
