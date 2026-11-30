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
            } catch (e: Throwable) { throw AssertionError("Pantalla: ${dump()}", e) }
        }
    }

    @Test
    fun otraCartaYSalir() {
        ActivityScenario.launch(MainActivity::class.java).use {
            try {
                tap("play")
                tap("spicy")
                tap("start")
                tap("ver-carta")
                tap("otra-carta")
                assertTrue(!has("otra-carta"))
                tap("esconder")
                rule.waitUntil(5000) { has("bloquear") }
            } catch (e: Throwable) { throw AssertionError("Pantalla: ${dump()}", e) }
        }
    }
}
