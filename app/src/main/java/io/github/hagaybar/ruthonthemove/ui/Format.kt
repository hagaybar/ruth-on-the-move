package io.github.hagaybar.ruthonthemove.ui

import android.content.Context
import android.icu.text.CompactDecimalFormat
import io.github.hagaybar.ruthonthemove.R
import io.github.hagaybar.ruthonthemove.domain.Period
import io.github.hagaybar.ruthonthemove.domain.PeriodKind
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Numbers and dates, in the phone's language. Shared by the screens and the share image. */
object Format {
    private val locale: Locale get() = Locale.getDefault()

    fun steps(n: Long): String = NumberFormat.getIntegerInstance(locale).format(n)

    /** "8.2K" — for the small month-grid cells. */
    fun compact(n: Long): String =
        CompactDecimalFormat.getInstance(locale, CompactDecimalFormat.CompactStyle.SHORT).format(n)

    fun weekdayShort(date: LocalDate): String = DateTimeFormatter.ofPattern("EEE", locale).format(date)
    fun weekdayNarrow(date: LocalDate): String = DateTimeFormatter.ofPattern("EEEEE", locale).format(date)
    fun dayAndMonth(date: LocalDate): String = DateTimeFormatter.ofPattern("d MMM", locale).format(date)

    /** The heading of a period: "Today", "Sunday, 6 December", "1 – 7 Dec", "December 2026". */
    fun periodTitle(context: Context, period: Period, today: LocalDate): String = when (period.kind) {
        PeriodKind.DAY -> when (period.start) {
            today -> context.getString(R.string.today)
            today.minusDays(1) -> context.getString(R.string.yesterday)
            else -> DateTimeFormatter.ofPattern("EEEE, d MMMM", locale).format(period.start)
        }
        PeriodKind.WEEK -> if (period.contains(today)) context.getString(R.string.this_week) else weekRange(period)
        PeriodKind.MONTH -> if (period.contains(today)) context.getString(R.string.this_month) else monthName(period)
    }

    /** The full, never-relative label: used on share images, which are read on another day. */
    fun periodLabel(period: Period): String = when (period.kind) {
        PeriodKind.DAY -> DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", locale).format(period.start)
        PeriodKind.WEEK -> weekRange(period) + " " + period.end.year
        PeriodKind.MONTH -> monthName(period)
    }

    private fun weekRange(period: Period) = "${dayAndMonth(period.start)} – ${dayAndMonth(period.end)}"

    private fun monthName(period: Period) =
        DateTimeFormatter.ofPattern("LLLL yyyy", locale).format(period.start).replaceFirstChar { it.titlecase(locale) }
}
