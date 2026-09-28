package me.ivanosh.tabex.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.StringRes
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.ivanosh.tabex.R
import me.ivanosh.tabex.data.TabexCourse
import me.ivanosh.tabex.domain.CourseCalculator
import me.ivanosh.tabex.domain.CourseState
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

private enum class Tab(@StringRes val title: Int, val icon: ImageVector) {
    Today(R.string.tab_today, Icons.Default.Home),
    Course(R.string.tab_course, Icons.Default.DateRange),
    Guide(R.string.tab_guide, Icons.Default.Info),
}

@Composable
fun TabexRoot(course: TabexCourse) {
    val state by course.repository.state.collectAsStateWithLifecycle()
    val current = state
    if (current == null) {
        OnboardingScreen(onStart = course::start)
    } else {
        MainScreen(course, current)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreen(course: TabexCourse, state: CourseState) {
    var tab by rememberSaveable { mutableStateOf(Tab.Today) }
    var showSettings by remember { mutableStateOf(false) }
    val now = rememberNow()
    val snapshot = remember(state, now) { CourseCalculator.snapshot(state, now, deviceTimeZone) }

    RequestNotificationPermission()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(tab.title)) },
                actions = {
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings))
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach {
                    NavigationBarItem(
                        selected = tab == it,
                        onClick = { tab = it },
                        icon = { Icon(it.icon, contentDescription = null) },
                        label = { Text(stringResource(it.title)) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (tab) {
                Tab.Today -> TodayScreen(snapshot, course)
                Tab.Course -> CourseScreen(snapshot)
                Tab.Guide -> GuideScreen()
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            settings = state.settings,
            onUpdate = course::updateSettings,
            onReset = course::reset,
            onDismiss = { showSettings = false },
        )
    }
}

/** Текущее время, обновляется раз в 15 секунд, чтобы таймеры на экране шли. */
@Composable
private fun rememberNow(): Instant {
    val now by produceState(Clock.System.now()) {
        while (true) {
            delay(15_000)
            value = Clock.System.now()
        }
    }
    return now
}

@Composable
private fun RequestNotificationPermission() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
