package io.github.hagaybar.ruthonthemove.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.hagaybar.ruthonthemove.data.Access
import io.github.hagaybar.ruthonthemove.data.Settings
import io.github.hagaybar.ruthonthemove.data.SettingsStore
import io.github.hagaybar.ruthonthemove.data.StepsRepository
import io.github.hagaybar.ruthonthemove.domain.Celebration
import io.github.hagaybar.ruthonthemove.domain.DaySteps
import io.github.hagaybar.ruthonthemove.domain.Period
import io.github.hagaybar.ruthonthemove.domain.PeriodKind
import io.github.hagaybar.ruthonthemove.domain.Summary
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale

/** Everything a screen needs, and nothing it must work out itself. */
data class StepsUiState(
    /** null while the first check is running. */
    val access: Access? = null,
    val period: Period,
    val today: LocalDate,
    /** Daily totals inside [period]; missing days had no data. */
    val days: List<DaySteps> = emptyList(),
    /** Steps per hour, for a DAY period. */
    val hours: List<Long> = List(24) { 0L },
    val settings: Settings = Settings(),
    /** Nothing at all recorded in the last two weeks: probably no app is writing steps. */
    val noRecentData: Boolean = false,
    /** Today's total, whichever period is on screen; the celebration quotes it. */
    val todaySteps: Long = 0L,
    val loading: Boolean = false,
    val celebrate: Boolean = false,
) {
    val summary: Summary get() = Summary.of(period, days, settings.goal, today)
    fun stepsOn(date: LocalDate): Long = days.firstOrNull { it.date == date }?.steps ?: 0L
}

class StepsViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = StepsRepository(app)
    private val store = SettingsStore(app)

    private val weekStart: DayOfWeek get() = WeekFields.of(Locale.getDefault()).firstDayOfWeek

    private val _state = MutableStateFlow(
        LocalDate.now().let { StepsUiState(period = Period.of(PeriodKind.DAY, it, weekStart), today = it) },
    )
    val state: StateFlow<StepsUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            store.settings.collect { settings -> _state.update { it.copy(settings = settings) } }
        }
    }

    /** Called whenever the app comes to the front, and by the refresh button. */
    fun refresh() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(loading = true) }
            val today = LocalDate.now()
            val access = repository.access()
            if (access != Access.READY) {
                _state.update { it.copy(access = access, today = today, loading = false) }
                return@launch
            }

            val recent = repository.daily(today.minusDays(13), today)
            val todaySteps = recent.firstOrNull { it.date == today }?.steps ?: 0L
            val period = _state.value.period
            val days = repository.daily(period.start, period.end)
            val hours = if (period.kind == PeriodKind.DAY) repository.hourly(period.start) else List(24) { 0L }

            val settings = store.settings.first()
            val celebrate = Celebration.shouldCelebrate(today, todaySteps, settings.goal, settings.lastCelebrated)
            if (celebrate) store.markCelebrated(today)

            _state.update {
                it.copy(
                    access = access,
                    today = today,
                    days = days,
                    hours = hours,
                    noRecentData = recent.all { d -> d.steps == 0L },
                    todaySteps = todaySteps,
                    loading = false,
                    celebrate = it.celebrate || celebrate,
                )
            }
        }
    }

    fun select(kind: PeriodKind) {
        val s = _state.value
        if (s.period.kind == kind) return
        // Keep looking at the same time: switching from a past day to Week shows that day's week.
        val anchor = if (s.period.contains(s.today)) s.today else s.period.start
        _state.update { it.copy(period = Period.of(kind, anchor, weekStart), days = emptyList()) }
        refresh()
    }

    fun shift(by: Long) {
        val s = _state.value
        if (by > 0 && s.period.isCurrentOrFuture(s.today)) return
        _state.update { it.copy(period = s.period.shift(by), days = emptyList()) }
        refresh()
    }

    fun goToToday() {
        val s = _state.value
        _state.update { it.copy(period = Period.of(s.period.kind, LocalDate.now(), weekStart), days = emptyList()) }
        refresh()
    }

    fun celebrationShown() = _state.update { it.copy(celebrate = false) }

    suspend fun permissionsToRequest(): Set<String> = repository.permissionsToRequest()

    fun setGoal(goal: Long) = viewModelScope.launch { store.setGoal(goal) }
    fun setPalette(id: String) = viewModelScope.launch { store.setPalette(id) }
    fun setCustomColors(start: Int, end: Int) = viewModelScope.launch { store.setCustomColors(start, end) }
}
