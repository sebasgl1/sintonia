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

    // ---------- Modo opinión ----------

    private fun opinion(vararg temas: String, players: List<List<String>> = listOf(emptyList(), emptyList())) =
        Options(style = Style.OPINION, temas = temas.toSet(), players = players)

    @Test
    fun opinionDaTresOpcionesDelMismoTema() {
        val m = Match(opinion("peliculas", "comida"), Cartas.todas, seed = 5)
        repeat(30) {
            val t = Temas.byId(m.card.pack)!!
            assertTrue(m.card.pack in setOf("peliculas", "comida"))
            assertTrue((m.card.left to m.card.right) in t.spectra)
            assertEquals(Match.CHOICES, m.choices.size)
            assertEquals(m.choices.size, m.choices.toSet().size)
            assertTrue(m.choices.all { it in t.items })
            m.lockGuess(90.0); m.finishRound(Side.IZQUIERDA); m.nextRound()
        }
    }

    @Test
    fun opinionElPsiquicoUbicaElObjetivo() {
        val m = Match(opinion("lugares"), Cartas.todas, seed = 2)
        assertEquals(Match.CENTER, m.target, 0.0)
        m.setClue(m.choices[1])
        m.placeTarget(150.0)
        m.lockGuess(147.0)
        val r = m.finishRound(null)
        assertEquals(4, r.points)
        assertEquals(m.history.last().clue, r.clue)
        m.nextRound()
        assertEquals(Match.CENTER, m.target, 0.0)
        assertEquals("", m.clue)
        m.placeTarget(500.0); assertEquals(180.0, m.target, 0.0)
    }

    @Test
    fun opinionOtraCartaCambiaOpcionesYBorraLaEscogida() {
        val m = Match(opinion("cosas", "situaciones"), Cartas.todas, seed = 8)
        val antes = m.choices
        m.setClue(antes[0])
        assertTrue(m.reroll())
        assertEquals("", m.clue)
        assertTrue(m.choices != antes)
        assertFalse(m.reroll())
    }

    @Test
    fun opinionElementosRecientesQuedanDeUltimos() {
        val t = Temas.byId("comida")!!
        val recent = t.items.drop(3).map { Match.itemKey("comida", it) }.toSet()
        repeat(5) { s ->
            val m = Match(opinion("comida"), Cartas.todas, recent, seed = s.toLong())
            assertEquals(t.items.take(3).toSet(), m.choices.toSet())
        }
    }

    @Test
    fun opinionNoRepiteTemaSeguido() {
        val m = Match(opinion("peliculas", "comida", "musica"), Cartas.todas, seed = 11)
        var prev = m.card.pack
        repeat(40) { m.lockGuess(90.0); m.finishRound(Side.DERECHA); m.nextRound(); assertTrue(m.card.pack != prev); prev = m.card.pack }
    }

    @Test
    fun opinionParcheConNombresDeJugadores() {
        val nombres = listOf("Ana", "Beto", "Caro", "Dani")
        val parche = Temas.byId(Temas.PARCHE)!!
        // Sin nombres el parche no se puede jugar: salen los otros temas
        val vacio = Match(opinion(Temas.PARCHE), Cartas.todas, seed = 1)
        assertTrue(vacio.card.pack != Temas.PARCHE)
        val conNombres = Temas.all.map { if (it.id == Temas.PARCHE) it.copy(items = nombres) else it }
        val m = Match(opinion(Temas.PARCHE), Cartas.todas, seed = 1, temas = conNombres)
        assertEquals(Temas.PARCHE, m.card.pack)
        assertTrue((m.card.left to m.card.right) in parche.spectra)
        assertTrue(m.choices.all { it in nombres })
        // Con solo dos nombres salen dos opciones
        val dos = Match(opinion(Temas.PARCHE), Cartas.todas, seed = 1, temas = Temas.all.map { if (it.id == Temas.PARCHE) it.copy(items = listOf("Ana", "Beto")) else it })
        assertEquals(2, dos.choices.size)
    }

    @Test
    fun opinionRestaurarConservaOpciones() {
        val a = Match(opinion("famosos"), Cartas.todas, seed = 4)
        a.setClue(a.choices[0]); a.placeTarget(30.0); a.lockGuess(40.0); a.finishRound(Side.IZQUIERDA); a.nextRound()
        val b = Match(opinion("famosos"), Cartas.todas, seed = 99)
        b.restore(a.team, a.card, a.target, a.rerollsLeft, a.bonusRounds, a.catchUp, a.scores, a.history.toList(),
            a.psychicTurnsSnapshot, a.clue, a.choices)
        assertEquals(a.choices, b.choices)
        assertEquals(a.card, b.card)
        // Lo que ya se jugó no vuelve a salir pronto
        repeat(10) { b.lockGuess(90.0); b.finishRound(Side.IZQUIERDA); b.nextRound(); assertFalse(a.history[0].clue in b.choices) }
    }

    @Test
    fun temasDeAdultosSoloSiSeActivan() {
        assertFalse("intimidad" in Temas.defaultIds)
        // Sin temas válidos se usan los demás, pero nunca los de adultos
        val m = Match(opinion(), Cartas.todas, seed = 3)
        repeat(60) { assertFalse(Temas.byId(m.card.pack)!!.adults); m.nextRound() }
        assertEquals("intimidad", Match(opinion("intimidad"), Cartas.todas, seed = 3).card.pack)
    }

    @Test
    fun situacionesLargasNoSeCortan() {
        val m = Match(opinion("pareja", "familia", "moral"), Cartas.todas, seed = 6)
        Temas.all.filter { it.situations }.flatMap { it.items }.forEach { m.setClue(it); assertEquals(it, m.clue) }
    }

    @Test
    fun temasBienArmados() {
        Temas.all.forEach { t ->
            assertTrue("${t.id} sin espectros", t.spectra.size >= 5)
            if (t.id != Temas.PARCHE) assertTrue("${t.id}: ${t.items.size}", t.items.size >= 40)
            t.items.forEach { assertTrue("${t.id}: $it", it.length <= 60) }
            assertEquals(t.id, t.spectra.size, t.spectra.toSet().size)
        }
        assertEquals(Temas.all.size, Temas.all.map { it.id }.toSet().size)
    }
}
