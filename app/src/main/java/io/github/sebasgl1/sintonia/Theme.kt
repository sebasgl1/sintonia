package io.github.sebasgl1.sintonia

import android.app.Activity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.TextUnit
import androidx.core.view.WindowCompat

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

/** Colores que cambian entre modo oscuro y modo luz. */
@Immutable
data class Paleta(
    val dark: Boolean,
    val fondo: Color,
    val texto: Color,
    val suave: Color,
    /** Tarjetas y botones secundarios. */
    val tarjeta: Color,
    val linea: Color,
    /** Títulos y textos destacados. */
    val acento: Color,
    val alerta: Color,
    /** Borde del dial. */
    val aro: Color,
    /** Nombre de cada equipo. */
    val equipos: List<Color>,
)

val Oscura = Paleta(
    dark = true, fondo = Ink, texto = Color(0xFFECEAF6), suave = Color(0xFFA2A4C2),
    tarjeta = Panel, linea = Color(0xFF3E4270), acento = Sun, alerta = Coral,
    aro = Color(0xFF2A2D4F), equipos = listOf(Teal, Plum),
)

val Clara = Paleta(
    dark = false, fondo = Color(0xFFF4F2FB), texto = Panel, suave = Color(0xFF5C5F82),
    tarjeta = Color(0xFFFFFFFF), linea = Color(0xFFB4B6D2), acento = Panel, alerta = Color(0xFFC2331F),
    aro = Color(0xFF2A2D4F), equipos = listOf(Color(0xFF0B756B), Color(0xFF5B3FD0)),
)

val LocalPaleta = staticCompositionLocalOf { Oscura }

/** Sin alto de línea fijo: así los títulos grandes no se montan cuando pasan a dos líneas. */
private val Letras = Typography().let { t -> t.copy(bodyLarge = t.bodyLarge.copy(lineHeight = TextUnit.Unspecified)) }

@Composable
fun SintoniaTheme(dark: Boolean, content: @Composable () -> Unit) {
    val p = if (dark) Oscura else Clara
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val scheme = base.copy(
        // En modo luz el amarillo no se lee como texto: los textos y campos usan el azul noche
        primary = if (dark) Sun else Panel, onPrimary = if (dark) Ink else Color.White,
        secondaryContainer = if (dark) Color(0xFF2B2E52) else Color(0xFFE4E1F4), onSecondaryContainer = p.acento,
        background = p.fondo, onBackground = p.texto,
        surface = p.tarjeta, onSurface = p.texto,
        surfaceVariant = if (dark) Color(0xFF2A2D4F) else Color(0xFFE4E1F4), onSurfaceVariant = p.suave,
        surfaceContainer = p.tarjeta, surfaceContainerHigh = p.tarjeta,
        surfaceContainerHighest = if (dark) Color(0xFF2A2D4F) else Color(0xFFE4E1F4),
        error = p.alerta, outline = p.linea,
    )
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(LocalPaleta provides p) {
        MaterialTheme(colorScheme = scheme, typography = Letras) {
            Surface(modifier = Modifier.fillMaxSize(), color = p.fondo, contentColor = p.texto, content = content)
        }
    }
}
