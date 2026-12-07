package com.example.poketrainer.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CatchingPokemon
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.ui.components.cajaError
import com.example.poketrainer.ui.components.verificarCorreo
import com.example.poketrainer.ui.components.verificarVacio
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun LoginScreen(onLoggedIn: () -> Unit, onRegisterClick: () -> Unit, viewmodel: LoginViewModel = viewModel(factory = LoginViewModel.Factory)) {
    val state = viewmodel.uiState.collectAsState().value

    LaunchedEffect(state.entro) {
        if (state.entro) {
            onLoggedIn()
        }
    }

    LoginContenido(
        state = state,
        onEmail = { viewmodel.email(it) },
        onPassword = { viewmodel.password(it) },
        onEntrar = {
            viewmodel.errorEmail(verificarCorreo(state.email))
            viewmodel.errorPassword(verificarVacio(state.password))
            if (!verificarCorreo(state.email) && !verificarVacio(state.password)) {
                viewmodel.entrar()
            }
        },
        onRegisterClick = onRegisterClick
    )
}

@Composable
fun LoginContenido(state: LoginState, onEmail: (String) -> Unit, onPassword: (String) -> Unit, onEntrar: () -> Unit, onRegisterClick: () -> Unit) {
    Scaffold { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Outlined.CatchingPokemon, contentDescription = null, tint = Color(0xFFC62828), modifier = Modifier.size(80.dp))
            Text("PokéTrainer", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.padding(top = 24.dp))
            OutlinedTextField(
                value = state.email,
                onValueChange = onEmail,
                label = { Text("Correo") },
                isError = state.errorEmail,
                supportingText = { if (state.errorEmail) { Text("ingresa un correo valido") } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.password,
                onValueChange = onPassword,
                label = { Text("Contraseña") },
                isError = state.errorPassword,
                supportingText = { if (state.errorPassword) { Text("ingresa tu contraseña") } },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
            if (state.mensaje != "") {
                cajaError(state.mensaje)
            }
            Spacer(modifier = Modifier.padding(top = 16.dp))
            Button(onClick = onEntrar, enabled = !state.cargando, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                if (state.cargando) {
                    Text("Cargando...")
                } else {
                    Text("Iniciar sesión")
                }
            }
            Spacer(modifier = Modifier.padding(top = 8.dp))
            TextButton(onClick = onRegisterClick) { Text("¿No tienes cuenta? Regístrate") }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun prLogin() {
    PokeTrainerTheme {
        LoginContenido(LoginState(email = "ash@poke.com"), {}, {}, {}, {})
    }
}
