package io.github.hagaybar.ruthonthemove.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.hagaybar.ruthonthemove.domain.HeatPalette

/**
 * A row of bars. Each bar is coloured by its own entry in [heats] (share of the goal), so the
 * chart uses the same cool-to-hot scale as the circle. [goalLine] draws a dashed line at that
 * value. Bars run right-to-left in a right-to-left language, matching the labels below.
 */
@Composable
fun StepBars(
    values: List<Long>,
    heats: List<Float>,
    palette: HeatPalette,
    labels: List<String?>,
    modifier: Modifier = Modifier,
    goalLine: Long? = null,
) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val lineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
    val empty = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
    Column(modifier) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(140.dp),
        ) {
            val n = values.size.coerceAtLeast(1)
            val top = maxOf(values.maxOrNull() ?: 0L, goalLine ?: 0L).coerceAtLeast(1L) * 1.1f
            val slot = size.width / n
            val barWidth = slot * if (n > 12) 0.7f else 0.55f
            values.forEachIndexed { i, v ->
                val pos = if (rtl) n - 1 - i else i
                val x = pos * slot + (slot - barWidth) / 2
                // Even an empty day keeps a faint stub, so the week still reads as seven days.
                drawRoundRect(
                    color = empty,
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(barWidth / 3),
                )
                if (v > 0) {
                    val h = (v / top) * size.height
                    drawRoundRect(
                        color = Color(palette.colorAt(heats.getOrElse(i) { 0f })),
                        topLeft = Offset(x, size.height - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(barWidth / 3),
                    )
                }
            }
            goalLine?.let { g ->
                val y = size.height - (g / top) * size.height
                drawLine(
                    lineColor,
                    Offset(0f, y),
                    Offset(size.width, y),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
            labels.forEach { label ->
                Text(
                    text = label ?: "",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}
