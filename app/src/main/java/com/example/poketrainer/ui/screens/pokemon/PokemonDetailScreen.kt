package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.ui.components.cajaError
import com.example.poketrainer.ui.components.cargando
import com.example.poketrainer.ui.components.mensajeError
import com.example.poketrainer.ui.components.pokemonsEjemplo
import com.example.poketrainer.ui.components.sprite
import com.example.poketrainer.ui.components.tipos
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun PokemonDetailScreen(id: Int, onBack: () -> Unit, onEdit: () -> Unit, onTrainerClick: (Int) -> Unit, viewmodel: PokemonDetailViewModel = viewModel(factory = PokemonDetailViewModel.Factory)) {
    val state = viewmodel.uiState.collectAsState().value

    LaunchedEffect(Unit) {
        viewmodel.cargar(id)
    }

    LaunchedEffect(state.liberado) {
        if (state.liberado) {
            onBack()
        }
    }

    PokemonDetailContenido(
        state = state,
        onBack = onBack,
        onEdit = onEdit,
        onTrainerClick = onTrainerClick,
        onReintentar = { viewmodel.cargar(id) },
        onPreguntarLiberar = { viewmodel.preguntarLiberar(it) },
        onLiberar = { viewmodel.liberar(id) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailContenido(state: PokemonDetailState, onBack: () -> Unit, onEdit: () -> Unit, onTrainerClick: (Int) -> Unit, onReintentar: () -> Unit, onPreguntarLiberar: (Boolean) -> Unit, onLiberar: () -> Unit) {
    val pokemon = state.pokemon

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(pokemon?.nombre ?: "Pokémon") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar") } }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (state.cargando) {
                cargando()
            } else if (pokemon == null) {
                mensajeError(state.mensaje, reintentar = onReintentar)
            } else {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    sprite(pokemon.spriteUrl, 160.dp)
                    Text(pokemon.nombre, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.padding(top = 8.dp))
                    tipos(pokemon.tipos)
                    Spacer(modifier = Modifier.padding(top = 16.dp))
                    Text("Nivel ${pokemon.nivel}", fontSize = 18.sp)
                    Spacer(modifier = Modifier.padding(top = 6.dp))
                    LinearProgressIndicator(progress = { pokemon.nivel / 100f }, modifier = Modifier.fillMaxWidth().height(8.dp))
                    if (pokemon.trainer != null) {
                        Spacer(modifier = Modifier.padding(top = 16.dp))
                        Card(onClick = { onTrainerClick(pokemon.trainer.id) }, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Entrenador", color = Color(0xFFC62828))
                                Text(pokemon.trainer.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text("Región: ${pokemon.trainer.region}")
                            }
                        }
                    }
                    if (state.esMio) {
                        Spacer(modifier = Modifier.padding(top = 24.dp))
                        Button(onClick = onEdit, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Editar") }
                        Spacer(modifier = Modifier.padding(top = 8.dp))
                        OutlinedButton(onClick = { onPreguntarLiberar(true) }, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Liberar", color = Color.Red) }
                    }
                    if (state.mensaje != "") {
                        Spacer(modifier = Modifier.padding(top = 8.dp))
                        cajaError(state.mensaje)
                    }
                }
            }
        }
    }

    if (state.preguntarLiberar) {
        AlertDialog(
            onDismissRequest = { onPreguntarLiberar(false) },
            text = { Text("¿Deseas liberar a ${pokemon?.nombre}? no se puede deshacer", fontSize = 18.sp) },
            confirmButton = {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Button(onClick = { onPreguntarLiberar(false); onLiberar() }) { Text("Liberar") }
                    OutlinedButton(onClick = { onPreguntarLiberar(false) }) { Text("Cancelar") }
                }
            }
        )
    }
}

@Composable
@Preview(showBackground = true)
fun prPokemonDetail() {
    PokeTrainerTheme {
        PokemonDetailContenido(PokemonDetailState(cargando = false, pokemon = pokemonsEjemplo[0], esMio = true), {}, {}, {}, {}, {}, {})
    }
}
