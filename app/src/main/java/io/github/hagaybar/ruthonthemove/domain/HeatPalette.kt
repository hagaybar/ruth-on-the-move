package io.github.hagaybar.ruthonthemove.domain

/**
 * The colour scale the step circle moves along as the day "heats up".
 *
 * Colours are plain ARGB ints so this stays testable without Android. [colorAt] takes the share of
 * the goal reached: 0 is the first (coolest) stop, 1 — goal reached — is the last (hottest), and
 * anything beyond the goal stays at the hottest colour.
 */
data class HeatPalette(val id: String, val stops: List<Int>) {
    init {
        require(stops.size >= 2) { "a palette needs at least two colours" }
    }

    fun colorAt(fraction: Float): Int {
        val f = if (fraction.isNaN()) 0f else fraction.coerceIn(0f, 1f)
        val scaled = f * (stops.size - 1)
        val i = scaled.toInt().coerceAtMost(stops.size - 2)
        return lerp(stops[i], stops[i + 1], scaled - i)
    }

    companion object {
        val RAINBOW = HeatPalette(
            "rainbow",
            listOf(0xFF3D5AFE, 0xFF00B0FF, 0xFF00C853, 0xFFFFD600, 0xFFFF9100, 0xFFFF1744).map { it.toInt() },
        )
        val SUNSET = HeatPalette(
            "sunset",
            listOf(0xFF6A1B9A, 0xFFC2185B, 0xFFFF5252, 0xFFFF9100, 0xFFFFC400).map { it.toInt() },
        )
        val OCEAN = HeatPalette(
            "ocean",
            listOf(0xFF1A237E, 0xFF1565C0, 0xFF00ACC1, 0xFF1DE9B6, 0xFF76FF03).map { it.toInt() },
        )
        val BERRY = HeatPalette(
            "berry",
            listOf(0xFF4527A0, 0xFF8E24AA, 0xFFD81B60, 0xFFFF4081).map { it.toInt() },
        )

        val PRESETS = listOf(RAINBOW, SUNSET, OCEAN, BERRY)

        const val CUSTOM_ID = "custom"

        fun custom(start: Int, end: Int) = HeatPalette(CUSTOM_ID, listOf(start, end))

        /** A stored choice back to a palette; an unknown id (say, a removed preset) is Rainbow. */
        fun resolve(id: String, customStart: Int, customEnd: Int): HeatPalette =
            if (id == CUSTOM_ID) custom(customStart, customEnd) else PRESETS.firstOrNull { it.id == id } ?: RAINBOW

        /**
         * [color] if it reads well as text on a light background, otherwise a darker shade of it.
         * The hot ends of some palettes (lime, yellow) are bright enough to vanish on white.
         */
        fun readableOnLight(color: Int): Int {
            fun lin(c: Int): Double = (c / 255.0).let { if (it <= 0.03928) it / 12.92 else Math.pow((it + 0.055) / 1.055, 2.4) }
            val l = 0.2126 * lin((color shr 16) and 0xFF) + 0.7152 * lin((color shr 8) and 0xFF) + 0.0722 * lin(color and 0xFF)
            // Contrast against white of at least ~3:1 (large text) means luminance <= ~0.30.
            var c = color
            var lum = l
            while (lum > 0.30) {
                c = lerp(c, 0xFF000000.toInt(), 0.12f)
                lum = 0.2126 * lin((c shr 16) and 0xFF) + 0.7152 * lin((c shr 8) and 0xFF) + 0.0722 * lin(c and 0xFF)
            }
            return c
        }

        /** Channel-by-channel blend of two ARGB colours. */
        fun lerp(from: Int, to: Int, t: Float): Int {
            fun ch(c: Int, shift: Int) = (c ushr shift) and 0xFF
            fun mix(shift: Int) = (ch(from, shift) + (ch(to, shift) - ch(from, shift)) * t).let { Math.round(it) }
            return (mix(24) shl 24) or (mix(16) shl 16) or (mix(8) shl 8) or mix(0)
        }
    }
}
