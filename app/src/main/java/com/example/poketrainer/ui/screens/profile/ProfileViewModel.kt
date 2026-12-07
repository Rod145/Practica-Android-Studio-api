package com.example.poketrainer.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.PokeTrainerApp
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.dto.UpdateTrainerRequest
import com.example.poketrainer.data.repository.AuthRepository
import com.example.poketrainer.data.repository.TrainerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileState(
    val cargando: Boolean = true,
    val error: String = "",
    val id: Int = 0,
    val nombre: String = "",
    val email: String = "",
    val region: String = "Kanto",
    val errorNombre: Boolean = false,
    val errorEmail: Boolean = false,
    val guardando: Boolean = false,
    val mensaje: String = "",
    val preguntarSalir: Boolean = false,
    val preguntarEliminar: Boolean = false,
    val confirmacion: String = "",
    val sesionCerrada: Boolean = false
)

class ProfileViewModel(private val trainerRepository: TrainerRepository, private val authRepository: AuthRepository, private val tokenManager: TokenManager) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileState())
    val uiState = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun nombre(texto: String) {
        _uiState.update { it.copy(nombre = texto, mensaje = "") }
    }

    fun email(texto: String) {
        _uiState.update { it.copy(email = texto, mensaje = "") }
    }

    fun region(texto: String) {
        _uiState.update { it.copy(region = texto, mensaje = "") }
    }

    fun errorNombre(bol: Boolean) {
        _uiState.update { it.copy(errorNombre = bol) }
    }

    fun errorEmail(bol: Boolean) {
        _uiState.update { it.copy(errorEmail = bol) }
    }

    fun preguntarSalir(bol: Boolean) {
        _uiState.update { it.copy(preguntarSalir = bol) }
    }

    fun preguntarEliminar(bol: Boolean) {
        _uiState.update { it.copy(preguntarEliminar = bol, confirmacion = "") }
    }

    fun confirmacion(texto: String) {
        _uiState.update { it.copy(confirmacion = texto) }
    }

    fun cargar() {
        _uiState.update { it.copy(cargando = true, error = "") }
        viewModelScope.launch {
            val miId = tokenManager.trainerId.first() ?: 0
            when (val result = trainerRepository.getTrainer(miId)) {
                is ApiResult.Success -> _uiState.update { it.copy(cargando = false, id = result.data.id, nombre = result.data.name, email = result.data.email, region = result.data.region) }
                is ApiResult.Error -> _uiState.update { it.copy(cargando = false, error = result.message) }
            }
        }
    }

    fun guardar() {
        val state = _uiState.value
        _uiState.update { it.copy(guardando = true, mensaje = "") }
        viewModelScope.launch {
            val request = UpdateTrainerRequest(state.nombre.trim(), state.email.trim(), state.region)
            when (val result = trainerRepository.update(state.id, request)) {
                is ApiResult.Success -> _uiState.update { it.copy(guardando = false, mensaje = "Cambios guardados") }
                is ApiResult.Error -> _uiState.update { it.copy(guardando = false, mensaje = result.message) }
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { it.copy(sesionCerrada = true) }
        }
    }

    fun eliminarCuenta() {
        _uiState.update { it.copy(guardando = true, mensaje = "") }
        viewModelScope.launch {
            when (val result = trainerRepository.deleteAccount(_uiState.value.id)) {
                is ApiResult.Success -> _uiState.update { it.copy(guardando = false, sesionCerrada = true) }
                is ApiResult.Error -> _uiState.update { it.copy(guardando = false, mensaje = result.message) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                ProfileViewModel(app.container.trainerRepository, app.container.authRepository, app.container.tokenManager)
            }
        }
    }
}
