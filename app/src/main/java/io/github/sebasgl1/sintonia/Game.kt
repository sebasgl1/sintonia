package io.github.sebasgl1.sintonia

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject

sealed interface Screen {
    data object Home : Screen
    data object HowTo : Screen
    data object Setup : Screen
    /** Cartas que inventa el grupo. */
    data object MyCards : Screen
    /** Pasen el celular al psíquico del equipo que juega. */
    data object Handoff : Screen
    /** Solo el psíquico: ve la carta y el objetivo. */
    data object Psychic : Screen
    /** Todos: el equipo mueve la aguja. */
    data object Guess : Screen
    /** El otro equipo apuesta izquierda o derecha. */
    data object SideBet : Screen
    data object Reveal : Screen
    data object End : Screen
}

/** Modo oscuro, modo luz o el que tenga el celular. */
enum class Apariencia { SISTEMA, OSCURO, LUZ }

/** Estado de la app (pantalla, ajustes y partida). */
class Game(private val ctx: Context) {
    private val prefs = ctx.getSharedPreferences("sintonia", Context.MODE_PRIVATE)

    var screen by mutableStateOf<Screen>(Screen.Home)
    var options by mutableStateOf(Options())
    var match by mutableStateOf<Match?>(null)
        private set
    /** Sube cada vez que cambia algo de la partida, para que Compose repinte. */
    var tick by mutableIntStateOf(0)
        private set
    var sound by mutableStateOf(true)
    /** Jugar con el celular acostado (dial más grande). */
    var landscape by mutableStateOf(true)
    var look by mutableStateOf(Apariencia.SISTEMA)
    /** Si los ajustes de "Personalizar" están abiertos. */
    var customizing by mutableStateOf(false)
    /** Posición de la aguja mientras el equipo adivina. */
    var needle by mutableStateOf(90.0)
    var lastRound by mutableStateOf<Round?>(null)
        private set
    /** Cartas que inventó el grupo. */
    var myCards by mutableStateOf<List<Card>>(emptyList())
        private set
    /** Elementos que agregó el grupo para el modo opinión (tema, nombre). */
    var myItems by mutableStateOf<List<Pair<String, String>>>(emptyList())
        private set
    /** Modo opinión: dónde está ubicando el psíquico lo que escogió (null = todavía no lo ubica). */
    var placed by mutableStateOf<Double?>(null)
        private set

    val inGame get() = match != null && screen != Screen.Home && screen != Screen.HowTo && screen != Screen.Setup && screen != Screen.MyCards

    init {
        loadConfig()
        loadMyCards()
        loadMyItems()
        loadState()
    }

    private fun changed() { tick++ }

    /** Todas las cartas que puede usar la partida: las de la app y las del grupo. */
    private fun allCards() = Cartas.todas + myCards

    /** Cuántas cartas hay con los paquetes escogidos. */
    fun availableCards(o: Options = options) = allCards().count { it.pack in o.packs }

    fun packCount(id: String) = if (id == Cartas.MIAS) myCards.size else Cartas.count(id)

    /** Temas del modo opinión con los elementos del grupo; el parche lleva los nombres de los jugadores. */
    fun allTemas(o: Options = options): List<Tema> = Temas.all.map { t ->
        val mine = myItems.filter { it.first == t.id }.map { it.second }
        val extra = if (t.id == Temas.PARCHE) o.players.flatten() + mine else mine
        if (extra.isEmpty()) t else t.copy(items = (t.items + extra).map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() })
    }

    fun temaCount(id: String, o: Options = options) = allTemas(o).firstOrNull { it.id == id }?.items?.size ?: 0

    /** Cuántos elementos hay con los temas escogidos. */
    fun availableItems(o: Options = options) = allTemas(o).filter { it.id in o.temas }.sumOf { it.items.size }

    // ---------- flujo ----------

    fun start() {
        saveConfig()
        match = Match(options, allCards(), recentKeys(), temas = allTemas(options))
        lastRound = null
        placed = null
        needle = 90.0
        screen = Screen.Handoff
        changed()
    }

    fun toPsychic() { screen = Screen.Psychic }

    /** El que miró no era el psíquico: se cambia el objetivo para que no valga lo que vio. */
    fun backToHandoff() { match?.newTarget(); placed = null; changed(); screen = Screen.Handoff }

    fun reroll() { if (match?.reroll() == true) { if (match?.opinion == true) placed = null; changed() } }

    fun setClue(c: String) { match?.setClue(c); changed() }

    /** Modo opinión: el psíquico escoge una opción (o escribe la suya). */
    fun pick(item: String) {
        val m = match ?: return
        val before = m.clue
        m.setClue(item)
        if (m.clue != before) placed = null   // otra cosa: se vuelve a ubicar
        changed()
    }

    /** Modo opinión: el psíquico mueve el objetivo. */
    fun place(v: Double) { placed = v.coerceIn(Scoring.MIN, Scoring.MAX) }

    /** ¿Ya puede esconder? En modo opinión debe escoger algo y ubicarlo. */
    val readyToHide: Boolean get() {
        val m = match ?: return false
        return if (m.opinion) m.clue.isNotBlank() && placed != null else !(m.options.writtenClue && m.clue.isBlank())
    }

    fun toGuess() {
        val m = match ?: return
        if (m.opinion) { val p = placed ?: return; m.placeTarget(p); changed() }
        needle = 90.0; screen = Screen.Guess
    }

    fun nudge(delta: Double) { needle = (needle + delta).coerceIn(Scoring.MIN, Scoring.MAX) }

    fun lockGuess() {
        val m = match ?: return
        m.lockGuess(needle)
        if (m.needsSide) screen = Screen.SideBet else finish(null)
    }

    fun finish(side: Side?) {
        val m = match ?: return
        val r = m.finishRound(side)
        lastRound = r
        if (m.opinion) rememberKey(Match.itemKey(r.card.pack, r.clue)) else rememberCard(r.card)
        screen = Screen.Reveal
        changed()
        saveState()
    }

    fun next() {
        val m = match ?: return
        if (m.over) { screen = Screen.End; saveState(); return }
        m.nextRound()
        placed = null
        screen = Screen.Handoff
        changed()
        saveState()
    }

    fun playAgain() = start()

    fun quit() {
        match = null
        lastRound = null
        screen = Screen.Home
        prefs.edit().remove("state").apply()
    }

    fun teamName(i: Int) = (match?.options ?: options).teams.getOrNull(i)?.ifBlank { "Equipo ${i + 1}" } ?: "Equipo ${i + 1}"

    // ---------- cartas del grupo ----------

    fun addMyCard(left: String, right: String): Boolean {
        val l = left.trim().take(40); val r = right.trim().take(40)
        if (l.isEmpty() || r.isEmpty()) return false
        val c = Card(l, r, Cartas.MIAS)
        if (myCards.any { it.key.equals(c.key, ignoreCase = true) }) return false
        myCards = myCards + c
        saveMyCards()
        return true
    }

    fun removeMyCard(c: Card) { myCards = myCards - c; saveMyCards() }

    fun addMyItem(tema: String, name: String): Boolean {
        val n = name.trim().take(60)
        if (n.isEmpty() || Temas.byId(tema) == null) return false
        if (allTemas().firstOrNull { it.id == tema }?.items?.any { it.equals(n, ignoreCase = true) } == true) return false
        myItems = myItems + (tema to n)
        saveMyItems()
        return true
    }

    fun removeMyItem(item: Pair<String, String>) { myItems = myItems - item; saveMyItems() }

    private fun saveMyItems() {
        val a = JSONArray(); myItems.forEach { a.put(JSONObject().put("t", it.first).put("n", it.second)) }
        prefs.edit().putString("mios_opinion", a.toString()).apply()
    }

    private fun loadMyItems() {
        val raw = prefs.getString("mios_opinion", null) ?: return
        myItems = runCatching {
            val a = JSONArray(raw)
            (0 until a.length()).map { a.getJSONObject(it).let { o -> o.getString("t") to o.getString("n") } }
        }.getOrDefault(emptyList())
    }

    private fun saveMyCards() {
        val a = JSONArray(); myCards.forEach { a.put(JSONObject().put("l", it.left).put("r", it.right)) }
        prefs.edit().putString("mias", a.toString()).apply()
    }

    private fun loadMyCards() {
        val raw = prefs.getString("mias", null) ?: return
        myCards = runCatching {
            val a = JSONArray(raw)
            (0 until a.length()).map { a.getJSONObject(it).let { o -> Card(o.getString("l"), o.getString("r"), Cartas.MIAS) } }
        }.getOrDefault(emptyList())
    }

    // ---------- cartas recientes (para no repetir entre partidas) ----------

    private fun recentMap(): MutableMap<String, Long> = runCatching {
        val o = JSONObject(prefs.getString("recientes", "{}")!!)
        val now = System.currentTimeMillis()
        o.keys().asSequence().associateWith { o.getLong(it) }.filterValues { now - it < RECENT_MS }.toMutableMap()
    }.getOrDefault(mutableMapOf())

    private fun recentKeys(): Set<String> = recentMap().keys

    private fun rememberCard(c: Card) = rememberKey(c.key)

    private fun rememberKey(key: String) {
        val m = recentMap(); m[key] = System.currentTimeMillis()
        val o = JSONObject(); m.forEach { (k, v) -> o.put(k, v) }
        prefs.edit().putString("recientes", o.toString()).apply()
    }

    // ---------- guardar ----------

    private fun optionsJson(o: Options) = JSONObject()
        .put("mode", o.mode.name).put("t0", o.teams[0]).put("t1", o.teams[1])
        .put("goal", o.goal).put("coop", o.coopRounds).put("lr", o.leftRight)
        .put("packs", JSONArray(o.packs.toList())).put("secs", o.guessSeconds)
        .put("p0", JSONArray(o.players.getOrElse(0) { emptyList() })).put("p1", JSONArray(o.players.getOrElse(1) { emptyList() }))
        .put("clue", o.writtenClue).put("style", o.style.name).put("temas", JSONArray(o.temas.toList()))

    private fun strings(a: JSONArray?) = if (a == null) emptyList() else (0 until a.length()).map { a.getString(it) }

    private fun optionsOf(j: JSONObject) = Options(
        mode = runCatching { Mode.valueOf(j.getString("mode")) }.getOrDefault(Mode.EQUIPOS),
        teams = listOf(j.optString("t0", "Equipo 1"), j.optString("t1", "Equipo 2")),
        goal = j.optInt("goal", 10),
        coopRounds = j.optInt("coop", 7),
        leftRight = j.optBoolean("lr", true),
        packs = j.optJSONArray("packs")?.let { strings(it).toSet() } ?: Cartas.defaultPacks,
        guessSeconds = j.optInt("secs", 0),
        players = listOf(strings(j.optJSONArray("p0")), strings(j.optJSONArray("p1"))),
        writtenClue = j.optBoolean("clue", false),
        style = runCatching { Style.valueOf(j.getString("style")) }.getOrDefault(Style.PISTA),
        temas = j.optJSONArray("temas")?.let { strings(it).toSet() } ?: Temas.defaultIds,
    )

    fun saveConfig() {
        prefs.edit()
            .putString("options", optionsJson(options).toString())
            .putBoolean("sound", sound)
            .putBoolean("acostado", landscape)
            .putString("apariencia", look.name)
            .apply()
    }

    private fun loadConfig() {
        options = prefs.getString("options", null)?.let { raw -> runCatching { optionsOf(JSONObject(raw)) }.getOrNull() }
            ?: Options(packs = Cartas.defaultPacks)
        sound = prefs.getBoolean("sound", true)
        landscape = prefs.getBoolean("acostado", true)
        look = runCatching { Apariencia.valueOf(prefs.getString("apariencia", "SISTEMA")!!) }.getOrDefault(Apariencia.SISTEMA)
        // Paquetes nuevos: se activan una vez para quien ya tenía su configuración guardada
        val known = prefs.getStringSet("paquetes_vistos", null)
            ?: if (prefs.contains("options")) setOf("clasicas", "parche", "comida", "entretenimiento", "vida", "picante") else null
        val fresh = Cartas.packs.filter { !it.adults && known != null && it.id !in known }.map { it.id }
        if (fresh.isNotEmpty()) options = options.copy(packs = options.packs + fresh)
        prefs.edit().putStringSet("paquetes_vistos", Cartas.packs.map { it.id }.toSet()).apply()
        // Igual con los temas nuevos del modo opinión
        val knownTemas = prefs.getStringSet("temas_vistos", null)
            ?: if (prefs.contains("options")) Temas.defaultIds - setOf("dulces", "pareja", "familia", "moral") else null
        val freshTemas = if (knownTemas == null) emptySet() else Temas.defaultIds - knownTemas
        if (freshTemas.isNotEmpty()) options = options.copy(temas = options.temas + freshTemas)
        prefs.edit().putStringSet("temas_vistos", Temas.defaultIds).apply()
    }

    private fun cardJson(c: Card) = JSONObject().put("l", c.left).put("r", c.right).put("p", c.pack)
    private fun cardOf(o: JSONObject) = Card(o.getString("l"), o.getString("r"), o.optString("p", "clasicas"))

    /** Guarda la partida por si Android cierra la app en segundo plano. */
    fun saveState() {
        val m = match ?: return
        val hist = JSONArray()
        m.history.forEach { r ->
            hist.put(JSONObject().put("team", r.team).put("card", cardJson(r.card)).put("target", r.target)
                .put("guess", r.guess).put("points", r.points).put("side", r.sideCall?.name ?: "")
                .put("sideOk", r.sideOk?.toString() ?: "").put("psychic", r.psychic ?: "").put("clue", r.clue))
        }
        val turns = m.psychicTurnsSnapshot
        val o = JSONObject()
            .put("team", m.team).put("card", cardJson(m.card)).put("target", m.target)
            .put("rerolls", m.rerollsLeft).put("bonus", m.bonusRounds).put("catchUp", m.catchUp)
            .put("s0", m.scores[0]).put("s1", m.scores[1]).put("history", hist)
            .put("turn0", turns[0]).put("turn1", turns[1]).put("clue", m.clue)
            .put("choices", JSONArray(m.choices))
            .put("opts", optionsJson(m.options))
            .put("screen", when (screen) { Screen.Reveal -> "reveal"; Screen.End -> "end"; else -> "handoff" })
        prefs.edit().putString("state", o.toString()).apply()
    }

    private fun loadState() {
        val raw = prefs.getString("state", null) ?: return
        runCatching {
            val o = JSONObject(raw)
            val opts = o.optJSONObject("opts")?.let { optionsOf(it) } ?: options
            val m = Match(opts, allCards(), recentKeys(), temas = allTemas(opts))
            val h = o.getJSONArray("history")
            val hist = (0 until h.length()).map { i ->
                val r = h.getJSONObject(i)
                Round(r.getInt("team"), cardOf(r.getJSONObject("card")), r.getDouble("target"), r.getDouble("guess"),
                    r.getInt("points"), r.getString("side").takeIf { it.isNotEmpty() }?.let { Side.valueOf(it) },
                    r.getString("sideOk").takeIf { it.isNotEmpty() }?.toBoolean(),
                    r.optString("psychic", "").takeIf { it.isNotEmpty() }, r.optString("clue", ""))
            }
            m.restore(o.getInt("team"), cardOf(o.getJSONObject("card")), o.getDouble("target"), o.getInt("rerolls"),
                o.getInt("bonus"), o.getBoolean("catchUp"), intArrayOf(o.getInt("s0"), o.getInt("s1")), hist,
                intArrayOf(o.optInt("turn0", 0), o.optInt("turn1", 0)), o.optString("clue", ""),
                strings(o.optJSONArray("choices")))
            match = m
            lastRound = hist.lastOrNull()
        }.onFailure { prefs.edit().remove("state").apply() }
    }

    /** Si había una partida sin terminar, se puede seguir desde el inicio. */
    val canResume get() = match?.over == false

    fun resume() {
        val m = match ?: return
        val raw = prefs.getString("state", null)
        val where = raw?.let { runCatching { JSONObject(it).getString("screen") }.getOrNull() }
        screen = when {
            m.over -> Screen.End
            where == "reveal" && lastRound != null -> Screen.Reveal
            else -> Screen.Handoff
        }
        changed()
    }

    companion object {
        /** Las cartas que salieron en los últimos 3 días van al final del mazo. */
        const val RECENT_MS = 3L * 24 * 60 * 60 * 1000
    }
}
