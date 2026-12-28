package io.github.sebasgl1.sintonia

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Medidas del dial dentro de su espacio. Deja lugar para el borde y el eje. */
private class DialGeo(width: Float, height: Float) {
    val r = min(width / 2f / 1.08f, height / 1.22f)
    val cx = width / 2f
    val cy = height - r * 0.14f

    /** Punto a la distancia [rad] del eje; [v] va de 0 (izquierda) a 180 (derecha). */
    fun at(rad: Float, v: Double): Offset {
        val a = Math.toRadians(180.0 - v)
        return Offset(cx + (rad * cos(a)).toFloat(), cy - (rad * sin(a)).toFloat())
    }

    fun valueAt(p: Offset): Double {
        val dx = (p.x - cx).toDouble()
        val dy = (cy - p.y).toDouble()
        var deg = Math.toDegrees(atan2(dy, dx))
        if (dy < 0) deg = if (dx < 0) 180.0 else 0.0
        return (180.0 - deg).coerceIn(0.0, 180.0)
    }
}

/**
 * Media luna del juego. [needle] y [target] van de 0 (izquierda) a 180 (derecha).
 * [open] destapa el objetivo de izquierda a derecha: 0 = tapado, 1 = a la vista.
 * Si [onNeedle] no es null, se puede arrastrar o tocar para mover la aguja.
 */
@Composable
fun Dial(
    needle: Double?, target: Double?, open: Float = 1f,
    modifier: Modifier = Modifier.fillMaxWidth().aspectRatio(1.75f), onNeedle: ((Double) -> Unit)? = null,
) {
    val p = LocalPaleta.current
    val move by rememberUpdatedState(onNeedle)
    Canvas(
        modifier.testTag("dial").pointerInput(onNeedle != null) {
            if (onNeedle == null) return@pointerInput
            awaitEachGesture {
                val g = DialGeo(size.width.toFloat(), size.height.toFloat())
                val down = awaitFirstDown()
                move?.invoke(g.valueAt(down.position)); down.consume()
                while (true) {
                    val ev = awaitPointerEvent()
                    val ch = ev.changes.firstOrNull() ?: break
                    if (!ch.pressed) break
                    move?.invoke(g.valueAt(ch.position)); ch.consume()
                }
            }
        },
    ) {
        val g = DialGeo(size.width, size.height)
        val r = g.r
        val center = Offset(g.cx, g.cy)
        fun half(rad: Float, color: Color) = drawArc(color, 180f, 180f, true, Offset(g.cx - rad, g.cy - rad), Size(rad * 2, rad * 2))
        half(r * 1.035f, p.aro)
        half(r, Cream)
        // Marcas: la mitad y los cuartos resaltan más que las demás (sin números, para no volverlo exacto)
        for (i in 1 until 12) {
            val (from, width, color) = when (i) {
                6 -> Triple(0.62f, r * 0.022f, Color(0x8C101227))        // mitad
                3, 9 -> Triple(0.74f, r * 0.016f, Color(0x66101227))     // cuartos
                else -> Triple(0.88f, r * 0.008f, Color(0x2E101227))
            }
            drawLine(color, g.at(r * from, i * 15.0), g.at(r * 0.99f, i * 15.0), width, StrokeCap.Round)
        }
        if (target != null && open > 0f) {
            if (open >= 1f) drawTarget(g, target)
            else {
                val edge = 180f * open
                val seen = Path().apply {
                    moveTo(g.cx, g.cy)
                    arcTo(Rect(center, r * 1.05f), 180f, edge, false)
                    close()
                }
                clipPath(seen) { drawTarget(g, target) }
                drawLine(Ink, center, g.at(r, edge.toDouble()), r * 0.012f, StrokeCap.Round)
            }
        }
        if (needle != null) {
            // Con el objetivo a la vista la aguja es más corta, para no tapar los números
            val tip = g.at(r * (if (target != null) 0.93f - 0.14f * min(1f, open * 4f) else 0.93f), needle)
            drawLine(Ink, center, tip, r * 0.05f, StrokeCap.Round)
            drawLine(Coral, center, tip, r * 0.026f, StrokeCap.Round)
        }
        drawCircle(Ink, r * 0.09f, center)
        drawCircle(Coral, r * 0.045f, center)
    }
}

/** Objetivo: franjas con color y rayas (se distinguen aunque haya poca luz o no se vean bien los colores). */
private fun DrawScope.drawTarget(g: DialGeo, target: Double) {
    val r = g.r
    val box = Rect(Offset(g.cx, g.cy), r)
    fun band(half: Double, color: Color, stripes: Int) {
        val a = (target - half).coerceIn(0.0, 180.0)
        val b = (target + half).coerceIn(0.0, 180.0)
        if (b <= a) return
        drawArc(color, (180 + a).toFloat(), (b - a).toFloat(), true, box.topLeft, box.size)
        if (stripes == 0) return
        val path = Path().apply {
            moveTo(g.cx, g.cy)
            arcTo(box, (180 + a).toFloat(), (b - a).toFloat(), false)
            close()
        }
        clipPath(path) {
            val step = r / (6f * stripes)
            var x = g.cx - r * 2
            while (x < g.cx + r * 2) {
                drawLine(Color(0x33101227), Offset(x, g.cy), Offset(x + r, g.cy - r), r * 0.012f * stripes)
                x += step
            }
        }
    }
    band(Scoring.BAND * 2.5, Band2, 0)
    band(Scoring.BAND * 1.5, Band3, 1)
    band(Scoring.BAND * 0.5, Band4, 2)
    labelPaint.textSize = r * 0.08f
    for ((k, t) in listOf(-2 to "2", -1 to "3", 0 to "4", 1 to "3", 2 to "2")) {
        val v = target + k * Scoring.BAND
        if (v !in 1.0..179.0) continue
        val at = g.at(r * 0.88f, v)
        drawContext.canvas.nativeCanvas.drawText(t, at.x, at.y + r * 0.028f, labelPaint)
    }
}

private val labelPaint = android.graphics.Paint().apply {
    color = android.graphics.Color.parseColor("#101227"); isFakeBoldText = true
    textAlign = android.graphics.Paint.Align.CENTER; isAntiAlias = true
}

/** Confeti que cae cuando dan en el centro. */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(2200)) }
    val pieces = remember {
        val rnd = kotlin.random.Random(System.nanoTime())
        List(70) { floatArrayOf(rnd.nextFloat(), rnd.nextFloat() * 0.4f, 0.6f + rnd.nextFloat(), rnd.nextFloat() * 360f, rnd.nextInt(4).toFloat()) }
    }
    val colors = listOf(Sun, Coral, Teal, Plum)
    Canvas(modifier.fillMaxSize()) {
        val k = t.value
        if (k >= 1f) return@Canvas
        val w = 9.dp.toPx()
        val h = 14.dp.toPx()
        pieces.forEach { (x, y0, speed, rot, c) ->
            val y = (y0 - 0.4f + k * speed * 1.6f) * size.height
            val xx = x * size.width + sin((k * 6 + rot).toDouble()).toFloat() * 18.dp.toPx()
            rotate(rot + k * 540f, Offset(xx, y)) {
                drawRect(colors[c.toInt()].copy(alpha = 1f - k * 0.6f), Offset(xx - w / 2, y - h / 2), Size(w, h))
            }
        }
    }
}
