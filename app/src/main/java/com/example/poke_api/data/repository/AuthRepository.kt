package com.example.poke_api.data.repository

package com.example.poketrainer.data.repository

import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.PokeApiService
import com.example.poketrainer.data.remote.dto.AuthResponse
import com.example.poketrainer.data.remote.dto.LoginRequest
import com.example.poketrainer.data.remote.dto.RegisterRequest
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.data.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(private val api: PokeApiService, private val tokenManager: TokenManager) {

    val isLoggedIn: Flow<Boolean> = tokenManager.token.map { it != null }

    suspend fun login(email: String, password: String): ApiResult<TrainerDto> =
        authenticate { api.login(LoginRequest(email, password)) }

    suspend fun register(request: RegisterRequest): ApiResult<TrainerDto> =
        authenticate { api.register(request) }

    // Login y registro hacen lo mismo: guardar token y devolver el entrenador
    private suspend fun authenticate(call: suspend () -> AuthResponse): ApiResult<TrainerDto> =
        when (val result = safeApiCall { call() }) {
            is ApiResult.Success -> {
                tokenManager.save(result.data.accessToken, result.data.trainer.id)
                ApiResult.Success(result.data.trainer)
            }
            is ApiResult.Error -> result
        }

    suspend fun logout() {
        safeApiCall { api.logout() }
        tokenManager.clear()
    }
}