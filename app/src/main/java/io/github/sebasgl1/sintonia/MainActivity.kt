package io.github.sebasgl1.sintonia

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    private lateinit var game: Game
    private lateinit var fx: SoundFx

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        game = Game(applicationContext)
        fx = SoundFx(applicationContext)
        setContent { SintoniaTheme { App(game, fx) } }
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

@Composable
fun App(game: Game, fx: SoundFx) {
    var askQuit by remember { mutableStateOf(false) }
    val s = game.screen
    GameMode(active = game.inGame)
    LaunchedEffect(game.sound) { fx.enabled = game.sound }

    BackHandler(enabled = s != Screen.Home) {
        when {
            game.inGame -> askQuit = true
            s == Screen.MyCards -> game.screen = Screen.Setup
            else -> game.screen = Screen.Home
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalFx provides fx) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).windowInsetsPadding(StableInsets)) {
            AnimatedContent(targetState = s, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "screen") { screen ->
                val lying = game.landscape && screen != Screen.Home && screen != Screen.HowTo && screen != Screen.Setup && screen != Screen.MyCards
                Box(if (lying) Modifier.fillMaxSize().lyingDown() else Modifier.fillMaxSize()) { when (screen) {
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
                } }
            }
            if (!game.inGame) {
                TextButton(
                    onClick = { game.sound = !game.sound; game.saveConfig() },
                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).testTag("sound-toggle"),
                ) { Text(if (game.sound) "🔊" else "🔇", fontSize = 20.sp) }
            }
            if (askQuit) QuitOverlay(game.landscape && game.inGame, onStay = { askQuit = false }, onQuit = { askQuit = false; game.quit() })
        }
    }

}

/** Confirmación para salir, dibujada dentro de la pantalla (así sale girada si el celular está acostado). */
@Composable
fun QuitOverlay(lying: Boolean, onStay: () -> Unit, onQuit: () -> Unit) {
    Box(Modifier.fillMaxSize().then(if (lying) Modifier.lyingDown() else Modifier)) {
        Box(Modifier.fillMaxSize().background(Color(0xCC000000)).clickable(onClick = onStay), contentAlignment = Alignment.Center) {
            Column(
                Modifier.padding(24.dp).widthIn(max = 380.dp).clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surface)
                    .clickable(enabled = false) {}.padding(22.dp),
            ) {
                Text("¿Salir de la partida?", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Muted("Se pierde la partida en curso.", Modifier.padding(top = 6.dp, bottom = 16.dp))
                BigButton("Seguir jugando", "seguir") { onStay() }
                TextButton(onClick = onQuit, modifier = Modifier.fillMaxWidth().testTag("salir")) { Text("Salir", color = Coral) }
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

// ---------- Piezas comunes ----------

@Composable
fun Page(scroll: Boolean = true, bottom: (@Composable ColumnScope.() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).fillMaxWidth()
                .then(if (scroll) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .padding(horizontal = 22.dp, vertical = 18.dp),
            content = content,
        )
        if (bottom != null) Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 14.dp), content = bottom)
    }
}

@Composable
fun BigButton(text: String, tag: String? = null, enabled: Boolean = true, color: Color = MaterialTheme.colorScheme.primary, onClick: () -> Unit) {
    Button(
        onClick = onClick, enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(58.dp).then(if (tag != null) Modifier.testTag(tag) else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Ink),
    ) { Text(text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun GhostButton(text: String, tag: String? = null, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(52.dp).then(if (tag != null) Modifier.testTag(tag) else Modifier),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) { Text(text, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground) }
}

@Composable
fun SectionTitle(text: String) {
    Text(text.uppercase(), fontSize = 12.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 22.dp, bottom = 10.dp))
}

@Composable
fun Muted(text: String, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start) {
    Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 15.sp, textAlign = align, modifier = modifier)
}

@Composable
fun SwitchRow(title: String, desc: String, checked: Boolean, tag: String? = null, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp).background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp)
            if (desc.isNotEmpty()) Muted(desc, Modifier.padding(top = 2.dp))
        }
        Switch(checked = checked, onCheckedChange = onChange, modifier = if (tag != null) Modifier.testTag(tag) else Modifier)
    }
}

@Composable
fun Chip(text: String, selected: Boolean, tag: String, onClick: () -> Unit) {
    Box(
        Modifier.padding(end = 8.dp, bottom = 8.dp).clip(RoundedCornerShape(22.dp))
            .background(if (selected) Sun else MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick).testTag(tag).padding(horizontal = 16.dp, vertical = 10.dp),
    ) { Text(text, color = if (selected) Ink else MaterialTheme.colorScheme.onSurface, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) }
}

@Composable
fun Stepper(label: String, value: Int, range: IntRange, tag: String, onChange: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp).background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 16.sp, modifier = Modifier.weight(1f))
        TextButton(onClick = { onChange(value - 1) }, enabled = value > range.first, modifier = Modifier.testTag("$tag-menos")) { Text("−", fontSize = 22.sp) }
        Text("$value", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp), textAlign = TextAlign.Center)
        TextButton(onClick = { onChange(value + 1) }, enabled = value < range.last, modifier = Modifier.testTag("$tag-mas")) { Text("+", fontSize = 22.sp) }
    }
}

// ---------- Dial ----------

/**
 * Media luna del juego. [needle] y [target] van de 0 (izquierda) a 180 (derecha).
 * [reveal] abre la cortina que tapa el objetivo (0 = tapado, 1 = destapado).
 * Si [onNeedle] no es null, se puede arrastrar o tocar para mover la aguja.
 */
@Composable
fun Dial(
    needle: Double?, target: Double?, reveal: Float = 1f,
    modifier: Modifier = Modifier.fillMaxWidth().aspectRatio(1.75f), onNeedle: ((Double) -> Unit)? = null,
) {
    val move by rememberUpdatedState(onNeedle)
    Canvas(
        modifier.testTag("dial")
            .pointerInput(onNeedle != null) {
                if (onNeedle == null) return@pointerInput
                fun valueAt(p: Offset): Double {
                    val cx = size.width / 2f
                    val cy = size.height * 0.94f
                    val dx = (p.x - cx).toDouble()
                    val dy = (cy - p.y).toDouble()
                    var deg = Math.toDegrees(atan2(dy, dx))
                    if (dy < 0) deg = if (dx < 0) 180.0 else 0.0
                    return (180.0 - deg).coerceIn(0.0, 180.0)
                }
                awaitEachGesture {
                    val down = awaitFirstDown()
                    move?.invoke(valueAt(down.position)); down.consume()
                    while (true) {
                        val ev = awaitPointerEvent()
                        val ch = ev.changes.firstOrNull() ?: break
                        if (!ch.pressed) break
                        move?.invoke(valueAt(ch.position)); ch.consume()
                    }
                }
            },
    ) {
        val cx = size.width / 2f
        val cy = size.height * 0.94f
        val r = minOf(size.width / 2f, cy) * 0.97f
        val topLeft = Offset(cx - r, cy - r)
        val box = Size(r * 2, r * 2)
        // Fondo
        drawArc(Color(0xFF2A2D4F), 180f, 180f, true, Offset(cx - r - 10f, cy - r - 10f), Size(r * 2 + 20f, r * 2 + 20f))
        drawArc(Cream, 180f, 180f, true, topLeft, box)
        // Marcas: la mitad y los cuartos resaltan más que las demás (sin números, para no volverlo exacto)
        for (i in 1 until 12) {
            val a = Math.toRadians(180.0 - i * 15.0)
            val (from, width, color) = when (i) {
                6 -> Triple(0.62f, r * 0.022f, Color(0x8C101227))        // mitad
                3, 9 -> Triple(0.74f, r * 0.016f, Color(0x66101227))     // cuartos
                else -> Triple(0.88f, r * 0.008f, Color(0x2E101227))
            }
            drawLine(color, Offset(cx + (r * from * cos(a)).toFloat(), cy - (r * from * sin(a)).toFloat()),
                Offset(cx + (r * cos(a)).toFloat(), cy - (r * sin(a)).toFloat()), width, StrokeCap.Round)
        }
        // Objetivo: franjas con color y rayas (se distinguen aunque haya poca luz o no se vean bien los colores)
        if (target != null && reveal > 0f) {
            fun band(half: Double, color: Color, stripes: Int) {
                val a = (target - half).coerceIn(0.0, 180.0)
                val b = (target + half).coerceIn(0.0, 180.0)
                if (b <= a) return
                drawArc(color, (180 + a).toFloat(), (b - a).toFloat(), true, topLeft, box)
                if (stripes > 0) {
                    val path = Path().apply {
                        moveTo(cx, cy)
                        arcTo(Rect(topLeft, box), (180 + a).toFloat(), (b - a).toFloat(), false)
                        close()
                    }
                    clipPath(path) {
                        val step = r / (6f * stripes)
                        var x = cx - r * 2
                        while (x < cx + r * 2) {
                            drawLine(Color(0x33101227), Offset(x, cy), Offset(x + r, cy - r), r * 0.012f * stripes)
                            x += step
                        }
                    }
                }
            }
            band(Scoring.BAND * 2.5, Band2, 0)
            band(Scoring.BAND * 1.5, Band3, 1)
            band(Scoring.BAND * 0.5, Band4, 2)
            listOf(-2 to "2", -1 to "3", 0 to "4", 1 to "3", 2 to "2").forEach { (k, t) ->
                val v = target + k * Scoring.BAND
                if (v in 1.0..179.0) drawLabel(t, cx, cy, r * 0.86f, v, r * 0.075f)
            }
            // Cortina: tapa el objetivo y se abre de izquierda a derecha, como en el juego de mesa
            if (reveal < 1f) {
                val start = 180f * reveal
                drawArc(Panel, 180f + start, 180f - start, true, Offset(cx - r - 1f, cy - r - 1f), Size(r * 2 + 2f, r * 2 + 2f))
                val a = Math.toRadians(180.0 - start)
                drawLine(Sun, Offset(cx, cy), Offset(cx + (r * cos(a)).toFloat(), cy - (r * sin(a)).toFloat()), 6f, StrokeCap.Round)
            }
        }
        // Aguja
        if (needle != null) {
            val a = Math.toRadians(180.0 - needle)
            val tip = Offset(cx + (r * 0.93f * cos(a)).toFloat(), cy - (r * 0.93f * sin(a)).toFloat())
            drawLine(Ink, Offset(cx, cy), tip, 14f, StrokeCap.Round)
            drawLine(Coral, Offset(cx, cy), tip, 7f, StrokeCap.Round)
        }
        drawCircle(Ink, r * 0.09f, Offset(cx, cy))
        drawCircle(Coral, r * 0.045f, Offset(cx, cy))
    }
}

private val labelPaint = android.graphics.Paint().apply {
    color = android.graphics.Color.parseColor("#101227"); isFakeBoldText = true
    textAlign = android.graphics.Paint.Align.CENTER; isAntiAlias = true
}

private fun DrawScope.drawLabel(t: String, cx: Float, cy: Float, rad: Float, v: Double, textPx: Float) {
    val a = Math.toRadians(180.0 - v)
    val p = Offset(cx + (rad * cos(a)).toFloat(), cy - (rad * sin(a)).toFloat())
    labelPaint.textSize = textPx
    drawContext.canvas.nativeCanvas.drawText(t, p.x, p.y + textPx * 0.35f, labelPaint)
}

/** Confeti que cae cuando dan en el centro. */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(2200)) }
    val pieces = remember {
        val rnd = kotlin.random.Random(System.nanoTime())
        List(70) { floatArrayOf(rnd.nextFloat(), rnd.nextFloat() * 0.4f, 0.6f + rnd.nextFloat(), rnd.nextFloat() * 360f, rnd.nextInt(4).toFloat()) }
    }
    val colors = listOf(Sun, Coral, Teal, Plum)
    Canvas(modifier.fillMaxSize()) {
        val p = t.value
        if (p >= 1f) return@Canvas
        pieces.forEach { (x, y0, speed, rot, c) ->
            val y = (y0 - 0.4f + p * speed * 1.6f) * size.height
            val xx = x * size.width + sin((p * 6 + rot).toDouble()).toFloat() * 18f
            rotate(rot + p * 540f, Offset(xx, y)) {
                drawRect(colors[c.toInt()].copy(alpha = 1f - p * 0.6f), Offset(xx - 6f, y - 10f), Size(12f, 20f))
            }
        }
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

/** Los dos extremos de la carta, debajo del dial. */
@Composable
fun CardBanner(card: Card) {
    Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Teal).padding(12.dp).testTag("carta-izq")) {
            Text("⬅ ${card.left}", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }
        Box(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Coral).padding(12.dp).testTag("carta-der"), contentAlignment = Alignment.CenterEnd) {
            Text("${card.right} ➡", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp, textAlign = TextAlign.End)
        }
    }
}

/** La pista escrita por el psíquico (o lo que ubicó, en modo opinión), grande y entre comillas. */
@Composable
fun ClueLine(clue: String, psychic: String?, tema: Tema? = null) {
    if (clue.isBlank()) return
    Column(Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surface).padding(12.dp)) {
        Muted(when {
            tema != null -> "${tema.emoji} ${tema.name} · " + (psychic?.let { "$it ubicó" } ?: "el psíquico ubicó")
            psychic != null -> "Pista de $psychic"
            else -> "La pista"
        })
        Text("“$clue”", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Sun, modifier = Modifier.testTag("pista"))
    }
}

/** Marcador: equipos con su puntaje, o cartas y puntos en modo juntos. */
@Composable
fun Scoreboard(game: Game) {
    val m = game.match ?: return
    game.tick
    if (m.teamMode) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (i in 0..1) {
                val active = m.team == i && game.screen != Screen.Reveal && game.screen != Screen.End
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                        .background(if (active) TeamColors[i] else MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(game.teamName(i), Modifier.weight(1f), color = if (active) Ink else MaterialTheme.colorScheme.onSurface, maxLines = 1)
                        Text("${m.scores[i]}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = if (active) Ink else TeamColors[i])
                    }
                }
            }
        }
        Muted("Gana el primero en llegar a ${m.options.goal}", Modifier.padding(top = 4.dp).fillMaxWidth(), TextAlign.Center)
    } else {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surface).padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            val n = if (game.screen == Screen.Reveal || game.screen == Screen.End) m.history.size else m.roundNumber
            Text("Carta ${minOf(n, m.coopTotalRounds)} de ${m.coopTotalRounds}", Modifier.weight(1f))
            Text("${m.coopScore} puntos", fontWeight = FontWeight.Bold, color = Sun)
        }
    }
}

// ---------- Pantallas ----------

@Composable
fun HomeScreen(game: Game) {
    Page(bottom = {
        if (game.canResume) { BigButton("Seguir la partida", "resume") { game.resume() }; Spacer(Modifier.height(10.dp)) }
        BigButton(if (game.canResume) "Partida nueva" else "Jugar", "play", color = if (game.canResume) Teal else Sun) { game.screen = Screen.Setup }
        Spacer(Modifier.height(10.dp))
        GhostButton("Cómo se juega", "howto") { game.screen = Screen.HowTo }
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { UpdateButton() }
    }) {
        Spacer(Modifier.height(30.dp))
        Text("Sintonía", fontSize = 46.sp, fontWeight = FontWeight.Black, color = Sun)
        Muted("Lean la mente de su parche con una sola pista.")
        Spacer(Modifier.height(26.dp))
        Dial(needle = 52.0, target = 128.0)
        CardBanner(Card("Me da pereza", "Me emociona"))
        Spacer(Modifier.height(18.dp))
        Muted("Un solo celular · de 2 a 20 personas · sin internet")
    }
}

@Composable
fun HowToScreen(game: Game) {
    Page(bottom = { BigButton("Entendido", "entendido") { game.screen = Screen.Home } }) {
        Text("Cómo se juega", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        val rules = listOf(
            "🎯 La idea" to "Hay un objetivo escondido en la media luna, entre dos extremos (por ejemplo Me da pereza ↔ Me emociona). Solo el psíquico lo ve.",
            "🔮 El psíquico" to "Mira la carta y el objetivo en secreto, y dice en voz alta UNA pista que lo ubique. Si el objetivo está casi en Me emociona, podría decir \"un puente festivo\". Si escribieron los nombres, la app dice a quién le toca.",
            "🧭 Su equipo" to "Discute y mueve la aguja a donde cree que está el objetivo. Con ◀ ▶ se ajusta grado a grado. Cuando estén de acuerdo, bloquean.",
            "↔️ El otro equipo" to "Apuesta si el objetivo quedó a la izquierda o a la derecha de la aguja. Si acierta, gana 1 punto (salvo que hayan dado en el centro).",
            "🏅 Puntos" to "Centro: 4 · al lado: 3 · borde: 2. Si un equipo da en el centro y sigue perdiendo, juega otra vez.",
            "🏆 Ganar" to "Gana el primer equipo en llegar a la meta (10 puntos por defecto). Si empatan arriba de la meta, sigue hasta que uno pase adelante.",
            "🤝 Todos juntos" to "Sin equipos: juegan todos contra el dial y suman puntos. Dar en el centro regala una carta extra.",
            "🃏 Paquetes y cartas propias" to "Escojan los temas que quieran y creen cartas con los chistes de su parche en \"Mis cartas\". Las que ya salieron en los últimos días quedan de últimas.",
            "✍️ Pista escrita" to "Si la activan, el psíquico escribe su pista y queda en pantalla mientras adivinan. Al final se ven todas en el resumen.",
            "🚫 Reglas de la pista" to "Nada de números, porcentajes ni señalar. La pista debe ser una idea, no una posición.",
            "💬 Modo Opinión" to "Sin pistas: la app le da al psíquico un tema, dos extremos y 3 opciones (por ejemplo Películas: Nunca la vería ↔ La repetiría siempre, con Titanic, Shrek o Coco). Escoge una que conozca, la ubica en el dial según su gusto y esconde. Los demás ven lo que escogió y adivinan dónde lo puso. El psíquico no puede hablar mientras adivinan.",
            "👯 El parche" to "En el Modo Opinión, el tema \"El parche\" usa los nombres de los jugadores y la gente que agreguen: ¿qué tan puntual es Pipe? ¿qué tan buen bailarín es Sara?",
        )
        rules.forEach { (t, d) ->
            Column(Modifier.fillMaxWidth().padding(vertical = 5.dp).background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp)).padding(14.dp)) {
                Text(t, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                Muted(d, Modifier.padding(top = 4.dp))
            }
        }
    }
}

/** Nombres de jugadores: campo para agregar y etiquetas para quitar. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayersEditor(title: String, names: List<String>, tag: String, onChange: (List<String>) -> Unit) {
    var text by remember { mutableStateOf("") }
    fun add() {
        val n = text.trim().take(16)
        if (n.isNotEmpty() && names.none { it.equals(n, ignoreCase = true) }) onChange(names + n)
        text = ""
    }
    Text(title, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = text, onValueChange = { text = it }, singleLine = true, placeholder = { Text("Nombre") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { add() }),
            modifier = Modifier.weight(1f).testTag("$tag-input"),
        )
        TextButton(onClick = { add() }, modifier = Modifier.testTag("$tag-add")) { Text("Agregar") }
    }
    if (names.isNotEmpty()) {
        FlowRow(Modifier.padding(top = 6.dp)) {
            names.forEach { n ->
                Box(
                    Modifier.padding(end = 6.dp, bottom = 6.dp).clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surface)
                        .clickable { onChange(names - n) }.padding(horizontal = 12.dp, vertical = 7.dp),
                ) { Text("$n  ✕", fontSize = 14.sp) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupScreen(game: Game) {
    val o = game.options
    val opinion = o.style == Style.OPINION
    val available = if (opinion) game.availableItems(o) else game.availableCards(o)
    Page(bottom = {
        if (available < 5) Muted(
            when {
                available > 0 -> if (opinion) "Hay pocos elementos: se van a repetir." else "Hay pocas cartas: se van a repetir."
                opinion -> "Escojan al menos un tema con elementos."
                else -> "Escojan al menos un paquete con cartas."
            },
            Modifier.fillMaxWidth().padding(bottom = 6.dp), TextAlign.Center)
        BigButton("¡A jugar!", "start", enabled = available > 0) { game.start() }
    }) {
        Text("Nueva partida", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        SectionTitle("Juego")
        FlowRow {
            Chip("🔮 Con pista", !opinion, "estilo-pista") { game.options = o.copy(style = Style.PISTA) }
            Chip("💬 Opinión", opinion, "estilo-opinion") { game.options = o.copy(style = Style.OPINION) }
        }
        Muted(
            if (opinion) "La app le da algo al psíquico (una película, una comida, alguien del parche…), él lo ubica según su gusto y los demás adivinan dónde lo puso."
            else "El objetivo sale al azar y el psíquico da una pista para ubicarlo."
        )
        SectionTitle("Modo")
        FlowRow {
            Chip("👥 Dos equipos", o.mode == Mode.EQUIPOS, "mode-equipos") { game.options = o.copy(mode = Mode.EQUIPOS) }
            Chip("🤝 Todos juntos", o.mode == Mode.JUNTOS, "mode-juntos") { game.options = o.copy(mode = Mode.JUNTOS) }
        }
        if (o.mode == Mode.EQUIPOS) {
            SectionTitle("Equipos")
            for (i in 0..1) {
                OutlinedTextField(
                    value = o.teams[i],
                    onValueChange = { v -> game.options = o.copy(teams = o.teams.toMutableList().also { it[i] = v.take(18) }) },
                    label = { Text("Nombre del equipo ${i + 1}") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag("team-$i"),
                )
                PlayersEditor("Jugadores (opcional: así la app dice quién es el psíquico)", o.players.getOrElse(i) { emptyList() }, "players-$i") { list ->
                    game.options = o.copy(players = o.players.toMutableList().also { while (it.size < 2) it += emptyList<String>(); it[i] = list })
                }
                Spacer(Modifier.height(6.dp))
            }
            SectionTitle("Reglas")
            Stepper("Puntos para ganar", o.goal, 5..20, "meta") { game.options = o.copy(goal = it) }
            SwitchRow("Apuesta izquierda / derecha", "El otro equipo gana 1 punto si adivina hacia qué lado quedó el objetivo.", o.leftRight, "left-right") {
                game.options = o.copy(leftRight = it)
            }
        } else {
            SectionTitle("Jugadores")
            PlayersEditor("Opcional: así la app dice quién da la pista en cada carta", o.players.getOrElse(0) { emptyList() }, "players-0") { list ->
                game.options = o.copy(players = listOf(list, o.players.getOrElse(1) { emptyList() }))
            }
            SectionTitle("Reglas")
            Stepper("Cartas", o.coopRounds, 3..15, "cartas") { game.options = o.copy(coopRounds = it) }
        }
        if (!opinion) SwitchRow("✍️ Pista escrita", "El psíquico escribe su pista y queda en pantalla mientras adivinan.", o.writtenClue, "pista-escrita") {
            game.options = o.copy(writtenClue = it)
        }
        SectionTitle("Tiempo para adivinar")
        FlowRow {
            listOf(0 to "Sin tiempo", 60 to "1 min", 90 to "1:30", 120 to "2 min").forEach { (sec, label) ->
                Chip(label, o.guessSeconds == sec, "time-$sec") { game.options = o.copy(guessSeconds = sec) }
            }
        }
        if (opinion) {
            SectionTitle("Temas · $available elementos")
            FlowRow {
                Temas.all.forEach { t ->
                    val on = t.id in o.temas
                    Chip("${t.emoji} ${t.name} (${game.temaCount(t.id, o)})", on, "tema-${t.id}") {
                        game.options = o.copy(temas = if (on) o.temas - t.id else o.temas + t.id)
                    }
                }
            }
            Muted("👯 El parche usa los nombres de los jugadores y la gente que agreguen en \"Mis elementos\".")
            Muted("🌶️ Intimidad es para grupos de adultos; viene apagado.")
            Spacer(Modifier.height(8.dp))
            GhostButton("⭐ Mis elementos", "mis-cartas") { game.screen = Screen.MyCards }
        } else {
        SectionTitle("Paquetes de cartas · $available cartas")
        FlowRow {
            Cartas.packs.forEach { p ->
                val on = p.id in o.packs
                Chip("${p.emoji} ${p.name} (${game.packCount(p.id)})", on, "pack-${p.id}") {
                    game.options = o.copy(packs = if (on) o.packs - p.id else o.packs + p.id)
                }
            }
            val on = Cartas.MIAS in o.packs
            Chip("⭐ Mis cartas (${game.myCards.size})", on, "pack-mias") {
                game.options = o.copy(packs = if (on) o.packs - Cartas.MIAS else o.packs + Cartas.MIAS)
            }
        }
        Muted("🌶️ El paquete picante es para grupos de adultos: coqueteo, rumba, tusas y red flags.")
        Spacer(Modifier.height(8.dp))
        GhostButton("⭐ Crear mis cartas", "mis-cartas") { game.screen = Screen.MyCards }
        }
        SectionTitle("Pantalla y sonido")
        SwitchRow("📱 Celular acostado", "Dial más grande. Durante la partida, gira el celular hacia la izquierda.", game.landscape, "acostado") {
            game.landscape = it
        }
        SwitchRow("🔊 Sonidos", "", game.sound, "sound") { game.sound = it }
    }
}

@Composable
fun MyCardsScreen(game: Game) {
    if (game.options.style == Style.OPINION) { MyItemsScreen(game); return }
    var left by remember { mutableStateOf("") }
    var right by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    Page(bottom = { BigButton("Listo", "mis-cartas-listo") { game.screen = Screen.Setup } }) {
        Text("Mis cartas", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Muted("Inventen cartas con los chistes de su parche: dos extremos opuestos. Salen mezcladas con las demás si el paquete ⭐ Mis cartas está activado.")
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(left, { left = it.take(40); msg = "" }, label = { Text("Extremo izquierdo (ej. Plan de Pipe)") }, singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("mia-izq"))
        OutlinedTextField(right, { right = it.take(40); msg = "" }, label = { Text("Extremo derecho (ej. Plan de Sara)") }, singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp).testTag("mia-der"))
        Spacer(Modifier.height(8.dp))
        BigButton("Agregar carta", "mia-agregar", enabled = left.isNotBlank() && right.isNotBlank(), color = Teal) {
            if (game.addMyCard(left, right)) { left = ""; right = ""; msg = "✅ Carta agregada" } else msg = "Esa carta ya existe."
        }
        if (msg.isNotEmpty()) Muted(msg, Modifier.padding(top = 6.dp))
        SectionTitle("Sus cartas · ${game.myCards.size}")
        if (game.myCards.isEmpty()) Muted("Todavía no hay ninguna.")
        game.myCards.reversed().forEach { c ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surface)
                    .padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("${c.left}  ↔  ${c.right}", Modifier.weight(1f), fontSize = 15.sp)
                TextButton(onClick = { game.removeMyCard(c) }) { Text("✕", color = Coral, fontSize = 18.sp) }
            }
        }
    }
}

/** Modo opinión: elementos que agrega el grupo a cada tema (gente del parche, lugares conocidos…). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyItemsScreen(game: Game) {
    var tema by remember { mutableStateOf(Temas.PARCHE) }
    var name by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    Page(bottom = { BigButton("Listo", "mis-cartas-listo") { game.screen = Screen.Setup } }) {
        Text("Mis elementos", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Muted("Agreguen cosas que todos conozcan: gente del parche, la finca de alguien, la película favorita del grupo… Salen en el Modo Opinión junto con las demás.")
        SectionTitle("Tema")
        FlowRow {
            Temas.all.forEach { t -> Chip("${t.emoji} ${t.name}", tema == t.id, "mio-tema-${t.id}") { tema = t.id; msg = "" } }
        }
        OutlinedTextField(name, { name = it.take(60); msg = "" },
            label = { Text(if (tema == Temas.PARCHE) "Nombre (ej. la tía Gloria)" else "Elemento (ej. la finca de Sara)") },
            singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 4.dp).testTag("mio-input"))
        Spacer(Modifier.height(8.dp))
        BigButton("Agregar", "mio-agregar", enabled = name.isNotBlank(), color = Teal) {
            if (game.addMyItem(tema, name)) { name = ""; msg = "✅ Agregado" } else msg = "Ya está en ese tema."
        }
        if (msg.isNotEmpty()) Muted(msg, Modifier.padding(top = 6.dp))
        val names = game.options.players.flatten()
        if (names.isNotEmpty()) Muted("👯 Los jugadores (${names.joinToString()}) ya salen en El parche.", Modifier.padding(top = 10.dp))
        SectionTitle("Agregados · ${game.myItems.size}")
        if (game.myItems.isEmpty()) Muted("Todavía no hay ninguno.")
        game.myItems.reversed().forEach { item ->
            val t = Temas.byId(item.first)
            Row(
                Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surface)
                    .padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("${t?.emoji ?: ""} ${item.second}", Modifier.weight(1f), fontSize = 15.sp)
                TextButton(onClick = { game.removeMyItem(item) }) { Text("✕", color = Coral, fontSize = 18.sp) }
            }
        }
    }
}

@Composable
fun HandoffScreen(game: Game) {
    val m = game.match ?: return
    game.tick
    val who = m.psychic
    Page(bottom = { BigButton(if (who != null) "Soy $who: ver la carta" else "Soy el psíquico: ver la carta", "ver-carta") { game.toPsychic() } }) {
        Scoreboard(game)
        Spacer(Modifier.height(28.dp))
        if (m.teamMode) {
            if (m.catchUp) {
                Text("¡Remontada!", color = Sun, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Muted("Dieron en el centro y van perdiendo: juegan otra vez.")
                Spacer(Modifier.height(14.dp))
            }
            Text("Turno de", fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(game.teamName(m.team), fontSize = 40.sp, fontWeight = FontWeight.Black, color = TeamColors[m.team])
        } else {
            Text("Carta ${m.roundNumber}", fontSize = 40.sp, fontWeight = FontWeight.Black, color = Sun)
        }
        Spacer(Modifier.height(14.dp))
        if (who != null) {
            Text("🔮 Psíquico: $who", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Plum, modifier = Modifier.testTag("psiquico"))
            Text("Pásenle el celular a $who.", fontSize = 18.sp, modifier = Modifier.padding(top = 4.dp))
        } else {
            Text(
                if (m.teamMode) "Escojan a su psíquico de esta ronda y pásenle el celular."
                else "Escojan quién da la pista esta vez (vayan rotando) y pásenle el celular.",
                fontSize = 18.sp,
            )
        }
        Spacer(Modifier.height(10.dp))
        Muted(if (m.opinion) "Los demás, no miren la pantalla hasta que el psíquico esconda su respuesta."
            else "Los demás, no miren la pantalla hasta que el psíquico diga su pista.")
    }
}

/**
 * Pantalla con el dial. Con el celular acostado: dial grande a la izquierda (con los extremos de la carta debajo)
 * y la información y los botones a la derecha. Con el celular derecho: todo en columna.
 */
@Composable
fun DialScreen(
    game: Game,
    card: Card,
    dial: @Composable (Modifier) -> Unit,
    bottom: @Composable ColumnScope.() -> Unit,
    info: @Composable ColumnScope.() -> Unit,
) {
    if (game.landscape) {
        Row(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp)) {
            Column(Modifier.weight(2f).fillMaxHeight()) {
                dial(Modifier.weight(1f).fillMaxWidth())
                CardBanner(card)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f).fillMaxHeight()) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), content = info)
                Spacer(Modifier.height(8.dp))
                bottom()
            }
        }
    } else {
        Page(bottom = bottom) {
            info()
            Spacer(Modifier.height(14.dp))
            dial(Modifier.fillMaxWidth().aspectRatio(1.75f))
            CardBanner(card)
        }
    }
}

@Composable
fun PsychicScreen(game: Game) {
    val m = game.match ?: return
    if (m.opinion) { OpinionPsychicScreen(game); return }
    game.tick
    var writing by remember { mutableStateOf(false) }
    val needsClue = m.options.writtenClue && m.clue.isBlank()
    DialScreen(game, m.card, dial = { Dial(needle = null, target = m.target, modifier = it) }, bottom = {
        if (m.rerollsLeft > 0) { GhostButton("Otra carta", "otra-carta") { game.reroll() }; Spacer(Modifier.height(8.dp)) }
        if (m.options.writtenClue) {
            GhostButton(if (m.clue.isBlank()) "✍️ Escribir mi pista" else "✍️ Cambiar mi pista", "escribir-pista") { writing = true }
            Spacer(Modifier.height(8.dp))
        }
        BigButton("Ya tengo mi pista: esconder", "esconder", enabled = !needsClue) { game.toGuess() }
        TextButton(onClick = { game.backToHandoff() }, modifier = Modifier.fillMaxWidth().testTag("no-soy")) {
            Text("No soy el psíquico, volver", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }) {
        Text(
            when {
                m.psychic != null -> "🔮 Solo ${m.psychic}"
                m.teamMode -> "🔮 Psíquico de ${game.teamName(m.team)}"
                else -> "🔮 Solo el psíquico"
            },
            fontSize = 22.sp, fontWeight = FontWeight.Bold, color = if (m.teamMode) TeamColors[m.team] else Plum,
        )
        Muted("El objetivo es la franja de colores. Piensa una pista que lo ubique entre los dos extremos.", Modifier.padding(top = 4.dp))
        ClueLine(m.clue, null)
        Spacer(Modifier.height(10.dp))
        Muted(
            if (m.options.writtenClue) "Escribe tu pista, esconde el objetivo y pasa el celular. Nada de números."
            else "Cuando la tengas, esconde el objetivo, pasa el celular y di tu pista en voz alta. Nada de números ni de señalar."
        )
    }
    if (writing) {
        var text by remember { mutableStateOf(m.clue) }
        AlertDialog(
            onDismissRequest = { writing = false },
            title = { Text("Tu pista") },
            text = {
                Column {
                    if (game.landscape) Muted("Gira el celular para escribir.", Modifier.padding(bottom = 6.dp))
                    OutlinedTextField(text, { text = it.take(60) }, singleLine = true, placeholder = { Text("Ej. un puente festivo") },
                        modifier = Modifier.fillMaxWidth().testTag("pista-input"))
                }
            },
            confirmButton = {
                TextButton(onClick = { game.setClue(text); writing = false }, enabled = text.isNotBlank(), modifier = Modifier.testTag("pista-ok")) { Text("Listo") }
            },
            dismissButton = { TextButton(onClick = { writing = false }) { Text("Cancelar") } },
        )
    }
}

/** Modo opinión: el psíquico escoge una de las opciones (o escribe otra) y la ubica arrastrando la franja. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OpinionPsychicScreen(game: Game) {
    val m = game.match ?: return
    game.tick
    val view = LocalView.current
    var writing by remember { mutableStateOf(false) }
    var lastTick by remember { mutableDoubleStateOf(-100.0) }
    val tema = m.tema
    val picked = m.clue
    val onPlace: (Double) -> Unit = { v ->
        game.place(v)
        if (abs(v - lastTick) >= 5.0) { view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); lastTick = v }
    }
    DialScreen(game, m.card, dial = { mod ->
        Dial(
            needle = null, target = if (picked.isNotBlank()) game.placed else null, modifier = mod,
            onNeedle = onPlace.takeIf { picked.isNotBlank() },
        )
    }, bottom = {
        if (m.rerollsLeft > 0) { GhostButton("Otras opciones", "otra-carta") { game.reroll() }; Spacer(Modifier.height(8.dp)) }
        BigButton("Listo: esconder", "esconder", enabled = game.readyToHide) { game.toGuess() }
        TextButton(onClick = { game.backToHandoff() }, modifier = Modifier.fillMaxWidth().testTag("no-soy")) {
            Text("No soy el psíquico, volver", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }) {
        Text(
            when {
                m.psychic != null -> "🔮 Solo ${m.psychic}"
                m.teamMode -> "🔮 Psíquico de ${game.teamName(m.team)}"
                else -> "🔮 Solo el psíquico"
            },
            fontSize = 22.sp, fontWeight = FontWeight.Bold, color = if (m.teamMode) TeamColors[m.team] else Plum,
        )
        if (tema != null) Text("${tema.emoji} ${tema.name}", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Sun, modifier = Modifier.padding(top = 4.dp).testTag("tema"))
        Muted(if (tema?.situations == true) "1. Escoge una situación:" else "1. Escoge uno que conozcas:", Modifier.padding(top = 8.dp, bottom = 6.dp))
        FlowRow {
            m.choices.forEachIndexed { i, c -> Chip(c, c == picked, "opcion-$i") { game.pick(c) } }
            if (picked.isNotBlank() && picked !in m.choices) Chip(picked, true, "opcion-propia") { writing = true }
            Chip("✍️ Otro", false, "opcion-otro") { writing = true }
        }
        Muted(
            when {
                picked.isBlank() -> "2. Luego lo ubicas en el dial según tu opinión."
                game.placed == null -> "2. Toca el dial para ubicar “$picked” según tu opinión."
                else -> "2. Arrastra la franja hasta que quede donde tú lo pondrías."
            },
            Modifier.padding(top = 4.dp),
        )
        Muted("Luego esconde y pasa el celular. No digas nada: los demás verán lo que escogiste.", Modifier.padding(top = 8.dp))
    }
    if (writing) {
        var text by remember { mutableStateOf(if (picked in m.choices) "" else picked) }
        AlertDialog(
            onDismissRequest = { writing = false },
            title = { Text(tema?.let { "Otro de ${it.name.lowercase()}" } ?: "Otro") },
            text = {
                Column {
                    if (game.landscape) Muted("Gira el celular para escribir.", Modifier.padding(bottom = 6.dp))
                    OutlinedTextField(text, { text = it.take(60) }, singleLine = true, placeholder = { Text(if (tema?.situations == true) "Ej. leerle el diario a un hermano" else "Algo que todos conozcan") },
                        modifier = Modifier.fillMaxWidth().testTag("opcion-input"))
                }
            },
            confirmButton = {
                TextButton(onClick = { game.pick(text); writing = false }, enabled = text.isNotBlank(), modifier = Modifier.testTag("opcion-ok")) { Text("Listo") }
            },
            dismissButton = { TextButton(onClick = { writing = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
fun GuessScreen(game: Game) {
    val m = game.match ?: return
    val view = LocalView.current
    val fx = LocalFx.current
    val ctx = LocalContext.current
    var lastTick by remember { mutableDoubleStateOf(game.needle) }
    var left by remember { mutableIntStateOf(m.options.guessSeconds) }
    if (m.options.guessSeconds > 0) {
        LaunchedEffect(Unit) {
            while (left > 0) { delay(1000); left-- }
            buzz(ctx)
            fx?.play(Fx.CERO)
        }
    }
    fun tickIfNeeded(v: Double) {
        if (abs(v - lastTick) >= 5.0) { view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); lastTick = v }
    }
    DialScreen(game, m.card, dial = { mod ->
        Dial(needle = game.needle, target = null, modifier = mod) { v -> game.needle = v; tickIfNeeded(v) }
    }, bottom = {
        // Aguja fina: un grado por toque
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { game.nudge(-1.0); view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) },
                modifier = Modifier.weight(1f).height(46.dp).testTag("aguja-izq"), shape = RoundedCornerShape(14.dp)) { Text("◀", fontSize = 18.sp) }
            OutlinedButton(onClick = { game.nudge(1.0); view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) },
                modifier = Modifier.weight(1f).height(46.dp).testTag("aguja-der"), shape = RoundedCornerShape(14.dp)) { Text("▶", fontSize = 18.sp) }
        }
        Spacer(Modifier.height(8.dp))
        BigButton("Bloquear respuesta", "bloquear") { fx?.play(Fx.BLOQUEAR); game.lockGuess() }
    }) {
        Scoreboard(game)
        Spacer(Modifier.height(12.dp))
        Text(
            when {
                m.opinion -> (if (m.teamMode) "${game.teamName(m.team)}: " else "") + "¿dónde lo puso ${m.psychic ?: "el psíquico"}? Muevan la aguja."
                m.teamMode -> "${game.teamName(m.team)}: muevan la aguja a donde creen que está el objetivo."
                else -> "Muevan la aguja a donde creen que está el objetivo."
            },
            fontSize = 17.sp,
        )
        ClueLine(m.clue, m.psychic, m.tema)
        if (m.options.guessSeconds > 0) {
            Text(if (left > 0) "⏱ ${left / 60}:${"%02d".format(left % 60)}" else "⏱ ¡Tiempo!", fontSize = 22.sp,
                fontWeight = FontWeight.Bold, color = if (left <= 10) Coral else Sun, modifier = Modifier.padding(top = 6.dp))
        }
        Muted("Arrastra o toca la media luna. ◀ ▶ para afinar.", Modifier.padding(top = 8.dp))
    }
}

@Composable
fun SideBetScreen(game: Game) {
    val m = game.match ?: return
    val other = 1 - m.team
    DialScreen(game, m.card, dial = { Dial(needle = m.lockedGuess, target = null, modifier = it) }, bottom = {
        if (game.landscape) {
            BigButton("⬅ Izquierda", "izquierda", color = Teal) { game.finish(Side.IZQUIERDA) }
            Spacer(Modifier.height(8.dp))
            BigButton("Derecha ➡", "derecha", color = Coral) { game.finish(Side.DERECHA) }
        } else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) { BigButton("⬅ Izquierda", "izquierda", color = Teal) { game.finish(Side.IZQUIERDA) } }
            Box(Modifier.weight(1f)) { BigButton("Derecha ➡", "derecha", color = Coral) { game.finish(Side.DERECHA) } }
        }
    }) {
        Scoreboard(game)
        Spacer(Modifier.height(12.dp))
        Text(game.teamName(other), fontSize = 26.sp, fontWeight = FontWeight.Black, color = TeamColors[other])
        Text("¿El objetivo quedó a la izquierda o a la derecha de la aguja?", fontSize = 17.sp)
        Muted("Si aciertan, ganan 1 punto.")
        ClueLine(m.clue, m.psychic, m.tema)
    }
}

@Composable
fun RevealScreen(game: Game) {
    val m = game.match ?: return
    val r = game.lastRound ?: return
    val fx = LocalFx.current
    val ctx = LocalContext.current
    val anim = remember { Animatable(0f) }
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(r) {
        delay(300)
        fx?.play(Fx.REVELAR)
        anim.animateTo(1f, tween(1300))
        shown = true
        revealBuzz(ctx, r.points == 4)
        fx?.play(when (r.points) { 4 -> Fx.DIANA; 0 -> Fx.CERO; else -> Fx.BIEN })
    }
    Box(Modifier.fillMaxSize()) {
        DialScreen(game, r.card, dial = { Dial(needle = r.guess, target = r.target, reveal = anim.value, modifier = it) }, bottom = {
            BigButton(if (m.over) "Ver resultado" else "Siguiente ronda", "siguiente", enabled = shown) { game.next() }
        }) {
            Scoreboard(game)
            Spacer(Modifier.height(12.dp))
            if (shown) {
                Text(
                    when (r.points) { 4 -> "🎯 ¡En el centro! 4 puntos"; 3 -> "¡Muy cerca! 3 puntos"; 2 -> "Casi… 2 puntos"; else -> "Fuera del objetivo: 0 puntos" },
                    fontSize = 22.sp, fontWeight = FontWeight.Black, color = if (r.points > 0) Sun else Coral, modifier = Modifier.testTag("resultado"),
                )
                if (m.teamMode) {
                    Muted("Para ${game.teamName(r.team)}" + (r.psychic?.let { " · psíquico: $it" } ?: ""), Modifier.padding(top = 2.dp))
                    if (r.sideCall != null) {
                        val other = game.teamName(1 - r.team)
                        Text(
                            when (r.sideOk) {
                                true -> "✅ $other acertó el lado: +1 punto"
                                false -> "❌ $other no acertó el lado"
                                null -> "Dieron en el centro: la apuesta de $other no cuenta"
                            },
                            fontSize = 16.sp, modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    if (m.catchUp && !m.over) Text("¡Remontada! ${game.teamName(m.team)} juega otra vez.", color = Sun, modifier = Modifier.padding(top = 8.dp))
                } else {
                    r.psychic?.let { Muted("Psíquico: $it", Modifier.padding(top = 2.dp)) }
                    if (r.points == 4) Text("🎁 ¡Carta extra!", color = Sun, fontSize = 18.sp, modifier = Modifier.padding(top = 8.dp))
                }
            }
            ClueLine(r.clue, r.psychic, if (m.opinion) Temas.byId(r.card.pack) else null)
        }
        if (shown && r.points == 4) Confetti()
    }
}

@Composable
fun EndScreen(game: Game) {
    val m = game.match ?: return
    val fx = LocalFx.current
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { fx?.play(Fx.VICTORIA) }
    Box(Modifier.fillMaxSize()) {
        Page(bottom = {
            BigButton("Jugar otra vez", "otra-vez") { game.playAgain() }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) { GhostButton("📤 Compartir", "compartir") { runCatching { ShareCard.share(ctx, m) { game.teamName(it) } } } }
                Box(Modifier.weight(1f)) { GhostButton("Inicio", "inicio") { game.quit() } }
            }
        }) {
            Spacer(Modifier.height(20.dp))
            if (m.teamMode) {
                val w = m.winner ?: 0
                Text("🏆", fontSize = 64.sp)
                Text("¡Gana ${game.teamName(w)}!", fontSize = 34.sp, fontWeight = FontWeight.Black, color = TeamColors[w])
                Spacer(Modifier.height(10.dp))
                Text("${game.teamName(0)} ${m.scores[0]} – ${m.scores[1]} ${game.teamName(1)}", fontSize = 20.sp)
            } else {
                Text("🤝", fontSize = 64.sp)
                Text("${m.coopScore} puntos", fontSize = 40.sp, fontWeight = FontWeight.Black, color = Sun)
                Muted("en ${m.history.size} cartas")
                Spacer(Modifier.height(10.dp))
                Text(Match.coopRating(m.coopScore, m.history.size), fontSize = 20.sp)
            }
            val stats = m.psychicStats()
            if (stats.isNotEmpty()) {
                SectionTitle("Psíquicos")
                stats.forEachIndexed { i, s ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        Text((if (i == 0) "🥇 " else "") + s.name, Modifier.weight(1f), fontSize = 16.sp, fontWeight = if (i == 0) FontWeight.Bold else FontWeight.Normal)
                        Text("${s.points} pts en ${s.rounds} · prom. ${"%.1f".format(s.average).replace('.', ',')}", fontSize = 15.sp)
                    }
                }
            }
            m.bestRound()?.let { b ->
                SectionTitle("La más precisa")
                Text("${b.card.left} ↔ ${b.card.right}", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Muted(
                    "A ${"%.1f".format(b.distance).replace('.', ',')}° del centro" +
                        (b.psychic?.let { " · psíquico: $it" } ?: "") + (if (b.clue.isNotBlank()) " · “${b.clue}”" else "")
                )
            }
            SectionTitle("Resumen")
            m.history.forEachIndexed { i, r ->
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row {
                        Text("${i + 1}. ${r.card.left} ↔ ${r.card.right}", Modifier.weight(1f), fontSize = 15.sp)
                        Text(if (m.teamMode) "${game.teamName(r.team).take(10)}: ${r.points}" else "${r.points}", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (r.clue.isNotBlank()) Muted("“${r.clue}”" + (r.psychic?.let { " — $it" } ?: ""))
                }
            }
        }
        if (m.teamMode || m.coopScore >= m.history.size * 2) Confetti()
    }
}

// ---------- Actualizaciones ----------

private sealed class Upd {
    data object Idle : Upd()
    data object Checking : Upd()
    data object UpToDate : Upd()
    data class Available(val info: UpdateInfo, val patch: PatchInfo?) : Upd()
    data class Downloading(val progress: Float, val patch: Boolean) : Upd()
    data class Ready(val apk: java.io.File, val name: String) : Upd()
    data class Failed(val msg: String) : Upd()
}

private fun mb(bytes: Long) = "%.1f MB".format(bytes / 1_000_000.0).replace('.', ',')

/** "Buscar actualización": descarga solo lo que cambió (o la app completa si no hay parche) y la instala. */
@Composable
fun UpdateButton() {
    val ctx = LocalContext.current
    val updater = remember { Updater(ctx.applicationContext) }
    val scope = rememberCoroutineScope()
    var st by remember { mutableStateOf<Upd>(Upd.Idle) }

    TextButton(onClick = {
        st = Upd.Checking
        scope.launch {
            st = runCatching { updater.check() }.fold(
                onSuccess = { info -> if (info == null) Upd.UpToDate else Upd.Available(info, updater.patchFor(info)) },
                onFailure = { Upd.Failed("No se pudo revisar. ¿Hay internet?") },
            )
        }
    }, modifier = Modifier.testTag("update-check")) {
        Text("v${updater.versionName} · Buscar actualización", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
    }

    val s = st
    if (s == Upd.Idle) return
    val close = { st = Upd.Idle }
    AlertDialog(
        onDismissRequest = { if (s !is Upd.Downloading && s != Upd.Checking) close() },
        title = {
            Text(when (s) {
                Upd.Checking -> "Buscando…"
                Upd.UpToDate -> "Estás al día"
                is Upd.Available -> "Versión ${s.info.versionName} disponible"
                is Upd.Downloading -> if (s.patch) "Descargando lo que cambió…" else "Descargando…"
                is Upd.Ready -> "Lista para instalar"
                is Upd.Failed -> "Algo falló"
                Upd.Idle -> ""
            })
        },
        text = {
            Column {
                when (s) {
                    Upd.Checking -> LinearProgressIndicator(Modifier.fillMaxWidth())
                    Upd.UpToDate -> Text("Ya tienes la última versión (v${updater.versionName}).")
                    is Upd.Available -> {
                        if (s.info.notes.isNotBlank()) {
                            Text("Novedades:", fontWeight = FontWeight.Bold)
                            Text(s.info.notes, fontSize = 14.sp, modifier = Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState()))
                            Spacer(Modifier.height(10.dp))
                        }
                        Text(
                            if (s.patch != null) "Descarga: ${mb(s.patch.size)} (solo lo que cambió, en vez de ${mb(s.info.apkSize)})"
                            else "Descarga: ${mb(s.info.apkSize)} (la app completa)",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    is Upd.Downloading -> {
                        LinearProgressIndicator(progress = { s.progress }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(6.dp))
                        Text("${(s.progress * 100).toInt()} %")
                    }
                    is Upd.Ready -> Text(
                        if (updater.canInstall()) "Android te pedirá confirmar la instalación. Tu partida guardada se conserva."
                        else "Primero permite que Sintonía instale actualizaciones (solo se pide una vez) y vuelve aquí."
                    )
                    is Upd.Failed -> Text(s.msg)
                    Upd.Idle -> {}
                }
            }
        },
        confirmButton = {
            when (s) {
                is Upd.Available -> TextButton(onClick = {
                    st = Upd.Downloading(0f, s.patch != null)
                    scope.launch {
                        st = runCatching { updater.prepare(s.info) { p -> st = Upd.Downloading(p, s.patch != null) } }.fold(
                            onSuccess = { Upd.Ready(it, s.info.versionName) },
                            onFailure = { Upd.Failed(it.message ?: "No se pudo descargar. Intenta de nuevo.") },
                        )
                    }
                }) { Text("Actualizar") }
                is Upd.Ready -> {
                    if (updater.canInstall()) TextButton(onClick = { runCatching { updater.install(s.apk) } }) { Text("Instalar") }
                    else TextButton(onClick = { runCatching { updater.askInstallPermission() } }) { Text("Dar permiso") }
                }
                Upd.UpToDate, is Upd.Failed -> TextButton(onClick = close) { Text("Listo") }
                else -> {}
            }
        },
        dismissButton = {
            when (s) {
                is Upd.Available, is Upd.Ready -> TextButton(onClick = close) { Text("Ahora no") }
                else -> {}
            }
        },
    )
}
