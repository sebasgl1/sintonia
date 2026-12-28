package io.github.sebasgl1.sintonia

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Pantallas de antes de jugar: inicio, instrucciones, ajustes y cartas del grupo.

/** Botón grande del inicio: nombre del juego y una línea que lo explica. */
@Composable
private fun PlayCard(title: String, desc: String, tag: String, primary: Boolean, onClick: () -> Unit) {
    val p = LocalPaleta.current
    val color = if (primary) Ink else p.texto
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier.fillMaxWidth().padding(vertical = 6.dp).testTag(tag).clip(shape)
            .then(if (primary) Modifier.background(Sun) else Modifier.background(p.tarjeta).border(1.dp, p.linea, shape))
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 22.dp, vertical = 14.dp),
    ) {
        Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
        Text(desc, fontSize = 16.sp, color = color)
    }
}

@Composable
fun HomeScreen(game: Game) {
    fun setup(style: Style) { game.options = game.options.copy(style = style); game.screen = Screen.Setup }
    Page {
        Spacer(Modifier.height(44.dp))
        Text("Sintonía", Modifier.fillMaxWidth(), fontSize = 56.sp, fontWeight = FontWeight.Black, color = LocalPaleta.current.acento, textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
        Text("Lean la mente de su parche", Modifier.fillMaxWidth(), fontSize = 18.sp, color = LocalPaleta.current.suave, textAlign = TextAlign.Center)
        Spacer(Modifier.height(34.dp))
        Dial(needle = 128.0, target = null, open = 0f)
        Spacer(Modifier.height(34.dp))
        if (game.canResume) {
            BigButton("Seguir la partida", "resume") { game.resume() }
            Spacer(Modifier.height(8.dp))
        }
        PlayCard("Opinión", "La app da el tema, ustedes la opinión", "play-opinion", primary = !game.canResume) { setup(Style.OPINION) }
        PlayCard("Con pista", "Una sola pista para dar en el blanco", "play", primary = false) { setup(Style.PISTA) }
        LinkButton("Cómo se juega", "howto", Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp)) { game.screen = Screen.HowTo }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { UpdateButton() }
    }
}

@Composable
fun HowToScreen(game: Game) {
    Page(bottom = { BigButton("Entendido", "entendido") { game.screen = Screen.Home } }) {
        ScreenTitle("Cómo se juega")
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
            Column(Modifier.fillMaxWidth().padding(vertical = 6.dp).card().padding(14.dp)) {
                Text(t, fontWeight = FontWeight.Black, fontSize = 17.sp)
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
    Muted(title, Modifier.padding(top = 8.dp))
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
                    Modifier.padding(end = 8.dp, bottom = 8.dp).card()
                        .clickable { onChange(names - n) }.padding(horizontal = 12.dp, vertical = 9.dp),
                ) { Text("$n  ✕", fontSize = 15.sp) }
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
        ScreenTitle(if (opinion) "Opinión" else "Con pista")
        Muted(
            if (opinion) "La app le da algo al psíquico (una película, una comida, una situación…), él lo ubica según su opinión y los demás adivinan dónde lo puso."
            else "El objetivo sale al azar y el psíquico da una sola pista para ubicarlo.",
            Modifier.padding(top = 4.dp),
        )
        SectionTitle("¿Cómo juegan?")
        FlowRow {
            Chip("👥 Dos equipos", o.mode == Mode.EQUIPOS, "mode-equipos") { game.options = o.copy(mode = Mode.EQUIPOS) }
            Chip("🤝 Todos juntos", o.mode == Mode.JUNTOS, "mode-juntos") { game.options = o.copy(mode = Mode.JUNTOS) }
        }
        Muted(setupSummary(o, available), Modifier.padding(top = 6.dp))
        Spacer(Modifier.height(14.dp))
        GhostButton(if (game.customizing) "Ocultar ajustes" else "Personalizar", "personalizar") { game.customizing = !game.customizing }
        if (game.customizing) CustomSettings(game, available)
    }
}

/** Los ajustes en una línea, para saber con qué se va a jugar sin abrirlos. */
private fun setupSummary(o: Options, available: Int): String = listOfNotNull(
    if (o.mode == Mode.EQUIPOS) "Hasta ${o.goal} puntos" else "${o.coopRounds} cartas",
    if (o.mode == Mode.EQUIPOS && o.leftRight) "con apuesta" else null,
    if (o.guessSeconds > 0) "${o.guessSeconds / 60}:${"%02d".format(o.guessSeconds % 60)} para adivinar" else "sin tiempo",
    if (o.style == Style.OPINION) "$available elementos" else "$available cartas para escoger",
).joinToString(" · ")

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomSettings(game: Game, available: Int) {
    val o = game.options
    val opinion = o.style == Style.OPINION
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
    SectionTitle("Colores")
    FlowRow {
        listOf(Apariencia.SISTEMA to "Como el celular", Apariencia.OSCURO to "Oscuro", Apariencia.LUZ to "Luz").forEach { (a, label) ->
            Chip(label, game.look == a, "color-${a.name.lowercase()}") { game.look = a; game.saveConfig() }
        }
    }
}

@Composable
fun MyCardsScreen(game: Game) {
    if (game.options.style == Style.OPINION) { MyItemsScreen(game); return }
    var left by remember { mutableStateOf("") }
    var right by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    Page(bottom = { BigButton("Listo", "mis-cartas-listo") { game.screen = Screen.Setup } }) {
        ScreenTitle("Mis cartas")
        Muted("Inventen cartas con los chistes de su parche: dos extremos opuestos. Salen mezcladas con las demás si el paquete ⭐ Mis cartas está activado.")
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(left, { left = it.take(40); msg = "" }, label = { Text("Extremo izquierdo (ej. Plan de Pipe)") }, singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("mia-izq"))
        OutlinedTextField(right, { right = it.take(40); msg = "" }, label = { Text("Extremo derecho (ej. Plan de Sara)") }, singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp).testTag("mia-der"))
        Spacer(Modifier.height(8.dp))
        BigButton("Agregar carta", "mia-agregar", enabled = left.isNotBlank() && right.isNotBlank()) {
            if (game.addMyCard(left, right)) { left = ""; right = ""; msg = "✅ Carta agregada" } else msg = "Esa carta ya existe."
        }
        if (msg.isNotEmpty()) Muted(msg, Modifier.padding(top = 6.dp))
        SectionTitle("Sus cartas · ${game.myCards.size}")
        if (game.myCards.isEmpty()) Muted("Todavía no hay ninguna.")
        game.myCards.reversed().forEach { c ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 5.dp).card().padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("${c.left}  ↔  ${c.right}", Modifier.weight(1f), fontSize = 15.sp)
                TextButton(onClick = { game.removeMyCard(c) }) { Text("✕", color = LocalPaleta.current.alerta, fontSize = 16.sp) }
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
        ScreenTitle("Mis elementos")
        Muted("Agreguen cosas que todos conozcan: gente del parche, la finca de alguien, la película favorita del grupo… Salen en el Modo Opinión junto con las demás.")
        SectionTitle("Tema")
        FlowRow {
            Temas.all.forEach { t -> Chip("${t.emoji} ${t.name}", tema == t.id, "mio-tema-${t.id}") { tema = t.id; msg = "" } }
        }
        OutlinedTextField(name, { name = it.take(60); msg = "" },
            label = { Text(if (tema == Temas.PARCHE) "Nombre (ej. la tía Gloria)" else "Elemento (ej. la finca de Sara)") },
            singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 4.dp).testTag("mio-input"))
        Spacer(Modifier.height(8.dp))
        BigButton("Agregar", "mio-agregar", enabled = name.isNotBlank()) {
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
                Modifier.fillMaxWidth().padding(vertical = 5.dp).card().padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("${t?.emoji ?: ""} ${item.second}", Modifier.weight(1f), fontSize = 15.sp)
                TextButton(onClick = { game.removeMyItem(item) }) { Text("✕", color = LocalPaleta.current.alerta, fontSize = 16.sp) }
            }
        }
    }
}
