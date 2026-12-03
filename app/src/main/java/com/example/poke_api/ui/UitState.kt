package com.example.poke_api.ui

sealed interface UiState<out T> {

    data object Loading : UiState<Nothing>

    data class Success<T>(val data: T) : UiState<T>

    data class Error(val message: String, val code: Int? = null) : UiState<Nothing>

}