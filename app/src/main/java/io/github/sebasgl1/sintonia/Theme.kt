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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

// ---------- Papeles de color (iguales en modo oscuro y en modo luz) ----------

/** Amarillo del dial. */
val Taxi = Color(0xFFFFC91F)
val TaxiCanto = Color(0xFFFFE48A)
/** Las dos caras de cada doblez del abanico. */
val AbanicoLuz = Color(0xFFFFD54F)
val AbanicoSombra = Color(0xFFE3A500)
val Oro = Color(0xFFE0A800)
val Tinta = Color(0xFF212226)
val Crema = Color(0xFFFFF0B8)
val Naranja = Color(0xFFFF962B)
val NaranjaCanto = Color(0xFFFFC58A)
val Rojo = Color(0xFFCF1040)
val RojoCanto = Color(0xFFF0547A)

/** Colores que cambian entre modo oscuro y modo luz. */
@Immutable
data class Paleta(
    val dark: Boolean,
    val fondo: Color,
    val texto: Color,
    val suave: Color,
    /** Hoja de papel de tarjetas y botones secundarios, y su canto. */
    val hoja: Color,
    val hojaCanto: Color,
    val linea: Color,
    /** Señala el turno. */
    val acento: Color,
    /** Botón principal. */
    val boton: Color,
    val botonCanto: Color,
    val botonTexto: Color,
    /** Ondas de papel detrás del dial. */
    val onda1: Color,
    val onda2: Color,
    val ondaCanto: Color,
    /** Borde del dial. */
    val aro: Color,
    val aroCanto: Color,
)

val Oscura = Paleta(
    dark = true,
    fondo = Color(0xFF26272C), texto = Color(0xFFF7F7F5), suave = Color(0xFFB9BBC4),
    hoja = Color(0xFF383A42), hojaCanto = Color(0xFF5A5D68), linea = Color(0xFF8B8E99),
    acento = Color(0xFFFF8297),
    boton = Taxi, botonCanto = TaxiCanto, botonTexto = Tinta,
    onda1 = Color(0xFF2D2F36), onda2 = Color(0xFF34363E), ondaCanto = Color(0xFF42444D),
    aro = Color(0xFF53565F), aroCanto = Color(0xFF71747F),
)

val Clara = Paleta(
    dark = false,
    fondo = Color(0xFFF7F7F5), texto = Tinta, suave = Color(0xFF5B5D66),
    hoja = Color(0xFFFFFFFF), hojaCanto = Color(0xFFFFFFFF), linea = Color(0xFF80828C),
    acento = Color(0xFFBF0C39),
    boton = Tinta, botonCanto = Color(0xFF55575F), botonTexto = Taxi,
    onda1 = Color(0xFFEFEEE9), onda2 = Color(0xFFE5E4DD), ondaCanto = Color(0xFFFFFFFF),
    aro = Tinta, aroCanto = Color(0xFF55575F),
)

val LocalPaleta = staticCompositionLocalOf { Oscura }

// ---------- Tipografía ----------

val Londrina = FontFamily(
    Font(R.font.londrina_solid_regular, FontWeight.Normal),
    Font(R.font.londrina_solid_black, FontWeight.Black),
)

/** Sin alto de línea fijo: así los títulos grandes no se montan cuando pasan a dos líneas. */
private fun TextStyle.papel() = copy(fontFamily = Londrina, lineHeight = TextUnit.Unspecified, letterSpacing = 0.sp)

private val Letras = Typography().let { t ->
    Typography(
        displayLarge = t.displayLarge.papel(), displayMedium = t.displayMedium.papel(), displaySmall = t.displaySmall.papel(),
        headlineLarge = t.headlineLarge.papel(), headlineMedium = t.headlineMedium.papel(), headlineSmall = t.headlineSmall.papel(),
        titleLarge = t.titleLarge.papel(), titleMedium = t.titleMedium.papel(), titleSmall = t.titleSmall.papel(),
        bodyLarge = t.bodyLarge.papel().copy(fontSize = 18.sp), bodyMedium = t.bodyMedium.papel().copy(fontSize = 17.sp), bodySmall = t.bodySmall.papel().copy(fontSize = 15.sp),
        labelLarge = t.labelLarge.papel().copy(fontSize = 18.sp), labelMedium = t.labelMedium.papel(), labelSmall = t.labelSmall.papel(),
    )
}

@Composable
fun SintoniaTheme(dark: Boolean, content: @Composable () -> Unit) {
    val p = if (dark) Oscura else Clara
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val scheme = base.copy(
        primary = p.boton, onPrimary = p.botonTexto,
        secondaryContainer = p.hoja, onSecondaryContainer = p.texto,
        background = p.fondo, onBackground = p.texto,
        surface = p.hoja, onSurface = p.texto,
        surfaceVariant = p.onda2, onSurfaceVariant = p.suave,
        surfaceContainer = p.hoja, surfaceContainerHigh = p.hoja, surfaceContainerHighest = p.onda2,
        error = p.acento, outline = p.linea,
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
