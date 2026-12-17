package com.example.service

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import android.text.format.DateFormat
import androidx.compose.ui.geometry.Offset
import com.example.model.BatteryTelemetry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date

class DeviceTelemetryMonitor(private val context: Context) {

    private val _battery = MutableStateFlow(readBatteryOnce())
    val battery: StateFlow<BatteryTelemetry> = _battery.asStateFlow()

    private val _parallaxOffset = MutableStateFlow(Offset.Zero)
    val parallaxOffset: StateFlow<Offset> = _parallaxOffset.asStateFlow()

    private val _isFlashlightOn = MutableStateFlow(false)
    val isFlashlightOn: StateFlow<Boolean> = _isFlashlightOn.asStateFlow()

    private val _hasFlashlight = MutableStateFlow(detectFlashlightAvailability())
    val hasFlashlight: StateFlow<Boolean> = _hasFlashlight.asStateFlow()

    private val _nextAlarmText = MutableStateFlow(readNextAlarm())
    val nextAlarmText: StateFlow<String> = _nextAlarmText.asStateFlow()

    private var demoCharging = false
    private var isRegistered = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            intent ?: return
            _battery.value = parseBatteryIntent(intent, demoCharging)
        }
    }

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val sensorListener = object : SensorEventListener {
        private var baseX = 0f
        private var baseY = 0f
        private var initialized = false

        override fun onSensorChanged(event: SensorEvent?) {
            event ?: return
            val rawX = event.values.getOrNull(0) ?: 0f
            val rawY = event.values.getOrNull(1) ?: 0f
            if (!initialized) {
                baseX = rawX
                baseY = rawY
                initialized = true
            }
            val dx = ((rawY - baseY) * 28f).coerceIn(-26f, 26f)
            val dy = ((rawX - baseX) * 28f).coerceIn(-26f, 26f)
            // Low-pass smoothing
            val prev = _parallaxOffset.value
            _parallaxOffset.value = Offset(
                x = prev.x * 0.82f + dx * 0.18f,
                y = prev.y * 0.82f + dy * 0.18f
            )
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    fun start() {
        if (!isRegistered) {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_BATTERY_CHANGED)
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_POWER_DISCONNECTED)
            }
            val sticky = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(batteryReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                context.registerReceiver(batteryReceiver, filter)
            }
            if (sticky != null) {
                _battery.value = parseBatteryIntent(sticky, demoCharging)
            }
            rotationSensor?.let {
                sensorManager?.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_UI)
            }
            isRegistered = true
        }
        _nextAlarmText.value = readNextAlarm()
    }

    fun stop() {
        if (isRegistered) {
            runCatching { context.unregisterReceiver(batteryReceiver) }
            sensorManager?.unregisterListener(sensorListener)
            isRegistered = false
        }
    }

    fun setDemoCharging(enabled: Boolean) {
        demoCharging = enabled
        _battery.value = _battery.value.copy(isDemoChargingActive = enabled)
    }

    fun refreshAlarm() {
        _nextAlarmText.value = readNextAlarm()
    }

    fun toggleFlashlight(): Boolean {
        val camManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
        val newState = !_isFlashlightOn.value
        val cameraId = runCatching {
            camManager.cameraIdList.firstOrNull { id ->
                val chars = camManager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            }
        }.getOrNull() ?: return false

        return runCatching {
            camManager.setTorchMode(cameraId, newState)
            _isFlashlightOn.value = newState
            true
        }.getOrDefault(false)
    }

    fun getMusicVolumeFraction(): Float {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 0.5f
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        return cur.toFloat() / max.toFloat()
    }

    fun setMusicVolumeFraction(fraction: Float) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (fraction.coerceIn(0f, 1f) * max).toInt()
        runCatching {
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
    }

    private fun detectFlashlightAvailability(): Boolean {
        val camManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
        return runCatching {
            camManager.cameraIdList.any { id ->
                camManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrDefault(false)
    }

    private fun readNextAlarm(): String {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return "No Alarm"
        val info = am.nextAlarmClock ?: return "No Alarm"
        val fmt = DateFormat.getTimeFormat(context)
        return fmt.format(Date(info.triggerTime))
    }

    private fun readBatteryOnce(): BatteryTelemetry {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        return if (intent != null) parseBatteryIntent(intent, demoCharging) else BatteryTelemetry()
    }

    private fun parseBatteryIntent(intent: Intent, isDemo: Boolean): BatteryTelemetry {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 84)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val pct = ((level * 100f) / scale).toInt().coerceIn(0, 100)

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val source = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "Fast AC"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB-C"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> if (charging) "Charging" else "On Battery"
        }

        val tempRaw = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 310)
        val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4150)
        val health = when (intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Optimal"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Warm"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Healthy"
        }

        return BatteryTelemetry(
            level = pct,
            isCharging = charging,
            chargeSource = source,
            temperatureC = tempRaw / 10f,
            voltageMv = voltage,
            healthLabel = health,
            isDemoChargingActive = isDemo
        )
    }
}
