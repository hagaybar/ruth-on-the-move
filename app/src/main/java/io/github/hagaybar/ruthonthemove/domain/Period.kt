package io.github.hagaybar.ruthonthemove.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** The three ways of looking at steps. */
enum class PeriodKind { DAY, WEEK, MONTH }

/**
 * One concrete day, week or month: [start] to [end], both inclusive.
 *
 * Weeks start on [weekStart], which the caller takes from the phone's region (Sunday in Israel and
 * the US, Monday in most of Europe) — never hard-coded here.
 */
data class Period(
    val kind: PeriodKind,
    val start: LocalDate,
    val end: LocalDate,
    val weekStart: DayOfWeek,
) {
    val days: List<LocalDate>
        get() = generateSequence(start) { it.plusDays(1) }.takeWhile { !it.isAfter(end) }.toList()

    fun contains(date: LocalDate): Boolean = !date.isBefore(start) && !date.isAfter(end)

    /** The previous (-1) or next (+1) period of the same kind. */
    fun shift(by: Long): Period = when (kind) {
        PeriodKind.DAY -> of(kind, start.plusDays(by), weekStart)
        PeriodKind.WEEK -> of(kind, start.plusWeeks(by), weekStart)
        PeriodKind.MONTH -> of(kind, start.plusMonths(by), weekStart)
    }

    /** True for the period holding [today] or any later one: nothing to move forward to. */
    fun isCurrentOrFuture(today: LocalDate): Boolean = !end.isBefore(today)

    companion object {
        fun of(kind: PeriodKind, containing: LocalDate, weekStart: DayOfWeek): Period = when (kind) {
            PeriodKind.DAY -> Period(kind, containing, containing, weekStart)
            PeriodKind.WEEK -> {
                val first = containing.with(TemporalAdjusters.previousOrSame(weekStart))
                Period(kind, first, first.plusDays(6), weekStart)
            }
            PeriodKind.MONTH -> Period(
                kind,
                containing.withDayOfMonth(1),
                containing.with(TemporalAdjusters.lastDayOfMonth()),
                weekStart,
            )
        }
    }
}
