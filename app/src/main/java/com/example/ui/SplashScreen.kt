package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(
    onDismiss: () -> Unit
) {
    // Auto transition timer
    LaunchedEffect(Unit) {
        delay(4000)
        onDismiss()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "SpaceXLaunch")
    
    // Orbital rotation
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Orbit"
    )

    // Thruster pulse
    val thrusterPulse by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Thruster"
    )

    // Radar pulse wave
    val radarPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Radar"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF030712),
                        Color(0xFF0B1329),
                        Color(0xFF020617)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        // Space canvas with stars & orbit trajectory
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height * 0.32f)
            val orbitRadius = size.width * 0.35f

            // Background ambient stars
            val starPositions = listOf(
                Offset(size.width * 0.15f, size.height * 0.12f),
                Offset(size.width * 0.85f, size.height * 0.18f),
                Offset(size.width * 0.22f, size.height * 0.45f),
                Offset(size.width * 0.78f, size.height * 0.52f),
                Offset(size.width * 0.10f, size.height * 0.75f),
                Offset(size.width * 0.88f, size.height * 0.82f),
                Offset(size.width * 0.50f, size.height * 0.08f)
            )
            for (pos in starPositions) {
                drawCircle(color = Color.White.copy(alpha = 0.5f), radius = 2.dp.toPx(), center = pos)
                drawCircle(color = NeonCyan.copy(alpha = 0.25f), radius = 4.dp.toPx(), center = pos)
            }

            // Radar concentric rings
            for (i in 1..3) {
                drawCircle(
                    color = NeonCyan.copy(alpha = 0.08f * i),
                    radius = orbitRadius * (0.35f * i),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Pulsing scan wave
            drawCircle(
                color = NeonCyan.copy(alpha = (1f - radarPulse) * 0.3f),
                radius = orbitRadius * 1.3f * radarPulse,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )

            // SpaceX Orbital Ellipse Path
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(
                        Color.Transparent,
                        NeonCyan.copy(alpha = 0.2f),
                        ElectricBlue.copy(alpha = 0.6f),
                        NeonCyan
                    )
                ),
                radius = orbitRadius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f))
            )

            // Orbiting Satellite Node
            val rad = Math.toRadians(orbitAngle.toDouble())
            val satX = center.x + (orbitRadius * cos(rad)).toFloat()
            val satY = center.y + (orbitRadius * sin(rad) * 0.6f).toFloat()
            val satPos = Offset(satX, satY)

            // Satellite glow & thruster trail
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonCyan, Color.Transparent),
                    center = satPos,
                    radius = 24.dp.toPx()
                ),
                radius = 24.dp.toPx(),
                center = satPos
            )
            drawCircle(color = Color.White, radius = 5.dp.toPx(), center = satPos)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Enterprise Tag
            Row(
                modifier = Modifier
                    .padding(top = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                    .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(EmeraldMatrix)
                )
                Text(
                    text = "ENTERPRISE MISSION READY",
                    color = NeonCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            }

            // Center: SpaceX Cinematic Core Logo & Company Branding
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                // Rocket / Satellite Core Emblem
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .shadow(24.dp, CircleShape, spotColor = NeonCyan)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0284C7))
                            )
                        )
                        .border(2.dp, Brush.sweepGradient(listOf(NeonCyan, ElectricBlue, EmeraldMatrix, NeonCyan)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Net Hunter Extreme",
                        tint = NeonCyan,
                        modifier = Modifier.size(54.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // App Title
                Text(
                    text = "Net Hunter Extreme",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    fontFamily = FontFamily.SansSerif
                )

                // Company Developer Branding
                Text(
                    text = "",
                    color = TitaniumText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Bottom Section: Google Cybersecurity Certificate Badge & Skip Action
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                // Official Google Cybersecurity Professional Certificate Shield Box
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF0D1527).copy(alpha = 0.95f),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.linearGradient(
                            listOf(GoogleBlue, GoogleRed, GoogleYellow, GoogleGreen)
                        ),
                        width = 1.5.dp
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Google 4-Color Shield Emblem
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1E293B))
                                .border(1.dp, GoogleBlue.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Google Certified",
                                tint = GoogleBlue,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Google Cybersecurity",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Professional",
                                    color = GoogleYellow,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = "Certified by Google • Research with Google",
                                color = TitaniumText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Skip / Enter Button
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "MASUK KE CONTROL CENTER",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Enter",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
