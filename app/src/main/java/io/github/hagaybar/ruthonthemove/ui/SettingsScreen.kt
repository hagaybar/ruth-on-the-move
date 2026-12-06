package io.github.hagaybar.ruthonthemove.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.hagaybar.ruthonthemove.BuildConfig
import io.github.hagaybar.ruthonthemove.R
import io.github.hagaybar.ruthonthemove.data.Settings
import io.github.hagaybar.ruthonthemove.domain.HeatPalette
import io.github.hagaybar.ruthonthemove.ui.components.HeatRing
import kotlin.math.roundToLong

class SettingsActions(
    val back: () -> Unit = {},
    val setGoal: (Long) -> Unit = {},
    val setPalette: (String) -> Unit = {},
    val setCustomColors: (Int, Int) -> Unit = { _, _ -> },
    val openHealthConnect: () -> Unit = {},
    val openPrivacy: () -> Unit = {},
)

/** Colours offered for "My colours". */
private val SWATCHES = listOf(
    0xFF1A237E, 0xFF3D5AFE, 0xFF00B0FF, 0xFF00BFA5, 0xFF00C853, 0xFF76FF03,
    0xFFFFD600, 0xFFFF9100, 0xFFFF1744, 0xFFD81B60, 0xFF8E24AA, 0xFF6D4C41,
).map { it.toInt() }

private const val GOAL_MIN = 1_000f
private const val GOAL_MAX = 25_000f
private const val GOAL_STEP = 500f

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(settings: Settings, actions: SettingsActions, animate: Boolean = true) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = actions.back) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            // Daily goal: the slider moves locally and saves when let go, so dragging is smooth.
            Section(stringResource(R.string.settings_goal))
            var goal by remember(settings.goal) { mutableFloatStateOf(settings.goal.toFloat()) }
            Text(
                stringResource(R.string.settings_goal_value, Format.steps(goal.roundToLong())),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Slider(
                value = goal,
                onValueChange = { goal = (it / GOAL_STEP).roundToLong() * GOAL_STEP },
                onValueChangeFinished = { actions.setGoal(goal.roundToLong()) },
                valueRange = GOAL_MIN..GOAL_MAX,
                steps = ((GOAL_MAX - GOAL_MIN) / GOAL_STEP).toInt() - 1,
            )

            Spacer(Modifier.height(16.dp))
            Section(stringResource(R.string.settings_colors))
            Text(
                stringResource(R.string.settings_colors_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))

            val names = mapOf(
                HeatPalette.RAINBOW.id to R.string.palette_rainbow,
                HeatPalette.SUNSET.id to R.string.palette_sunset,
                HeatPalette.OCEAN.id to R.string.palette_ocean,
                HeatPalette.BERRY.id to R.string.palette_berry,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HeatPalette.PRESETS.forEach { p ->
                    PaletteChip(stringResource(names.getValue(p.id)), p, settings.paletteId == p.id) { actions.setPalette(p.id) }
                }
                PaletteChip(
                    stringResource(R.string.palette_custom),
                    HeatPalette.custom(settings.customStart, settings.customEnd),
                    settings.paletteId == HeatPalette.CUSTOM_ID,
                ) { actions.setPalette(HeatPalette.CUSTOM_ID) }
            }

            if (settings.paletteId == HeatPalette.CUSTOM_ID) {
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.custom_start), style = MaterialTheme.typography.labelLarge)
                Swatches(settings.customStart) { actions.setCustomColors(it, settings.customEnd) }
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.custom_end), style = MaterialTheme.typography.labelLarge)
                Swatches(settings.customEnd) { actions.setCustomColors(settings.customStart, it) }
            }

            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.settings_preview), style = MaterialTheme.typography.labelLarge)
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf(0.15f, 0.55f, 1f).forEach { heat ->
                    HeatRing(heat, settings.palette, Modifier.width(96.dp), animate = animate) {
                        Text("${(heat * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Link(stringResource(R.string.settings_permissions), actions.openHealthConnect)
            Link(stringResource(R.string.settings_privacy), actions.openPrivacy)
            Text(
                stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }
    }
}

@Composable
private fun Section(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
    )
}

@Composable
private fun PaletteChip(label: String, palette: HeatPalette, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Box(
            Modifier
                .size(width = 96.dp, height = 40.dp)
                .background(Brush.horizontalGradient(palette.stops.map(::Color)), shape)
                .then(if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, shape) else Modifier),
        )
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Swatches(selected: Int, onPick: (Int) -> Unit) {
    FlowRow(
        Modifier.padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SWATCHES.forEach { c ->
            Box(
                Modifier
                    .size(36.dp)
                    .background(Color(c), CircleShape)
                    // A 0.dp border is a hairline in Compose, not "none", so it is added only when selected.
                    .then(if (c == selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                    .clickable { onPick(c) },
            )
        }
    }
}

@Composable
private fun Link(label: String, onClick: () -> Unit) {
    Text(
        label,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
    )
}
