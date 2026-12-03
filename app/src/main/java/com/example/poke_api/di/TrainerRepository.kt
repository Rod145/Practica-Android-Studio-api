package com.example.poke_api.di

package com.example.poketrainer.data.repository

import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.PokeApiService
import com.example.poketrainer.data.remote.dto.UpdateTrainerRequest
import com.example.poketrainer.data.safeApiCall

class TrainerRepository(private val api: PokeApiService, private val tokenManager: TokenManager) {
    suspend fun getTrainers(page: Int = 1) = safeApiCall { api.getTrainers(page) }
    suspend fun getTrainer(id: Int) = safeApiCall { api.getTrainer(id).data }
    suspend fun update(id: Int, body: UpdateTrainerRequest) = safeApiCall { api.updateTrainer(id, body).data }

    // Al eliminar la cuenta se borra también el token local
    suspend fun deleteAccount(id: Int) = safeApiCall { api.deleteTrainer(id) }
        .also { if (it is com.example.poketrainer.data.ApiResult.Success) tokenManager.clear() }
}