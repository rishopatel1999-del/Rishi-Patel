package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.MainTab
import com.example.model.WatchDestination
import com.example.ui.screens.AppsHubScreen
import com.example.ui.screens.FitnessSuiteScreen
import com.example.ui.screens.FlowBreathingScreen
import com.example.ui.screens.MomentTimeGameScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.StopwatchTimerScreen
import com.example.ui.screens.WatchCalculatorScreen
import com.example.ui.screens.WatchHomeScreen
import com.example.ui.screens.WatchStudioScreen
import com.example.ui.screens.WatchTorchScreen
import com.example.ui.theme.CyanMuted
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SyskaMomentTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.WatchCaseDark
import com.example.viewmodel.WatchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SyskaMomentTheme {
                SyskaMomentApp()
            }
        }
    }
}

@Composable
fun SyskaMomentApp(
    viewModel: WatchViewModel = viewModel()
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val config by viewModel.watchFaceConfig.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val now by viewModel.currentDateTime.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedNotificationCategory.collectAsStateWithLifecycle()
    val listenerEnabled by viewModel.notificationAccessEnabled.collectAsStateWithLifecycle()
    val workoutState by viewModel.workoutState.collectAsStateWithLifecycle()
    val watchApps by viewModel.watchApps.collectAsStateWithLifecycle()
    val gameHighScore by viewModel.momentGameHighScore.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSensorsAndPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusBanner()
    }

    val (mainTimeText, timeSuffixText) = viewModel.formattedWatchTime(config, now)
    val dateText = viewModel.formattedDate(config, now)
    val unreadNotifCount = notifications.count { !it.isRead }
    val pinnedApps = watchApps.filter { it.isPinnedToWatch }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianVoid,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail && destination == WatchDestination.Main) {
                    NavigationBar(containerColor = WatchCaseDark) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            val (filledIcon, outlinedIcon) = tabIcons(tab)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    if (tab == MainTab.ALERTS && unreadNotifCount > 0) {
                                        BadgedBox(badge = { Badge { Text("$unreadNotifCount") } }) {
                                            Icon(
                                                imageVector = if (selected) filledIcon else outlinedIcon,
                                                contentDescription = tab.title
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) filledIcon else outlinedIcon,
                                            contentDescription = tab.title
                                        )
                                    }
                                },
                                label = { Text(tab.title) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CyanPulse,
                                    selectedTextColor = CyanPulse,
                                    indicatorColor = CyanMuted,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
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
                if (useNavigationRail && destination == WatchDestination.Main) {
                    NavigationRail(containerColor = WatchCaseDark) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            val (filledIcon, outlinedIcon) = tabIcons(tab)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) filledIcon else outlinedIcon,
                                        contentDescription = tab.title
                                    )
                                },
                                label = { Text(tab.title, color = if (selected) CyanPulse else TextPrimary) }
                            )
                        }
                    }
                }

                Crossfade(
                    targetState = destination,
                    label = "root_destination",
                    modifier = Modifier.weight(1f)
                ) { dest ->
                    when (dest) {
                        WatchDestination.Main -> {
                            when (selectedTab) {
                                MainTab.WATCH -> WatchHomeScreen(
                                    config = config,
                                    telemetry = telemetry,
                                    mainTimeText = mainTimeText,
                                    timeSuffixText = timeSuffixText,
                                    dateText = dateText,
                                    now = now,
                                    pinnedApps = pinnedApps,
                                    notifications = notifications,
                                    onOpenTab = viewModel::selectTab,
                                    onOpenApp = viewModel::openWatchApp,
                                    onCrownTap = {
                                        viewModel.triggerHaptic(22L)
                                        viewModel.selectTab(MainTab.APPS)
                                    }
                                )

                                MainTab.STUDIO -> WatchStudioScreen(
                                    config = config,
                                    telemetry = telemetry,
                                    mainTimeText = mainTimeText,
                                    timeSuffixText = timeSuffixText,
                                    dateText = dateText,
                                    now = now,
                                    viewModel = viewModel
                                )

                                MainTab.FITNESS -> FitnessSuiteScreen(
                                    telemetry = telemetry,
                                    workoutState = workoutState,
                                    viewModel = viewModel
                                )

                                MainTab.APPS -> AppsHubScreen(
                                    apps = watchApps,
                                    highScore = gameHighScore,
                                    viewModel = viewModel
                                )

                                MainTab.ALERTS -> NotificationsScreen(
                                    notifications = notifications,
                                    selectedCategory = selectedCategory,
                                    listenerEnabled = listenerEnabled,
                                    viewModel = viewModel
                                )
                            }
                        }

                        WatchDestination.MomentTimeGame -> MomentTimeGameScreen(
                            highScore = gameHighScore,
                            onSubmitScore = viewModel::submitMomentGameScore,
                            onHaptic = viewModel::triggerHaptic,
                            onBack = viewModel::navigateBackToMain
                        )

                        WatchDestination.FlowBreathingSession -> FlowBreathingScreen(
                            onCompleteSession = viewModel::completeFlowSession,
                            onHapticTick = { viewModel.triggerHaptic(24L) },
                            onBack = viewModel::navigateBackToMain
                        )

                        WatchDestination.StopwatchTimer -> StopwatchTimerScreen(
                            onBack = viewModel::navigateBackToMain
                        )

                        WatchDestination.WatchTorch -> WatchTorchScreen(
                            onBack = viewModel::navigateBackToMain
                        )

                        WatchDestination.WatchCalculator -> WatchCalculatorScreen(
                            onBack = viewModel::navigateBackToMain
                        )
                    }
                }
            }
        }
    }
}

private fun tabIcons(tab: MainTab) = when (tab) {
    MainTab.WATCH -> Icons.Filled.Watch to Icons.Outlined.Watch
    MainTab.STUDIO -> Icons.Filled.Palette to Icons.Outlined.Palette
    MainTab.FITNESS -> Icons.Filled.FitnessCenter to Icons.Outlined.FitnessCenter
    MainTab.APPS -> Icons.Filled.Apps to Icons.Outlined.Apps
    MainTab.ALERTS -> Icons.Filled.Notifications to Icons.Outlined.Notifications
}
