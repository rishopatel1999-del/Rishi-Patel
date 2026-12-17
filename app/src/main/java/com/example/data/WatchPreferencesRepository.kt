package com.example.data

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ClockFontStyle
import com.example.model.DateFormatStyle
import com.example.model.DialBackgroundPreset
import com.example.model.WatchDialShape
import com.example.model.WatchFaceConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

private val Context.watchDataStore by preferencesDataStore(name = "syska_sw100_prefs")

class WatchPreferencesRepository(private val context: Context) {

    private object Keys {
        val USE_LIVE_TIME = booleanPreferencesKey("use_live_time")
        val CUSTOM_HOUR = intPreferencesKey("custom_hour")
        val CUSTOM_MINUTE = intPreferencesKey("custom_minute")
        val IS_24_HOUR = booleanPreferencesKey("is_24_hour")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val BG_PRESET = stringPreferencesKey("bg_preset")
        val CUSTOM_PHOTO_PATH = stringPreferencesKey("custom_photo_path")
        val BG_DIM = floatPreferencesKey("bg_dim")
        val TIME_COLOR = longPreferencesKey("time_color")
        val ACCENT_COLOR = longPreferencesKey("accent_color")
        val TIME_POS_X = floatPreferencesKey("time_pos_x")
        val TIME_POS_Y = floatPreferencesKey("time_pos_y")
        val TIME_SCALE = floatPreferencesKey("time_scale")
        val CLOCK_FONT = stringPreferencesKey("clock_font")
        val DIAL_SHAPE = stringPreferencesKey("dial_shape")
        val DATE_FORMAT = stringPreferencesKey("date_format")
        val SHOW_BATTERY = booleanPreferencesKey("show_battery")
        val SHOW_DAY_DATE = booleanPreferencesKey("show_day_date")
        val SHOW_STEPS = booleanPreferencesKey("show_steps")
        val SHOW_HEART = booleanPreferencesKey("show_heart")
        val SHOW_ANALOG_HANDS = booleanPreferencesKey("show_analog_hands")

        val SAVED_STEPS = intPreferencesKey("saved_steps")
        val STEP_GOAL = intPreferencesKey("step_goal")
        val FLOW_MINUTES = intPreferencesKey("flow_minutes")
        val MOMENT_GAME_HIGH_SCORE = intPreferencesKey("moment_game_high_score")
        val PINNED_APPS = stringPreferencesKey("pinned_apps")
    }

    val watchFaceConfig: Flow<WatchFaceConfig> = context.watchDataStore.data.map { prefs ->
        WatchFaceConfig(
            useLiveSystemTime = prefs[Keys.USE_LIVE_TIME] ?: true,
            customHour = prefs[Keys.CUSTOM_HOUR] ?: 10,
            customMinute = prefs[Keys.CUSTOM_MINUTE] ?: 9,
            is24HourFormat = prefs[Keys.IS_24_HOUR] ?: false,
            showSeconds = prefs[Keys.SHOW_SECONDS] ?: true,
            backgroundPreset = prefs[Keys.BG_PRESET]?.let { name ->
                DialBackgroundPreset.entries.firstOrNull { it.name == name }
            } ?: DialBackgroundPreset.NEBULA,
            customPhotoPath = prefs[Keys.CUSTOM_PHOTO_PATH],
            backgroundDim = prefs[Keys.BG_DIM] ?: 0.22f,
            timeColorHex = prefs[Keys.TIME_COLOR] ?: 0xFFFFFFFFL,
            accentColorHex = prefs[Keys.ACCENT_COLOR] ?: 0xFF00E5FFL,
            timePositionX = prefs[Keys.TIME_POS_X] ?: 0f,
            timePositionY = prefs[Keys.TIME_POS_Y] ?: -0.04f,
            timeScale = prefs[Keys.TIME_SCALE] ?: 1.0f,
            clockFontStyle = prefs[Keys.CLOCK_FONT]?.let { name ->
                ClockFontStyle.entries.firstOrNull { it.name == name }
            } ?: ClockFontStyle.CHRONO_MONO,
            dialShape = prefs[Keys.DIAL_SHAPE]?.let { name ->
                WatchDialShape.entries.firstOrNull { it.name == name }
            } ?: WatchDialShape.ROUND_SW100,
            dateFormatStyle = prefs[Keys.DATE_FORMAT]?.let { name ->
                DateFormatStyle.entries.firstOrNull { it.name == name }
            } ?: DateFormatStyle.DAY_MONTH,
            showBattery = prefs[Keys.SHOW_BATTERY] ?: true,
            showDayAndDate = prefs[Keys.SHOW_DAY_DATE] ?: true,
            showStepsComplication = prefs[Keys.SHOW_STEPS] ?: true,
            showHeartComplication = prefs[Keys.SHOW_HEART] ?: true,
            showAnalogHands = prefs[Keys.SHOW_ANALOG_HANDS] ?: false
        )
    }

    val savedSteps: Flow<Int> = context.watchDataStore.data.map { it[Keys.SAVED_STEPS] ?: 0 }
    val stepGoal: Flow<Int> = context.watchDataStore.data.map { it[Keys.STEP_GOAL] ?: 8000 }
    val flowMinutes: Flow<Int> = context.watchDataStore.data.map { it[Keys.FLOW_MINUTES] ?: 0 }
    val momentGameHighScore: Flow<Int> =
        context.watchDataStore.data.map { it[Keys.MOMENT_GAME_HIGH_SCORE] ?: 0 }

    val pinnedAppIds: Flow<Set<String>> = context.watchDataStore.data.map { prefs ->
        val raw = prefs[Keys.PINNED_APPS]
        if (raw.isNullOrBlank()) {
            setOf("moment_game", "whatsapp", "instagram", "play_store", "stopwatch", "torch", "calculator", "flow_session")
        } else {
            raw.split(",").filter { it.isNotBlank() }.toSet()
        }
    }

    suspend fun saveWatchFaceConfig(config: WatchFaceConfig) {
        context.watchDataStore.edit { prefs ->
            prefs[Keys.USE_LIVE_TIME] = config.useLiveSystemTime
            prefs[Keys.CUSTOM_HOUR] = config.customHour
            prefs[Keys.CUSTOM_MINUTE] = config.customMinute
            prefs[Keys.IS_24_HOUR] = config.is24HourFormat
            prefs[Keys.SHOW_SECONDS] = config.showSeconds
            prefs[Keys.BG_PRESET] = config.backgroundPreset.name
            if (config.customPhotoPath != null) {
                prefs[Keys.CUSTOM_PHOTO_PATH] = config.customPhotoPath
            } else {
                prefs.remove(Keys.CUSTOM_PHOTO_PATH)
            }
            prefs[Keys.BG_DIM] = config.backgroundDim
            prefs[Keys.TIME_COLOR] = config.timeColorHex
            prefs[Keys.ACCENT_COLOR] = config.accentColorHex
            prefs[Keys.TIME_POS_X] = config.timePositionX
            prefs[Keys.TIME_POS_Y] = config.timePositionY
            prefs[Keys.TIME_SCALE] = config.timeScale
            prefs[Keys.CLOCK_FONT] = config.clockFontStyle.name
            prefs[Keys.DIAL_SHAPE] = config.dialShape.name
            prefs[Keys.DATE_FORMAT] = config.dateFormatStyle.name
            prefs[Keys.SHOW_BATTERY] = config.showBattery
            prefs[Keys.SHOW_DAY_DATE] = config.showDayAndDate
            prefs[Keys.SHOW_STEPS] = config.showStepsComplication
            prefs[Keys.SHOW_HEART] = config.showHeartComplication
            prefs[Keys.SHOW_ANALOG_HANDS] = config.showAnalogHands
        }
    }

    suspend fun copyPickedPhotoToInternalStorage(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val destFile = File(context.filesDir, "sw100_custom_dial_${System.currentTimeMillis()}.jpg")
            // Clean older custom dial images to keep storage tidy
            context.filesDir.listFiles()?.forEach { file ->
                if (file.name.startsWith("sw100_custom_dial_")) {
                    file.delete()
                }
            }
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            if (destFile.exists() && destFile.length() > 0L) destFile.absolutePath else null
        }.getOrNull()
    }

    suspend fun saveSteps(steps: Int) {
        context.watchDataStore.edit { it[Keys.SAVED_STEPS] = steps }
    }

    suspend fun saveStepGoal(goal: Int) {
        context.watchDataStore.edit { it[Keys.STEP_GOAL] = goal.coerceIn(1000, 50000) }
    }

    suspend fun addFlowMinutes(minutes: Int) {
        context.watchDataStore.edit { prefs ->
            val current = prefs[Keys.FLOW_MINUTES] ?: 0
            prefs[Keys.FLOW_MINUTES] = current + minutes
        }
    }

    suspend fun updateMomentGameHighScore(score: Int) {
        context.watchDataStore.edit { prefs ->
            val current = prefs[Keys.MOMENT_GAME_HIGH_SCORE] ?: 0
            if (score > current) {
                prefs[Keys.MOMENT_GAME_HIGH_SCORE] = score
            }
        }
    }

    suspend fun togglePinnedApp(appId: String) {
        context.watchDataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_APPS]?.split(",")?.filter { it.isNotBlank() }?.toMutableSet()
                ?: mutableSetOf("moment_game", "whatsapp", "instagram", "play_store", "stopwatch", "torch", "calculator", "flow_session")
            if (!current.add(appId)) {
                current.remove(appId)
            }
            prefs[Keys.PINNED_APPS] = current.joinToString(",")
        }
    }
}
