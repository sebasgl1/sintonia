package io.github.sebasgl1.sintonia

import kotlin.math.abs
import kotlin.random.Random

/**
 * Reglas de Sintonía, sin nada de Android (se prueban con JUnit).
 *
 * El dial va de 0 (extremo izquierdo de la carta) a 180 (extremo derecho).
 * El objetivo es una franja escondida: centro = 4 puntos, a los lados 3 y luego 2.
 */

data class Card(val left: String, val right: String, val pack: String = "clasicas") {
    val spicy get() = pack == "picante"
    /** Para recordar qué cartas ya salieron. */
    val key get() = "$left|$right"
}

enum class Mode { EQUIPOS, JUNTOS }

enum class Side { IZQUIERDA, DERECHA }

data class Options(
    val mode: Mode = Mode.EQUIPOS,
    val teams: List<String> = listOf("Equipo 1", "Equipo 2"),
    val goal: Int = 10,             // puntos para ganar (equipos)
    val coopRounds: Int = 7,        // cartas en modo todos juntos
    val leftRight: Boolean = true,  // el otro equipo apuesta izquierda/derecha
    val packs: Set<String> = setOf("clasicas", "parche", "comida", "entretenimiento", "vida", "mias"),
    val guessSeconds: Int = 0,      // tiempo para adivinar (0 = sin tiempo)
    /** Jugadores de cada equipo (en modo juntos se usa la primera lista). Vacío = sin nombres. */
    val players: List<List<String>> = listOf(emptyList(), emptyList()),
    val writtenClue: Boolean = false,
)

data class Round(
    val team: Int,
    val card: Card,
    val target: Double,
    val guess: Double,
    val points: Int,
    val sideCall: Side? = null,
    val sideOk: Boolean? = null,
    val psychic: String? = null,
    val clue: String = "",
) {
    val distance get() = abs(target - guess)
}

/** Resumen de un psíquico al final de la partida. */
data class PsychicStat(val name: String, val rounds: Int, val points: Int) {
    val average get() = if (rounds == 0) 0.0 else points.toDouble() / rounds
}

object Scoring {
    /** Ancho de cada franja en grados. */
    const val BAND = 7.0
    const val MIN = 0.0
    const val MAX = 180.0

    /** Puntos según qué tan cerca quedó la aguja del centro del objetivo. */
    fun points(target: Double, guess: Double): Int {
        val d = abs(target - guess)
        return when {
            d <= BAND / 2 -> 4
            d <= BAND * 1.5 -> 3
            d <= BAND * 2.5 -> 2
            else -> 0
        }
    }

    /** Dónde está el objetivo respecto a la aguja (null si cayó justo en el centro). */
    fun side(target: Double, guess: Double): Side? = when {
        abs(target - guess) <= BAND / 2 -> null
        target < guess -> Side.IZQUIERDA
        else -> Side.DERECHA
    }

    /** Objetivo al azar; puede quedar cerca de los extremos, como en el juego de mesa. */
    fun randomTarget(r: Random): Double = 4.0 + r.nextDouble() * (MAX - MIN - 8.0)
}

/**
 * Una partida completa.
 * [recent]: cartas que salieron en partidas de los últimos días; van al final del mazo para que no se repitan pronto.
 */
class Match(val options: Options, cards: List<Card>, recent: Set<String> = emptySet(), seed: Long = System.nanoTime()) {
    private val rnd = Random(seed)
    private val deck: ArrayDeque<Card>
    private val used = mutableListOf<Card>()

    init {
        val pool = cards.filter { it.pack in options.packs }.distinctBy { it.key }.ifEmpty { cards.filter { !it.spicy } }
        val (seen, fresh) = pool.partition { it.key in recent }
        deck = ArrayDeque(fresh.shuffled(rnd) + seen.shuffled(rnd))
    }

    val scores = IntArray(2)
    val history = mutableListOf<Round>()
    /** Cuántas veces ha tenido psíquico cada equipo (para rotar los nombres). */
    private val psychicTurns = IntArray(2)

    /** Equipo que juega (en modo juntos siempre 0). */
    var team = 0
        private set
    var card: Card = draw()
        private set
    var target: Double = Scoring.randomTarget(rnd)
        private set
    var rerollsLeft = 1
        private set
    /** Rondas extra ganadas en modo juntos (por dar en el centro). */
    var bonusRounds = 0
        private set
    /** El equipo que juega repite turno (dio en el centro yendo perdiendo). */
    var catchUp = false
        private set
    /** Pista escrita por el psíquico en esta ronda. */
    var clue = ""
        private set

    private var guess: Double = 90.0

    val teamMode get() = options.mode == Mode.EQUIPOS
    val roundNumber get() = history.size + 1
    val coopTotalRounds get() = options.coopRounds + bonusRounds
    val coopScore get() = history.sumOf { it.points }

    private fun slot(t: Int) = if (teamMode) t else 0
    private fun roster(t: Int) = options.players.getOrNull(slot(t)).orEmpty()

    /** Nombre del psíquico de esta ronda, si hay jugadores con nombre. */
    val psychic: String?
        get() {
            val list = roster(team)
            return if (list.isEmpty()) null else list[psychicTurns[slot(team)] % list.size]
        }

    private fun draw(): Card {
        if (deck.isEmpty()) {
            // Se acabaron: vuelven a salir las usadas, en otro orden
            deck.addAll(used.shuffled(rnd)); used.clear()
        }
        return deck.removeFirst().also { used += it }
    }

    /** El psíquico pide otra carta (una vez por turno). */
    fun reroll(): Boolean {
        if (rerollsLeft <= 0) return false
        rerollsLeft--
        card = draw()
        return true
    }

    /** Objetivo nuevo con la misma carta (si lo vio quien no era el psíquico). */
    fun newTarget() { target = Scoring.randomTarget(rnd) }

    fun setClue(c: String) { clue = c.trim().take(60) }

    fun lockGuess(g: Double) { guess = g.coerceIn(Scoring.MIN, Scoring.MAX) }

    val lockedGuess get() = guess

    /** ¿Toca que el otro equipo apueste izquierda/derecha? */
    val needsSide get() = teamMode && options.leftRight

    /** Cierra la ronda con la apuesta del otro equipo (o sin ella) y deja todo listo para la siguiente. */
    fun finishRound(sideCall: Side? = null): Round {
        val pts = Scoring.points(target, guess)
        val actual = Scoring.side(target, guess)
        val sideOk = if (needsSide && sideCall != null && pts < 4) sideCall == actual else null
        val r = Round(team, card, target, guess, pts, if (needsSide) sideCall else null, sideOk, psychic, clue)
        history += r
        psychicTurns[slot(team)]++
        if (teamMode) {
            scores[team] += pts
            if (sideOk == true) scores[1 - team] += 1
            // Remontada: si da en el centro y sigue perdiendo, juega otra vez
            catchUp = pts == 4 && scores[team] < scores[1 - team] && winner == null
            if (!catchUp) team = 1 - team
        } else if (pts == 4) {
            bonusRounds++
        }
        return r
    }

    /** Prepara la siguiente carta y objetivo. */
    fun nextRound() {
        card = draw()
        target = Scoring.randomTarget(rnd)
        rerollsLeft = 1
        guess = 90.0
        clue = ""
    }

    /** Equipo ganador (null si la partida sigue). En modo juntos, -1 cuando se acaban las cartas. */
    val winner: Int?
        get() = if (teamMode) {
            val best = scores.max()
            when {
                best < options.goal -> null
                scores[0] == scores[1] -> null   // empate arriba de la meta: muerte súbita
                scores[0] > scores[1] -> 0
                else -> 1
            }
        } else if (history.size >= coopTotalRounds) -1 else null

    val over get() = winner != null

    /** Psíquicos ordenados del mejor al peor (promedio de puntos, y luego más rondas). */
    fun psychicStats(): List<PsychicStat> = history.filter { it.psychic != null }.groupBy { it.psychic!! }
        .map { (n, rs) -> PsychicStat(n, rs.size, rs.sumOf { it.points }) }
        .sortedWith(compareByDescending<PsychicStat> { it.average }.thenByDescending { it.rounds })

    /** La ronda en que la aguja quedó más cerca del centro. */
    fun bestRound(): Round? = history.minByOrNull { it.distance }

    val psychicTurnsSnapshot get() = psychicTurns.copyOf()

    /** Para restaurar una partida guardada. */
    fun restore(team: Int, card: Card, target: Double, rerolls: Int, bonus: Int, catchUp: Boolean,
                scores: IntArray, history: List<Round>, psychicTurns: IntArray = intArrayOf(0, 0), clue: String = "") {
        this.team = team; this.card = card; this.target = target; this.rerollsLeft = rerolls
        this.bonusRounds = bonus; this.catchUp = catchUp; this.clue = clue
        scores.copyInto(this.scores)
        psychicTurns.copyInto(this.psychicTurns)
        this.history.clear(); this.history.addAll(history)
        // Que no se repitan pronto las cartas que ya salieron
        val seen = history.map { it.card }.toSet() + card
        deck.removeAll { it in seen }
        used.clear(); used.addAll(seen)
    }

    companion object {
        /** Calificación del modo juntos según el puntaje promedio por carta. */
        fun coopRating(score: Int, rounds: Int): String {
            val avg = if (rounds == 0) 0.0 else score.toDouble() / rounds
            return when {
                avg >= 3.3 -> "¡Telepatía total! Comparten un solo cerebro."
                avg >= 2.6 -> "Muy sintonizados. Casi leen mentes."
                avg >= 1.8 -> "Buena onda. Se entienden bastante."
                avg >= 1.0 -> "Hay interferencia… pero hay señal."
                else -> "Están en frecuencias distintas. ¡Revancha!"
            }
        }
    }
}
