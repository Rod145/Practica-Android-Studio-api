package com.example.poketrainer.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Formas de la sección 8.1:
//   extraSmall 4 dp  → campos de texto (OutlinedTextField usa extraSmall por defecto)
//   small      8 dp  → TypeChip
//   medium    12 dp  → tarjetas (Card / ElevatedCard / OutlinedCard)
//   large     16 dp  → FAB
// Botones y LevelBadge usan forma de píldora: CircleShape (ya es el valor por defecto de Button).
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
