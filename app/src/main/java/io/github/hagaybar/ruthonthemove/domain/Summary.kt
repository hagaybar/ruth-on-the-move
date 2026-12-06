package io.github.hagaybar.ruthonthemove.domain

import java.time.LocalDate

/** One day's total as Health Connect reports it. */
data class DaySteps(val date: LocalDate, val steps: Long)

/**
 * What the screen and the share image say about a period.
 *
 * Only days that have *started* count: a week viewed on Tuesday is averaged over Sunday–Tuesday,
 * not over seven days of which five have not happened yet. Days in the past with no data count as
 * zero — a day the phone recorded nothing is a day of no recorded steps.
 */
data class Summary(
    val total: Long,
    /** Days of the period up to and including today. */
    val elapsedDays: Int,
    val average: Long,
    /** How many elapsed days reached the goal. */
    val goalDays: Int,
    val best: DaySteps?,
    /**
     * How "hot" the period is: a day's steps over the goal, or for a week or month the daily
     * average over the goal. 1.0 is exactly on goal; it can exceed 1.
     */
    val heat: Float,
) {
    val goalReached: Boolean get() = heat >= 1f

    companion object {
        fun of(period: Period, days: List<DaySteps>, goal: Long, today: LocalDate): Summary {
            val byDate = days.associate { it.date to it.steps }
            val elapsed = period.days.filter { !it.isAfter(today) }
            val counted = elapsed.map { DaySteps(it, byDate[it] ?: 0L) }

            val total = counted.sumOf { it.steps }
            val average = if (counted.isEmpty()) 0L else total / counted.size
            val safeGoal = goal.coerceAtLeast(1)
            val heat = when (period.kind) {
                PeriodKind.DAY -> total.toFloat() / safeGoal
                else -> average.toFloat() / safeGoal
            }
            return Summary(
                total = total,
                elapsedDays = counted.size,
                average = average,
                goalDays = counted.count { it.steps >= goal },
                best = counted.filter { it.steps > 0 }.maxByOrNull { it.steps },
                heat = heat,
            )
        }
    }
}
