package io.github.sebasgl1.sintonia

import android.content.Context
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.hasText
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Pruebas de pantalla: juegan rondas completas pasando el celular. */
@RunWith(AndroidJUnit4::class)
class FlowTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Before fun setUp() {
        InstrumentationRegistry.getInstrumentation().targetContext
            .getSharedPreferences("sintonia", Context.MODE_PRIVATE).edit().clear().putBoolean("sound", false).commit()
    }

    private fun has(tag: String) = rule.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()

    private fun dump(): String = runCatching {
        rule.onAllNodes(SemanticsMatcher("todo") { true }).fetchSemanticsNodes().mapNotNull { n ->
            n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
                ?: n.config.getOrNull(SemanticsProperties.TestTag)?.let { "#$it" }
        }.joinToString(" | ").take(1500)
    }.getOrElse { "sin pantalla: $it" }

    private fun tap(tag: String) {
        rule.waitUntil(5000) { has(tag) }
        runCatching { rule.onNodeWithTag(tag).performScrollTo() }
        rule.onNodeWithTag(tag).performClick()
        rule.waitForIdle()
    }

    /** Una ronda: el psíquico mira, esconde, el equipo mueve la aguja y bloquea. */
    private fun playRound(side: String?) {
        tap("ver-carta")
        rule.waitUntil(5000) { has("esconder") }
        tap("esconder")
        rule.waitUntil(5000) { has("dial") }
        rule.onNodeWithTag("dial").performTouchInput { down(centerLeft + androidx.compose.ui.geometry.Offset(width * 0.3f, -height * 0.2f)); moveBy(androidx.compose.ui.geometry.Offset(40f, -20f)); up() }
        tap("bloquear")
        if (side != null) tap(side)
        rule.waitUntil(8000) { has("resultado") }
        rule.onNodeWithTag("siguiente").assertIsEnabled()
        tap("siguiente")
    }

    @Test
    fun equiposVariasRondas() {
        ActivityScenario.launch(MainActivity::class.java).use {
            try {
                tap("play")
                tap("start")
                playRound("izquierda")
                playRound("derecha")
                rule.waitUntil(5000) { has("ver-carta") }
            } catch (e: Throwable) { throw AssertionError("Pantalla: ${dump()}", e) }
        }
    }

    @Test
    fun todosJuntosHastaElFinal() {
        ActivityScenario.launch(MainActivity::class.java).use {
            try {
                tap("play")
                tap("mode-juntos")
                tap("acostado")                     // esta prueba juega con el celular derecho
                repeat(4) { tap("cartas-menos") }   // 3 cartas
                tap("start")
                var guard = 0
                while (!has("otra-vez") && guard++ < 8) playRound(null)
                assertTrue("no llegó al final", has("otra-vez"))
                assertTrue("falta compartir", has("compartir"))
            } catch (e: Throwable) { throw AssertionError("Pantalla: ${dump()}", e) }
        }
    }

    @Test
    fun otraCartaYSalir() {
        ActivityScenario.launch(MainActivity::class.java).use {
            try {
                tap("play")
                tap("pack-picante")
                tap("start")
                tap("ver-carta")
                tap("otra-carta")
                assertTrue(!has("otra-carta"))
                tap("esconder")
                rule.waitUntil(5000) { has("bloquear") }
            } catch (e: Throwable) { throw AssertionError("Pantalla: ${dump()}", e) }
        }
    }

    private fun type(tag: String, text: String) {
        rule.waitUntil(5000) { has(tag) }
        runCatching { rule.onNodeWithTag(tag).performScrollTo() }
        rule.onNodeWithTag(tag).performTextInput(text)
        rule.waitForIdle()
    }

    @Test
    fun jugadoresYPistaEscrita() {
        ActivityScenario.launch(MainActivity::class.java).use {
            try {
                tap("play")
                type("players-0-input", "Ana"); tap("players-0-add")
                type("players-1-input", "Beto"); tap("players-1-add")
                tap("pista-escrita")
                tap("start")
                rule.waitUntil(5000) { has("psiquico") }
                assertTrue(rule.onAllNodes(hasText("Ana", substring = true)).fetchSemanticsNodes().isNotEmpty())
                tap("ver-carta")
                tap("escribir-pista")
                type("pista-input", "una sopa recién servida")
                tap("pista-ok")
                rule.waitUntil(5000) { !has("pista-input") }   // que se cierre la ventana de la pista
                var tries = 0
                while (!has("bloquear") && tries++ < 4) { tap("esconder"); runCatching { rule.waitUntil(1500) { has("bloquear") } } }
                rule.waitUntil(5000) { has("bloquear") && has("pista") }
                tap("aguja-der"); tap("aguja-der")
                tap("bloquear")
                tap("izquierda")
                rule.waitUntil(8000) { has("resultado") }
                tap("siguiente")
                rule.waitUntil(5000) { rule.onAllNodes(hasText("Beto", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            } catch (e: Throwable) { throw AssertionError("Pantalla: ${dump()}", e) }
        }
    }

    @Test
    fun misCartasSalenEnLaPartida() {
        ActivityScenario.launch(MainActivity::class.java).use {
            try {
                tap("play")
                tap("mis-cartas")
                type("mia-izq", "Plan de Pipe")
                type("mia-der", "Plan de Sara")
                tap("mia-agregar")
                tap("mis-cartas-listo")
                Cartas.packs.filter { !it.adults }.forEach { tap("pack-${it.id}") }
                tap("start")
                tap("ver-carta")
                rule.waitUntil(5000) { rule.onAllNodes(hasText("Plan de Pipe", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            } catch (e: Throwable) { throw AssertionError("Pantalla: ${dump()}", e) }
        }
    }
}
