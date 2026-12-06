package io.github.hagaybar.ruthonthemove.domain

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import java.time.DayOfWeek.SUNDAY
import java.time.LocalDate

class SummaryTest {
    private val today = LocalDate.of(2026, 12, 8) // a Tuesday
    private val week = Period.of(PeriodKind.WEEK, today, SUNDAY) // Sun 6 – Sat 12

    private fun d(day: Int, steps: Long) = DaySteps(LocalDate.of(2026, 12, day), steps)

    @Test
    fun `a day's heat is its steps over the goal`() {
        val s = Summary.of(Period.of(PeriodKind.DAY, today, SUNDAY), listOf(d(8, 6_000)), 8_000, today)
        assertThat(s.total).isEqualTo(6_000)
        assertThat(s.heat).isWithin(1e-4f).of(0.75f)
        assertThat(s.goalReached).isFalse()
    }

    @Test
    fun `a week in progress is averaged only over the days that have started`() {
        val s = Summary.of(week, listOf(d(6, 9_000), d(7, 3_000), d(8, 6_000)), 8_000, today)
        assertThat(s.elapsedDays).isEqualTo(3)
        assertThat(s.total).isEqualTo(18_000)
        assertThat(s.average).isEqualTo(6_000)
        assertThat(s.goalDays).isEqualTo(1)
        assertThat(s.best).isEqualTo(d(6, 9_000))
        assertThat(s.heat).isWithin(1e-4f).of(0.75f)
    }

    @Test
    fun `a past day with no data counts as zero, not as missing`() {
        val s = Summary.of(week, listOf(d(6, 9_000), d(8, 9_000)), 8_000, today)
        assertThat(s.elapsedDays).isEqualTo(3)
        assertThat(s.average).isEqualTo(6_000)
    }

    @Test
    fun `reaching the goal exactly counts as reaching it`() {
        val s = Summary.of(Period.of(PeriodKind.DAY, today, SUNDAY), listOf(d(8, 8_000)), 8_000, today)
        assertThat(s.goalReached).isTrue()
    }

    @Test
    fun `a period entirely in the future is empty and safe`() {
        val next = week.shift(1)
        val s = Summary.of(next, emptyList(), 8_000, today)
        assertThat(s.elapsedDays).isEqualTo(0)
        assertThat(s.average).isEqualTo(0)
        assertThat(s.best).isNull()
        assertThat(s.heat).isEqualTo(0f)
    }

    @Test
    fun `a zero goal does not divide by zero`() {
        val s = Summary.of(Period.of(PeriodKind.DAY, today, SUNDAY), listOf(d(8, 100)), 0, today)
        assertThat(s.heat.isFinite()).isTrue()
    }

    @Test
    fun `a whole past month sums every day`() {
        val nov = Period.of(PeriodKind.MONTH, LocalDate.of(2026, 11, 1), SUNDAY)
        val days = (1..30).map { DaySteps(LocalDate.of(2026, 11, it), 1_000L * it) }
        val s = Summary.of(nov, days, 10_000, today)
        assertThat(s.elapsedDays).isEqualTo(30)
        assertThat(s.total).isEqualTo(1_000L * (30 * 31 / 2))
        assertThat(s.goalDays).isEqualTo(21) // days 10..30
        assertThat(s.best!!.date).isEqualTo(LocalDate.of(2026, 11, 30))
    }
}
