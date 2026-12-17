package com.example.model

enum class DialBackgroundPreset(val label: String) {
    NEBULA("Cosmic Nebula"),
    CARBON("Forged Carbon"),
    AURORA("Night Aurora"),
    AMOLED_PURE("Pure AMOLED"),
    CUSTOM_PHOTO("My Photo")
}

enum class ClockFontStyle(val label: String) {
    CHRONO_MONO("Chrono Mono"),
    SPORT_OUTFIT("Sport Display"),
    MODERN_SANS("Clean Sans")
}

enum class WatchDialShape(val label: String) {
    ROUND_SW100("SW100 Round"),
    SQUIRCLE_PRO("Moment Pro")
}

enum class DateFormatStyle(val label: String) {
    DAY_MONTH("MON • DEC 14"),
    FULL_DATE("MON, 14 DEC 2026"),
    COMPACT("14/12 MON")
}

data class WatchFaceConfig(
    val useLiveSystemTime: Boolean = true,
    val customHour: Int = 10,
    val customMinute: Int = 9,
    val is24HourFormat: Boolean = false,
    val showSeconds: Boolean = true,
    val backgroundPreset: DialBackgroundPreset = DialBackgroundPreset.NEBULA,
    val customPhotoPath: String? = null,
    val backgroundDim: Float = 0.22f,
    val timeColorHex: Long = 0xFFFFFFFFL,
    val accentColorHex: Long = 0xFF00E5FFL,
    val timePositionX: Float = 0f,
    val timePositionY: Float = -0.04f,
    val timeScale: Float = 1.0f,
    val clockFontStyle: ClockFontStyle = ClockFontStyle.CHRONO_MONO,
    val dialShape: WatchDialShape = WatchDialShape.ROUND_SW100,
    val dateFormatStyle: DateFormatStyle = DateFormatStyle.DAY_MONTH,
    val showBattery: Boolean = true,
    val showDayAndDate: Boolean = true,
    val showStepsComplication: Boolean = true,
    val showHeartComplication: Boolean = true,
    val showAnalogHands: Boolean = false
)

data class DeviceTelemetry(
    val batteryPercent: Int = 86,
    val isCharging: Boolean = false,
    val stepsToday: Int = 0,
    val stepGoal: Int = 8000,
    val stepSource: String = "Motion Sensor Ready",
    val hasHardwareStepSensor: Boolean = false,
    val hasHardwareHeartSensor: Boolean = false,
    val heartRateBpm: Int = 72,
    val heartRateSource: String = "Pulse Tap / Sensor",
    val rpmCadence: Int = 0,
    val flowScore: Int = 82,
    val flowMinutesToday: Int = 0,
    val activeCalories: Int = 0,
    val distanceKm: Float = 0f
)

enum class NotificationCategory(val label: String) {
    ALL("All"),
    WHATSAPP("WhatsApp"),
    INSTAGRAM("Instagram"),
    PLAY_STORE("Play Store"),
    FITNESS("Fitness"),
    OTHER("Apps")
}

data class WatchNotificationItem(
    val id: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val message: String,
    val timestampMillis: Long,
    val category: NotificationCategory,
    val isRead: Boolean = false
)

enum class WatchAppCategory {
    SOCIAL, STORE, GAME, UTILITY, FITNESS
}

data class WatchAppShortcut(
    val id: String,
    val name: String,
    val subtitle: String,
    val packageName: String? = null,
    val fallbackUrl: String? = null,
    val category: WatchAppCategory,
    val isPinnedToWatch: Boolean = true
)

enum class MainTab(val title: String) {
    WATCH("Watch"),
    STUDIO("Studio"),
    FITNESS("Fitness"),
    APPS("Apps"),
    ALERTS("Alerts")
}

sealed interface WatchDestination {
    data object Main : WatchDestination
    data object MomentTimeGame : WatchDestination
    data object StopwatchTimer : WatchDestination
    data object WatchTorch : WatchDestination
    data object WatchCalculator : WatchDestination
    data object FlowBreathingSession : WatchDestination
}
