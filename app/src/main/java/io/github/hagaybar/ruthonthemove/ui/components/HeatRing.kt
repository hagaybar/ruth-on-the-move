package io.github.hagaybar.ruthonthemove.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import io.github.hagaybar.ruthonthemove.domain.HeatPalette
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * The big circle. Its ring fills towards the goal and its colour moves along [palette] from cool
 * to hot; once the goal is reached it glows and pulses gently.
 *
 * On first show (and whenever [heat] changes) the ring sweeps up from empty, so opening the app
 * shows the day "heating up" to where it is.
 */
@Composable
fun HeatRing(
    heat: Float,
    palette: HeatPalette,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val progress = remember { Animatable(if (animate) 0f else heat) }
    LaunchedEffect(heat) {
        if (animate) progress.animateTo(heat, tween(durationMillis = 1400, easing = FastOutSlowInEasing))
        else progress.snapTo(heat)
    }
    val pulse = if (animate && heat >= 1f) {
        rememberInfiniteTransition(label = "glow").animateFloat(
            initialValue = 0.25f,
            targetValue = 0.6f,
            animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
            label = "glow",
        ).value
    } else if (heat >= 1f) 0.45f else 0f

    val track = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    Box(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val f = progress.value
            val shown = f.coerceIn(0f, 1f)
            val current = Color(palette.colorAt(f))
            val stroke = size.minDimension * 0.075f
            val radius = (size.minDimension - stroke) / 2f - size.minDimension * 0.04f
            val arcSize = Size(radius * 2, radius * 2)
            val topLeft = Offset(center.x - radius, center.y - radius)

            // Warm wash inside the circle, in the current colour.
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(current.copy(alpha = 0.22f), current.copy(alpha = 0.04f)),
                    center = center,
                    radius = radius,
                ),
                radius = radius - stroke / 2,
            )
            if (pulse > 0f) {
                drawCircle(
                    color = current.copy(alpha = pulse * 0.45f),
                    radius = radius + stroke * 0.95f,
                    style = Stroke(width = stroke * 0.55f),
                )
            }
            drawCircle(track, radius = radius, style = Stroke(width = stroke))

            if (shown > 0f) {
                val sweep = 360f * shown
                // The arc carries the whole journey: cool where it starts, the current colour at
                // its tip.
                val steps = 24
                val stops = Array(steps + 1) { i ->
                    val t = i / steps.toFloat()
                    (t * shown) to Color(palette.colorAt(t * f.coerceAtMost(1f)))
                }
                rotate(-90f) {
                    drawArc(
                        brush = Brush.sweepGradient(*stops, center = center),
                        startAngle = 0f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke),
                    )
                }
                // Round ends drawn as dots, so the gradient's wrap-around never shows.
                drawCircle(Color(palette.colorAt(0f)), radius = stroke / 2, center = Offset(center.x, center.y - radius))
                val angle = Math.toRadians((sweep - 90f).toDouble())
                drawCircle(
                    current,
                    radius = stroke / 2,
                    center = Offset(center.x + radius * cos(angle).toFloat(), center.y + radius * sin(angle).toFloat()),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, content = content)
    }
}

/**
 * The colour the ring is currently showing, for text drawn next to it. On a light background a
 * too-bright colour (lime, yellow) is darkened so the text stays readable.
 */
fun heatColor(palette: HeatPalette, heat: Float, lightBackground: Boolean): Color {
    val c = palette.colorAt(min(heat, 1f))
    return Color(if (lightBackground) HeatPalette.readableOnLight(c) else c)
}
