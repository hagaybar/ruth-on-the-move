package io.github.hagaybar.ruthonthemove.screens

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.hagaybar.ruthonthemove.data.Access
import io.github.hagaybar.ruthonthemove.data.Settings
import io.github.hagaybar.ruthonthemove.domain.DaySteps
import io.github.hagaybar.ruthonthemove.domain.HeatPalette
import io.github.hagaybar.ruthonthemove.domain.Period
import io.github.hagaybar.ruthonthemove.domain.PeriodKind
import io.github.hagaybar.ruthonthemove.share.ShareCard
import io.github.hagaybar.ruthonthemove.share.ShareCardRenderer
import io.github.hagaybar.ruthonthemove.ui.HomeActions
import io.github.hagaybar.ruthonthemove.ui.HomeScreen
import io.github.hagaybar.ruthonthemove.ui.SettingsActions
import io.github.hagaybar.ruthonthemove.ui.SettingsScreen
import io.github.hagaybar.ruthonthemove.ui.StepsUiState
import io.github.hagaybar.ruthonthemove.ui.theme.RuthTheme
import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Assume.assumeFalse
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runners.model.Statement
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.Locale

/**
 * Renders the real screens and share images to PNG files (build/screenshots), with made-up step
 * data, so they can be looked at without a phone. Runs on the JVM with Robolectric's native
 * graphics. Each test also checks the image is not blank.
 *
 * Robolectric's native graphics have no build for Linux on ARM (the development box), so there
 * these tests skip; CI runs on x86 and fails if anything is skipped, so they always run there.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h860dp-xhdpi")
class Screenshots {
    val compose = createAndroidComposeRule<ComponentActivity>()

    /**
     * Skips on Linux/ARM BEFORE the compose rule starts an activity (which is where native
     * graphics are first needed), hence a rule outside it rather than @Before.
     */
    private val needsNativeGraphics = TestRule { base, _ ->
        object : Statement() {
            override fun evaluate() {
                val arm = System.getProperty("os.arch").orEmpty().let { it == "aarch64" || it == "arm64" }
                assumeFalse("no native graphics for Linux on ARM", arm && System.getProperty("os.name").orEmpty().contains("Linux"))
                base.evaluate()
            }
        }
    }

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(needsNativeGraphics).around(compose)

    private val defaultLocale = Locale.getDefault()

    @After
    fun restoreLocale() = Locale.setDefault(defaultLocale)

    private val today = LocalDate.of(2026, 12, 6) // a Sunday

    private fun hebrew() {
        Locale.setDefault(Locale("iw", "IL"))
        RuntimeEnvironment.setQualifiers("+iw-rIL-ldrtl")
    }

    private fun weekStart() = if (Locale.getDefault().language in setOf("iw", "he")) DayOfWeek.SUNDAY else DayOfWeek.MONDAY

    /** A plausible walking pattern, the same every run. */
    private fun dayValue(date: LocalDate): Long {
        val n = date.toEpochDay()
        return 3_000L + ((n * 7919L) % 9_000L) + if (n % 5 == 0L) 2_500L else 0L
    }

    /** 5,710 steps by evening: on the way to the 8,000 goal, not there. */
    private val hours: List<Long> = listOf(
        0, 0, 0, 0, 0, 0, 80, 410, 720, 260, 230, 560,
        940, 430, 170, 150, 510, 690, 380, 130, 50, 0, 0, 0,
    ).map { it.toLong() }

    private fun state(kind: PeriodKind, settings: Settings = Settings(), todaySteps: Long? = null): StepsUiState {
        val period = Period.of(kind, today, weekStart())
        val days = period.days.filter { !it.isAfter(today) }.map {
            DaySteps(it, if (it == today) todaySteps ?: hours.sum() else dayValue(it))
        }
        return StepsUiState(
            access = Access.READY,
            period = period,
            today = today,
            days = days,
            hours = if (kind == PeriodKind.DAY) hours else List(24) { 0L },
            settings = settings,
            todaySteps = todaySteps ?: hours.sum(),
        )
    }

    private fun save(name: String, bitmap: Bitmap) {
        // A blank render is the usual failure: check there is more than one colour in it.
        val sample = (0 until 40).map { bitmap.getPixel(bitmap.width * (it % 8 + 1) / 10, bitmap.height * (it / 8 + 1) / 7) }
        assertThat(sample.toSet().size).isGreaterThan(1)
        val dir = File(System.getProperty("screenshots.dir") ?: "build/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun screen(name: String, content: @androidx.compose.runtime.Composable () -> Unit) {
        compose.setContent { RuthTheme(dynamic = false) { content() } }
        compose.waitForIdle()
        // captureToImage() waits for a redraw that Robolectric's paused clock never delivers, so the
        // window is drawn straight into a bitmap instead.
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(android.graphics.Canvas(bitmap))
        save(name, bitmap)
    }

    private fun card(name: String, state: StepsUiState) =
        save(name, ShareCardRenderer.render(ShareCard.from(ApplicationProvider.getApplicationContext(), state)))

    // ---- Main screen ----

    @Test fun home_day() = screen("home_day_en") { HomeScreen(state(PeriodKind.DAY), HomeActions(), animate = false) }

    @Test fun home_day_goal() = screen("home_day_goal_en") {
        HomeScreen(state(PeriodKind.DAY, todaySteps = 10_250), HomeActions(), animate = false)
    }

    @Test fun home_week() = screen("home_week_en") { HomeScreen(state(PeriodKind.WEEK), HomeActions(), animate = false) }

    @Test fun home_month() = screen("home_month_en") { HomeScreen(state(PeriodKind.MONTH), HomeActions(), animate = false) }

    @Test fun home_day_hebrew() {
        hebrew()
        screen("home_day_he") { HomeScreen(state(PeriodKind.DAY), HomeActions(), animate = false) }
    }

    @Test fun home_month_hebrew() {
        hebrew()
        screen("home_month_he") {
            HomeScreen(state(PeriodKind.MONTH, Settings(paletteId = HeatPalette.SUNSET.id)), HomeActions(), animate = false)
        }
    }

    @Test fun permission() = screen("permission_en") {
        HomeScreen(state(PeriodKind.DAY).copy(access = Access.NEEDS_PERMISSION), HomeActions(), animate = false)
    }

    @Test fun no_data() = screen("no_data_en") {
        HomeScreen(state(PeriodKind.DAY, todaySteps = 0).copy(hours = List(24) { 0L }, noRecentData = true), HomeActions(), animate = false)
    }

    @Test fun settings() = screen("settings_en") {
        SettingsScreen(Settings(paletteId = HeatPalette.CUSTOM_ID), SettingsActions(), animate = false)
    }

    @Test fun settings_hebrew() {
        hebrew()
        screen("settings_he") { SettingsScreen(Settings(), SettingsActions(), animate = false) }
    }

    // ---- Share images ----

    @Test fun share_day() = card("share_day_en", state(PeriodKind.DAY))

    @Test fun share_day_goal() = card("share_day_goal_en", state(PeriodKind.DAY, todaySteps = 10_250))

    @Test fun share_week() = card("share_week_en", state(PeriodKind.WEEK))

    @Test fun share_month() = card("share_month_en", state(PeriodKind.MONTH, Settings(paletteId = HeatPalette.OCEAN.id)))

    @Test fun share_week_hebrew() {
        hebrew()
        card("share_week_he", state(PeriodKind.WEEK))
    }

    @Test fun share_day_goal_hebrew() {
        hebrew()
        card("share_day_goal_he", state(PeriodKind.DAY, todaySteps = 10_250))
    }
}
