package io.github.hagaybar.ruthonthemove.domain

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import java.time.LocalDate

class CelebrationTest {
    private val today = LocalDate.of(2026, 12, 6)

    @Test
    fun `celebrates the first time the goal is seen reached today`() {
        assertThat(Celebration.shouldCelebrate(today, 8_000, 8_000, null)).isTrue()
        assertThat(Celebration.shouldCelebrate(today, 9_500, 8_000, today.minusDays(1))).isTrue()
    }

    @Test
    fun `only once a day`() {
        assertThat(Celebration.shouldCelebrate(today, 12_000, 8_000, today)).isFalse()
    }

    @Test
    fun `not before the goal`() {
        assertThat(Celebration.shouldCelebrate(today, 7_999, 8_000, null)).isFalse()
    }

    @Test
    fun `never for a zero goal`() {
        assertThat(Celebration.shouldCelebrate(today, 0, 0, null)).isFalse()
    }
}
