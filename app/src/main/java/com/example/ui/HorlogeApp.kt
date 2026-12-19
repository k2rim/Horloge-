package com.example.ui

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.HorlogeTab
import com.example.ui.components.HapticAndToneHelper
import com.example.ui.screens.ClockScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StopwatchScreen
import com.example.ui.screens.TimerScreen
import com.example.ui.screens.WorldClockScreen
import com.example.ui.theme.HorlogeThemeExtras

private data class NavDestination(
    val tab: HorlogeTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navDestinations = listOf(
    NavDestination(
        tab = HorlogeTab.CLOCK,
        labelRes = R.string.nav_clock,
        selectedIcon = Icons.Rounded.Schedule,
        unselectedIcon = Icons.Outlined.Schedule,
        testTag = "nav_tab_clock"
    ),
    NavDestination(
        tab = HorlogeTab.WORLD,
        labelRes = R.string.nav_world,
        selectedIcon = Icons.Rounded.Public,
        unselectedIcon = Icons.Outlined.Public,
        testTag = "nav_tab_world"
    ),
    NavDestination(
        tab = HorlogeTab.STOPWATCH,
        labelRes = R.string.nav_stopwatch,
        selectedIcon = Icons.Rounded.Timer,
        unselectedIcon = Icons.Outlined.Timer,
        testTag = "nav_tab_stopwatch"
    ),
    NavDestination(
        tab = HorlogeTab.TIMER,
        labelRes = R.string.nav_timer,
        selectedIcon = Icons.Rounded.HourglassBottom,
        unselectedIcon = Icons.Outlined.HourglassBottom,
        testTag = "nav_tab_timer"
    )
)

@Composable
fun HorlogeApp(
    viewModel: HorlogeViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val savedCities by viewModel.savedCities.collectAsStateWithLifecycle()
    val stopwatchState by viewModel.stopwatchState.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(HorlogeTab.CLOCK) }
    var showSettings by rememberSaveable { mutableStateOf(false) }

    // Keep screen awake toggle
    DisposableEffect(settings.keepScreenAwake) {
        val window = (context as? Activity)?.window
        if (settings.keepScreenAwake) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Immediate real-time sync whenever returning to foreground
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.syncClockNow()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Alert user with chime + haptic when timer finishes
    LaunchedEffect(Unit) {
        viewModel.timerFinishedEvents.collect {
            HapticAndToneHelper.playTimerFinishedAlert(context, settings.hapticFeedback)
        }
    }

    val colorScheme = MaterialTheme.colorScheme
    val extra = HorlogeThemeExtras.colors

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail && !showSettings) {
                    NavigationBar(
                        containerColor = colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (currentTab != dest.tab) {
                                        HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                                        currentTab = dest.tab
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(text = stringResource(dest.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = colorScheme.primary,
                                    selectedTextColor = colorScheme.primary,
                                    indicatorColor = colorScheme.primaryContainer,
                                    unselectedIconColor = extra.mutedText,
                                    unselectedTextColor = extra.mutedText
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !showSettings) {
                    NavigationRail(
                        containerColor = colorScheme.surface,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (currentTab != dest.tab) {
                                        HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                                        currentTab = dest.tab
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(text = stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = colorScheme.primary,
                                    selectedTextColor = colorScheme.primary,
                                    indicatorColor = colorScheme.primaryContainer,
                                    unselectedIconColor = extra.mutedText,
                                    unselectedTextColor = extra.mutedText
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    AnimatedContent(
                        targetState = if (showSettings) "settings" else currentTab.name,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                        label = "screen_transition"
                    ) { route ->
                        when (route) {
                            "settings" -> SettingsScreen(
                                nowMillis = nowMillis,
                                settings = settings,
                                onBack = { showSettings = false },
                                onSet24Hour = viewModel::set24HourFormat,
                                onSetShowSeconds = viewModel::setShowSeconds,
                                onSetSweepSecondHand = viewModel::setSweepSecondHand,
                                onSetDisplayMode = viewModel::setDisplayMode,
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetKeepScreenAwake = viewModel::setKeepScreenAwake,
                                onSetHapticFeedback = viewModel::setHapticFeedback
                            )
                            HorlogeTab.CLOCK.name -> ClockScreen(
                                nowMillis = nowMillis,
                                settings = settings,
                                onToggleDisplayMode = viewModel::toggleDisplayMode,
                                onOpenSettings = { showSettings = true }
                            )
                            HorlogeTab.WORLD.name -> WorldClockScreen(
                                nowMillis = nowMillis,
                                settings = settings,
                                savedCities = savedCities,
                                onAddCity = viewModel::addWorldCity,
                                onRemoveCity = viewModel::removeWorldCity
                            )
                            HorlogeTab.STOPWATCH.name -> StopwatchScreen(
                                state = stopwatchState,
                                settings = settings,
                                onToggle = viewModel::toggleStopwatch,
                                onLap = viewModel::recordLap,
                                onReset = viewModel::resetStopwatch
                            )
                            HorlogeTab.TIMER.name -> TimerScreen(
                                state = timerState,
                                settings = settings,
                                onSelectPreset = viewModel::selectTimerPreset,
                                onAdjustDuration = viewModel::adjustConfiguredTimer,
                                onStartOrPause = viewModel::startOrPauseTimer,
                                onAddOneMinute = viewModel::addOneMinuteToTimer,
                                onReset = viewModel::resetTimer,
                                onDismissFinished = viewModel::dismissFinishedTimer
                            )
                        }
                    }
                }
            }
        }
    }
}
