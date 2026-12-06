package io.github.hagaybar.ruthonthemove.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.hagaybar.ruthonthemove.R
import io.github.hagaybar.ruthonthemove.data.Access
import io.github.hagaybar.ruthonthemove.domain.PeriodKind
import io.github.hagaybar.ruthonthemove.ui.components.Confetti
import io.github.hagaybar.ruthonthemove.ui.components.HeatRing
import io.github.hagaybar.ruthonthemove.ui.components.MonthGrid
import io.github.hagaybar.ruthonthemove.ui.components.StepBars
import io.github.hagaybar.ruthonthemove.ui.components.heatColor
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** What the main screen can ask for. */
class HomeActions(
    val select: (PeriodKind) -> Unit = {},
    val shift: (Long) -> Unit = {},
    val today: () -> Unit = {},
    val refresh: () -> Unit = {},
    val share: () -> Unit = {},
    val settings: () -> Unit = {},
    val allow: () -> Unit = {},
    val openHealthConnect: () -> Unit = {},
    val install: () -> Unit = {},
    val celebrationDone: () -> Unit = {},
)

/**
 * The main screen, drawn entirely from [state] so it can be rendered in tests without a phone.
 * [animate] is off in screenshots, where an animation would be caught half-way.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(state: StepsUiState, actions: HomeActions, animate: Boolean = true) {
    Box(Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.app_name), fontWeight = FontWeight.SemiBold) },
                    actions = {
                        if (state.access == Access.READY) {
                            IconButton(onClick = actions.refresh) {
                                Icon(Icons.Filled.Refresh, stringResource(R.string.action_refresh))
                            }
                            IconButton(onClick = actions.share) {
                                Icon(Icons.Filled.Share, stringResource(R.string.action_share))
                            }
                        }
                        IconButton(onClick = actions.settings) {
                            Icon(Icons.Filled.Settings, stringResource(R.string.action_settings))
                        }
                    },
                )
            },
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when (state.access) {
                    null -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                    Access.READY -> PeriodContent(state, actions, animate)
                    Access.NEEDS_PERMISSION -> StatusMessage(
                        title = stringResource(R.string.permission_title),
                        body = stringResource(R.string.permission_body),
                        primary = stringResource(R.string.permission_button) to actions.allow,
                        secondary = stringResource(R.string.permission_settings_button) to actions.openHealthConnect,
                    )
                    Access.NEEDS_INSTALL -> StatusMessage(
                        title = stringResource(R.string.hc_install_title),
                        body = stringResource(R.string.hc_install_body),
                        primary = stringResource(R.string.hc_install_button) to actions.install,
                    )
                    Access.NOT_SUPPORTED -> StatusMessage(
                        title = stringResource(R.string.hc_unsupported_title),
                        body = stringResource(R.string.hc_unsupported_body),
                    )
                }
            }
        }
        if (state.celebrate) {
            Celebration(state, actions.celebrationDone)
        }
    }
}

@Composable
private fun PeriodContent(state: StepsUiState, actions: HomeActions, animate: Boolean) {
    val context = LocalContext.current
    val period = state.period
    val summary = state.summary
    val palette = state.settings.palette
    val goal = state.settings.goal
    val accent = heatColor(palette, summary.heat, lightBackground = MaterialTheme.colorScheme.background.luminance() > 0.5f)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val kinds = PeriodKind.entries
        TabRow(selectedTabIndex = kinds.indexOf(period.kind)) {
            kinds.forEach { kind ->
                Tab(
                    selected = kind == period.kind,
                    onClick = { actions.select(kind) },
                    text = {
                        Text(
                            stringResource(
                                when (kind) {
                                    PeriodKind.DAY -> R.string.tab_day
                                    PeriodKind.WEEK -> R.string.tab_week
                                    PeriodKind.MONTH -> R.string.tab_month
                                },
                            ),
                        )
                    },
                )
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { actions.shift(-1) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.action_previous))
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    Format.periodTitle(context, period, state.today),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
            val atEnd = period.isCurrentOrFuture(state.today)
            IconButton(onClick = { actions.shift(1) }, enabled = !atEnd) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.action_next))
            }
        }
        if (!period.contains(state.today)) {
            TextButton(onClick = actions.today) { Text(stringResource(R.string.action_today)) }
        }

        if (state.noRecentData) {
            Card(
                Modifier.fillMaxWidth().padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.no_data_title), style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.no_data_body), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        HeatRing(
            heat = summary.heat,
            palette = palette,
            animate = animate,
            modifier = Modifier.fillMaxWidth(0.8f).padding(vertical = 8.dp),
        ) {
            Text(
                Format.steps(summary.total),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(stringResource(R.string.steps), style = MaterialTheme.typography.titleMedium, color = accent)
            if (period.kind == PeriodKind.DAY) {
                Text(
                    stringResource(R.string.of_goal, Format.steps(goal)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // The sentence under the circle.
        val headline = when {
            period.kind == PeriodKind.DAY && summary.goalReached -> "✓ " + stringResource(R.string.goal_reached)
            period.kind == PeriodKind.DAY -> stringResource(R.string.percent_of_goal, (summary.heat * 100).roundToInt())
            else -> stringResource(R.string.average_per_day, Format.steps(summary.average))
        }
        Text(
            headline,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (summary.goalReached) accent else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        if (period.kind != PeriodKind.DAY && summary.elapsedDays > 0) {
            Text(
                pluralStringResource(R.plurals.goal_days, summary.elapsedDays, summary.goalDays, summary.elapsedDays),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            summary.best?.let { best ->
                Text(
                    stringResource(R.string.best_day, Format.dayAndMonth(best.date), Format.steps(best.steps)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        ElevatedCard(Modifier.fillMaxWidth().padding(16.dp)) {
            Column(Modifier.padding(16.dp)) {
                when (period.kind) {
                    PeriodKind.DAY -> {
                        Text(stringResource(R.string.steps_per_hour), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(12.dp))
                        var running = 0L
                        val cumulative = state.hours.map { running += it; running.toFloat() / goal.coerceAtLeast(1) }
                        StepBars(
                            values = state.hours,
                            heats = cumulative,
                            palette = palette,
                            labels = List(24) { h -> if (h % 6 == 0) h.toString() else null },
                        )
                    }
                    PeriodKind.WEEK -> {
                        Text(stringResource(R.string.steps_per_day), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(12.dp))
                        val days = period.days
                        StepBars(
                            values = days.map(state::stepsOn),
                            heats = days.map { state.stepsOn(it).toFloat() / goal.coerceAtLeast(1) },
                            palette = palette,
                            labels = days.map(Format::weekdayShort),
                            goalLine = goal,
                        )
                    }
                    PeriodKind.MONTH -> MonthGrid(period, state::stepsOn, goal, palette, state.today)
                }
            }
        }

        if (period.kind == PeriodKind.WEEK) {
            DayList(state)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun DayList(state: StepsUiState) {
    val palette = state.settings.palette
    val goal = state.settings.goal
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Text(stringResource(R.string.day_list_title), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        state.period.days.filter { !it.isAfter(state.today) }.reversed().forEach { day ->
            val steps = state.stepsOn(day)
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(12.dp)
                        .background(
                            if (steps > 0) Color(palette.colorAt(steps.toFloat() / goal.coerceAtLeast(1)))
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                            CircleShape,
                        ),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    "${Format.weekdayShort(day)} · ${Format.dayAndMonth(day)}",
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    Format.steps(steps) + if (steps >= goal) "  ✓" else "",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (steps >= goal) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}

@Composable
private fun StatusMessage(
    title: String,
    body: String,
    primary: Pair<String, () -> Unit>? = null,
    secondary: Pair<String, () -> Unit>? = null,
) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(body, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        primary?.let { (label, onClick) -> Button(onClick = onClick) { Text(label) } }
        secondary?.let { (label, onClick) ->
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onClick) { Text(label) }
        }
    }
}

/** Confetti over everything plus a card saying so; tap anywhere or wait to dismiss. */
@Composable
private fun Celebration(state: StepsUiState, onDone: () -> Unit) {
    val palette = state.settings.palette
    val colors = remember(palette) { (0..8).map { Color(palette.colorAt(it / 8f)) } + Color(0xFFFFD700) }
    var cardVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        cardVisible = true
        delay(3600)
        cardVisible = false
    }
    Box(
        Modifier
            .fillMaxSize()
            .clickable(onClick = onDone),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(visible = cardVisible, enter = scaleIn() + fadeIn(), exit = fadeOut()) {
            ElevatedCard {
                Column(Modifier.padding(horizontal = 32.dp, vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.celebrate_title), style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.celebrate_body, Format.steps(state.todaySteps)),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        Confetti(colors, onFinished = onDone)
    }
}
