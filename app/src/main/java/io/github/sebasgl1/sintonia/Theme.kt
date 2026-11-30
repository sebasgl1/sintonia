package io.github.sebasgl1.sintonia

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF101227)
val Cream = Color(0xFFF7EEDC)
val Coral = Color(0xFFFF6B5B)
val Teal = Color(0xFF2EC4B6)
val Sun = Color(0xFFFFC145)
val Plum = Color(0xFF9B7BFF)
val Panel = Color(0xFF1B1E3A)

/** Colores de las franjas del objetivo: 2, 3 y 4 puntos. */
val Band2 = Color(0xFFFFC145)
val Band3 = Color(0xFFFF8A4C)
val Band4 = Color(0xFFFF4F6D)

val TeamColors = listOf(Teal, Plum)

private val Scheme = darkColorScheme(
    primary = Sun, onPrimary = Ink,
    secondaryContainer = Color(0xFF2B2E52), onSecondaryContainer = Sun,
    background = Ink, onBackground = Color(0xFFECEAF6),
    surface = Panel, onSurface = Color(0xFFECEAF6),
    surfaceVariant = Color(0xFF2A2D4F), onSurfaceVariant = Color(0xFFA2A4C2),
    error = Coral, outline = Color(0xFF3E4270),
)

@Composable
fun SintoniaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background, content = content)
    }
}
