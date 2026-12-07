package com.example.poketrainer.data.repository

import com.example.poketrainer.data.remote.PokeApiService
import com.example.poketrainer.data.remote.dto.StorePokemonRequest
import com.example.poketrainer.data.remote.dto.UpdatePokemonRequest
import com.example.poketrainer.data.safeApiCall

class PokemonRepository(private val api: PokeApiService) {

    suspend fun getMyPokemon(page: Int = 1) = safeApiCall { api.getMyPokemon(page) }

    suspend fun getPokemon(id: Int) = safeApiCall { api.getPokemon(id).data }

    suspend fun create(body: StorePokemonRequest) = safeApiCall { api.createPokemon(body).data }

    suspend fun update(id: Int, body: UpdatePokemonRequest) = safeApiCall { api.updatePokemon(id, body).data }

    suspend fun delete(id: Int) = safeApiCall { api.deletePokemon(id) }
}
