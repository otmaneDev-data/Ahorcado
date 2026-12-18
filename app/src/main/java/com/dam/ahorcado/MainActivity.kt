package com.dam.ahorcado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dam.ahorcado.ui.navigation.AppNavHost
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // leo los ajustes aquí para que el tema oscuro se aplique en cuanto se cambia
            val settingsViewModel: SettingsViewModel = viewModel()
            val ajustes by settingsViewModel.uiState.collectAsState()

            AhorcadoTheme(darkTheme = ajustes.temaOscuro) {
                AppNavHost(settingsViewModel = settingsViewModel)
            }
        }
    }
}
