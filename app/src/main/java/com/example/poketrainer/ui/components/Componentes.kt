package com.example.poketrainer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CatchingPokemon
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.theme.colorTipo
import com.example.poketrainer.ui.theme.nombreTipo

val regiones = listOf("Kanto", "Johto", "Hoenn", "Sinnoh", "Unova", "Kalos", "Alola", "Galar", "Paldea")

val entrenadorEjemplo = TrainerDto(1, "Ash", "ash@poke.com", "Kanto", pokemonCount = 2)

val pokemonsEjemplo = listOf(
    PokemonDto(25, 1, "Pikachu", "electric", 12, null, entrenadorEjemplo),
    PokemonDto(1, 1, "Bulbasaur", "grass,poison", 8, null, entrenadorEjemplo)
)

fun verificarVacio(texto: String): Boolean {
    if (texto.isBlank()) {
        return true
    }
    return false
}

fun verificarCorreo(texto: String): Boolean {
    if (texto.isBlank() || !texto.contains("@") || !texto.contains(".")) {
        return true
    }
    return false
}

fun verificarPassword(texto: String): Boolean {
    if (texto.length < 8) {
        return true
    }
    return false
}

fun verificarNivel(texto: String): Boolean {
    val nivel = texto.toIntOrNull()
    if (nivel == null || nivel < 1 || nivel > 100) {
        return true
    }
    return false
}

@Composable
fun cargando() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Cargando...", fontSize = 18.sp)
    }
}

@Composable
fun cajaError(texto: String) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(MaterialTheme.colorScheme.errorContainer)) {
        Text(texto, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(16.dp))
    }
}

@Composable
fun mensajeError(texto: String, reintentar: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        cajaError(texto)
        Spacer(modifier = Modifier.padding(top = 16.dp))
        Button(onClick = reintentar) { Text("Reintentar") }
    }
}

@Composable
fun sprite(url: String?, tamano: Dp) {
    if (url == null) {
        Icon(Icons.Outlined.CatchingPokemon, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(tamano))
    } else {
        AsyncImage(model = url, contentDescription = null, modifier = Modifier.size(tamano))
    }
}

@Composable
fun tipos(tipos: List<String>) {
    Row {
        tipos.forEach { tipo ->
            Text(nombreTipo(tipo), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.background(colorTipo(tipo), RoundedCornerShape(8.dp)).padding(horizontal = 10.dp, vertical = 4.dp))
            Spacer(modifier = Modifier.padding(start = 6.dp))
        }
    }
}

@Composable
fun cajaPokemon(pokemon: PokemonDto, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            sprite(pokemon.spriteUrl, 64.dp)
            Spacer(modifier = Modifier.padding(start = 12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(pokemon.nombre, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.padding(top = 4.dp))
                tipos(pokemon.tipos)
            }
            Text("Nv. ${pokemon.nivel}", color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun selectorRegion(region: String, onCambiar: (String) -> Unit) {
    var expandido by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expandido, onExpandedChange = { expandido = it }) {
        OutlinedTextField(
            value = region,
            onValueChange = {},
            readOnly = true,
            label = { Text("Región") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandido) },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            regiones.forEach {
                DropdownMenuItem(text = { Text(it) }, onClick = { onCambiar(it); expandido = false })
            }
        }
    }
}
