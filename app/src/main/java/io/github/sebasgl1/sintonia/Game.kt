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
    /** Posición de la aguja mientras el equipo adivina. */
    var needle by mutableStateOf(90.0)
    var lastRound by mutableStateOf<Round?>(null)
        private set

    val inGame get() = match != null && screen != Screen.Home && screen != Screen.HowTo && screen != Screen.Setup

    init {
        loadConfig()
        loadState()
    }

    private fun changed() { tick++ }

    // ---------- flujo ----------

    fun start() {
        saveConfig()
        match = Match(options, Cartas.todas)
        lastRound = null
        needle = 90.0
        screen = Screen.Handoff
        changed()
    }

    fun toPsychic() { screen = Screen.Psychic }

    /** El que miró no era el psíquico: se cambia el objetivo para que no valga lo que vio. */
    fun backToHandoff() { match?.newTarget(); changed(); screen = Screen.Handoff }

    fun reroll() { if (match?.reroll() == true) changed() }

    fun toGuess() { needle = 90.0; screen = Screen.Guess }

    fun lockGuess() {
        val m = match ?: return
        m.lockGuess(needle)
        if (m.needsSide) screen = Screen.SideBet else finish(null)
    }

    fun finish(side: Side?) {
        val m = match ?: return
        lastRound = m.finishRound(side)
        screen = Screen.Reveal
        changed()
        saveState()
    }

    fun next() {
        val m = match ?: return
        if (m.over) { screen = Screen.End; saveState(); return }
        m.nextRound()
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

    // ---------- guardar ----------

    fun saveConfig() {
        prefs.edit()
            .putString("mode", options.mode.name)
            .putString("team0", options.teams[0])
            .putString("team1", options.teams[1])
            .putInt("goal", options.goal)
            .putInt("coopRounds", options.coopRounds)
            .putBoolean("leftRight", options.leftRight)
            .putBoolean("spicy", options.spicy)
            .putInt("guessSeconds", options.guessSeconds)
            .putBoolean("sound", sound)
            .putBoolean("acostado", landscape)
            .apply()
    }

    private fun loadConfig() {
        options = Options(
            mode = runCatching { Mode.valueOf(prefs.getString("mode", "EQUIPOS")!!) }.getOrDefault(Mode.EQUIPOS),
            teams = listOf(prefs.getString("team0", "Equipo 1")!!, prefs.getString("team1", "Equipo 2")!!),
            goal = prefs.getInt("goal", 10),
            coopRounds = prefs.getInt("coopRounds", 7),
            leftRight = prefs.getBoolean("leftRight", true),
            spicy = prefs.getBoolean("spicy", false),
            guessSeconds = prefs.getInt("guessSeconds", 0),
        )
        sound = prefs.getBoolean("sound", true)
        landscape = prefs.getBoolean("acostado", true)
    }

    private fun cardJson(c: Card) = JSONObject().put("l", c.left).put("r", c.right).put("s", c.spicy)
    private fun cardOf(o: JSONObject) = Card(o.getString("l"), o.getString("r"), o.optBoolean("s"))

    /** Guarda la partida por si Android cierra la app en segundo plano. */
    fun saveState() {
        val m = match ?: return
        val hist = JSONArray()
        m.history.forEach { r ->
            hist.put(JSONObject().put("team", r.team).put("card", cardJson(r.card)).put("target", r.target)
                .put("guess", r.guess).put("points", r.points).put("side", r.sideCall?.name ?: "")
                .put("sideOk", r.sideOk?.toString() ?: ""))
        }
        val o = JSONObject()
            .put("team", m.team).put("card", cardJson(m.card)).put("target", m.target)
            .put("rerolls", m.rerollsLeft).put("bonus", m.bonusRounds).put("catchUp", m.catchUp)
            .put("s0", m.scores[0]).put("s1", m.scores[1]).put("history", hist)
            .put("opts", JSONObject().put("mode", m.options.mode.name).put("t0", m.options.teams[0]).put("t1", m.options.teams[1])
                .put("goal", m.options.goal).put("coop", m.options.coopRounds).put("lr", m.options.leftRight)
                .put("spicy", m.options.spicy).put("secs", m.options.guessSeconds))
            .put("screen", when (screen) { Screen.Reveal -> "reveal"; Screen.End -> "end"; else -> "handoff" })
        prefs.edit().putString("state", o.toString()).apply()
    }

    private fun loadState() {
        val raw = prefs.getString("state", null) ?: return
        runCatching {
            val o = JSONObject(raw)
            val opts = o.optJSONObject("opts")?.let { j ->
                Options(Mode.valueOf(j.getString("mode")), listOf(j.getString("t0"), j.getString("t1")), j.getInt("goal"),
                    j.getInt("coop"), j.getBoolean("lr"), j.getBoolean("spicy"), j.getInt("secs"))
            } ?: options
            val m = Match(opts, Cartas.todas)
            val h = o.getJSONArray("history")
            val hist = (0 until h.length()).map { i ->
                val r = h.getJSONObject(i)
                Round(r.getInt("team"), cardOf(r.getJSONObject("card")), r.getDouble("target"), r.getDouble("guess"),
                    r.getInt("points"), r.getString("side").takeIf { it.isNotEmpty() }?.let { Side.valueOf(it) },
                    r.getString("sideOk").takeIf { it.isNotEmpty() }?.toBoolean())
            }
            m.restore(o.getInt("team"), cardOf(o.getJSONObject("card")), o.getDouble("target"), o.getInt("rerolls"),
                o.getInt("bonus"), o.getBoolean("catchUp"), intArrayOf(o.getInt("s0"), o.getInt("s1")), hist)
            match = m
            lastRound = hist.lastOrNull()
        }.onFailure { prefs.edit().remove("state").apply() }
    }

    /** Si había una partida guardada, se puede seguir desde el inicio. */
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
}
