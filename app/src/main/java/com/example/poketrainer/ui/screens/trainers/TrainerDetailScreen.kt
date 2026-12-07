package com.example.poketrainer.ui.screens.trainers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.ui.components.cajaPokemon
import com.example.poketrainer.ui.components.cargando
import com.example.poketrainer.ui.components.entrenadorEjemplo
import com.example.poketrainer.ui.components.mensajeError
import com.example.poketrainer.ui.components.pokemonsEjemplo
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun TrainerDetailScreen(id: Int, onBack: () -> Unit, onPokemonClick: (Int) -> Unit, onEditProfile: () -> Unit, viewmodel: TrainerDetailViewModel = viewModel(factory = TrainerDetailViewModel.Factory)) {
    val state = viewmodel.uiState.collectAsState().value

    LaunchedEffect(Unit) {
        viewmodel.cargar(id)
    }

    TrainerDetailContenido(state, onBack, onPokemonClick, onEditProfile, onReintentar = { viewmodel.cargar(id) })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerDetailContenido(state: TrainerDetailState, onBack: () -> Unit, onPokemonClick: (Int) -> Unit, onEditProfile: () -> Unit, onReintentar: () -> Unit) {
    val entrenador = state.entrenador

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(entrenador?.name ?: "Entrenador") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar") } }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (state.cargando) {
                cargando()
            } else if (entrenador == null) {
                mensajeError(state.mensaje, reintentar = onReintentar)
            } else {
                val pokemons = entrenador.pokemon ?: emptyList()
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Column {
                            Text(entrenador.name, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            Text("Región: ${entrenador.region}")
                            Text("${pokemons.size} Pokémon", color = Color(0xFFC62828))
                            if (state.esYo) {
                                Spacer(modifier = Modifier.padding(top = 12.dp))
                                Button(onClick = onEditProfile, modifier = Modifier.fillMaxWidth()) { Text("Editar perfil") }
                            }
                        }
                    }
                    if (pokemons.isEmpty()) {
                        item { Text("Este entrenador aún no tiene Pokémon") }
                    }
                    items(pokemons) { pokemon ->
                        cajaPokemon(pokemon, onClick = { onPokemonClick(pokemon.id) })
                    }
                }
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun prTrainerDetail() {
    PokeTrainerTheme {
        TrainerDetailContenido(TrainerDetailState(cargando = false, entrenador = entrenadorEjemplo.copy(pokemon = pokemonsEjemplo), esYo = true), {}, {}, {}, {})
    }
}
