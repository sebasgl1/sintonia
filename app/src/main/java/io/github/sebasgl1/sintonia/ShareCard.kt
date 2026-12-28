package io.github.sebasgl1.sintonia

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import java.io.File

/** Imagen con el resultado de la partida, para mandarla al grupo. */
object ShareCard {
    private const val W = 1080
    private const val H = 1440

    private val INK = Color.parseColor("#26272C")
    private val PANEL = Color.parseColor("#383A42")
    private val CREAM = Color.parseColor("#FFC91F")
    private val SUN = Color.parseColor("#FFC91F")
    private val NEEDLE = Color.parseColor("#212226")
    private val TEXT = Color.parseColor("#F7F7F5")
    private val MUTED = Color.parseColor("#B9BBC4")
    private val TEAMS = intArrayOf(Color.parseColor("#FFC91F"), Color.parseColor("#FF962B"))
    private val BANDS = intArrayOf(Color.parseColor("#FFF0B8"), Color.parseColor("#FF962B"), Color.parseColor("#CF1040"))

    fun render(m: Match, regular: Typeface = Typeface.DEFAULT, bold: Typeface = Typeface.DEFAULT_BOLD, teamName: (Int) -> String): Bitmap {
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(INK)
        val pad = 72f
        var y = 120f

        fun paint(size: Float, color: Int, strong: Boolean = false) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size; this.color = color; typeface = if (strong) bold else regular
        }
        /** Texto con saltos de línea; devuelve el alto ocupado. */
        fun text(t: String, p: TextPaint, x: Float = pad, width: Int = (W - 2 * pad).toInt(), align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL, maxLines: Int = 3): Float {
            val l = StaticLayout.Builder.obtain(t, 0, t.length, p, width).setAlignment(align).setMaxLines(maxLines)
                .setEllipsize(android.text.TextUtils.TruncateAt.END).build()
            c.save(); c.translate(x, y); l.draw(c); c.restore()
            return l.height.toFloat()
        }

        y += text("Sintonía", paint(84f, SUN, true))
        y += 10f
        y += text("Resultado de la partida", paint(36f, MUTED))
        y += 50f

        // Resultado principal
        if (m.teamMode) {
            val w = m.winner ?: if (m.scores[0] >= m.scores[1]) 0 else 1
            y += text("🏆 ¡Gana ${teamName(w)}!", paint(70f, TEAMS[w], true), maxLines = 2)
            y += 24f
            val box = RectF(pad, y, W - pad, y + 150f)
            c.drawRoundRect(box, 36f, 36f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = PANEL })
            val half = (W - 2 * pad) / 2
            for (i in 0..1) {
                val x = pad + i * half
                val save = y
                y += 22f
                text(teamName(i), paint(38f, TEXT), x, half.toInt(), Layout.Alignment.ALIGN_CENTER, 1)
                y += 50f
                text("${m.scores[i]}", paint(64f, TEAMS[i], true), x, half.toInt(), Layout.Alignment.ALIGN_CENTER, 1)
                y = save
            }
            y += 190f
        } else {
            y += text("🤝 ${m.coopScore} puntos en ${m.history.size} cartas", paint(64f, SUN, true), maxLines = 2)
            y += 16f
            y += text(Match.coopRating(m.coopScore, m.history.size), paint(42f, TEXT), maxLines = 2)
            y += 50f
        }

        // La ronda más precisa, con su dial
        m.bestRound()?.let { b ->
            y += text("LA MÁS PRECISA", paint(30f, MUTED, true))
            y += 16f
            val r = 230f
            val cx = W / 2f
            val cy = y + r + 10f
            drawDial(c, cx, cy, r, b.target, b.guess)
            y = cy + 30f
            y += text("${b.card.left}  ↔  ${b.card.right}", paint(40f, TEXT, true), align = Layout.Alignment.ALIGN_CENTER, maxLines = 2)
            y += 8f
            val extra = listOfNotNull(
                "${b.points} puntos",
                b.psychic?.let { "psíquico: $it" },
                b.clue.takeIf { it.isNotBlank() }?.let { "“$it”" },
            ).joinToString(" · ")
            y += text(extra, paint(34f, SUN), align = Layout.Alignment.ALIGN_CENTER, maxLines = 2)
            y += 50f
        }

        // Mejor psíquico
        m.psychicStats().firstOrNull()?.let { s ->
            y += text("MEJOR PSÍQUICO", paint(30f, MUTED, true))
            y += 10f
            val avg = "%.1f".format(s.average).replace('.', ',')
            y += text("🥇 ${s.name} · ${s.points} puntos · promedio $avg", paint(42f, TEXT, true), maxLines = 2)
            y += 40f
        }

        // Pistas (las de más puntos primero)
        val clues = m.history.filter { it.clue.isNotBlank() }.sortedByDescending { it.points }.take(4)
        if (clues.isNotEmpty() && y < H - 320f) {
            y += text("PISTAS", paint(30f, MUTED, true))
            y += 10f
            for (r in clues) {
                if (y > H - 200f) break
                y += text("“${r.clue}”  ·  ${r.card.left} ↔ ${r.card.right}  ·  ${r.points} pts", paint(34f, TEXT), maxLines = 2)
                y += 12f
            }
        }

        // Pie
        y = H - 90f
        text("Jugado con Sintonía 🎯", paint(32f, MUTED), align = Layout.Alignment.ALIGN_CENTER, maxLines = 1)
        return bmp
    }

    private fun drawDial(c: Canvas, cx: Float, cy: Float, r: Float, target: Double, guess: Double) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val oval = RectF(cx - r, cy - r, cx + r, cy + r)
        p.color = PANEL; c.drawArc(RectF(cx - r - 12, cy - r - 12, cx + r + 12, cy + r + 12), 180f, 180f, true, p)
        p.color = CREAM; c.drawArc(oval, 180f, 180f, true, p)
        listOf(2.5, 1.5, 0.5).forEachIndexed { i, k ->
            val a = (target - Scoring.BAND * k).coerceIn(0.0, 180.0)
            val b = (target + Scoring.BAND * k).coerceIn(0.0, 180.0)
            p.color = BANDS[i]
            if (b > a) c.drawArc(oval, (180 + a).toFloat(), (b - a).toFloat(), true, p)
        }
        val ang = Math.toRadians(180.0 - guess)
        val tx = cx + (r * 0.93 * Math.cos(ang)).toFloat()
        val ty = cy - (r * 0.93 * Math.sin(ang)).toFloat()
        p.strokeCap = Paint.Cap.ROUND
        p.style = Paint.Style.STROKE
        p.color = Color.WHITE; p.strokeWidth = 22f; c.drawLine(cx, cy, tx, ty, p)
        p.color = NEEDLE; p.strokeWidth = 14f; c.drawLine(cx, cy, tx, ty, p)
        p.style = Paint.Style.FILL
        p.color = NEEDLE; c.drawCircle(cx, cy, r * 0.13f, p)
        p.color = SUN; c.drawCircle(cx, cy, r * 0.055f, p)
    }

    /** Guarda la imagen y abre el menú de compartir de Android (WhatsApp, etc.). */
    fun share(ctx: Context, m: Match, teamName: (Int) -> String) {
        val dir = File(ctx.cacheDir, "shares").apply { mkdirs() }
        val file = File(dir, "sintonia-resultado.png")
        val regular = runCatching { ResourcesCompat.getFont(ctx, R.font.londrina_solid_regular) }.getOrNull() ?: Typeface.DEFAULT
        val bold = runCatching { ResourcesCompat.getFont(ctx, R.font.londrina_solid_black) }.getOrNull() ?: Typeface.DEFAULT_BOLD
        val bmp = render(m, regular, bold, teamName)
        file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bmp.recycle()
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.updates", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "¡Así nos fue en Sintonía! 🎯")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        ctx.startActivity(Intent.createChooser(send, "Compartir resultado").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
