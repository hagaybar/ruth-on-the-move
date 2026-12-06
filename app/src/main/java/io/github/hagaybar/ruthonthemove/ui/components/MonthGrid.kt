package io.github.hagaybar.ruthonthemove.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hagaybar.ruthonthemove.domain.HeatPalette
import io.github.hagaybar.ruthonthemove.domain.Period
import io.github.hagaybar.ruthonthemove.ui.Format
import java.time.LocalDate

/**
 * A month as a calendar, each day filled with its colour on the heat scale and its step count.
 * Weeks start on the phone's first day of the week; rows mirror in right-to-left languages.
 */
@Composable
fun MonthGrid(
    period: Period,
    stepsOn: (LocalDate) -> Long,
    goal: Long,
    palette: HeatPalette,
    today: LocalDate,
    modifier: Modifier = Modifier,
) {
    val lead = ((period.start.dayOfWeek.value - period.weekStart.value) + 7) % 7
    val cells: List<LocalDate?> = List(lead) { null } + period.days
    val weeks = cells.chunked(7).map { it + List(7 - it.size) { null } }
    val headerDays = (0 until 7).map { period.start.minusDays(lead.toLong()).plusDays(it.toLong()) }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            headerDays.forEach { d ->
                Text(
                    Format.weekdayNarrow(d),
                    Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        weeks.forEach { week ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { date ->
                    if (date == null) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        DayCell(date, stepsOn(date), goal, palette, today, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(date: LocalDate, steps: Long, goal: Long, palette: HeatPalette, today: LocalDate, modifier: Modifier) {
    val future = date.isAfter(today)
    val shape = RoundedCornerShape(10.dp)
    val fill = when {
        future || steps == 0L -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
        else -> Color(palette.colorAt(steps.toFloat() / goal.coerceAtLeast(1)))
    }
    val ink = when {
        future || steps == 0L -> MaterialTheme.colorScheme.onSurfaceVariant
        fill.luminance() > 0.5f -> Color(0xFF1B1B1B)
        else -> Color.White
    }
    var m = modifier.aspectRatio(0.82f).background(fill, shape)
    if (date == today) m = m.border(2.dp, MaterialTheme.colorScheme.onSurface, shape)
    Box(m, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(2.dp)) {
            Text(
                date.dayOfMonth.toString(),
                color = ink,
                fontWeight = if (steps >= goal && !future) FontWeight.Bold else FontWeight.Normal,
                fontSize = 13.sp,
            )
            if (!future && steps > 0) {
                Text(Format.compact(steps), color = ink, fontSize = 10.sp, maxLines = 1, softWrap = false)
            }
        }
    }
}
