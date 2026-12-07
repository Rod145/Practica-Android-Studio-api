package com.example.poketrainer.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.PokeTrainerApp
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonDetailState(
    val cargando: Boolean = true,
    val mensaje: String = "",
    val pokemon: PokemonDto? = null,
    val esMio: Boolean = false,
    val preguntarLiberar: Boolean = false,
    val liberado: Boolean = false
)

class PokemonDetailViewModel(private val repository: PokemonRepository, private val tokenManager: TokenManager) : ViewModel() {
    private val _uiState = MutableStateFlow(PokemonDetailState())
    val uiState = _uiState.asStateFlow()

    fun preguntarLiberar(bol: Boolean) {
        _uiState.update { it.copy(preguntarLiberar = bol) }
    }

    fun cargar(id: Int) {
        _uiState.update { it.copy(cargando = true, mensaje = "") }
        viewModelScope.launch {
            val miId = tokenManager.trainerId.first()
            when (val result = repository.getPokemon(id)) {
                is ApiResult.Success -> _uiState.update { it.copy(cargando = false, pokemon = result.data, esMio = result.data.userId == miId) }
                is ApiResult.Error -> _uiState.update { it.copy(cargando = false, mensaje = result.message) }
            }
        }
    }

    fun liberar(id: Int) {
        viewModelScope.launch {
            when (val result = repository.delete(id)) {
                is ApiResult.Success -> _uiState.update { it.copy(liberado = true) }
                is ApiResult.Error -> _uiState.update { it.copy(mensaje = result.message) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                PokemonDetailViewModel(app.container.pokemonRepository, app.container.tokenManager)
            }
        }
    }
}
