package com.dam.ahorcado.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.theme.AhorcadoTheme

// Pantalla de inicio: nombre, categoría y dificultad
@Composable
fun HomeScreen(
    onJugar: (String, Category, Difficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    // rememberSaveable para no perder lo escrito al rotar
    var nombre by rememberSaveable { mutableStateOf("") }
    var errorNombre by rememberSaveable { mutableStateOf(false) }
    var categoria by rememberSaveable { mutableStateOf(Category.ANIMALES) }
    var dificultad by rememberSaveable { mutableStateOf(Difficulty.NORMAL) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = nombre,
            onValueChange = { texto ->
                // quito / y ? porque el nombre va dentro de la ruta y la rompería
                nombre = texto.replace("/", "").replace("?", "")
                errorNombre = false
            },
            label = {
                Text(stringResource(if (errorNombre) R.string.error_nombre else R.string.nombre))
            },
            isError = errorNombre,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        SelectorCategoria(seleccionada = categoria, onSeleccion = { categoria = it })
        SelectorDificultad(seleccionada = dificultad, onSeleccion = { dificultad = it })

        Button(
            onClick = {
                // si el nombre está vacío no dejo jugar y marco el error
                if (nombre.trim().isEmpty()) {
                    errorNombre = true
                } else {
                    onJugar(nombre.trim(), categoria, dificultad)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.jugar))
        }
    }
}

// No guarda estado: recibe la categoría seleccionada y avisa con onSeleccion
@Composable
fun SelectorCategoria(seleccionada: Category, onSeleccion: (Category) -> Unit) {
    val categorias = listOf(Category.ANIMALES, Category.INFORMATICA, Category.DEPORTES)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = stringResource(R.string.categoria),
                style = MaterialTheme.typography.titleMedium
            )
            for (categoria in categorias) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = categoria == seleccionada,
                        onClick = { onSeleccion(categoria) }
                    )
                    Text(stringResource(categoria.nombre))
                }
            }
        }
    }
}

// Menú desplegable para la dificultad
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorDificultad(seleccionada: Difficulty, onSeleccion: (Difficulty) -> Unit) {
    val dificultades = listOf(Difficulty.FACIL, Difficulty.NORMAL, Difficulty.DIFICIL)
    // si el menú está abierto o no; no hace falta guardarlo al rotar
    var expandido by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = it }
    ) {
        OutlinedTextField(
            value = stringResource(seleccionada.nombre),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.dificultad)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            for (dificultad in dificultades) {
                DropdownMenuItem(
                    text = { Text(stringResource(dificultad.nombre)) },
                    onClick = {
                        onSeleccion(dificultad)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    AhorcadoTheme {
        HomeScreen(onJugar = { _, _, _ -> })
    }
}

@Preview(locale = "en")
@Composable
fun HomeScreenDarkPreview() {
    AhorcadoTheme(darkTheme = true) {
        Surface {
            HomeScreen(onJugar = { _, _, _ -> })
        }
    }
}
