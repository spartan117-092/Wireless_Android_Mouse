package com.example.bluetooth_mouse

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun SensorMonitorScreen(accelX: Float, accelY: Float, mouseX: Int, mouseY: Int, vX: Float, vY: Float) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Jetpack Physics Engine Test",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        // --- CALLING YOUR NEW MODULAR ARROW FILE HERE ---
        MotionArrow(vX = vX, vY = vY, sizeDp = 120)

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "RAW ACCELERATION (m/s²)",
            color = Color.Gray,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = String.format(Locale.US, "X: %.2f | Y: %.2f", accelX, accelY),
            color = Color(0xFF00E676),
            fontSize = 26.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "CALCULATED HID PACKET STEPS",
            color = Color.Gray,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "dX: $mouseX",
            color = Color(0xFF00B0FF),
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = "dY: $mouseY",
            color = Color(0xFF00B0FF),
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}