package com.dam.ahorcado.ui.navigation

import androidx.annotation.StringRes
import com.dam.ahorcado.R

enum class AppScreen(val ruta: String, @StringRes val titulo: Int) {
    Inicio("inicio", R.string.app_name),
    Juego("juego/{jugador}/{categoria}/{dificultad}", R.string.titulo_juego),
    Resultado("resultado/{jugador}/{puntuacion}", R.string.titulo_resultado),
    Ajustes("ajustes", R.string.ajustes)
}
