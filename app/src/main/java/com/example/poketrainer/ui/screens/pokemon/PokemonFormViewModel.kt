package com.example.poketrainer.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.PokeTrainerApp
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.StorePokemonRequest
import com.example.poketrainer.data.remote.dto.UpdatePokemonRequest
import com.example.poketrainer.data.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonFormState(
    val nombre: String = "",
    val tipo: String = "",
    val nivel: String = "1",
    val errorNombre: Boolean = false,
    val errorTipo: Boolean = false,
    val errorNivel: Boolean = false,
    val yaCargo: Boolean = false,
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val mensaje: String = "",
    val idGuardado: Int? = null
)

class PokemonFormViewModel(private val repository: PokemonRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PokemonFormState())
    val uiState = _uiState.asStateFlow()

    fun nombre(texto: String) {
        _uiState.update { it.copy(nombre = texto) }
    }

    fun tipo(texto: String) {
        _uiState.update { it.copy(tipo = texto) }
    }

    fun nivel(texto: String) {
        _uiState.update { it.copy(nivel = texto) }
    }

    fun errorNombre(bol: Boolean) {
        _uiState.update { it.copy(errorNombre = bol) }
    }

    fun errorTipo(bol: Boolean) {
        _uiState.update { it.copy(errorTipo = bol) }
    }

    fun errorNivel(bol: Boolean) {
        _uiState.update { it.copy(errorNivel = bol) }
    }

    fun cargar(id: Int) {
        if (_uiState.value.yaCargo) {
            return
        }
        _uiState.update { it.copy(yaCargo = true, cargando = true) }
        viewModelScope.launch {
            when (val result = repository.getPokemon(id)) {
                is ApiResult.Success -> _uiState.update { it.copy(cargando = false, nombre = result.data.nombre, tipo = result.data.tipo, nivel = result.data.nivel.toString()) }
                is ApiResult.Error -> _uiState.update { it.copy(cargando = false, mensaje = result.message) }
            }
        }
    }

    fun guardar(id: Int?) {
        val state = _uiState.value
        val nivel = state.nivel.toInt()
        _uiState.update { it.copy(guardando = true, mensaje = "") }
        viewModelScope.launch {
            val result = if (id == null) {
                repository.create(StorePokemonRequest(state.nombre.trim(), state.tipo.trim(), nivel))
            } else {
                repository.update(id, UpdatePokemonRequest(state.nombre.trim(), state.tipo.trim(), nivel))
            }
            when (result) {
                is ApiResult.Success -> _uiState.update { it.copy(guardando = false, idGuardado = result.data.id) }
                is ApiResult.Error -> _uiState.update { it.copy(guardando = false, mensaje = result.message) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                PokemonFormViewModel(app.container.pokemonRepository)
            }
        }
    }
}
