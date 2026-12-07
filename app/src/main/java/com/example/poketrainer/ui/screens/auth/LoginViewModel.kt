package com.example.poketrainer.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.PokeTrainerApp
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginState(
    val email: String = "",
    val password: String = "",
    val errorEmail: Boolean = false,
    val errorPassword: Boolean = false,
    val cargando: Boolean = false,
    val mensaje: String = "",
    val entro: Boolean = false
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginState())
    val uiState = _uiState.asStateFlow()

    fun email(texto: String) {
        _uiState.update { it.copy(email = texto) }
    }

    fun password(texto: String) {
        _uiState.update { it.copy(password = texto) }
    }

    fun errorEmail(bol: Boolean) {
        _uiState.update { it.copy(errorEmail = bol) }
    }

    fun errorPassword(bol: Boolean) {
        _uiState.update { it.copy(errorPassword = bol) }
    }

    fun entrar() {
        _uiState.update { it.copy(cargando = true, mensaje = "") }
        viewModelScope.launch {
            val result = authRepository.login(_uiState.value.email.trim(), _uiState.value.password)
            when (result) {
                is ApiResult.Success -> _uiState.update { it.copy(cargando = false, entro = true) }
                is ApiResult.Error -> _uiState.update { it.copy(cargando = false, mensaje = result.message) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                LoginViewModel(app.container.authRepository)
            }
        }
    }
}
