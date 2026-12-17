package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.sqrt

data class HardwareBatteryState(
    val percent: Int = 86,
    val isCharging: Boolean = false
)

data class HardwareSensorSnapshot(
    val sessionSteps: Int = 0,
    val rpmCadence: Int = 0,
    val heartRateBpm: Int = 72,
    val hasHardwareStepSensor: Boolean = false,
    val hasHardwareHeartSensor: Boolean = false,
    val stepSourceLabel: String = "Accelerometer Motion",
    val heartSourceLabel: String = "Pulse Tap Estimator"
)

class SystemHardwareManager(private val context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val stepCounterSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private val accelerometerSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val heartRateSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_HEART_RATE)

    private val _batteryState = MutableStateFlow(readCurrentBattery())
    val batteryState: StateFlow<HardwareBatteryState> = _batteryState.asStateFlow()

    private val _sensorSnapshot = MutableStateFlow(
        HardwareSensorSnapshot(
            hasHardwareStepSensor = stepCounterSensor != null,
            hasHardwareHeartSensor = heartRateSensor != null,
            stepSourceLabel = if (stepCounterSensor != null) "HW Step Counter" else "Motion Sensor",
            heartSourceLabel = if (heartRateSensor != null) "HW Heart Sensor" else "Pulse Tap"
        )
    )
    val sensorSnapshot: StateFlow<HardwareSensorSnapshot> = _sensorSnapshot.asStateFlow()

    private var initialHardwareSteps: Float? = null
    private var accelSteps: Int = 0
    private var lastPeakTimeMs: Long = 0L
    private var lastAccelMagnitude: Float = 9.8f
    private var wasAboveThreshold: Boolean = false
    private val recentStepTimestamps = ArrayDeque<Long>()

    private var batteryRegistered = false
    private var sensorsRegistered = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            intent ?: return
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 86
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            _batteryState.value = HardwareBatteryState(pct, charging)
        }
    }

    private fun readCurrentBattery(): HardwareBatteryState {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val pct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            ?.takeIf { it in 0..100 } ?: 86
        val charging = bm?.isCharging ?: false
        return HardwareBatteryState(pct, charging)
    }

    fun startMonitoring(useHardwareStepSensor: Boolean, useHardwareHeartSensor: Boolean) {
        if (!batteryRegistered) {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(batteryReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                context.registerReceiver(batteryReceiver, filter)
            }
            batteryRegistered = true
        }

        stopSensorsOnly()

        if (useHardwareStepSensor && stepCounterSensor != null) {
            sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI)
        }
        if (accelerometerSensor != null) {
            sensorManager.registerListener(this, accelerometerSensor, SensorManager.SENSOR_DELAY_GAME)
        }
        if (useHardwareHeartSensor && heartRateSensor != null) {
            sensorManager.registerListener(this, heartRateSensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
        sensorsRegistered = true

        _sensorSnapshot.value = _sensorSnapshot.value.copy(
            stepSourceLabel = if (useHardwareStepSensor && stepCounterSensor != null) {
                "HW Step Counter"
            } else if (accelerometerSensor != null) {
                "Motion Cadence Sensor"
            } else {
                "Active Step Log"
            },
            heartSourceLabel = if (useHardwareHeartSensor && heartRateSensor != null) {
                "HW Heart Sensor"
            } else {
                "Pulse Tap Estimator"
            }
        )
    }

    private fun stopSensorsOnly() {
        if (sensorsRegistered) {
            sensorManager.unregisterListener(this)
            sensorsRegistered = false
        }
    }

    fun stopMonitoring() {
        stopSensorsOnly()
        if (batteryRegistered) {
            runCatching { context.unregisterReceiver(batteryReceiver) }
            batteryRegistered = false
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        when (event.sensor.type) {
            Sensor.TYPE_STEP_COUNTER -> {
                val total = event.values.firstOrNull() ?: return
                if (initialHardwareSteps == null) {
                    initialHardwareSteps = total
                }
                val delta = (total - (initialHardwareSteps ?: total)).toInt().coerceAtLeast(0)
                recordCadenceTick()
                _sensorSnapshot.value = _sensorSnapshot.value.copy(
                    sessionSteps = maxOf(delta, accelSteps),
                    stepSourceLabel = "HW Step Counter"
                )
            }

            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val magnitude = sqrt(x * x + y * y + z * z)
                val delta = kotlin.math.abs(magnitude - lastAccelMagnitude)
                lastAccelMagnitude = magnitude
                val now = System.currentTimeMillis()

                // Detect genuine walking/motion cadence peaks
                if (delta > 3.2f && !wasAboveThreshold && (now - lastPeakTimeMs) > 320L) {
                    wasAboveThreshold = true
                    lastPeakTimeMs = now
                    accelSteps += 1
                    recordCadenceTick()
                    val currentSteps = maxOf(_sensorSnapshot.value.sessionSteps, accelSteps)
                    _sensorSnapshot.value = _sensorSnapshot.value.copy(
                        sessionSteps = currentSteps
                    )
                } else if (delta < 1.5f) {
                    wasAboveThreshold = false
                }
                decayRpmIfIdle(now)
            }

            Sensor.TYPE_HEART_RATE -> {
                val bpm = event.values.firstOrNull()?.toInt() ?: return
                if (bpm in 35..220) {
                    _sensorSnapshot.value = _sensorSnapshot.value.copy(
                        heartRateBpm = bpm,
                        heartSourceLabel = "HW Heart Sensor"
                    )
                }
            }
        }
    }

    private fun recordCadenceTick() {
        val now = System.currentTimeMillis()
        recentStepTimestamps.addLast(now)
        while (recentStepTimestamps.isNotEmpty() && now - recentStepTimestamps.first() > 8000L) {
            recentStepTimestamps.removeFirst()
        }
        val rpm = if (recentStepTimestamps.size >= 2) {
            val spanSec = ((now - recentStepTimestamps.first()) / 1000f).coerceAtLeast(1f)
            (((recentStepTimestamps.size - 1) / spanSec) * 60f / 2f).toInt().coerceIn(20, 180)
        } else {
            _sensorSnapshot.value.rpmCadence
        }
        _sensorSnapshot.value = _sensorSnapshot.value.copy(rpmCadence = rpm)
    }

    private fun decayRpmIfIdle(now: Long) {
        val last = recentStepTimestamps.lastOrNull() ?: return
        if (now - last > 3500L && _sensorSnapshot.value.rpmCadence > 0) {
            recentStepTimestamps.clear()
            _sensorSnapshot.value = _sensorSnapshot.value.copy(rpmCadence = 0)
        }
    }

    fun updateManualPulseBpm(bpm: Int) {
        _sensorSnapshot.value = _sensorSnapshot.value.copy(
            heartRateBpm = bpm.coerceIn(40, 210),
            heartSourceLabel = "Pulse Tap Measured"
        )
    }

    fun updateManualRpm(rpm: Int) {
        _sensorSnapshot.value = _sensorSnapshot.value.copy(
            rpmCadence = rpm.coerceIn(0, 180)
        )
    }

    fun vibratePulse(durationMs: Long = 28L) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(durationMs)
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
