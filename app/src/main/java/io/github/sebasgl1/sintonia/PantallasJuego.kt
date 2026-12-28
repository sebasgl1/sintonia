package io.github.sebasgl1.sintonia

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.abs

// Pantallas de la partida.

private fun psychicName(game: Game, m: Match) = m.psychic ?: if (m.teamMode) "el psíquico de ${game.teamName(m.team)}" else "el psíquico"

/** Pasar el celular: el nombre de quien sigue, gigante. */
@Composable
fun HandoffScreen(game: Game) {
    val m = game.match ?: return
    game.tick
    val p = LocalPaleta.current
    val who = m.psychic
    val score = scoreOf(game, m, m.team)
    Box(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
        if (game.landscape) FanDecoration(Modifier.align(Alignment.BottomStart).width(150.dp).height(85.dp))
        ScoreCorner(score.left, score.leftName, score.active == 0, false, Modifier.align(Alignment.TopStart).fillMaxWidth(0.28f))
        ScoreCorner(score.right, score.rightName, score.active == 1, true, Modifier.align(Alignment.TopEnd).fillMaxWidth(0.28f))
        Column(
            Modifier.align(Alignment.Center).fillMaxWidth(if (game.landscape) 0.6f else 0.92f).padding(bottom = if (game.landscape) 56.dp else 70.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (m.catchUp) Text("¡Remontada! Juegan otra vez", color = p.acento, fontSize = 21.sp, textAlign = TextAlign.Center)
            Text(
                when {
                    who != null && m.teamMode -> "Turno de ${game.teamName(m.team)}. Pásenle el celular a"
                    who != null -> "Pásenle el celular a"
                    m.teamMode -> "Escojan a su psíquico"
                    else -> "Escojan quién sigue"
                },
                fontSize = 22.sp, color = p.suave, textAlign = TextAlign.Center,
            )
            val big = who ?: if (m.teamMode) game.teamName(m.team) else "Carta ${m.roundNumber}"
            Text(
                big, if (who != null) Modifier.testTag("psiquico") else Modifier, fontSize = if (big.length <= 9) 84.sp else 54.sp,
                fontWeight = FontWeight.Black, textAlign = TextAlign.Center,
            )
            Text(if (m.opinion) "Los demás, no miren hasta que esconda su respuesta." else "Los demás, no miren hasta que diga su pista.",
                fontSize = 19.sp, color = p.suave, textAlign = TextAlign.Center)
            if (game.landscape && m.history.isEmpty()) Text("↻ Giren el celular hacia la izquierda", fontSize = 19.sp, color = p.acento, textAlign = TextAlign.Center)
        }
        PaperButton(
            if (who != null) "Soy $who: ver" else "Soy el psíquico: ver", "ver-carta",
            Modifier.align(Alignment.BottomCenter).widthIn(max = 340.dp).fillMaxWidth(if (game.landscape) 0.5f else 1f).height(60.dp),
        ) { game.toPsychic() }
    }
}

/** El psíquico ve el objetivo y piensa su pista. */
@Composable
fun PsychicScreen(game: Game) {
    val m = game.match ?: return
    if (m.opinion) { OpinionPsychicScreen(game); return }
    game.tick
    var writing by remember { mutableStateOf(false) }
    val needsClue = m.options.writtenClue && m.clue.isBlank()
    val canReroll = m.rerollsLeft > 0
    DialScreen(
        game, m.card, scoreOf(game, m, m.team),
        small = "Solo para ${psychicName(game, m)}",
        title = m.clue.ifBlank { "Piensa una pista" },
        left = {
            LinkButton("No soy yo, volver", "no-soy", size = 17.sp) { game.backToHandoff() }
            if (canReroll) SideButton("Otra carta", "otra-carta", primary = false) { game.reroll() }
        },
        right = {
            if (m.options.writtenClue) SideButton("Escribir", "escribir-pista", primary = false) { writing = true }
            SideButton("Esconder", "esconder", enabled = !needsClue) { game.toGuess() }
        },
    ) { Dial(needle = null, target = m.target, modifier = it, waves = game.landscape) }
    if (writing) WriteDialog(
        title = "Tu pista", start = m.clue, hint = "Ej. un puente festivo", tag = "pista", landscape = game.landscape,
        onCancel = { writing = false },
    ) { game.setClue(it); writing = false }
}

/** Ventana para escribir una pista o una opción propia. */
@Composable
private fun WriteDialog(title: String, start: String, hint: String, tag: String, landscape: Boolean, onCancel: () -> Unit, onOk: (String) -> Unit) {
    var text by remember { mutableStateOf(start) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(title, fontWeight = FontWeight.Black) },
        text = {
            Column {
                if (landscape) Muted("Gira el celular para escribir.", Modifier.padding(bottom = 6.dp))
                OutlinedTextField(text, { text = it.take(60) }, singleLine = true, placeholder = { Text(hint) },
                    modifier = Modifier.fillMaxWidth().testTag("$tag-input"))
            }
        },
        confirmButton = {
            TextButton(onClick = { onOk(text) }, enabled = text.isNotBlank(), modifier = Modifier.testTag("$tag-ok")) { Text("Listo") }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancelar") } },
    )
}

/** Modo opinión, en dos pasos: primero escoge una de las opciones y luego la ubica en el dial. */
@Composable
fun OpinionPsychicScreen(game: Game) {
    val m = game.match ?: return
    game.tick
    var choosing by remember { mutableStateOf(m.clue.isBlank()) }
    if (choosing || m.clue.isBlank()) ChooseStep(game, m) { game.pick(it); choosing = false }
    else PlaceStep(game, m) { choosing = true }
}

@Composable
private fun ChooseStep(game: Game, m: Match, onPick: (String) -> Unit) {
    game.tick   // al pedir otras opciones cambia la partida, no el objeto
    val p = LocalPaleta.current
    val choices = m.choices
    val clue = m.clue
    val card = m.card
    val canReroll = m.rerollsLeft > 0
    val tema = m.tema
    val situations = tema?.situations == true
    var writing by remember { mutableStateOf(false) }
    val intro: @Composable () -> Unit = {
        Text("Solo para ${psychicName(game, m)}", fontSize = 19.sp, color = p.suave)
        Text(if (situations) "Escoge una situación" else "Escoge algo que conozcas", fontSize = 36.sp, fontWeight = FontWeight.Black)
        if (tema != null) Text("${tema.emoji} ${tema.name}", Modifier.padding(top = 4.dp).testTag("tema"), fontSize = 19.sp, color = p.acento)
        Text("Después la ubicas en el dial, entre “${card.left.lowercase()}” y “${card.right.lowercase()}”.", Modifier.padding(top = 10.dp), fontSize = 19.sp, color = p.suave)
    }
    val options: @Composable () -> Unit = {
        choices.forEachIndexed { i, c -> OptionCard(c, "opcion-$i", seed = 40 + i) { onPick(c) } }
        if (clue.isNotBlank() && clue !in choices) OptionCard(clue, "opcion-propia", seed = 44) { onPick(clue) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            if (canReroll) LinkButton("Otras opciones", "otra-carta") { game.reroll() }
            LinkButton("Escribir la mía", "opcion-otro") { writing = true }
        }
    }
    if (game.landscape) {
        Row(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
            Column(Modifier.weight(0.31f).fillMaxHeight()) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) { intro() }
                LinkButton("No soy yo, volver", "no-soy", size = 17.sp) { game.backToHandoff() }
            }
            Spacer(Modifier.width(22.dp))
            Column(
                Modifier.weight(0.69f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
            ) { options() }
        }
    } else {
        Page(bottom = { LinkButton("No soy yo, volver", "no-soy", Modifier.align(Alignment.CenterHorizontally)) { game.backToHandoff() } }) {
            intro()
            Spacer(Modifier.height(22.dp))
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) { options() }
        }
    }
    if (writing) WriteDialog(
        title = tema?.let { "Otra de ${it.name.lowercase()}" } ?: "Otra opción", start = if (clue in choices) "" else clue,
        hint = if (situations) "Ej. leerle el diario a un hermano" else "Algo que todos conozcan", tag = "opcion", landscape = game.landscape,
        onCancel = { writing = false },
    ) { writing = false; onPick(it) }
}

@Composable
private fun PlaceStep(game: Game, m: Match, onChange: () -> Unit) {
    game.tick
    val view = LocalView.current
    var lastTick by remember { mutableDoubleStateOf(-100.0) }
    DialScreen(
        game, m.card, scoreOf(game, m, m.team),
        small = if (game.placed == null) "Toca el dial para ubicarlo según tu opinión" else "Arrástralo hasta donde tú lo pondrías",
        title = m.clue,
        left = { SideButton("Cambiar", "cambiar-opcion", primary = false) { onChange() } },
        right = { SideButton("Esconder", "esconder", enabled = game.readyToHide) { game.toGuess() } },
    ) { mod ->
        Dial(needle = null, target = game.placed, modifier = mod, waves = game.landscape) { v ->
            game.place(v)
            if (abs(v - lastTick) >= 5.0) { view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); lastTick = v }
        }
    }
}

/** Todos: el equipo mueve la aguja. El objetivo está debajo del abanico. */
@Composable
fun GuessScreen(game: Game) {
    val m = game.match ?: return
    val view = LocalView.current
    val fx = LocalFx.current
    val ctx = LocalContext.current
    val p = LocalPaleta.current
    var lastTick by remember { mutableDoubleStateOf(game.needle) }
    var left by remember { mutableIntStateOf(m.options.guessSeconds) }
    if (m.options.guessSeconds > 0) {
        LaunchedEffect(Unit) {
            while (left > 0) { delay(1000); left-- }
            buzz(ctx)
            fx?.play(Fx.CERO)
        }
    }
    fun nudge(d: Double) { game.nudge(d); view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }
    val time = when {
        m.options.guessSeconds <= 0 -> ""
        left > 0 -> " · ⏱ ${left / 60}:${"%02d".format(left % 60)}"
        else -> " · ⏱ ¡Tiempo!"
    }
    val question = when {
        m.opinion -> "¿Dónde lo puso ${psychicName(game, m)}?"
        m.clue.isNotBlank() -> m.psychic?.let { "Pista de $it" } ?: "La pista"
        m.teamMode -> game.teamName(m.team)
        else -> "Entre todos"
    }
    DialScreen(
        game, m.card, scoreOf(game, m, m.team),
        small = question + time,
        smallColor = if (m.options.guessSeconds > 0 && left <= 10) p.acento else null,
        title = m.clue.ifBlank { "¿Dónde está el objetivo?" },
        titleTag = if (m.clue.isNotBlank()) "pista" else null,
        left = {
            // Aguja fina: un grado por toque
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PaperButton("◀", "aguja-izq", Modifier.weight(1f).height(54.dp), primary = false, size = 20.sp, description = "Mover un poco a la izquierda") { nudge(-1.0) }
                PaperButton("▶", "aguja-der", Modifier.weight(1f).height(54.dp), primary = false, size = 20.sp, description = "Mover un poco a la derecha") { nudge(1.0) }
            }
        },
        right = { SideButton("Bloquear", "bloquear") { fx?.play(Fx.BLOQUEAR); game.lockGuess() } },
    ) { mod ->
        Dial(needle = game.needle, target = null, open = 0f, modifier = mod, waves = game.landscape) { v ->
            game.needle = v
            if (abs(v - lastTick) >= 5.0) { view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); lastTick = v }
        }
    }
}

/** El otro equipo apuesta: el botón de cada lado queda en su lado del dial. */
@Composable
fun SideBetScreen(game: Game) {
    val m = game.match ?: return
    val other = 1 - m.team
    DialScreen(
        game, m.card, scoreOf(game, m, other),
        small = "${game.teamName(other)}, apuesten por 1 punto",
        title = "¿A qué lado de la aguja está?",
        left = { SideButton("Izquierda", "izquierda") { game.finish(Side.IZQUIERDA) } },
        right = { SideButton("Derecha", "derecha") { game.finish(Side.DERECHA) } },
    ) { Dial(needle = m.lockedGuess, target = null, open = 0f, modifier = it, waves = game.landscape) }
}

/** El abanico se pliega y deja ver el objetivo. Los puntos se suman solo cuando ya está a la vista. */
@Composable
fun RevealScreen(game: Game) {
    val m = game.match ?: return
    val r = game.lastRound ?: return
    val fx = LocalFx.current
    val ctx = LocalContext.current
    val anim = remember { Animatable(0f) }
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(r) {
        delay(500)
        fx?.play(Fx.REVELAR)
        anim.animateTo(1f, tween(1500, easing = FastOutSlowInEasing))
        shown = true
        revealBuzz(ctx, r.points == 4)
        fx?.play(when (r.points) { 4 -> Fx.DIANA; 0 -> Fx.CERO; else -> Fx.BIEN })
    }
    val detail = when {
        !shown -> if (m.opinion) "¿Dónde lo puso ${r.psychic ?: "el psíquico"}?" else "¿Dónde estaba?"
        r.sideCall != null && r.sideOk == true -> "${game.teamName(1 - r.team)} acertó el lado: +1"
        r.sideCall != null && r.sideOk == false -> "${game.teamName(1 - r.team)} no acertó el lado"
        m.teamMode && m.catchUp && !m.over -> "¡Remontada! ${game.teamName(r.team)} juega otra vez"
        !m.teamMode && r.points == 4 -> "¡Ganan una carta extra!"
        r.clue.isNotBlank() -> r.clue
        else -> r.psychic?.let { "Psíquico: $it" } ?: "Resultado"
    }
    Box(Modifier.fillMaxSize()) {
        DialScreen(
            game, r.card, scoreOf(game, m, if (m.teamMode) r.team else null, hide = if (shown) null else r),
            small = detail,
            title = when {
                !shown -> r.clue.ifBlank { "Y el objetivo era…" }
                r.points == 4 -> "¡En el centro! +4"
                r.points == 3 -> "¡Muy cerca! +3"
                r.points == 2 -> "Casi… +2"
                else -> "Se fue lejos: 0"
            },
            titleTag = if (shown) "resultado" else null,
            right = { SideButton(if (shown && m.over) "Resultado" else "Siguiente", "siguiente", enabled = shown) { game.next() } },
        ) { Dial(needle = r.guess, target = r.target, open = anim.value, modifier = it, waves = game.landscape) }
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
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PaperButton("Otra vez", "otra-vez", Modifier.weight(1f).height(56.dp)) { game.playAgain() }
                PaperButton("Compartir", "compartir", Modifier.weight(1f).height(56.dp), primary = false, size = 20.sp) {
                    runCatching { ShareCard.share(ctx, m) { game.teamName(it) } }
                }
                PaperButton("Inicio", "inicio", Modifier.weight(0.7f).height(56.dp), primary = false, size = 20.sp) { game.quit() }
            }
        }) {
            if (m.teamMode) {
                Text("🏆 ¡Gana ${game.teamName(m.winner ?: 0)}!", fontSize = 48.sp, fontWeight = FontWeight.Black)
                Text("${game.teamName(0)} ${m.scores[0]} – ${m.scores[1]} ${game.teamName(1)}", Modifier.padding(top = 6.dp), fontSize = 24.sp)
            } else {
                Text("🤝 ${m.coopScore} puntos", fontSize = 48.sp, fontWeight = FontWeight.Black)
                Muted("en ${m.history.size} cartas")
                Text(Match.coopRating(m.coopScore, m.history.size), Modifier.padding(top = 6.dp), fontSize = 24.sp)
            }
            val stats = m.psychicStats()
            if (stats.isNotEmpty()) {
                SectionTitle("Psíquicos")
                Column(Modifier.fillMaxWidth().card(61).padding(horizontal = 16.dp, vertical = 10.dp)) {
                    stats.forEachIndexed { i, s ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                            Text((if (i == 0) "🥇 " else "") + s.name, Modifier.weight(1f), fontSize = 20.sp, fontWeight = if (i == 0) FontWeight.Black else FontWeight.Normal)
                            Text("${s.points} pts en ${s.rounds} · prom. ${"%.1f".format(s.average).replace('.', ',')}", fontSize = 18.sp)
                        }
                    }
                }
            }
            m.bestRound()?.let { b ->
                SectionTitle("La más precisa")
                Column(Modifier.fillMaxWidth().card(62).padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text("${b.card.left} ↔ ${b.card.right}", fontSize = 20.sp)
                    Muted(
                        "A ${"%.1f".format(b.distance).replace('.', ',')}° del centro" +
                            (b.psychic?.let { " · psíquico: $it" } ?: "") + (if (b.clue.isNotBlank()) " · “${b.clue}”" else "")
                    )
                }
            }
            SectionTitle("Resumen")
            m.history.forEachIndexed { i, r ->
                Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                    Row {
                        Text("${i + 1}. ${r.card.left} ↔ ${r.card.right}", Modifier.weight(1f), fontSize = 18.sp)
                        Text(if (m.teamMode) "${game.teamName(r.team).take(10)}: ${r.points}" else "${r.points}", fontSize = 18.sp, fontWeight = FontWeight.Black)
                    }
                    if (r.clue.isNotBlank()) Muted("“${r.clue}”" + (r.psychic?.let { " — $it" } ?: ""))
                }
            }
        }
        if (m.teamMode || m.coopScore >= m.history.size * 2) Confetti()
    }
}
