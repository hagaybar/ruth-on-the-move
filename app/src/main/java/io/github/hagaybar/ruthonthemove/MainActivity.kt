package io.github.hagaybar.ruthonthemove

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.hagaybar.ruthonthemove.data.StepsRepository
import io.github.hagaybar.ruthonthemove.share.Sharer
import io.github.hagaybar.ruthonthemove.ui.HomeActions
import io.github.hagaybar.ruthonthemove.ui.HomeScreen
import io.github.hagaybar.ruthonthemove.ui.SettingsActions
import io.github.hagaybar.ruthonthemove.ui.SettingsScreen
import io.github.hagaybar.ruthonthemove.ui.StepsViewModel
import io.github.hagaybar.ruthonthemove.ui.theme.RuthTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            RuthTheme {
                RuthApp()
            }
        }
    }
}

@Composable
private fun RuthApp(vm: StepsViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showSettings by rememberSaveable { mutableStateOf(false) }

    // Fresh numbers every time the app comes to the front.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }

    val askHealthConnect = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract(),
    ) { vm.refresh() }

    BackHandler(enabled = showSettings) { showSettings = false }

    if (showSettings) {
        SettingsScreen(
            settings = state.settings,
            actions = SettingsActions(
                back = { showSettings = false },
                setGoal = { vm.setGoal(it) },
                setPalette = { vm.setPalette(it) },
                setCustomColors = { s, e -> vm.setCustomColors(s, e) },
                openHealthConnect = { openHealthConnectSettings(context) },
                openPrivacy = { context.startActivity(Intent(context, PrivacyActivity::class.java)) },
            ),
        )
    } else {
        HomeScreen(
            state = state,
            actions = HomeActions(
                select = vm::select,
                shift = vm::shift,
                today = vm::goToToday,
                refresh = vm::refresh,
                share = {
                    scope.launch {
                        runCatching { Sharer.share(context, state) }.onFailure {
                            Toast.makeText(context, R.string.share_failed, Toast.LENGTH_LONG).show()
                        }
                    }
                },
                settings = { showSettings = true },
                allow = { scope.launch { askHealthConnect.launch(vm.permissionsToRequest()) } },
                openHealthConnect = { openHealthConnectSettings(context) },
                install = { installHealthConnect(context) },
                celebrationDone = vm::celebrationShown,
            ),
        )
    }
}

/**
 * Health Connect's own settings, where access can be granted or withdrawn by hand. Needed because
 * after two refusals Health Connect stops showing the permission dialog altogether.
 */
private fun openHealthConnectSettings(context: Context) {
    val attempts = listOf(
        Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS),
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
    )
    for (intent in attempts) {
        try {
            context.startActivity(intent)
            return
        } catch (_: ActivityNotFoundException) {
            // try the next one
        }
    }
}

/** The Play Store page for Health Connect (Android 9–13, where it is a separate app). */
private fun installHealthConnect(context: Context) {
    val pkg = StepsRepository.HEALTH_CONNECT_PACKAGE
    val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg&url=healthconnect%3A%2F%2Fonboarding"))
        .setPackage("com.android.vending")
    try {
        context.startActivity(market)
    } catch (_: ActivityNotFoundException) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg")))
    }
}
