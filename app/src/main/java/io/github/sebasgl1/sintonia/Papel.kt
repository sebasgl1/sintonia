package io.github.sebasgl1.sintonia

import android.graphics.Bitmap
import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/*
 * Estilo de papel recortado: hojas con borde de tijera, canto claro (el grosor de la cartulina) y sombra.
 * Todo son trazos calculados; no hay imágenes.
 */

// ---------- Formas ----------

/** Rectángulo cortado con tijera: esquinas y lados apenas torcidos, siempre iguales para la misma [seed]. */
fun paperRect(w: Float, h: Float, jitter: Float, seed: Int): Path {
    val rnd = Random(seed)
    fun n() = (rnd.nextFloat() * 2f - 1f) * jitter
    val c = listOf(Offset(n(), n()), Offset(w + n(), n()), Offset(w + n(), h + n()), Offset(n(), h + n()))
    return Path().apply {
        moveTo(c[0].x, c[0].y)
        for (i in 0..3) {
            val a = c[i]
            val b = c[(i + 1) % 4]
            cubicTo(
                a.x + (b.x - a.x) * 0.33f + n() * 0.6f, a.y + (b.y - a.y) * 0.33f + n() * 0.6f,
                a.x + (b.x - a.x) * 0.66f + n() * 0.6f, a.y + (b.y - a.y) * 0.66f + n() * 0.6f,
                b.x, b.y,
            )
        }
        close()
    }
}

/** Punto del dial: [v] va de 0 (izquierda) a 180 (derecha). */
private fun polar(cx: Float, cy: Float, r: Float, v: Double): Offset {
    val a = Math.toRadians(180.0 - v)
    return Offset(cx + (r * cos(a)).toFloat(), cy - (r * sin(a)).toFloat())
}

/** Media luna cortada con tijera: ondulación lenta, sin vértices. */
private fun cutArc(cx: Float, cy: Float, r: Float, jitter: Float, seed: Int): Path {
    val rnd = Random(seed)
    val a = rnd.nextDouble() * 6
    val b = rnd.nextDouble() * 6
    val pts = (0..36).map { i ->
        val t = Math.toRadians(i * 5.0)
        polar(cx, cy, r + jitter * (sin(3.1 * t + a) + 0.6 * sin(7.3 * t + b)).toFloat(), i * 5.0)
    }
    return Path().apply {
        moveTo(pts[0].x, pts[0].y)
        for (i in 1 until pts.size - 1) {
            val m = (pts[i] + pts[i + 1]) / 2f
            quadraticBezierTo(pts[i].x, pts[i].y, m.x, m.y)
        }
        lineTo(pts.last().x, pts.last().y)
        close()
    }
}

/** Porción del dial entre los ángulos [from] y [to]. */
private fun wedge(cx: Float, cy: Float, r: Float, from: Double, to: Double, inner: Float = 0f): Path = Path().apply {
    val steps = max(1, ((to - from) / 3.0).toInt())
    if (inner <= 0f) moveTo(cx, cy)
    else {
        val p = polar(cx, cy, inner, to)
        val q = polar(cx, cy, inner, from)
        moveTo(p.x, p.y)
        lineTo(q.x, q.y)
    }
    for (i in 0..steps) {
        val p = polar(cx, cy, r, from + (to - from) * i / steps)
        lineTo(p.x, p.y)
    }
    close()
}

/** Dibuja una hoja: sombra, canto claro y cara. [high] = hoja levantada, con más sombra. */
private fun DrawScope.sheet(path: Path, face: Color, edge: Color, dark: Boolean, high: Boolean = false) {
    shadow(path, dark, high)
    drawPath(path, edge)
    translate(0f, 1.2.dp.toPx()) { drawPath(path, face) }
}

/** Sombra suave hecha con copias desplazadas (funciona igual en todas las versiones de Android). */
private fun DrawScope.shadow(path: Path, dark: Boolean, high: Boolean) {
    val layers = if (high) 5 else 3
    val dy = (if (high) 6.dp else 3.dp).toPx()
    val dx = 1.5.dp.toPx()
    val color = Color.Black.copy(alpha = if (dark) 0.15f else 0.06f)
    for (i in 1..layers) translate(dx * i / layers, dy * i / layers) { drawPath(path, color) }
}

/**
 * Pone una hoja de papel detrás del contenido.
 * [fold] dobla la esquina de abajo a la derecha y deja ver el revés amarillo.
 */
fun Modifier.paper(face: Color, edge: Color, p: Paleta, seed: Int = 1, high: Boolean = false, fold: Boolean = false) = drawWithCache {
    val page = paperRect(size.width, size.height, 1.8.dp.toPx(), seed)
    val f = 20.dp.toPx()
    val w = size.width
    val h = size.height
    val o = 3.dp.toPx()
    val hole = Path().apply { moveTo(w - f, h + o); lineTo(w + o, h - f); lineTo(w + o, h + o * 2); lineTo(w - f, h + o * 2); close() }
    val flap = Path().apply {
        moveTo(w - f, h + o * 0.6f)
        quadraticBezierTo(w - f, h - f * 0.7f, w - f * 0.75f, h - f * 0.8f)
        quadraticBezierTo(w - f * 0.4f, h - f * 0.9f, w + o * 0.6f, h - f)
        close()
    }
    onDrawBehind {
        sheet(page, face, edge, p.dark, high)
        if (fold) {
            drawPath(hole, p.fondo)
            shadow(flap, p.dark, false)
            drawPath(flap, Taxi)
        }
    }
}

/** Grano del papel por encima de toda la pantalla. */
@Composable
fun Modifier.paperGrain(p: Paleta): Modifier {
    val brush = remember(p.dark) {
        val n = 160
        val rnd = Random(4)
        val rgb = if (p.dark) 0xFFFFFF else 0x000000
        val px = IntArray(n * n) { (rnd.nextInt(if (p.dark) 14 else 12) shl 24) or rgb }
        ShaderBrush(ImageShader(Bitmap.createBitmap(px, n, n, Bitmap.Config.ARGB_8888).asImageBitmap(), TileMode.Repeated, TileMode.Repeated))
    }
    return drawWithContent { drawContent(); drawRect(brush) }
}

// ---------- Dial ----------

/** Medidas del dial dentro de su espacio. Deja lugar para el borde, la pestaña del 4 y el broche. */
private class DialGeo(val width: Float, val height: Float) {
    val r = min(width / 2f / 1.08f, height / 1.22f)
    val cx = width / 2f
    val cy = height - r * 0.14f
    /** Unidad del diseño: el dial se dibujó con radio 250. */
    val u = r / 250f

    fun valueAt(p: Offset): Double {
        val dx = (p.x - cx).toDouble()
        val dy = (cy - p.y).toDouble()
        var deg = Math.toDegrees(atan2(dy, dx))
        if (dy < 0) deg = if (dx < 0) 180.0 else 0.0
        return (180.0 - deg).coerceIn(0.0, 180.0)
    }
}

private class Band(val path: Path, val face: Color, val edge: Color, val high: Boolean)

/** Trazos fijos del dial: solo se recalculan si cambia el tamaño o el objetivo. */
private class DialShapes(val g: DialGeo, val target: Double?) {
    val waves = listOf(cutArc(g.cx, g.cy, g.r * 1.19f, 1.6f * g.u, 11), cutArc(g.cx, g.cy, g.r * 1.115f, 1.6f * g.u, 12))
    val rim = cutArc(g.cx, g.cy, g.r + 12 * g.u, 1.8f * g.u, 13)
    val face = cutArc(g.cx, g.cy, g.r, 1.3f * g.u, 14)
    val ticks = (15..165 step 15).map { v ->
        v.toDouble() to wedge(g.cx, g.cy, g.r - 6 * g.u, v - 1.2, v + 1.2, g.r - (if (v % 45 == 0) 29 else 24) * g.u)
    }
    /** De afuera hacia el centro: 2, 3 y 4. El 4 sobresale como una pestaña. */
    val bands: List<Band> = if (target == null) emptyList() else listOf(
        Triple(-2.5 to -1.5, 0, false), Triple(1.5 to 2.5, 0, false),
        Triple(-1.5 to -0.5, 1, false), Triple(0.5 to 1.5, 1, false),
        Triple(-0.5 to 0.5, 2, true),
    ).mapNotNull { (range, k, high) ->
        val a = (target + range.first * Scoring.BAND).coerceIn(0.0, 180.0)
        val b = (target + range.second * Scoring.BAND).coerceIn(0.0, 180.0)
        if (b <= a) null
        else Band(
            wedge(g.cx, g.cy, g.r + floatArrayOf(-2f, 5f, 17f)[k] * g.u, a, b),
            listOf(Crema, Naranja, Rojo)[k], listOf(Color.White, NaranjaCanto, RojoCanto)[k], high,
        )
    }
    val hub = Path().apply {
        val rnd = Random(15)
        val q = g.r * 0.135f
        for (i in 0 until 24) {
            val a = i * Math.PI / 12
            val rr = q + (rnd.nextFloat() - 0.5f) * 1.2f * g.u
            val x = g.cx + (rr * cos(a)).toFloat()
            val y = g.cy + (rr * sin(a)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }

    /** Aguja en forma de flecha apuntando hacia arriba; [extra] la agranda para el borde blanco. */
    fun needle(tip: Float, extra: Float) = Path().apply {
        val x = g.cx
        val y = g.cy
        val u = g.u
        moveTo(x - 9 * u - extra, y)
        lineTo(x - 5 * u - extra, y - tip + 30 * u)
        lineTo(x - 11 * u - extra, y - tip + 31 * u)
        lineTo(x + u, y - tip - extra * 1.6f)
        lineTo(x + 11 * u + extra, y - tip + 30 * u)
        lineTo(x + 5 * u + extra, y - tip + 31 * u)
        lineTo(x + 9 * u + extra, y)
        close()
    }
}

/**
 * Media luna del juego. [needle] y [target] van de 0 (izquierda) a 180 (derecha).
 * [open] pliega el abanico que esconde el objetivo: 0 = cerrado, 1 = todo a la vista.
 * [waves] dibuja las ondas de papel detrás. Si [onNeedle] no es null, se puede tocar o arrastrar.
 */
@Composable
fun Dial(
    needle: Double?, target: Double?, open: Float = 1f,
    modifier: Modifier = Modifier.fillMaxWidth().aspectRatio(1.75f), waves: Boolean = false, onNeedle: ((Double) -> Unit)? = null,
) {
    val p = LocalPaleta.current
    val ctx = LocalContext.current
    val move by rememberUpdatedState(onNeedle)
    val cache = remember { arrayOfNulls<DialShapes>(1) }
    val label = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = runCatching { ResourcesCompat.getFont(ctx, R.font.londrina_solid_black) }.getOrNull()
        }
    }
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
        val old = cache[0]
        val s = if (old != null && old.g.width == size.width && old.g.height == size.height && old.target == target) old
            else DialShapes(DialGeo(size.width, size.height), target).also { cache[0] = it }
        val g = s.g
        val u = g.u

        if (waves) {
            // Las ondas siguen hacia abajo, como si salieran del borde de la pantalla
            s.waves.forEachIndexed { i, w ->
                val half = g.r * (if (i == 0) 1.19f else 1.115f)
                val face = if (i == 0) p.onda1 else p.onda2
                sheet(w, face, p.ondaCanto, p.dark)
                drawRect(face, Offset(g.cx - half, g.cy - 1f), Size(half * 2, size.height - g.cy + 24.dp.toPx()))
            }
        }
        sheet(s.rim, p.aro, p.aroCanto, p.dark, high = true)
        sheet(s.face, Taxi, TaxiCanto, p.dark)

        // Hasta dónde se ha plegado el abanico: a la izquierda de este ángulo ya se ve el dial
        val edge = 180.0 * open.coerceIn(0f, 1f)
        s.ticks.forEach { (v, path) ->
            val covered = target != null && v < edge && abs(v - target) < 20
            if (!covered) drawPath(path, Tinta)
        }
        if (target != null && edge > 0.5) {
            val visible = wedge(g.cx, g.cy, g.r * 1.2f, 0.0, edge)
            val draw: DrawScope.() -> Unit = {
                s.bands.forEach { sheet(it.path, it.face, it.edge, p.dark, it.high) }
                for ((k, text) in listOf(-2 to "2", -1 to "3", 0 to "4", 1 to "3", 2 to "2")) {
                    val v = target + k * Scoring.BAND
                    if (v !in 1.0..179.0) continue
                    val at = polar(g.cx, g.cy, g.r - 26 * u, v)
                    label.textSize = 22 * u
                    label.color = (if (k == 0) Color.White else Tinta).toArgb()
                    drawContext.canvas.nativeCanvas.drawText(text, at.x, at.y + 7 * u, label)
                }
            }
            if (edge >= 180.0) draw() else clipPath(visible) { draw() }
        }
        if (edge < 178.0) fan(g, edge, p.dark)

        if (needle != null) {
            // Con el objetivo a la vista la aguja es más corta, para no tapar los números
            val tip = g.r - (if (target != null) 14f + 32f * min(1f, open * 4f) else 14f) * u
            rotate((needle - 90.0).toFloat(), Offset(g.cx, g.cy)) {
                val outline = s.needle(tip, 3.2f * u)
                shadow(outline, p.dark, true)
                drawPath(outline, Color.White)
                drawPath(s.needle(tip, 0f), Tinta)
            }
        }
        // Eje: disco de papel y broche dorado
        val c = Offset(g.cx, g.cy)
        sheet(s.hub, Tinta, Color(0xFF55575F), p.dark, high = true)
        drawCircle(Oro, g.r * 0.062f, c)
        drawCircle(Taxi, g.r * 0.05f, c - Offset(u, 1.5f * u))
        drawCircle(Crema, g.r * 0.016f, c - Offset(4 * u, 6 * u))
    }
}

/** Abanico de papel plegado, desde el ángulo [from] hasta la derecha. Al abrirse, los dobleces se aprietan. */
private fun DrawScope.fan(g: DialGeo, from: Double, dark: Boolean) {
    val q = g.r - 40 * g.u
    val n = 18
    val step = (180.0 - from) / n
    shadow(wedge(g.cx, g.cy, q, from, 180.0), dark, true)
    for (i in 0 until n) {
        val p0 = polar(g.cx, g.cy, q - 7 * g.u, from + i * step)
        val p1 = polar(g.cx, g.cy, q + 3 * g.u, from + (i + 0.5) * step)
        val p2 = polar(g.cx, g.cy, q - 7 * g.u, from + (i + 1) * step)
        for ((a, b, color) in listOf(Triple(p0, p1, AbanicoLuz), Triple(p1, p2, AbanicoSombra))) {
            drawPath(Path().apply { moveTo(g.cx, g.cy); lineTo(a.x, a.y); lineTo(b.x, b.y); close() }, color)
        }
    }
    sheet(wedge(g.cx, g.cy, g.r * 0.36f, from, 180.0), Naranja, NaranjaCanto, dark)
    sheet(wedge(g.cx, g.cy, g.r * 0.25f, from, 180.0), Crema, Color.White, dark)
}

/** Abanico suelto, asomado desde abajo: adorno de las pantallas sin dial. */
@Composable
fun FanDecoration(modifier: Modifier = Modifier) {
    val p = LocalPaleta.current
    Canvas(modifier) {
        val g = DialGeo(size.width, size.width / 2f / 1.08f * 1.22f)
        sheet(cutArc(g.cx, g.cy, g.r * 1.05f, 1.4f * g.u, 21), p.onda2, p.ondaCanto, p.dark)
        fan(g, 0.0, p.dark)
    }
}

// ---------- Confeti ----------

/** Papelitos que caen cuando dan en el centro. */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(2400, easing = LinearEasing)) }
    val pieces = remember {
        val rnd = Random(System.nanoTime())
        List(70) { floatArrayOf(rnd.nextFloat(), rnd.nextFloat() * 0.4f, 0.6f + rnd.nextFloat(), rnd.nextFloat() * 360f, rnd.nextInt(4).toFloat()) }
    }
    val colors = listOf(Taxi, Naranja, Rojo, Crema)
    Canvas(modifier.fillMaxSize()) {
        val k = t.value
        if (k >= 1f) return@Canvas
        val w = 10.dp.toPx()
        val h = 15.dp.toPx()
        pieces.forEach { (x, y0, speed, rot, c) ->
            val y = (y0 - 0.4f + k * speed * 1.6f) * size.height
            val xx = x * size.width + sin((k * 6 + rot).toDouble()).toFloat() * 18.dp.toPx()
            rotate(rot + k * 540f, Offset(xx, y)) {
                drawRect(colors[c.toInt()].copy(alpha = 1f - k * 0.5f), Offset(xx - w / 2, y - h / 2), Size(w, h))
            }
        }
    }
}
