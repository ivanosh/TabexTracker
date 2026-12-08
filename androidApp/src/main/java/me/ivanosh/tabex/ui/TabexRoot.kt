package me.ivanosh.tabex.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import me.ivanosh.tabex.R
import me.ivanosh.tabex.data.TabexCourse
import me.ivanosh.tabex.domain.CourseCalculator
import me.ivanosh.tabex.domain.CourseState
import me.ivanosh.tabex.domain.Milestone
import me.ivanosh.tabex.update.AppUpdater

private enum class Tab(@StringRes val title: Int, val icon: ImageVector) {
    Today(R.string.tab_today, Icons.Default.Home),
    Course(R.string.tab_course, Icons.Default.DateRange),
    Guide(R.string.tab_guide, Icons.Default.Info)
}

@Composable
fun TabexRoot(course: TabexCourse, updater: AppUpdater?) {
    val state by course.repository.state.collectAsStateWithLifecycle()
    val current = state
    if (current == null) {
        OnboardingScreen(onStart = course::start)
    } else {
        MainScreen(course, current, updater)
    }
    if (updater != null) {
        LaunchedEffect(updater) { updater.checkIfDue() }
        UpdateDialogs(updater)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreen(course: TabexCourse, state: CourseState, updater: AppUpdater?) {
    var tab by rememberSaveable { mutableStateOf(Tab.Today) }
    val tabsState = rememberSaveableStateHolder()
    var showSettings by remember { mutableStateOf(false) }
    val now = rememberNow()
    val snapshot = remember(state, now) { CourseCalculator.snapshot(state, now, deviceTimeZone) }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val cheers = stringArrayResource(R.array.motivation)
    var milestone by remember { mutableStateOf<Milestone?>(null) }
    var showNotificationSetup by remember { mutableStateOf(false) }
    val onTakePill: (Instant?) -> Unit = { at ->
        val reached = if (at == null) course.takePill() else course.takePill(at)
        if (reached != null) {
            milestone = reached
        } else {
            scope.launch {
                snackbar.currentSnackbarData?.dismiss()
                snackbar.showSnackbar(cheers.random())
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(tab.title)) },
                actions = {
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach {
                    NavigationBarItem(
                        selected = tab == it,
                        onClick = { tab = it },
                        icon = { Icon(it.icon, contentDescription = null) },
                        label = { Text(stringResource(it.title)) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            // Состояние вкладок (например, текущий совет на «Сегодня») не сбрасывается при переключении.
            tabsState.SaveableStateProvider(tab.name) {
                when (tab) {
                    Tab.Today -> TodayScreen(
                        snapshot = snapshot,
                        course = course,
                        onTakePill = onTakePill,
                        onOpenNotificationSetup = { showNotificationSetup = true }
                    )
                    Tab.Course -> CourseScreen(snapshot)
                    Tab.Guide -> GuideScreen()
                }
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            settings = state.settings,
            onUpdate = course::updateSettings,
            onOpenNotificationSetup = {
                showSettings = false
                showNotificationSetup = true
            },
            onReset = course::reset,
            updater = updater,
            onDismiss = { showSettings = false }
        )
    }

    milestone?.let { MilestoneDialog(it, onDismiss = { milestone = null }) }

    if (showNotificationSetup) {
        AlertDialog(
            onDismissRequest = { showNotificationSetup = false },
            title = { Text(stringResource(R.string.notif_setup_title)) },
            text = { NotificationSetup(Modifier.verticalScroll(rememberScrollState())) },
            confirmButton = {
                TextButton(onClick = { showNotificationSetup = false }) { Text(stringResource(R.string.close)) }
            }
        )
    }
}

/** Текущее время, обновляется раз в 15 секунд, чтобы таймеры на экране шли. */
@Composable
private fun rememberNow(): Instant {
    var now by remember { mutableStateOf(Clock.System.now()) }
    // После возвращения из фона время должно обновиться сразу, а не через очередной тик.
    LifecycleResumeEffect(Unit) {
        now = Clock.System.now()
        onPauseOrDispose { }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            now = Clock.System.now()
        }
    }
    return now
}
