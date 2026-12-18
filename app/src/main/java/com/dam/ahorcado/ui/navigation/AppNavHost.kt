package com.dam.ahorcado.ui.navigation

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.screens.GameScreen
import com.dam.ahorcado.ui.screens.HomeScreen
import com.dam.ahorcado.ui.screens.ResultScreen
import com.dam.ahorcado.ui.screens.SettingsScreen
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.SettingsViewModel

// Android Studio me pide este OptIn porque TopAppBar es experimental
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(settingsViewModel: SettingsViewModel) {
    // el navController es el que me deja moverme entre pantallas
    val navController = rememberNavController()
    // el GameViewModel lo creo aquí y no dentro de cada pantalla,
    // así Juego y Resultado usan el mismo y Resultado puede ver las palabras jugadas
    val gameViewModel: GameViewModel = viewModel()
    val ajustes by settingsViewModel.uiState.collectAsState()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route
    // según la ruta actual miro en qué pantalla estoy (para el título de la barra)
    val pantalla = when (rutaActual) {
        AppScreen.Juego.ruta -> AppScreen.Juego
        AppScreen.Resultado.ruta -> AppScreen.Resultado
        AppScreen.Ajustes.ruta -> AppScreen.Ajustes
        else -> AppScreen.Inicio
    }

    // rememberSaveable para que el diálogo no se cierre al rotar
    var mostrarDialogo by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(pantalla.titulo)) },
                actions = {
                    if (pantalla == AppScreen.Juego) {
                        TextButton(onClick = { mostrarDialogo = true }) {
                            Text(stringResource(R.string.abandonar))
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = pantalla != AppScreen.Ajustes,
                    onClick = {
                        // Al quitar Ajustes de la pila volvemos donde estábamos
                        navController.popBackStack(AppScreen.Ajustes.ruta, inclusive = true)
                    },
                    icon = { Icon(Icons.Filled.PlayArrow, contentDescription = null) },
                    label = { Text(stringResource(R.string.jugar)) }
                )
                NavigationBarItem(
                    selected = pantalla == AppScreen.Ajustes,
                    onClick = {
                        if (pantalla != AppScreen.Ajustes) {
                            navController.navigate(AppScreen.Ajustes.ruta)
                        }
                    },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                    label = { Text(stringResource(R.string.ajustes)) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppScreen.Inicio.ruta,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = AppScreen.Inicio.ruta) {
                HomeScreen(
                    onJugar = { jugador, categoria, dificultad ->
                        // empiezo la partida aquí y no en GameScreen, porque si no
                        // se reiniciaría cada vez que se gira la pantalla
                        gameViewModel.empezarPartida(categoria, dificultad, ajustes.palabrasPorPartida)
                        navController.navigate("juego/$jugador/${categoria.name}/${dificultad.name}")
                    }
                )
            }
            composable(route = AppScreen.Juego.ruta) { entry ->
                // saco los argumentos de la ruta (siempre llegan como texto)
                val jugador = entry.arguments?.getString("jugador") ?: ""
                val categoria = Category.valueOf(
                    entry.arguments?.getString("categoria") ?: Category.ANIMALES.name
                )
                val dificultad = Difficulty.valueOf(
                    entry.arguments?.getString("dificultad") ?: Difficulty.NORMAL.name
                )

                // El botón Atrás del sistema también pide confirmación
                BackHandler { mostrarDialogo = true }

                GameScreen(
                    jugador = jugador,
                    categoria = categoria,
                    dificultad = dificultad,
                    pistasActivadas = ajustes.pistas,
                    mostrarCategoria = ajustes.mostrarCategoria,
                    onVerResultado = { puntuacion ->
                        // quito la partida de la pila para que Atrás en Resultado no vuelva a ella
                        navController.popBackStack(AppScreen.Inicio.ruta, inclusive = false)
                        navController.navigate("resultado/$jugador/$puntuacion")
                    },
                    gameViewModel = gameViewModel
                )
            }
            composable(route = AppScreen.Resultado.ruta) { entry ->
                val jugador = entry.arguments?.getString("jugador") ?: ""
                val puntuacion = entry.arguments?.getString("puntuacion")?.toInt() ?: 0
                val context = LocalContext.current
                val asunto = stringResource(R.string.compartir_asunto)
                val texto = stringResource(R.string.compartir_texto, jugador, puntuacion)

                ResultScreen(
                    jugador = jugador,
                    puntuacion = puntuacion,
                    onCompartir = { compartir(context, asunto, texto) },
                    onJugarOtraVez = {
                        navController.popBackStack(AppScreen.Inicio.ruta, inclusive = false)
                    },
                    gameViewModel = gameViewModel
                )
            }
            composable(route = AppScreen.Ajustes.ruta) {
                SettingsScreen(settingsViewModel = settingsViewModel)
            }
        }
    }

    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text(stringResource(R.string.abandonar_titulo)) },
            text = { Text(stringResource(R.string.abandonar_texto)) },
            confirmButton = {
                TextButton(onClick = {
                    mostrarDialogo = false
                    navController.popBackStack(AppScreen.Inicio.ruta, inclusive = false)
                }) { Text(stringResource(R.string.si)) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) {
                    Text(stringResource(R.string.no))
                }
            }
        )
    }
}

// Intent implícito para compartir la puntuación con otra app (WhatsApp, correo...)
private fun compartir(context: Context, asunto: String, texto: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, asunto)
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    context.startActivity(Intent.createChooser(intent, asunto))
}
