package com.example.poketrainer.ui.screens.trainers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.components.cargando
import com.example.poketrainer.ui.components.entrenadorEjemplo
import com.example.poketrainer.ui.components.mensajeError
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun cajaEntrenador(entrenador: TrainerDto, esYo: Boolean, onClick: () -> Unit) {
    val nombre = if (esYo) "${entrenador.name} (Tú)" else entrenador.name
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(nombre, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("${entrenador.region} · ${entrenador.pokemonCount ?: 0} Pokémon", color = Color.Gray)
        }
    }
}

@Composable
fun TrainerListScreen(onTrainerClick: (Int) -> Unit, viewmodel: TrainerListViewModel = viewModel(factory = TrainerListViewModel.Factory)) {
    val state = viewmodel.uiState.collectAsState().value

    LaunchedEffect(Unit) {
        viewmodel.cargar()
    }

    TrainerListContenido(state, onTrainerClick, onReintentar = { viewmodel.cargar() })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerListContenido(state: TrainerListState, onTrainerClick: (Int) -> Unit, onReintentar: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Entrenadores") }) }) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (state.cargando) {
                cargando()
            } else if (state.mensaje != "") {
                mensajeError(state.mensaje, reintentar = onReintentar)
            } else if (state.entrenadores.isEmpty()) {
                Text("No hay entrenadores", modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.entrenadores) { entrenador ->
                        cajaEntrenador(entrenador, esYo = entrenador.id == state.miId, onClick = { onTrainerClick(entrenador.id) })
                    }
                }
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun prTrainerList() {
    val lista = listOf(entrenadorEjemplo, TrainerDto(2, "Misty", "misty@poke.com", "Kanto", pokemonCount = 5))
    PokeTrainerTheme {
        TrainerListContenido(TrainerListState(cargando = false, entrenadores = lista, miId = 1), {}, {})
    }
}
