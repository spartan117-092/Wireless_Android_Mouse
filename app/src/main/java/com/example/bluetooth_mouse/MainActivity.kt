package com.example.bluetooth_mouse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

class MainActivity : ComponentActivity() {

    // Motion physics ViewModel
    private val viewModel: SensorViewModel by viewModels()

    // Wi-Fi UDP manager
    private lateinit var connectionManager: ConnectionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize UDP connection
        connectionManager = ConnectionManager(this)

        setContent {

            // Live motion data
            val state by viewModel.motionState.collectAsState()

            // Send movement to PC
            if (state.mouseX != 0 || state.mouseY != 0) {

                connectionManager.sendMotionData(
                    dX = state.mouseX,
                    dY = state.mouseY
                )
            }

            // Debug UI
            SensorMonitorScreen(
                accelX = state.accelX,
                accelY = state.accelY,
                mouseX = state.mouseX,
                mouseY = state.mouseY,
                vX = state.vX,
                vY = state.vY
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()

        connectionManager.closeConnection()
    }
}