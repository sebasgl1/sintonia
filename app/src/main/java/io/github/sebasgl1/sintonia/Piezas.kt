package io.github.sebasgl1.sintonia

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Pantalla en columna con desplazamiento y botones fijos abajo. */
@Composable
fun Page(bottom: (@Composable ColumnScope.() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 18.dp),
            content = content,
        )
        if (bottom != null) Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp), content = bottom)
    }
}

/** Botón de la app. [primary] es el de la acción principal de la pantalla; los demás van solo con borde. */
@Composable
fun AppButton(
    text: String, tag: String?, modifier: Modifier, primary: Boolean = true, enabled: Boolean = true,
    size: TextUnit = 18.sp, color: Color = Sun, description: String? = null, onClick: () -> Unit,
) {
    val p = LocalPaleta.current
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier.then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .alpha(if (enabled) 1f else 0.4f).clip(shape)
            .then(if (primary) Modifier.background(color) else Modifier.border(1.dp, p.linea, shape))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = if (primary) Ink else p.texto, fontSize = size, fontWeight = if (primary) FontWeight.SemiBold else FontWeight.Medium,
            textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun BigButton(text: String, tag: String? = null, enabled: Boolean = true, onClick: () -> Unit) =
    AppButton(text, tag, Modifier.fillMaxWidth().height(58.dp), enabled = enabled, onClick = onClick)

@Composable
fun GhostButton(text: String, tag: String? = null, onClick: () -> Unit) =
    AppButton(text, tag, Modifier.fillMaxWidth().height(52.dp), primary = false, size = 16.sp, onClick = onClick)

/** Acción secundaria: solo texto. */
@Composable
fun LinkButton(text: String, tag: String, modifier: Modifier = Modifier, size: TextUnit = 15.sp, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = modifier.testTag(tag), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)) {
        Text(text, color = LocalPaleta.current.texto, fontSize = size, textAlign = TextAlign.Center)
    }
}

/** Opción grande para tocar. */
@Composable
fun OptionCard(text: String, tag: String, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().heightIn(min = 72.dp).testTag(tag).card()
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.CenterStart,
    ) { Text(text, fontSize = 19.sp) }
}

@Composable
fun ScreenTitle(text: String) = Text(text, fontSize = 30.sp, fontWeight = FontWeight.Bold)

@Composable
fun SectionTitle(text: String) {
    Text(text.uppercase(), fontSize = 12.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.SemiBold,
        color = LocalPaleta.current.suave, modifier = Modifier.padding(top = 22.dp, bottom = 10.dp))
}

@Composable
fun Muted(text: String, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start) {
    Text(text, color = LocalPaleta.current.suave, fontSize = 15.sp, textAlign = align, modifier = modifier)
}

/** Tarjeta para agrupar contenido. En modo luz lleva un borde fino, porque es blanca sobre un fondo claro. */
@Composable
fun Modifier.card(): Modifier {
    val p = LocalPaleta.current
    val shape = RoundedCornerShape(14.dp)
    return clip(shape).background(p.tarjeta).then(if (p.dark) Modifier else Modifier.border(1.dp, p.linea.copy(alpha = 0.5f), shape))
}

@Composable
fun SwitchRow(title: String, desc: String, checked: Boolean, tag: String? = null, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp).card().padding(horizontal = 16.dp, vertical = 8.dp),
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
    val p = LocalPaleta.current
    Box(
        Modifier.padding(end = 8.dp, bottom = 8.dp).testTag(tag).clip(RoundedCornerShape(22.dp))
            .background(if (selected) Sun else p.tarjeta)
            .then(if (p.dark || selected) Modifier else Modifier.border(1.dp, p.linea.copy(alpha = 0.5f), RoundedCornerShape(22.dp)))
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 14.dp, vertical = 11.dp),
    ) { Text(text, color = if (selected) Ink else p.texto, fontSize = 16.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) }
}

@Composable
fun Stepper(label: String, value: Int, range: IntRange, tag: String, onChange: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp).card().padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 16.sp, modifier = Modifier.weight(1f))
        TextButton(onClick = { onChange(value - 1) }, enabled = value > range.first, modifier = Modifier.testTag("$tag-menos")) { Text("−", fontSize = 22.sp) }
        Text("$value", fontSize = 18.sp, fontWeight = FontWeight.Black, modifier = Modifier.width(36.dp), textAlign = TextAlign.Center)
        TextButton(onClick = { onChange(value + 1) }, enabled = value < range.last, modifier = Modifier.testTag("$tag-mas")) { Text("+", fontSize = 22.sp) }
    }
}

// ---------- Marcador ----------

/** Un número grande con su nombre debajo. El color del equipo y el punto marcan a quién le toca. */
@Composable
fun ScoreCorner(number: String, name: String, active: Boolean, end: Boolean, modifier: Modifier = Modifier, strong: Boolean = active) {
    val p = LocalPaleta.current
    val color = if (active) p.equipos[if (end) 1 else 0] else p.suave
    Column(modifier, horizontalAlignment = if (end) Alignment.End else Alignment.Start) {
        Text(number, fontSize = 32.sp, fontWeight = FontWeight.Black, color = if (strong && !active) p.acento else color)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (active) {
                Box(Modifier.size(10.dp).background(color, CircleShape))
                Spacer(Modifier.width(6.dp))
            }
            Text(name, fontSize = 15.sp, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Lo que muestra el marcador en una pantalla: dos esquinas (equipos) o puntos y cartas (todos juntos). */
class Score(val left: String, val leftName: String, val right: String, val rightName: String, val active: Int?)

/**
 * Marcador del momento. [active] es el equipo al que le toca.
 * [hide] = la ronda que se está revelando: sus puntos no se suman todavía, para no dañar la sorpresa.
 */
fun scoreOf(game: Game, m: Match, active: Int?, hide: Round? = null): Score = if (m.teamMode) {
    val s = m.scores.copyOf()
    if (hide != null) {
        s[hide.team] -= hide.points
        if (hide.sideOk == true) s[1 - hide.team] -= 1
    }
    Score("${s[0]}", game.teamName(0), "${s[1]}", game.teamName(1), active)
} else {
    val n = if (game.screen == Screen.Reveal || game.screen == Screen.End) m.history.size else m.roundNumber
    val total = m.coopTotalRounds - (if (hide != null && hide.points == 4) 1 else 0)
    Score("${m.coopScore - (hide?.points ?: 0)}", "puntos", "${minOf(n, total)}/$total", "cartas", null)
}

// ---------- Pantalla con el dial ----------

/** Tamaño de un título según su largo, para que quepa en una o dos líneas. */
private fun titleSize(text: String): TextUnit = when {
    text.length <= 18 -> 30.sp
    text.length <= 34 -> 25.sp
    else -> 24.sp
}

/** Uno de los dos extremos de la carta. */
@Composable
fun Extreme(text: String, end: Boolean, tag: String, modifier: Modifier = Modifier) {
    Text(
        text, modifier.clip(RoundedCornerShape(14.dp)).background(if (end) Coral else Teal).padding(horizontal = 12.dp, vertical = 9.dp).testTag(tag),
        color = Ink, fontSize = if (text.length <= 22) 18.sp else 15.sp, fontWeight = FontWeight.Bold, textAlign = if (end) TextAlign.End else TextAlign.Start,
    )
}

/**
 * Pantalla con el dial como protagonista.
 * Acostado: dial grande al centro, marcador y extremos en las esquinas, título arriba y botones a los lados.
 * Derecho: lo mismo en columna.
 */
@Composable
fun DialScreen(
    game: Game, card: Card, score: Score, small: String, title: String,
    titleTag: String? = null, smallColor: Color? = null,
    left: (@Composable ColumnScope.() -> Unit)? = null,
    right: @Composable ColumnScope.() -> Unit,
    dial: @Composable (Modifier) -> Unit,
) {
    val p = LocalPaleta.current
    val header: @Composable (Modifier) -> Unit = { mod ->
        Column(mod, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(small, fontSize = 16.sp, color = smallColor ?: p.suave, textAlign = TextAlign.Center)
            Text(
                title, if (titleTag != null) Modifier.testTag(titleTag) else Modifier, fontSize = titleSize(title), fontWeight = FontWeight.Bold,
                color = if (titleTag != null) p.acento else p.texto,
                textAlign = TextAlign.Center, maxLines = 3, overflow = TextOverflow.Ellipsis,
            )
        }
    }
    if (game.landscape) {
        Box(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
            dial(Modifier.align(Alignment.BottomCenter).fillMaxWidth(0.64f).fillMaxHeight(0.76f))
            ScoreCorner(score.left, score.leftName, score.active == 0, false, Modifier.align(Alignment.TopStart).fillMaxWidth(0.17f), score.active != 1)
            ScoreCorner(score.right, score.rightName, score.active == 1, true, Modifier.align(Alignment.TopEnd).fillMaxWidth(0.17f), score.active != 0)
            header(Modifier.align(Alignment.TopCenter).fillMaxWidth(0.64f))
            Extreme(card.left, false, "carta-izq", Modifier.align(Alignment.TopStart).padding(top = 98.dp).fillMaxWidth(0.19f))
            Extreme(card.right, true, "carta-der", Modifier.align(Alignment.TopEnd).padding(top = 98.dp).fillMaxWidth(0.19f))
            if (left != null) Column(
                Modifier.align(Alignment.BottomStart).width(118.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally, content = left,
            )
            Column(
                Modifier.align(Alignment.BottomEnd).width(118.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally, content = right,
            )
        }
    } else {
        Page(bottom = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
                if (left != null) Column(Modifier.weight(1f), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally, left)
                Column(Modifier.weight(1f), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally, right)
            }
        }) {
            Row(Modifier.fillMaxWidth()) {
                ScoreCorner(score.left, score.leftName, score.active == 0, false, Modifier.weight(1f), score.active != 1)
                ScoreCorner(score.right, score.rightName, score.active == 1, true, Modifier.weight(1f), score.active != 0)
            }
            Spacer(Modifier.height(18.dp))
            header(Modifier.fillMaxWidth())
            Spacer(Modifier.height(18.dp))
            dial(Modifier.fillMaxWidth().aspectRatio(1.75f))
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Extreme(card.left, false, "carta-izq", Modifier.weight(1f))
                Extreme(card.right, true, "carta-der", Modifier.weight(1f))
            }
        }
    }
}

/** Botón de los lados del dial. */
@Composable
fun SideButton(text: String, tag: String, primary: Boolean = true, enabled: Boolean = true, color: Color = Sun, onClick: () -> Unit) =
    AppButton(text, tag, Modifier.fillMaxWidth().height(if (primary) 58.dp else 48.dp), primary, enabled, if (primary) 18.sp else 16.sp, color, onClick = onClick)
