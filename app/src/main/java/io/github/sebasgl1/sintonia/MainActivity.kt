package io.github.sebasgl1.sintonia

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {
    private lateinit var game: Game
    private lateinit var fx: SoundFx

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        game = Game(applicationContext)
        fx = SoundFx(applicationContext)
        setContent {
            val dark = when (game.look) {
                Apariencia.SISTEMA -> isSystemInDarkTheme()
                Apariencia.OSCURO -> true
                Apariencia.LUZ -> false
            }
            SintoniaTheme(dark) { App(game, fx) }
        }
    }

    override fun onStop() {
        super.onStop()
        game.saveState()
    }

    override fun onDestroy() {
        super.onDestroy()
        fx.release()
    }
}

val LocalFx = staticCompositionLocalOf<SoundFx?> { null }

@OptIn(ExperimentalLayoutApi::class)
val StableInsets: WindowInsets
    @Composable get() = WindowInsets.systemBarsIgnoringVisibility.union(WindowInsets.displayCutout).union(WindowInsets.ime)

/** Durante la partida: oculta los botones de Android y mantiene la pantalla encendida. */
@Composable
fun GameMode(active: Boolean) {
    val view = LocalView.current
    LaunchedEffect(active) {
        val window = (view.context as? Activity)?.window ?: return@LaunchedEffect
        val bars = WindowCompat.getInsetsController(window, view)
        if (active) {
            bars.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            bars.hide(WindowInsetsCompat.Type.systemBars())
        } else bars.show(WindowInsetsCompat.Type.systemBars())
        view.keepScreenOn = active
    }
}

fun buzz(ctx: Context) {
    runCatching {
        ctx.getSystemService(Vibrator::class.java)?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 250, 120, 250), -1))
    }
}

/** Vibración corta al revelar; doble y más larga si dieron en el centro. */
fun revealBuzz(ctx: Context, bullseye: Boolean) {
    runCatching {
        ctx.getSystemService(Vibrator::class.java)?.vibrate(
            if (bullseye) VibrationEffect.createWaveform(longArrayOf(0, 90, 70, 220), -1)
            else VibrationEffect.createOneShot(60, VibrationEffect.DEFAULT_AMPLITUDE)
        )
    }
}

@Composable
fun App(game: Game, fx: SoundFx) {
    var askQuit by remember { mutableStateOf(false) }
    val s = game.screen
    val p = LocalPaleta.current
    GameMode(active = game.inGame)
    LaunchedEffect(game.sound) { fx.enabled = game.sound }

    BackHandler(enabled = s != Screen.Home) {
        when {
            game.inGame -> askQuit = true
            s == Screen.MyCards -> game.screen = Screen.Setup
            else -> game.screen = Screen.Home
        }
    }

    CompositionLocalProvider(LocalFx provides fx) {
        Box(Modifier.fillMaxSize().background(p.fondo).windowInsetsPadding(StableInsets)) {
            AnimatedContent(targetState = s, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "screen") { screen ->
                val lying = game.landscape && screen != Screen.Home && screen != Screen.HowTo && screen != Screen.Setup && screen != Screen.MyCards
                Box(if (lying) Modifier.fillMaxSize().lyingDown() else Modifier.fillMaxSize()) {
                    when (screen) {
                        Screen.Home -> HomeScreen(game)
                        Screen.HowTo -> HowToScreen(game)
                        Screen.Setup -> SetupScreen(game)
                        Screen.MyCards -> MyCardsScreen(game)
                        Screen.Handoff -> HandoffScreen(game)
                        Screen.Psychic -> PsychicScreen(game)
                        Screen.Guess -> GuessScreen(game)
                        Screen.SideBet -> SideBetScreen(game)
                        Screen.Reveal -> RevealScreen(game)
                        Screen.End -> EndScreen(game)
                    }
                }
            }
            if (s == Screen.Home) {
                Row(Modifier.align(Alignment.TopEnd).padding(4.dp)) {
                    TextButton(
                        onClick = { game.look = if (p.dark) Apariencia.LUZ else Apariencia.OSCURO; game.saveConfig() },
                        modifier = Modifier.testTag("modo-color"),
                    ) { Text(if (p.dark) "☀️" else "🌙", fontSize = 20.sp) }
                    TextButton(
                        onClick = { game.sound = !game.sound; game.saveConfig() },
                        modifier = Modifier.testTag("sound-toggle"),
                    ) { Text(if (game.sound) "🔊" else "🔇", fontSize = 20.sp) }
                }
            }
            if (askQuit) QuitOverlay(game.landscape && game.inGame, onStay = { askQuit = false }, onQuit = { askQuit = false; game.quit() })
        }
    }
}

/** Confirmación para salir, dibujada dentro de la pantalla (así sale girada si el celular está acostado). */
@Composable
fun QuitOverlay(lying: Boolean, onStay: () -> Unit, onQuit: () -> Unit) {
    val p = LocalPaleta.current
    Box(Modifier.fillMaxSize().then(if (lying) Modifier.lyingDown() else Modifier)) {
        Box(Modifier.fillMaxSize().background(Color(0xCC000000)).clickable(onClick = onStay), contentAlignment = Alignment.Center) {
            Column(
                Modifier.padding(24.dp).widthIn(max = 380.dp).clip(RoundedCornerShape(20.dp)).background(p.tarjeta)
                    .clickable(enabled = false) {}.padding(22.dp),
            ) {
                Text("¿Salir de la partida?", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Muted("Se pierde la partida en curso.", Modifier.padding(top = 6.dp, bottom = 16.dp))
                BigButton("Seguir jugando", "seguir") { onStay() }
                LinkButton("Salir", "salir", Modifier.align(Alignment.CenterHorizontally).padding(top = 6.dp)) { onQuit() }
            }
        }
    }
}

/**
 * Dibuja el contenido girado 90° (para ver con el celular acostado, girándolo hacia la izquierda),
 * sin cambiar la orientación de Android. Los toques también se giran.
 */
fun Modifier.lyingDown() = layout { measurable, constraints ->
    val w = constraints.maxWidth
    val h = constraints.maxHeight
    val p = measurable.measure(Constraints.fixed(h, w))
    layout(w, h) { p.placeWithLayer((w - h) / 2, (h - w) / 2) { rotationZ = 90f } }
}
