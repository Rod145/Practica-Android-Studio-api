package com.example.poketrainer.ui.theme

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.poketrainer.R

/**
 * Los 18 tipos que devuelve la API (en inglés) con su etiqueta en español y su color (sección 8.2).
 * Uso: PokemonType.fromApi("grass")?.color ?: UnknownTypeColor
 */
enum class PokemonType(val apiName: String, @StringRes val label: Int, val color: Color) {
    FIRE("fire", R.string.type_fire, Color(0xFFF08030)),
    WATER("water", R.string.type_water, Color(0xFF6890F0)),
    GRASS("grass", R.string.type_grass, Color(0xFF78C850)),
    ELECTRIC("electric", R.string.type_electric, Color(0xFFF8D030)),
    POISON("poison", R.string.type_poison, Color(0xFFA040A0)),
    NORMAL("normal", R.string.type_normal, Color(0xFFA8A878)),
    PSYCHIC("psychic", R.string.type_psychic, Color(0xFFF85888)),
    ICE("ice", R.string.type_ice, Color(0xFF98D8D8)),
    FIGHTING("fighting", R.string.type_fighting, Color(0xFFC03028)),
    GROUND("ground", R.string.type_ground, Color(0xFFE0C068)),
    FLYING("flying", R.string.type_flying, Color(0xFFA890F0)),
    BUG("bug", R.string.type_bug, Color(0xFFA8B820)),
    ROCK("rock", R.string.type_rock, Color(0xFFB8A038)),
    GHOST("ghost", R.string.type_ghost, Color(0xFF705898)),
    DRAGON("dragon", R.string.type_dragon, Color(0xFF7038F8)),
    DARK("dark", R.string.type_dark, Color(0xFF705848)),
    STEEL("steel", R.string.type_steel, Color(0xFFB8B8D0)),
    FAIRY("fairy", R.string.type_fairy, Color(0xFFEE99AC));

    /** Texto blanco en tipos oscuros y oscuro en tipos claros (p. ej. Eléctrico). */
    val contentColor: Color get() = contentColorFor(color)

    companion object {
        /** null si el tipo no se reconoce (p. ej. uno inventado): muéstralo tal cual en gris. */
        fun fromApi(raw: String): PokemonType? =
            entries.firstOrNull { it.apiName.equals(raw.trim(), ignoreCase = true) }
    }
}

/** Color para tipos no reconocidos. */
val UnknownTypeColor = Color(0xFF9E9E9E)

/** Color del primer tipo de un Pokémon ("grass,poison" → verde), o gris si no se reconoce. */
fun typeColorOf(tipos: List<String>): Color =
    tipos.firstOrNull()?.let { PokemonType.fromApi(it)?.color } ?: UnknownTypeColor

fun contentColorFor(background: Color): Color =
    if (background.luminance() > 0.5f) Color(0xFF1C1B1F) else Color.White
