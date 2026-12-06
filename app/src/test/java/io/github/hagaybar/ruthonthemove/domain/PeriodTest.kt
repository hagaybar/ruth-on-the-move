package io.github.hagaybar.ruthonthemove.domain

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SUNDAY
import java.time.LocalDate

class PeriodTest {
    private val sunday6Dec = LocalDate.of(2026, 12, 6)

    @Test
    fun `a Sunday-start week holds the Sunday itself`() {
        val week = Period.of(PeriodKind.WEEK, sunday6Dec, SUNDAY)
        assertThat(week.start).isEqualTo(sunday6Dec)
        assertThat(week.end).isEqualTo(LocalDate.of(2026, 12, 12))
        assertThat(week.days).hasSize(7)
    }

    @Test
    fun `a Monday-start week puts Sunday last`() {
        val week = Period.of(PeriodKind.WEEK, sunday6Dec, MONDAY)
        assertThat(week.start).isEqualTo(LocalDate.of(2026, 11, 30))
        assertThat(week.end).isEqualTo(sunday6Dec)
    }

    @Test
    fun `a week crossing the year stays seven days`() {
        val week = Period.of(PeriodKind.WEEK, LocalDate.of(2027, 1, 1), SUNDAY)
        assertThat(week.start).isEqualTo(LocalDate.of(2026, 12, 27))
        assertThat(week.days).hasSize(7)
    }

    @Test
    fun `months run first to last day, February in a leap year included`() {
        val feb = Period.of(PeriodKind.MONTH, LocalDate.of(2028, 2, 14), SUNDAY)
        assertThat(feb.start).isEqualTo(LocalDate.of(2028, 2, 1))
        assertThat(feb.end).isEqualTo(LocalDate.of(2028, 2, 29))
        assertThat(feb.days).hasSize(29)
    }

    @Test
    fun `shifting moves by one whole period`() {
        val jan31 = Period.of(PeriodKind.MONTH, LocalDate.of(2027, 1, 31), SUNDAY)
        assertThat(jan31.shift(1).start).isEqualTo(LocalDate.of(2027, 2, 1))
        assertThat(jan31.shift(1).end).isEqualTo(LocalDate.of(2027, 2, 28))
        assertThat(Period.of(PeriodKind.DAY, sunday6Dec, SUNDAY).shift(-1).start).isEqualTo(sunday6Dec.minusDays(1))
        assertThat(Period.of(PeriodKind.WEEK, sunday6Dec, SUNDAY).shift(-1).start).isEqualTo(LocalDate.of(2026, 11, 29))
    }

    @Test
    fun `the current period has nothing after it to move to`() {
        assertThat(Period.of(PeriodKind.WEEK, sunday6Dec, SUNDAY).isCurrentOrFuture(sunday6Dec)).isTrue()
        assertThat(Period.of(PeriodKind.WEEK, sunday6Dec, SUNDAY).shift(-1).isCurrentOrFuture(sunday6Dec)).isFalse()
    }
}
