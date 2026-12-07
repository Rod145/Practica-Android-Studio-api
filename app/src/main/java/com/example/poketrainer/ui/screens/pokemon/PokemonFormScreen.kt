package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.ui.components.cajaError
import com.example.poketrainer.ui.components.cargando
import com.example.poketrainer.ui.components.verificarNivel
import com.example.poketrainer.ui.components.verificarVacio
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun PokemonFormScreen(pokemonId: Int?, onBack: () -> Unit, onSaved: (Int) -> Unit, viewmodel: PokemonFormViewModel = viewModel(factory = PokemonFormViewModel.Factory)) {
    val state = viewmodel.uiState.collectAsState().value

    LaunchedEffect(Unit) {
        if (pokemonId != null) {
            viewmodel.cargar(pokemonId)
        }
    }

    LaunchedEffect(state.idGuardado) {
        if (state.idGuardado != null) {
            onSaved(state.idGuardado)
        }
    }

    PokemonFormContenido(
        state = state,
        esNuevo = pokemonId == null,
        onNombre = { viewmodel.nombre(it) },
        onTipo = { viewmodel.tipo(it) },
        onNivel = { viewmodel.nivel(it) },
        onGuardar = {
            viewmodel.errorNombre(verificarVacio(state.nombre))
            viewmodel.errorTipo(verificarVacio(state.tipo))
            viewmodel.errorNivel(verificarNivel(state.nivel))
            val bien = !verificarVacio(state.nombre) && !verificarVacio(state.tipo) && !verificarNivel(state.nivel)
            if (bien) {
                viewmodel.guardar(pokemonId)
            }
        },
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonFormContenido(state: PokemonFormState, esNuevo: Boolean, onNombre: (String) -> Unit, onTipo: (String) -> Unit, onNivel: (String) -> Unit, onGuardar: () -> Unit, onBack: () -> Unit) {
    val titulo = if (esNuevo) "Capturar Pokémon" else "Editar Pokémon"
    val boton = if (esNuevo) "Capturar" else "Guardar cambios"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar") } }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (state.cargando) {
                cargando()
            } else {
                Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                    OutlinedTextField(
                        value = state.nombre,
                        onValueChange = onNombre,
                        label = { Text("Nombre") },
                        isError = state.errorNombre,
                        supportingText = { if (state.errorNombre) { Text("ingresa el nombre") } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.tipo,
                        onValueChange = onTipo,
                        label = { Text("Tipo") },
                        isError = state.errorTipo,
                        supportingText = { if (state.errorTipo) { Text("ingresa el tipo") } else { Text("en ingles, ejemplo: fire o grass,poison") } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.nivel,
                        onValueChange = onNivel,
                        label = { Text("Nivel") },
                        isError = state.errorNivel,
                        supportingText = { if (state.errorNivel) { Text("el nivel debe ser de 1 a 100") } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (state.mensaje != "") {
                        cajaError(state.mensaje)
                    }
                    Spacer(modifier = Modifier.padding(top = 24.dp))
                    Button(onClick = onGuardar, enabled = !state.guardando, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                        if (state.guardando) {
                            Text("Cargando...")
                        } else {
                            Text(boton)
                        }
                    }
                }
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun prPokemonForm() {
    PokeTrainerTheme {
        PokemonFormContenido(PokemonFormState(nombre = "Pikachu", tipo = "electric", nivel = "12"), true, {}, {}, {}, {}, {})
    }
}
