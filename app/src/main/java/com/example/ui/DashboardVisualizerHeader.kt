package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.domain.NetworkDevice
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import android.graphics.Paint
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DashboardVisualizerHeader(isDarkTheme: Boolean, devices: List<NetworkDevice>) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAnim"
    )
    val rotationAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotationAnim"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.linearGradient(
                listOf(NeonCyan.copy(alpha = 0.5f), ElectricBlue.copy(alpha = 0.2f))
            ),
            width = 1.dp
        )
    ) {
        Box(modifier = Modifier.fillMaxSize().background(
            Brush.radialGradient(
                listOf(ElectricBlue.copy(alpha = 0.2f), Color.Transparent),
                radius = 400f
            )
        )) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2, size.height / 2)
                
                // Draw Radar Circles
                for (i in 1..3) {
                    val radius = (size.height / 2.5f) * (i / 3f)
                    drawCircle(
                        color = NeonCyan.copy(alpha = 0.1f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }

                // Draw Pulse
                drawCircle(
                    color = NeonCyan.copy(alpha = 0.4f * (1f - pulseAnim)),
                    radius = (size.height / 2f) * pulseAnim,
                    center = center
                )

                // Draw orbiting nodes
                val activeCount = devices.size
                val displayCount = minOf(activeCount, 12)
                for (i in 0 until displayCount) {
                    val device = devices[i]
                    // Logical distance based on latency, not physical distance
                    val logicalDistance = ((device.latencyMs.toFloat() / 100f).coerceIn(0.2f, 1f))
                    val orbitRadius = (size.height / 2.2f) * logicalDistance
                    val angle = Math.toRadians((rotationAnim + (i * (360f / displayCount))).toDouble())
                    val x = center.x + orbitRadius * cos(angle).toFloat()
                    val y = center.y + orbitRadius * sin(angle).toFloat()
                    
                    drawCircle(
                        color = EmeraldMatrix,
                        radius = 5.dp.toPx(),
                        center = Offset(x, y)
                    )
                    // Line to center
                    drawLine(
                        color = EmeraldMatrix.copy(alpha = 0.2f),
                        start = center,
                        end = Offset(x, y),
                        strokeWidth = 1f
                    )
                    // Draw IP text
                    drawIntoCanvas { canvas ->
                        val paint = Paint().apply {
                            color = android.graphics.Color.WHITE
                            textSize = 24f
                            textAlign = Paint.Align.CENTER
                        }
                        val displayName = if (device.vendor != "Unknown" && device.vendor.isNotEmpty()) device.vendor.take(10) else device.ip.substringAfterLast(".")
                        canvas.nativeCanvas.drawText(displayName, x, y - 20f, paint)
                    }
                }
            }

            // Center Gateway Icon
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(NeonCyan.copy(alpha = 0.2f), ElectricBlue.copy(alpha = 0.2f))))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Router,
                    contentDescription = "Gateway",
                    tint = NeonCyan,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Status Text overlay
            Column(
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
            ) {
                Text("NETWORK TOPOLOGY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
                Text("$${devices.size} Nodes Active", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
            
            Surface(
                color = CrimsonThreat.copy(alpha = 0.1f),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp)
            ) {
                Text("AI ENGINE: ONLINE", fontSize = 8.sp, color = CrimsonThreat, modifier = Modifier.padding(4.dp), fontWeight = FontWeight.Bold)
            }
        }
    }
}
