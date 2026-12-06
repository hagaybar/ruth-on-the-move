package io.github.hagaybar.ruthonthemove.share

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import io.github.hagaybar.ruthonthemove.domain.HeatPalette
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a [ShareCard] into a 1080×1350 image (the 4:5 shape messaging apps show without
 * cropping). Plain Android drawing rather than an off-screen Compose window: it needs no screen,
 * runs off the main thread, and draws the same on every phone. Always light, whatever the phone's
 * theme, so the image reads the same in every chat.
 */
object ShareCardRenderer {
    const val WIDTH = 1080
    const val HEIGHT = 1350

    private const val INK = 0xFF1C1B1F.toInt()
    private const val MUTED = 0xFF5F5B66.toInt()
    private const val TRACK = 0xFFECE8EF.toInt()

    fun render(card: ShareCard): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val heat = card.heat.coerceIn(0f, 1f)
        val current = card.palette.colorAt(heat)
        val ink = HeatPalette.readableOnLight(current)

        // Background: white, warming towards the bottom in the current colour.
        canvas.drawRect(
            0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(),
            Paint().apply {
                shader = LinearGradient(
                    0f, 0f, 0f, HEIGHT.toFloat(),
                    Color.WHITE, HeatPalette.lerp(Color.WHITE, current, 0.16f), Shader.TileMode.CLAMP,
                )
            },
        )

        // Header.
        text(canvas, card.appName, 56f, size = 44f, color = ink, bold = true)
        text(canvas, card.periodLabel, 116f, size = 38f, color = MUTED)

        // The circle.
        val cx = WIDTH / 2f
        val cy = 480f
        val radius = 262f
        val stroke = 46f
        ring(canvas, card, cx, cy, radius, stroke, heat, current)

        // Text inside the circle.
        val numberPaint = paint(140f, INK, bold = true)
        val maxWidth = radius * 1.55f
        val w = numberPaint.measureText(card.total)
        if (w > maxWidth) numberPaint.textSize *= maxWidth / w
        val numberTop = cy - numberPaint.textSize * 0.72f - if (card.ringNote != null) 24f else 0f
        text(canvas, card.total, numberTop, paint = numberPaint)
        text(canvas, card.stepsWord, numberTop + numberPaint.textSize * 1.12f, size = 46f, color = ink, bold = true)
        card.ringNote?.let { text(canvas, it, numberTop + numberPaint.textSize * 1.12f + 62f, size = 34f, color = MUTED) }

        // Lines under the circle.
        var y = cy + radius + stroke + 56f
        text(canvas, card.headline, y, size = 50f, color = if (card.goalReached) ink else INK, bold = true)
        y += 76f
        card.details.forEach {
            text(canvas, it, y, size = 36f, color = MUTED)
            y += 54f
        }

        // The small chart along the bottom.
        bars(canvas, card, top = maxOf(y + 24f, 1000f), bottom = 1290f)
        return bitmap
    }

    private fun ring(canvas: Canvas, card: ShareCard, cx: Float, cy: Float, radius: Float, stroke: Float, heat: Float, current: Int) {
        val wash = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, radius,
                withAlpha(current, 0.22f), withAlpha(current, 0.05f), Shader.TileMode.CLAMP,
            )
        }
        canvas.drawCircle(cx, cy, radius - stroke / 2, wash)
        if (card.goalReached) {
            val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke * 0.55f
                color = withAlpha(current, 0.22f)
            }
            canvas.drawCircle(cx, cy, radius + stroke * 0.95f, glow)
        }
        val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            color = TRACK
        }
        canvas.drawCircle(cx, cy, radius, track)
        if (heat <= 0f) return

        val n = 24
        val colors = IntArray(n + 1) { card.palette.colorAt(it / n.toFloat() * heat) }
        val positions = FloatArray(n + 1) { it / n.toFloat() * heat }
        val sweep = SweepGradient(cx, cy, colors, positions).apply {
            setLocalMatrix(Matrix().apply { setRotate(-90f, cx, cy) })
        }
        val arc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            shader = sweep
        }
        canvas.drawArc(RectF(cx - radius, cy - radius, cx + radius, cy + radius), -90f, 360f * heat, false, arc)
        val dot = Paint(Paint.ANTI_ALIAS_FLAG)
        dot.color = card.palette.colorAt(0f)
        canvas.drawCircle(cx, cy - radius, stroke / 2, dot)
        val a = Math.toRadians((360.0 * heat) - 90.0)
        dot.color = current
        canvas.drawCircle(cx + radius * cos(a).toFloat(), cy + radius * sin(a).toFloat(), stroke / 2, dot)
    }

    private fun bars(canvas: Canvas, card: ShareCard, top: Float, bottom: Float) {
        val n = card.bars.size
        if (n == 0) return
        val left = 90f
        val right = WIDTH - 90f
        val labelSpace = 40f
        val chartBottom = bottom - labelSpace
        val height = chartBottom - top
        if (height < 40f) return
        val maxValue = maxOf(card.bars.maxOrNull() ?: 0L, card.goalLine ?: 0L).coerceAtLeast(1L) * 1.1f
        val slot = (right - left) / n
        val barWidth = slot * if (n > 12) 0.66f else 0.5f
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val labelPaint = paint(24f, MUTED)
        card.bars.forEachIndexed { i, v ->
            val pos = if (card.rtl) n - 1 - i else i
            val x = left + pos * slot + (slot - barWidth) / 2
            p.color = withAlpha(INK, 0.05f)
            canvas.drawRoundRect(RectF(x, top, x + barWidth, chartBottom), barWidth / 3, barWidth / 3, p)
            if (v > 0) {
                val h = (v / maxValue) * height
                p.color = card.palette.colorAt(card.barHeats.getOrElse(i) { 0f })
                canvas.drawRoundRect(RectF(x, chartBottom - h, x + barWidth, chartBottom), barWidth / 3, barWidth / 3, p)
            }
            card.barLabels.getOrNull(i)?.let { label ->
                val lw = labelPaint.measureText(label)
                canvas.drawText(label, x + barWidth / 2 - lw / 2, bottom - 6f, labelPaint)
            }
        }
        card.goalLine?.let { g ->
            val y = chartBottom - (g / maxValue) * height
            val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(INK, 0.35f)
                strokeWidth = 4f
                style = Paint.Style.STROKE
                pathEffect = DashPathEffect(floatArrayOf(18f, 14f), 0f)
            }
            canvas.drawLine(left, y, right, y, line)
        }
    }

    private fun paint(size: Float, color: Int, bold: Boolean = false) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        this.color = color
        typeface = Typeface.create(Typeface.DEFAULT, if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    /** One centred line (or wrapped lines) with its top at [top]. StaticLayout handles Hebrew. */
    private fun text(
        canvas: Canvas,
        value: String,
        top: Float,
        size: Float = 36f,
        color: Int = INK,
        bold: Boolean = false,
        paint: TextPaint = paint(size, color, bold),
    ) {
        val width = WIDTH - 120
        val layout = StaticLayout.Builder.obtain(value, 0, value.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(2)
            .build()
        canvas.save()
        canvas.translate(60f, top)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun withAlpha(color: Int, alpha: Float): Int = (Math.round(alpha * 255) shl 24) or (color and 0x00FFFFFF)
}
