package io.github.hagaybar.ruthonthemove.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.hagaybar.ruthonthemove.domain.HeatPalette
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

data class Settings(
    val goal: Long = DEFAULT_GOAL,
    val paletteId: String = HeatPalette.RAINBOW.id,
    val customStart: Int = DEFAULT_CUSTOM_START,
    val customEnd: Int = DEFAULT_CUSTOM_END,
    val lastCelebrated: LocalDate? = null,
) {
    val palette: HeatPalette get() = HeatPalette.resolve(paletteId, customStart, customEnd)

    companion object {
        const val DEFAULT_GOAL = 8_000L
        const val DEFAULT_CUSTOM_START = 0xFF00B0FF.toInt()
        const val DEFAULT_CUSTOM_END = 0xFFFF1744.toInt()
    }
}

private val Context.dataStore by preferencesDataStore(name = "settings")

/** Her choices, kept on the phone. Nothing here leaves the device. */
class SettingsStore(private val context: Context) {

    val settings: Flow<Settings> = context.dataStore.data.map { p ->
        Settings(
            goal = p[GOAL] ?: Settings.DEFAULT_GOAL,
            paletteId = p[PALETTE] ?: HeatPalette.RAINBOW.id,
            customStart = p[CUSTOM_START] ?: Settings.DEFAULT_CUSTOM_START,
            customEnd = p[CUSTOM_END] ?: Settings.DEFAULT_CUSTOM_END,
            lastCelebrated = p[LAST_CELEBRATED]?.let(LocalDate::ofEpochDay),
        )
    }

    suspend fun setGoal(goal: Long) = context.dataStore.edit { it[GOAL] = goal }
    suspend fun setPalette(id: String) = context.dataStore.edit { it[PALETTE] = id }
    suspend fun setCustomColors(start: Int, end: Int) = context.dataStore.edit {
        it[CUSTOM_START] = start
        it[CUSTOM_END] = end
        it[PALETTE] = HeatPalette.CUSTOM_ID
    }
    suspend fun markCelebrated(day: LocalDate) = context.dataStore.edit { it[LAST_CELEBRATED] = day.toEpochDay() }

    private companion object {
        val GOAL = longPreferencesKey("goal")
        val PALETTE = stringPreferencesKey("palette")
        val CUSTOM_START = intPreferencesKey("custom_start")
        val CUSTOM_END = intPreferencesKey("custom_end")
        val LAST_CELEBRATED = longPreferencesKey("last_celebrated")
    }
}
