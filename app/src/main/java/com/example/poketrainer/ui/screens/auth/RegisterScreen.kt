package com.example.poketrainer.ui.screens.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.ui.components.selectorRegion
import com.example.poketrainer.ui.components.cajaError
import com.example.poketrainer.ui.components.verificarCorreo
import com.example.poketrainer.ui.components.verificarPassword
import com.example.poketrainer.ui.components.verificarVacio
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun RegisterScreen(onBack: () -> Unit, onRegistered: () -> Unit, viewmodel: RegisterViewModel = viewModel(factory = RegisterViewModel.Factory)) {
    val state = viewmodel.uiState.collectAsState().value

    LaunchedEffect(state.registrado) {
        if (state.registrado) {
            onRegistered()
        }
    }

    RegisterContenido(
        state = state,
        onNombre = { viewmodel.nombre(it) },
        onEmail = { viewmodel.email(it) },
        onPassword = { viewmodel.password(it) },
        onConfirmar = { viewmodel.confirmar(it) },
        onRegion = { viewmodel.region(it) },
        onRegistrar = {
            viewmodel.errorNombre(verificarVacio(state.nombre))
            viewmodel.errorEmail(verificarCorreo(state.email))
            viewmodel.errorPassword(verificarPassword(state.password))
            viewmodel.errorConfirmar(state.password != state.confirmar)
            val bien = !verificarVacio(state.nombre) && !verificarCorreo(state.email) && !verificarPassword(state.password) && state.password == state.confirmar
            if (bien) {
                viewmodel.registrar()
            }
        },
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterContenido(state: RegisterState, onNombre: (String) -> Unit, onEmail: (String) -> Unit, onPassword: (String) -> Unit, onConfirmar: (String) -> Unit, onRegion: (String) -> Unit, onRegistrar: () -> Unit, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear cuenta") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
            OutlinedTextField(
                value = state.nombre,
                onValueChange = onNombre,
                label = { Text("Nombre de entrenador") },
                isError = state.errorNombre,
                supportingText = { if (state.errorNombre) { Text("ingresa tu nombre") } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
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
                supportingText = { if (state.errorPassword) { Text("minimo 8 caracteres") } },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.confirmar,
                onValueChange = onConfirmar,
                label = { Text("Confirmar contraseña") },
                isError = state.errorConfirmar,
                supportingText = { if (state.errorConfirmar) { Text("las contraseñas no coinciden") } },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
            selectorRegion(region = state.region, onCambiar = onRegion)
            if (state.mensaje != "") {
                Spacer(modifier = Modifier.padding(top = 8.dp))
                cajaError(state.mensaje)
            }
            Spacer(modifier = Modifier.padding(top = 24.dp))
            Button(onClick = onRegistrar, enabled = !state.cargando, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                if (state.cargando) {
                    Text("Cargando...")
                } else {
                    Text("Registrarme")
                }
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun prRegister() {
    PokeTrainerTheme {
        RegisterContenido(RegisterState(nombre = "Ash", errorEmail = true), {}, {}, {}, {}, {}, {}, {})
    }
}
