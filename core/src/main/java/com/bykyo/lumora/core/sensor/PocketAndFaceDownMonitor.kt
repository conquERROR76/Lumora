package com.bykyo.lumora.core.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SensorGuardState(
    val isInPocket: Boolean = false,
    val isFaceDown: Boolean = false,
) {
    fun shouldSuppress(pocketEnabled: Boolean, faceDownEnabled: Boolean): Boolean {
        return (pocketEnabled && isInPocket) || (faceDownEnabled && isFaceDown)
    }
}

class PocketAndFaceDownMonitor(context: Context) : SensorEventListener {

    private val sensorManager = context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val proximitySensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY)
    private val accelerometerSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val _state = MutableStateFlow(SensorGuardState())
    val state: StateFlow<SensorGuardState> = _state.asStateFlow()

    private var registered = false

    fun start(enableProximity: Boolean, enableFaceDown: Boolean) {
        if (registered || sensorManager == null) return
        if (enableProximity && proximitySensor != null) {
            sensorManager.registerListener(this, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
        if (enableFaceDown && accelerometerSensor != null) {
            sensorManager.registerListener(this, accelerometerSensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
        registered = true
    }

    fun stop() {
        if (!registered) return
        sensorManager?.unregisterListener(this)
        registered = false
        _state.value = SensorGuardState()
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_PROXIMITY -> {
                val maxRange = proximitySensor?.maximumRange ?: 5f
                val distance = event.values.firstOrNull() ?: maxRange
                val near = distance < maxRange && distance < 5f
                _state.value = _state.value.copy(isInPocket = near)
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val z = event.values.getOrNull(2) ?: 0f
                val faceDown = z < -7.5f
                _state.value = _state.value.copy(isFaceDown = faceDown)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
