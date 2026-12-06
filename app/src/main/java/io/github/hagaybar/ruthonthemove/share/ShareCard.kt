package io.github.hagaybar.ruthonthemove.share

import android.content.Context
import io.github.hagaybar.ruthonthemove.R
import io.github.hagaybar.ruthonthemove.domain.HeatPalette
import io.github.hagaybar.ruthonthemove.domain.PeriodKind
import io.github.hagaybar.ruthonthemove.ui.Format
import io.github.hagaybar.ruthonthemove.ui.StepsUiState
import kotlin.math.roundToInt

/**
 * Everything printed on a share image, already in words. The renderer only draws; it never
 * decides what to say, so the wording lives in one place with the screen's.
 */
data class ShareCard(
    val appName: String,
    val periodLabel: String,
    val total: String,
    val stepsWord: String,
    /** Small line inside the circle under "steps" (day: "of 8,000"). */
    val ringNote: String?,
    val headline: String,
    val details: List<String>,
    val heat: Float,
    val palette: HeatPalette,
    val bars: List<Long>,
    val barHeats: List<Float>,
    val barLabels: List<String?>,
    val goalLine: Long?,
    val rtl: Boolean,
) {
    val goalReached: Boolean get() = heat >= 1f

    companion object {
        fun from(context: Context, state: StepsUiState): ShareCard {
            val period = state.period
            val summary = state.summary
            val goal = state.settings.goal.coerceAtLeast(1)
            val res = context.resources
            val rtl = res.configuration.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL

            val headline = when {
                summary.goalReached && period.kind == PeriodKind.DAY -> context.getString(R.string.celebrate_title)
                period.kind == PeriodKind.DAY -> context.getString(R.string.percent_of_goal, (summary.heat * 100).roundToInt())
                else -> context.getString(R.string.average_per_day, Format.steps(summary.average))
            }
            val details = buildList {
                if (period.kind != PeriodKind.DAY && summary.elapsedDays > 0) {
                    add(res.getQuantityString(R.plurals.goal_days, summary.elapsedDays, summary.goalDays, summary.elapsedDays))
                    summary.best?.let { add(context.getString(R.string.best_day, Format.dayAndMonth(it.date), Format.steps(it.steps))) }
                }
            }

            val (bars, heats, labels) = when (period.kind) {
                PeriodKind.DAY -> {
                    var running = 0L
                    Triple(
                        state.hours,
                        state.hours.map { running += it; running.toFloat() / goal },
                        List(24) { h -> if (h % 6 == 0) h.toString() else null },
                    )
                }
                PeriodKind.WEEK -> Triple(
                    period.days.map(state::stepsOn),
                    period.days.map { state.stepsOn(it).toFloat() / goal },
                    period.days.map(Format::weekdayShort),
                )
                PeriodKind.MONTH -> Triple(
                    period.days.map(state::stepsOn),
                    period.days.map { state.stepsOn(it).toFloat() / goal },
                    period.days.map { d -> if (d.dayOfMonth == 1 || d.dayOfMonth % 7 == 0) d.dayOfMonth.toString() else null },
                )
            }

            return ShareCard(
                appName = context.getString(R.string.app_name),
                periodLabel = Format.periodLabel(period),
                total = Format.steps(summary.total),
                stepsWord = context.getString(R.string.steps),
                ringNote = if (period.kind == PeriodKind.DAY) context.getString(R.string.of_goal, Format.steps(goal)) else null,
                headline = headline,
                details = details,
                heat = summary.heat,
                palette = state.settings.palette,
                bars = bars,
                barHeats = heats,
                barLabels = labels,
                goalLine = if (period.kind == PeriodKind.DAY) null else goal,
                rtl = rtl,
            )
        }
    }
}
