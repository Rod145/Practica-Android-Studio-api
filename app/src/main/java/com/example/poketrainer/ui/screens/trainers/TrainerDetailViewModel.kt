package com.example.poketrainer.ui.screens.trainers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.PokeTrainerApp
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.data.repository.TrainerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TrainerDetailState(
    val cargando: Boolean = true,
    val mensaje: String = "",
    val entrenador: TrainerDto? = null,
    val esYo: Boolean = false
)

class TrainerDetailViewModel(private val repository: TrainerRepository, private val tokenManager: TokenManager) : ViewModel() {
    private val _uiState = MutableStateFlow(TrainerDetailState())
    val uiState = _uiState.asStateFlow()

    fun cargar(id: Int) {
        _uiState.update { it.copy(cargando = true, mensaje = "") }
        viewModelScope.launch {
            val miId = tokenManager.trainerId.first()
            when (val result = repository.getTrainer(id)) {
                is ApiResult.Success -> _uiState.update { it.copy(cargando = false, entrenador = result.data, esYo = result.data.id == miId) }
                is ApiResult.Error -> _uiState.update { it.copy(cargando = false, mensaje = result.message) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                TrainerDetailViewModel(app.container.trainerRepository, app.container.tokenManager)
            }
        }
    }
}
