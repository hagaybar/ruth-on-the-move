package io.github.hagaybar.ruthonthemove.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sin
import kotlin.random.Random

private class Piece(
    val x: Float, val y: Float, val vx: Float, val vy: Float,
    val spin: Float, val size: Float, val color: Color, val wobble: Float,
)

/** A burst of confetti falling over the whole screen for [durationMillis], then [onFinished]. */
@Composable
fun Confetti(colors: List<Color>, onFinished: () -> Unit, modifier: Modifier = Modifier, durationMillis: Int = 4000) {
    val pieces = remember {
        val r = Random(System.nanoTime())
        List(160) {
            Piece(
                x = r.nextFloat(),
                y = -r.nextFloat() * 0.5f,
                vx = (r.nextFloat() - 0.5f) * 0.25f,
                vy = 0.25f + r.nextFloat() * 0.35f,
                spin = (r.nextFloat() - 0.5f) * 720f,
                size = 6f + r.nextFloat() * 8f,
                color = colors[r.nextInt(colors.size)],
                wobble = r.nextFloat() * 6.28f,
            )
        }
    }
    val time = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        time.animateTo(1f, tween(durationMillis, easing = LinearEasing))
        onFinished()
    }
    Canvas(modifier.fillMaxSize()) {
        val t = time.value * durationMillis / 1000f
        val fade = if (time.value > 0.75f) (1f - time.value) / 0.25f else 1f
        val scale = density
        pieces.forEach { p ->
            val x = (p.x + p.vx * t + 0.03f * sin(p.wobble + t * 4f)) * size.width
            val y = (p.y + p.vy * t + 0.12f * t * t) * size.height
            if (y < -50f || y > size.height + 50f) return@forEach
            rotate(p.spin * t, pivot = Offset(x, y)) {
                drawRect(
                    color = p.color.copy(alpha = fade),
                    topLeft = Offset(x - p.size * scale / 2, y - p.size * scale / 4),
                    size = Size(p.size * scale, p.size * scale / 2),
                )
            }
        }
    }
}
