package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SystemHardwareManager
import com.example.data.WatchPreferencesRepository
import com.example.model.ClockFontStyle
import com.example.model.DateFormatStyle
import com.example.model.DeviceTelemetry
import com.example.model.DialBackgroundPreset
import com.example.model.MainTab
import com.example.model.NotificationCategory
import com.example.model.WatchAppCategory
import com.example.model.WatchAppShortcut
import com.example.model.WatchDestination
import com.example.model.WatchDialShape
import com.example.model.WatchFaceConfig
import com.example.model.WatchNotificationItem
import com.example.service.NotificationFeedBus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ActiveWorkoutState(
    val isRunning: Boolean = false,
    val modeName: String = "Outdoor Run",
    val elapsedSeconds: Int = 0,
    val workoutSteps: Int = 0,
    val workoutCalories: Int = 0,
    val targetRpm: Int = 78
)

class WatchViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val prefsRepo = WatchPreferencesRepository(appContext)
    private val hardwareManager = SystemHardwareManager(appContext)

    private val _selectedTab = MutableStateFlow(MainTab.WATCH)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _destination = MutableStateFlow<WatchDestination>(WatchDestination.Main)
    val destination: StateFlow<WatchDestination> = _destination.asStateFlow()

    private val _currentDateTime = MutableStateFlow(LocalDateTime.now())
    val currentDateTime: StateFlow<LocalDateTime> = _currentDateTime.asStateFlow()

    private val _selectedNotificationCategory = MutableStateFlow(NotificationCategory.ALL)
    val selectedNotificationCategory: StateFlow<NotificationCategory> =
        _selectedNotificationCategory.asStateFlow()

    private val _notificationAccessEnabled = MutableStateFlow(
        NotificationFeedBus.isNotificationListenerEnabled(appContext)
    )
    val notificationAccessEnabled: StateFlow<Boolean> = _notificationAccessEnabled.asStateFlow()

    private val _workoutState = MutableStateFlow(ActiveWorkoutState())
    val workoutState: StateFlow<ActiveWorkoutState> = _workoutState.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    val watchFaceConfig: StateFlow<WatchFaceConfig> = prefsRepo.watchFaceConfig
        .stateIn(viewModelScope, SharingStarted.Eagerly, WatchFaceConfig())

    val momentGameHighScore: StateFlow<Int> = prefsRepo.momentGameHighScore
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private val baseSavedSteps = prefsRepo.savedSteps
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    private val stepGoal = prefsRepo.stepGoal
        .stateIn(viewModelScope, SharingStarted.Eagerly, 8000)
    private val flowMinutes = prefsRepo.flowMinutes
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val telemetry: StateFlow<DeviceTelemetry> = combine(
        hardwareManager.batteryState,
        hardwareManager.sensorSnapshot,
        baseSavedSteps,
        stepGoal,
        flowMinutes
    ) { battery, sensor, savedSteps, goal, flowMins ->
        val totalSteps = savedSteps + sensor.sessionSteps
        val calories = (totalSteps * 0.042f).toInt()
        val km = totalSteps * 0.00076f
        val computedFlow = (68 + (flowMins * 3) + (totalSteps / 500)).coerceIn(60, 100)
        DeviceTelemetry(
            batteryPercent = battery.percent,
            isCharging = battery.isCharging,
            stepsToday = totalSteps,
            stepGoal = goal,
            stepSource = sensor.stepSourceLabel,
            hasHardwareStepSensor = sensor.hasHardwareStepSensor,
            hasHardwareHeartSensor = sensor.hasHardwareHeartSensor,
            heartRateBpm = sensor.heartRateBpm,
            heartRateSource = sensor.heartSourceLabel,
            rpmCadence = sensor.rpmCadence,
            flowScore = computedFlow,
            flowMinutesToday = flowMins,
            activeCalories = calories,
            distanceKm = km
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DeviceTelemetry())

    val notifications: StateFlow<List<WatchNotificationItem>> = NotificationFeedBus.notifications

    val watchApps: StateFlow<List<WatchAppShortcut>> = prefsRepo.pinnedAppIds
        .combine(MutableStateFlow(defaultCatalogApps())) { pinnedIds, catalog ->
            catalog.map { it.copy(isPinnedToWatch = pinnedIds.contains(it.id)) }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, defaultCatalogApps())

    private val pulseTapTimes = ArrayDeque<Long>()

    init {
        refreshSensorsAndPermissions()
        // Live 1-second clock & active workout tick
        viewModelScope.launch {
            while (true) {
                _currentDateTime.value = LocalDateTime.now()
                if (_workoutState.value.isRunning) {
                    val current = _workoutState.value
                    _workoutState.value = current.copy(
                        elapsedSeconds = current.elapsedSeconds + 1,
                        workoutCalories = ((current.elapsedSeconds + 1) * 0.14f).toInt()
                    )
                }
                delay(1000L)
            }
        }
    }

    fun refreshSensorsAndPermissions() {
        val hasActivityPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(
                appContext,
                android.Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED
        } else true

        val hasBodySensorPerm = ContextCompat.checkSelfPermission(
            appContext,
            android.Manifest.permission.BODY_SENSORS
        ) == PackageManager.PERMISSION_GRANTED

        hardwareManager.startMonitoring(
            useHardwareStepSensor = hasActivityPerm,
            useHardwareHeartSensor = hasBodySensorPerm
        )
        _notificationAccessEnabled.value = NotificationFeedBus.isNotificationListenerEnabled(appContext)
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        _destination.value = WatchDestination.Main
    }

    fun navigateTo(dest: WatchDestination) {
        _destination.value = dest
    }

    fun navigateBackToMain() {
        _destination.value = WatchDestination.Main
    }

    fun clearStatusBanner() {
        _statusBannerMessage.value = null
    }

    // Watch Face Studio Mutations
    fun updateWatchFace(transform: (WatchFaceConfig) -> WatchFaceConfig) {
        val updated = transform(watchFaceConfig.value)
        viewModelScope.launch {
            prefsRepo.saveWatchFaceConfig(updated)
        }
    }

    fun setTimeMode(useLive: Boolean) = updateWatchFace { it.copy(useLiveSystemTime = useLive) }
    fun setCustomTime(hour: Int, minute: Int) = updateWatchFace {
        it.copy(useLiveSystemTime = false, customHour = hour.coerceIn(0, 23), customMinute = minute.coerceIn(0, 59))
    }
    fun set24HourFormat(is24h: Boolean) = updateWatchFace { it.copy(is24HourFormat = is24h) }
    fun setShowSeconds(show: Boolean) = updateWatchFace { it.copy(showSeconds = show) }
    fun setBackgroundPreset(preset: DialBackgroundPreset) = updateWatchFace { it.copy(backgroundPreset = preset) }
    fun setBackgroundDim(dim: Float) = updateWatchFace { it.copy(backgroundDim = dim.coerceIn(0f, 0.75f)) }
    fun setTimeColor(hex: Long) = updateWatchFace { it.copy(timeColorHex = hex) }
    fun setAccentColor(hex: Long) = updateWatchFace { it.copy(accentColorHex = hex) }
    fun setTimePosition(x: Float, y: Float) = updateWatchFace {
        it.copy(timePositionX = x.coerceIn(-0.42f, 0.42f), timePositionY = y.coerceIn(-0.42f, 0.42f))
    }
    fun setTimeScale(scale: Float) = updateWatchFace { it.copy(timeScale = scale.coerceIn(0.75f, 1.35f)) }
    fun setClockFont(font: ClockFontStyle) = updateWatchFace { it.copy(clockFontStyle = font) }
    fun setDialShape(shape: WatchDialShape) = updateWatchFace { it.copy(dialShape = shape) }
    fun setDateFormat(fmt: DateFormatStyle) = updateWatchFace { it.copy(dateFormatStyle = fmt) }
    fun setShowBattery(show: Boolean) = updateWatchFace { it.copy(showBattery = show) }
    fun setShowDayDate(show: Boolean) = updateWatchFace { it.copy(showDayAndDate = show) }
    fun setShowStepsComplication(show: Boolean) = updateWatchFace { it.copy(showStepsComplication = show) }
    fun setShowHeartComplication(show: Boolean) = updateWatchFace { it.copy(showHeartComplication = show) }
    fun setShowAnalogHands(show: Boolean) = updateWatchFace { it.copy(showAnalogHands = show) }

    fun importCustomWatchPhoto(uri: Uri) {
        viewModelScope.launch {
            val savedPath = prefsRepo.copyPickedPhotoToInternalStorage(uri)
            if (savedPath != null) {
                prefsRepo.saveWatchFaceConfig(
                    watchFaceConfig.value.copy(
                        backgroundPreset = DialBackgroundPreset.CUSTOM_PHOTO,
                        customPhotoPath = savedPath
                    )
                )
                _statusBannerMessage.value = "Watch face photo updated"
            } else {
                _statusBannerMessage.value = "Could not load selected photo"
            }
        }
    }

    fun resetWatchFaceDefaults() {
        viewModelScope.launch {
            prefsRepo.saveWatchFaceConfig(WatchFaceConfig())
            _statusBannerMessage.value = "Watch face reset to Syska SW100 default"
        }
    }

    // Fitness Actions
    fun recordPulseTap(): Int {
        val now = System.currentTimeMillis()
        hardwareManager.vibratePulse(24L)
        if (pulseTapTimes.isNotEmpty() && now - pulseTapTimes.last() > 2200L) {
            pulseTapTimes.clear()
        }
        pulseTapTimes.addLast(now)
        while (pulseTapTimes.size > 6) {
            pulseTapTimes.removeFirst()
        }
        if (pulseTapTimes.size >= 2) {
            val intervals = pulseTapTimes.zipWithNext { a, b -> (b - a).toFloat() }
            val avgMs = intervals.average().toFloat().coerceAtLeast(280f)
            val bpm = (60000f / avgMs).toInt().coerceIn(42, 200)
            hardwareManager.updateManualPulseBpm(bpm)
            return bpm
        }
        return telemetry.value.heartRateBpm
    }

    fun recordRpmPedalTap() {
        hardwareManager.vibratePulse(18L)
        val current = telemetry.value.rpmCadence
        val next = if (current == 0) 68 else (current + 4).coerceAtMost(145)
        hardwareManager.updateManualRpm(next)
    }

    fun setRpmCadence(rpm: Int) {
        hardwareManager.updateManualRpm(rpm)
    }

    fun updateStepGoal(goal: Int) {
        viewModelScope.launch { prefsRepo.saveStepGoal(goal) }
    }

    fun logWalkSteps(deltaSteps: Int) {
        viewModelScope.launch {
            val next = (baseSavedSteps.value + deltaSteps).coerceAtLeast(0)
            prefsRepo.saveSteps(next)
        }
    }

    fun toggleWorkout(modeName: String) {
        val current = _workoutState.value
        if (current.isRunning && current.modeName == modeName) {
            _workoutState.value = current.copy(isRunning = false)
        } else {
            _workoutState.value = ActiveWorkoutState(
                isRunning = true,
                modeName = modeName,
                elapsedSeconds = if (current.modeName == modeName) current.elapsedSeconds else 0
            )
        }
        hardwareManager.vibratePulse(35L)
    }

    fun resetWorkout() {
        _workoutState.value = ActiveWorkoutState()
    }

    fun completeFlowSession(minutes: Int) {
        viewModelScope.launch {
            prefsRepo.addFlowMinutes(minutes)
            _statusBannerMessage.value = "+$minutes min added to Breath Flow"
        }
    }

    fun submitMomentGameScore(score: Int) {
        viewModelScope.launch {
            prefsRepo.updateMomentGameHighScore(score)
        }
    }

    fun triggerHaptic(ms: Long = 22L) {
        hardwareManager.vibratePulse(ms)
    }

    // Apps & External Launchers
    fun openWatchApp(app: WatchAppShortcut) {
        triggerHaptic(22L)
        when (app.id) {
            "moment_game" -> navigateTo(WatchDestination.MomentTimeGame)
            "stopwatch" -> navigateTo(WatchDestination.StopwatchTimer)
            "torch" -> navigateTo(WatchDestination.WatchTorch)
            "calculator" -> navigateTo(WatchDestination.WatchCalculator)
            "flow_session" -> navigateTo(WatchDestination.FlowBreathingSession)
            "fitness" -> selectTab(MainTab.FITNESS)
            "studio" -> selectTab(MainTab.STUDIO)
            else -> launchExternalApp(app)
        }
    }

    fun togglePinApp(appId: String) {
        viewModelScope.launch {
            prefsRepo.togglePinnedApp(appId)
        }
    }

    fun isPackageInstalled(packageName: String?): Boolean {
        if (packageName.isNullOrBlank()) return false
        return try {
            appContext.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    private fun launchExternalApp(app: WatchAppShortcut) {
        val pkg = app.packageName
        if (!pkg.isNullOrBlank()) {
            val launchIntent = appContext.packageManager.getLaunchIntentForPackage(pkg)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { appContext.startActivity(launchIntent) }
                return
            }
            // Fallback to Play Store listing for the app if not installed
            val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { appContext.startActivity(marketIntent) }.isSuccess) {
                return
            }
        }
        val fallbackUrl = app.fallbackUrl ?: return
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { appContext.startActivity(webIntent) }.isFailure) {
            _statusBannerMessage.value = "${app.name} is not installed on this device"
        }
    }

    // Notifications
    fun selectNotificationCategory(category: NotificationCategory) {
        _selectedNotificationCategory.value = category
    }

    fun openNotificationAccessSettings() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { appContext.startActivity(intent) }
    }

    fun sendTestNotification(sourceApp: String, title: String, body: String) {
        NotificationFeedBus.postWatchTestNotification(appContext, title, body, sourceApp)
        triggerHaptic(30L)
    }

    fun markAllNotificationsRead() = NotificationFeedBus.markAllRead()
    fun clearAllNotifications() = NotificationFeedBus.clearAll()

    // Formatting Helpers
    fun formattedWatchTime(config: WatchFaceConfig, now: LocalDateTime): Pair<String, String> {
        val target = if (config.useLiveSystemTime) {
            now
        } else {
            now.withHour(config.customHour).withMinute(config.customMinute)
        }
        val hour24 = target.hour
        val minute = target.minute
        val second = target.second
        val displayHour = if (config.is24HourFormat) {
            hour24
        } else {
            val h = hour24 % 12
            if (h == 0) 12 else h
        }
        val mainTime = String.format(Locale.US, "%02d:%02d", displayHour, minute)
        val suffix = buildString {
            if (config.showSeconds) {
                append(String.format(Locale.US, "%02d", second))
            }
            if (!config.is24HourFormat) {
                if (isNotEmpty()) append(" ")
                append(if (hour24 < 12) "AM" else "PM")
            }
        }
        return mainTime to suffix
    }

    fun formattedDate(config: WatchFaceConfig, now: LocalDateTime): String {
        return when (config.dateFormatStyle) {
            DateFormatStyle.DAY_MONTH -> now.format(DateTimeFormatter.ofPattern("EEE • MMM dd", Locale.US)).uppercase()
            DateFormatStyle.FULL_DATE -> now.format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.US)).uppercase()
            DateFormatStyle.COMPACT -> now.format(DateTimeFormatter.ofPattern("dd/MM EEE", Locale.US)).uppercase()
        }
    }

    override fun onCleared() {
        super.onCleared()
        hardwareManager.stopMonitoring()
    }

    private fun defaultCatalogApps(): List<WatchAppShortcut> = listOf(
        WatchAppShortcut(
            id = "moment_game",
            name = "Syska Moment Time",
            subtitle = "Reflex Arcade Game",
            category = WatchAppCategory.GAME
        ),
        WatchAppShortcut(
            id = "whatsapp",
            name = "WhatsApp",
            subtitle = "Messages & Quick Calls",
            packageName = "com.whatsapp",
            fallbackUrl = "https://play.google.com/store/apps/details?id=com.whatsapp",
            category = WatchAppCategory.SOCIAL
        ),
        WatchAppShortcut(
            id = "instagram",
            name = "Instagram",
            subtitle = "Reels, Stories & DMs",
            packageName = "com.instagram.android",
            fallbackUrl = "https://play.google.com/store/apps/details?id=com.instagram.android",
            category = WatchAppCategory.SOCIAL
        ),
        WatchAppShortcut(
            id = "play_store",
            name = "Play Store",
            subtitle = "Discover & Install Apps",
            packageName = "com.android.vending",
            fallbackUrl = "https://play.google.com/store/apps",
            category = WatchAppCategory.STORE
        ),
        WatchAppShortcut(
            id = "flow_session",
            name = "Breath Flow",
            subtitle = "Guided Calm & Recovery",
            category = WatchAppCategory.FITNESS
        ),
        WatchAppShortcut(
            id = "fitness",
            name = "SW100 Fitness",
            subtitle = "Steps, BPM, RPM & Flow",
            category = WatchAppCategory.FITNESS
        ),
        WatchAppShortcut(
            id = "stopwatch",
            name = "Chrono Timer",
            subtitle = "Stopwatch & Laps",
            category = WatchAppCategory.UTILITY
        ),
        WatchAppShortcut(
            id = "torch",
            name = "AMOLED Torch",
            subtitle = "Max Brightness Light",
            category = WatchAppCategory.UTILITY
        ),
        WatchAppShortcut(
            id = "calculator",
            name = "Wrist Calc",
            subtitle = "Quick Calculations",
            category = WatchAppCategory.UTILITY
        ),
        WatchAppShortcut(
            id = "spotify",
            name = "Spotify",
            subtitle = "Music & Podcasts",
            packageName = "com.spotify.music",
            fallbackUrl = "https://play.google.com/store/apps/details?id=com.spotify.music",
            category = WatchAppCategory.SOCIAL
        ),
        WatchAppShortcut(
            id = "gmail",
            name = "Gmail",
            subtitle = "Inbox & Alerts",
            packageName = "com.google.android.gm",
            fallbackUrl = "https://play.google.com/store/apps/details?id=com.google.android.gm",
            category = WatchAppCategory.SOCIAL
        ),
        WatchAppShortcut(
            id = "studio",
            name = "Face Studio",
            subtitle = "Edit Dial & Style",
            category = WatchAppCategory.UTILITY
        )
    )
}
