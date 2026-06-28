package com.example.bluetooth_mouse

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.atan2

@Composable
fun MotionArrow(
    vX: Float,
    vY: Float,
    modifier: Modifier = Modifier,
    sizeDp: Int = 120
) {
    // Calculate angle in degrees from velocity vectors.
    // Inverting vY because screen coordinate space scales downward (+Y is down)
    val angleRad = atan2(-vY, vX)
    val angleDegrees = Math.toDegrees(angleRad.toDouble()).toFloat()

    // Check if the phone is actually moving significantly to avoid spinning at rest
    val isMoving = (vX * vX + vY * vY) > 0.005f

    Canvas(modifier = modifier.size(sizeDp.dp)) {
        // Draw a neutral circle background when stationary, glowing green when moving
        drawCircle(
            color = if (isMoving) Color(0x2200E676) else Color(0x11FFFFFF),
            radius = size.minDimension / 2f
        )

        // Rotate the entire drawing canvas relative to the movement angle
        // Standard state points right (0 degrees)
        rotate(degrees = if (isMoving) angleDegrees else 0f) {
            val arrowPath = Path().apply {
                // Center point calculations
                val midX = size.width / 2f
                val midY = size.height / 2f

                // Build a sharp directional pointer profile
                moveTo(midX + 40.dp.toPx(), midY)                 // Tip pointing Right
                lineTo(midX - 30.dp.toPx(), midY - 25.dp.toPx()) // Top Wing
                lineTo(midX - 15.dp.toPx(), midY)                 // Inner Tail indent
                lineTo(midX - 30.dp.toPx(), midY + 25.dp.toPx()) // Bottom Wing
                close()
            }

            drawPath(
                path = arrowPath,
                color = if (isMoving) Color(0xFF00E676) else Color(0x44FFFFFF)
            )
        }
    }
}