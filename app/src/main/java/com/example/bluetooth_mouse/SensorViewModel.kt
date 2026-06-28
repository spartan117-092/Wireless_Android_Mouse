package com.example.bluetooth_mouse

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

// Motion data container exposed to UI / networking layer
data class MotionState(
    val accelX: Float = 0f,
    val accelY: Float = 0f,
    val mouseX: Int = 0,
    val mouseY: Int = 0,
    val vX: Float = 0f,
    val vY: Float = 0f
)

class SensorViewModel(application: Application) :
    AndroidViewModel(application),
    SensorEventListener {

    // Sensor manager setup
    private val sensorManager =
        application.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val linearId: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)

    // Reactive motion state for UI / Wi-Fi transport layer
    private val _motionState = MutableStateFlow(MotionState())
    val motionState: StateFlow<MotionState> = _motionState.asStateFlow()

    // ---------------- PHYSICS CONFIG ----------------

    // Ignores tiny sensor noise
    private val NOISE_DEADZONE = 0.15f

    // Simulated momentum decay
    private val FRICTION_DAMPING = 0.82f

    // Velocity -> cursor scaling
    private val MOUSE_SENSITIVITY = 25.0f

    // ---------------- INTERNAL STATE ----------------

    private var velocityX = 0f
    private var velocityY = 0f

    private var lastTimestamp: Long = 0

    init {
        linearId?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_GAME
            )
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {

        if (event == null ||
            event.sensor.type != Sensor.TYPE_LINEAR_ACCELERATION
        ) {
            return
        }

        // ---------------- DELTA TIME ----------------

        val currentTimestamp = event.timestamp

        if (lastTimestamp == 0L) {
            lastTimestamp = currentTimestamp
            return
        }

        val dt =
            (currentTimestamp - lastTimestamp) / 1_000_000_000.0f

        lastTimestamp = currentTimestamp

        // ---------------- RAW SENSOR VALUES ----------------

        val rawX = event.values[0]
        val rawY = event.values[1]

        // Remove tiny sensor jitter
        val accelX =
            if (abs(rawX) > NOISE_DEADZONE) rawX else 0.0f

        val accelY =
            if (abs(rawY) > NOISE_DEADZONE) rawY else 0.0f

        // ---------------- X AXIS PHYSICS ----------------

        if (accelX == 0.0f) {

            // Apply friction when no force exists
            velocityX *= FRICTION_DAMPING

            // Kill ultra-small drift
            if (abs(velocityX) < 0.01f) {
                velocityX = 0.0f
            }

        } else {

            // Integrate acceleration into velocity
            velocityX += accelX * dt
        }

        // ---------------- Y AXIS PHYSICS ----------------

        if (accelY == 0.0f) {

            velocityY *= FRICTION_DAMPING

            if (abs(velocityY) < 0.01f) {
                velocityY = 0.0f
            }

        } else {

            velocityY += accelY * dt
        }

        // ---------------- CURSOR DELTA GENERATION ----------------

        val targetMouseX =
            (velocityX * MOUSE_SENSITIVITY)
                .toInt()
                .coerceIn(-127, 127)

        // Negative because screen Y grows downward
        val targetMouseY =
            (-velocityY * MOUSE_SENSITIVITY)
                .toInt()
                .coerceIn(-127, 127)

        // ---------------- EXPOSE STATE ----------------

        _motionState.value = MotionState(
            accelX = accelX,
            accelY = accelY,
            mouseX = targetMouseX,
            mouseY = targetMouseY,
            vX = velocityX,
            vY = velocityY
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed currently
    }

    override fun onCleared() {
        super.onCleared()

        sensorManager.unregisterListener(this)
    }
}