package com.dam.ahorcado.data.model

import androidx.annotation.StringRes
import com.dam.ahorcado.R

enum class Category(@StringRes val nombre: Int) {
    ANIMALES(R.string.animales),
    INFORMATICA(R.string.informatica),
    DEPORTES(R.string.deportes)
}
