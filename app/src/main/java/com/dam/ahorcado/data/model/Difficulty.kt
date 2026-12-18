package com.dam.ahorcado.data.model

import androidx.annotation.StringRes
import com.dam.ahorcado.R

enum class Difficulty(@StringRes val nombre: Int, val intentos: Int) {
    FACIL(R.string.facil, 8),
    NORMAL(R.string.normal, 6),
    DIFICIL(R.string.dificil, 4)
}
