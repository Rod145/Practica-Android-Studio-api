package com.example.poketrainer.data.remote

import com.example.poketrainer.data.local.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {

        // OkHttp ejecuta el interceptor en un hilo de fondo, por eso runBlocking es aceptable aquí.
        val token = runBlocking { tokenManager.token.first() }

        val request = chain.request().newBuilder()
            .header("Accept", "application/json")
            .apply { if (token != null) header("Authorization", "Bearer " + token) }
            .build()

        val response = chain.proceed(request)

        // 401 global: el token se revocó o expiró. Se borra la sesión local y
        // PokeTrainerNavigation (que observa isLoggedIn) regresa a Login.
        // En login/registro un 401 solo significa "credenciales incorrectas": no se toca nada.
        if (response.code == 401 && token != null && !request.isAuthRoute()) {
            runBlocking { tokenManager.clear() }
        }

        return response
    }

    private fun okhttp3.Request.isAuthRoute(): Boolean {
        val path = url.encodedPath
        return path.endsWith("/login") || path.endsWith("/register")
    }
}
