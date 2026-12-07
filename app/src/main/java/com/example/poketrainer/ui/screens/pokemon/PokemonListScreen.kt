package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.ui.components.cajaPokemon
import com.example.poketrainer.ui.components.cargando
import com.example.poketrainer.ui.components.mensajeError
import com.example.poketrainer.ui.components.pokemonsEjemplo
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun PokemonListScreen(onPokemonClick: (Int) -> Unit, onAddClick: () -> Unit, viewmodel: PokemonListViewModel = viewModel(factory = PokemonListViewModel.Factory)) {
    val state = viewmodel.uiState.collectAsState().value

    LaunchedEffect(Unit) {
        viewmodel.cargar()
    }

    PokemonListContenido(state, onPokemonClick, onAddClick, onReintentar = { viewmodel.cargar() })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListContenido(state: PokemonListState, onPokemonClick: (Int) -> Unit, onAddClick: () -> Unit, onReintentar: () -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Mi equipo") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAddClick, icon = { Icon(Icons.Default.Add, contentDescription = null) }, text = { Text("Capturar") })
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (state.cargando) {
                cargando()
            } else if (state.mensaje != "") {
                mensajeError(state.mensaje, reintentar = onReintentar)
            } else if (state.pokemons.isEmpty()) {
                Text("Aún no has capturado ningún Pokémon", modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.pokemons) { pokemon ->
                        cajaPokemon(pokemon, onClick = { onPokemonClick(pokemon.id) })
                    }
                }
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun prPokemonList() {
    PokeTrainerTheme {
        PokemonListContenido(PokemonListState(cargando = false, pokemons = pokemonsEjemplo), {}, {}, {})
    }
}
