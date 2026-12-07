package com.example.poketrainer.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.ui.components.cargando
import com.example.poketrainer.ui.components.mensajeError
import com.example.poketrainer.ui.components.selectorRegion
import com.example.poketrainer.ui.components.verificarCorreo
import com.example.poketrainer.ui.components.verificarVacio
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun ProfileScreen(onSessionClosed: () -> Unit, viewmodel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)) {
    val state = viewmodel.uiState.collectAsState().value

    LaunchedEffect(state.sesionCerrada) {
        if (state.sesionCerrada) {
            onSessionClosed()
        }
    }

    ProfileContenido(
        state = state,
        onNombre = { viewmodel.nombre(it) },
        onEmail = { viewmodel.email(it) },
        onRegion = { viewmodel.region(it) },
        onGuardar = {
            viewmodel.errorNombre(verificarVacio(state.nombre))
            viewmodel.errorEmail(verificarCorreo(state.email))
            if (!verificarVacio(state.nombre) && !verificarCorreo(state.email)) {
                viewmodel.guardar()
            }
        },
        onReintentar = { viewmodel.cargar() },
        onPreguntarSalir = { viewmodel.preguntarSalir(it) },
        onCerrarSesion = { viewmodel.cerrarSesion() },
        onPreguntarEliminar = { viewmodel.preguntarEliminar(it) },
        onConfirmacion = { viewmodel.confirmacion(it) },
        onEliminar = { viewmodel.eliminarCuenta() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContenido(
    state: ProfileState,
    onNombre: (String) -> Unit,
    onEmail: (String) -> Unit,
    onRegion: (String) -> Unit,
    onGuardar: () -> Unit,
    onReintentar: () -> Unit,
    onPreguntarSalir: (Boolean) -> Unit,
    onCerrarSesion: () -> Unit,
    onPreguntarEliminar: (Boolean) -> Unit,
    onConfirmacion: (String) -> Unit,
    onEliminar: () -> Unit
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Mi perfil") }) }) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (state.cargando) {
                cargando()
            } else if (state.error != "") {
                mensajeError(state.error, reintentar = onReintentar)
            } else {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
                    OutlinedTextField(
                        value = state.nombre,
                        onValueChange = onNombre,
                        label = { Text("Nombre") },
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
                    selectorRegion(region = state.region, onCambiar = onRegion)
                    if (state.mensaje != "") {
                        Spacer(modifier = Modifier.padding(top = 8.dp))
                        Text(state.mensaje, color = Color(0xFFC62828))
                    }
                    Spacer(modifier = Modifier.padding(top = 24.dp))
                    Button(onClick = onGuardar, enabled = !state.guardando, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                        if (state.guardando) {
                            Text("Cargando...")
                        } else {
                            Text("Guardar cambios")
                        }
                    }
                    Spacer(modifier = Modifier.padding(top = 12.dp))
                    OutlinedButton(onClick = { onPreguntarSalir(true) }, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Cerrar sesión") }
                    Spacer(modifier = Modifier.padding(top = 12.dp))
                    TextButton(onClick = { onPreguntarEliminar(true) }, modifier = Modifier.fillMaxWidth()) { Text("Eliminar cuenta", color = Color.Red) }
                }
            }
        }
    }

    if (state.preguntarSalir) {
        AlertDialog(
            onDismissRequest = { onPreguntarSalir(false) },
            text = { Text("¿Deseas cerrar sesión?", fontSize = 18.sp) },
            confirmButton = {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Button(onClick = { onPreguntarSalir(false); onCerrarSesion() }) { Text("Cerrar sesión") }
                    OutlinedButton(onClick = { onPreguntarSalir(false) }) { Text("Cancelar") }
                }
            }
        )
    }

    if (state.preguntarEliminar) {
        AlertDialog(
            onDismissRequest = { onPreguntarEliminar(false) },
            text = {
                Column {
                    Text("Se borrarán tu cuenta y todos tus Pokémon. Escribe ELIMINAR para confirmar")
                    Spacer(modifier = Modifier.padding(top = 12.dp))
                    OutlinedTextField(value = state.confirmacion, onValueChange = onConfirmacion, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Button(onClick = { onPreguntarEliminar(false); onEliminar() }, enabled = state.confirmacion == "ELIMINAR") { Text("Eliminar") }
                    OutlinedButton(onClick = { onPreguntarEliminar(false) }) { Text("Cancelar") }
                }
            }
        )
    }
}

@Composable
@Preview(showBackground = true)
fun prProfile() {
    PokeTrainerTheme {
        ProfileContenido(ProfileState(cargando = false, nombre = "Ash", email = "ash@poke.com"), {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
    }
}
