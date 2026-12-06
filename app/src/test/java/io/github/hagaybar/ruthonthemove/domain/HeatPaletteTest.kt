package io.github.hagaybar.ruthonthemove.domain

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

class HeatPaletteTest {
    private val blue = 0xFF0000FF.toInt()
    private val red = 0xFFFF0000.toInt()
    private val two = HeatPalette("t", listOf(blue, red))

    @Test
    fun `nothing walked is the coolest colour and the goal is the hottest`() {
        assertThat(two.colorAt(0f)).isEqualTo(blue)
        assertThat(two.colorAt(1f)).isEqualTo(red)
    }

    @Test
    fun `beyond the goal stays hottest, below zero and NaN stay coolest`() {
        assertThat(two.colorAt(2.5f)).isEqualTo(red)
        assertThat(two.colorAt(-1f)).isEqualTo(blue)
        assertThat(two.colorAt(Float.NaN)).isEqualTo(blue)
    }

    @Test
    fun `halfway blends the two`() {
        assertThat(two.colorAt(0.5f)).isEqualTo(0xFF800080.toInt())
    }

    @Test
    fun `a many-stop palette passes through each stop`() {
        val p = HeatPalette.RAINBOW
        val n = p.stops.size - 1
        p.stops.forEachIndexed { i, c -> assertThat(p.colorAt(i / n.toFloat())).isEqualTo(c) }
    }

    @Test
    fun `colours stay opaque all the way along`() {
        HeatPalette.PRESETS.forEach { p ->
            (0..100).forEach { assertThat(p.colorAt(it / 100f) ushr 24).isEqualTo(0xFF) }
        }
    }

    @Test
    fun `a stored choice resolves back to its palette, unknown ids to Rainbow`() {
        assertThat(HeatPalette.resolve("ocean", 0, 0)).isEqualTo(HeatPalette.OCEAN)
        assertThat(HeatPalette.resolve("gone", 0, 0)).isEqualTo(HeatPalette.RAINBOW)
        assertThat(HeatPalette.resolve(HeatPalette.CUSTOM_ID, blue, red).stops).containsExactly(blue, red).inOrder()
    }

    @Test
    fun `text colours are darkened until they read on white, dark ones left alone`() {
        val navy = 0xFF1A237E.toInt()
        assertThat(HeatPalette.readableOnLight(navy)).isEqualTo(navy)
        val lime = 0xFF76FF03.toInt()
        val fixed = HeatPalette.readableOnLight(lime)
        assertThat(fixed).isNotEqualTo(lime)
        // Still recognisably green: green channel dominant.
        assertThat((fixed shr 8) and 0xFF).isGreaterThan((fixed shr 16) and 0xFF)
        assertThat(fixed ushr 24).isEqualTo(0xFF)
    }
}
