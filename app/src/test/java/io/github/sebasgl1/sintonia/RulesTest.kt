package io.github.sebasgl1.sintonia

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RulesTest {
    @Test
    fun puntosPorFranja() {
        assertEquals(4, Scoring.points(90.0, 90.0))
        assertEquals(4, Scoring.points(90.0, 93.4))
        assertEquals(3, Scoring.points(90.0, 96.0))
        assertEquals(3, Scoring.points(90.0, 79.6))
        assertEquals(2, Scoring.points(90.0, 107.0))
        assertEquals(0, Scoring.points(90.0, 108.0))
        assertEquals(0, Scoring.points(10.0, 170.0))
    }

    @Test
    fun ladoDelObjetivo() {
        assertEquals(Side.IZQUIERDA, Scoring.side(40.0, 100.0))
        assertEquals(Side.DERECHA, Scoring.side(140.0, 100.0))
        assertNull(Scoring.side(100.0, 101.0))
    }

    @Test
    fun objetivoDentroDelDial() {
        val r = Random(1)
        repeat(5000) { val t = Scoring.randomTarget(r); assertTrue(t in 0.0..180.0) }
    }

    @Test
    fun turnosAlternanYApuestaDaPunto() {
        val m = Match(Options(), Cartas.todas, seed = 3)
        assertEquals(0, m.team)
        m.lockGuess(if (m.target > 90) 0.0 else 180.0)          // lejos: 0 puntos
        val real = Scoring.side(m.target, m.lockedGuess)
        val r = m.finishRound(real)
        assertEquals(0, r.points)
        assertEquals(true, r.sideOk)
        assertEquals(1, m.scores[1])                            // el otro equipo gana 1 por acertar el lado
        assertEquals(1, m.team)
    }

    @Test
    fun remontadaRepiteTurno() {
        val m = Match(Options(leftRight = false), Cartas.todas, seed = 5)
        m.restore(0, m.card, 90.0, 1, 0, false, intArrayOf(2, 8), emptyList())
        m.lockGuess(90.0)
        m.finishRound()
        assertEquals(6, m.scores[0])
        assertTrue(m.catchUp)
        assertEquals(0, m.team)                                 // sigue jugando el mismo equipo
    }

    @Test
    fun ganadorYMuerteSubita() {
        val m = Match(Options(goal = 10, leftRight = false), Cartas.todas, seed = 7)
        m.restore(0, m.card, 90.0, 1, 0, false, intArrayOf(8, 10), emptyList())
        m.lockGuess(97.0)                                       // 3 puntos → 11 vs 10
        m.finishRound()
        assertEquals(0, m.winner)
        val e = Match(Options(goal = 10), Cartas.todas, seed = 7)
        e.restore(0, e.card, 90.0, 1, 0, false, intArrayOf(10, 10), emptyList())
        assertNull(e.winner)                                    // empate arriba de la meta: sigue
    }

    @Test
    fun juntosConRondaExtra() {
        val m = Match(Options(mode = Mode.JUNTOS, coopRounds = 2), Cartas.todas, seed = 9)
        m.restore(0, m.card, 90.0, 1, 0, false, intArrayOf(0, 0), emptyList())
        m.lockGuess(90.0); m.finishRound()                      // diana → carta extra
        assertEquals(3, m.coopTotalRounds)
        m.nextRound(); m.lockGuess(0.0); m.finishRound()
        assertFalse(m.over)
        m.nextRound(); m.lockGuess(0.0); m.finishRound()
        assertEquals(-1, m.winner)
        assertFalse(m.needsSide)
    }

    @Test
    fun cartasPicantesSoloSiSeActivan() {
        val m = Match(Options(), Cartas.todas, seed = 11)
        repeat(400) { assertFalse(m.card.spicy); m.nextRound() }
        assertTrue(Cartas.todas.size >= 200)
        assertEquals(Cartas.todas.size, Cartas.todas.map { it.left + "|" + it.right }.toSet().size)
    }

    @Test
    fun otraCartaSoloUnaVez() {
        val m = Match(Options(), Cartas.todas, seed = 13)
        assertTrue(m.reroll())
        assertFalse(m.reroll())
        m.nextRound()
        assertTrue(m.reroll())
    }

    @Test
    fun paquetesFiltranLasCartas() {
        val m = Match(Options(packs = setOf("comida")), Cartas.todas, seed = 21)
        repeat(100) { assertEquals("comida", m.card.pack); m.nextRound() }
        val mias = listOf(Card("Plan de Pipe", "Plan de Sara", Cartas.MIAS))
        val p = Match(Options(packs = setOf(Cartas.MIAS)), Cartas.todas + mias, seed = 22)
        assertEquals("Plan de Pipe", p.card.left)
        assertTrue(Cartas.packs.all { Cartas.count(it.id) >= 20 })
    }

    @Test
    fun recientesVanAlFinal() {
        val pool = Cartas.todas.filter { it.pack == "comida" }
        val recent = pool.drop(3).map { it.key }.toSet()      // solo 3 no han salido
        val m = Match(Options(packs = setOf("comida")), Cartas.todas, recent, seed = 23)
        val first = (0 until 3).map { m.card.key.also { m.nextRound() } }
        assertTrue(first.none { it in recent })
    }

    @Test
    fun psiquicoRotaPorEquipo() {
        val o = Options(players = listOf(listOf("Ana", "Beto"), listOf("Caro")), leftRight = false)
        val m = Match(o, Cartas.todas, seed = 24)
        val seen = mutableListOf<String?>()
        repeat(6) {
            seen += m.psychic
            m.lockGuess(if (m.target > 90) 0.0 else 180.0); m.finishRound(); m.nextRound()
        }
        assertEquals(listOf("Ana", "Caro", "Beto", "Caro", "Ana", "Caro"), seen)
        assertEquals(3, m.psychicStats().size)
        assertNull(Match(Options(), Cartas.todas, seed = 1).psychic)
    }

    @Test
    fun pistaYEstadisticas() {
        val m = Match(Options(mode = Mode.JUNTOS, players = listOf(listOf("Ana", "Beto"), emptyList())), Cartas.todas, seed = 25)
        m.restore(0, m.card, 90.0, 1, 0, false, intArrayOf(0, 0), emptyList())
        m.setClue("  una sopa recién servida  ")
        m.lockGuess(91.0)
        val r = m.finishRound()
        assertEquals("una sopa recién servida", r.clue)
        assertEquals("Ana", r.psychic)
        m.nextRound()
        assertEquals("", m.clue)
        m.lockGuess(m.target + 30); m.finishRound()
        assertEquals(r, m.bestRound())
        assertEquals("Ana", m.psychicStats().first().name)
    }
}
