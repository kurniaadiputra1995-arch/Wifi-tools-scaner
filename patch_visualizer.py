import re
with open('app/src/main/java/com/example/ui/DashboardVisualizerHeader.kt', 'r') as f:
    content = f.read()

# Add NetworkDevice import
if "import com.example.domain.NetworkDevice" not in content:
    content = content.replace("import com.example.ui.theme.*", "import com.example.ui.theme.*\nimport com.example.domain.NetworkDevice")
    content = content.replace("import androidx.compose.ui.graphics.drawscope.drawIntoCanvas\n", "")
    content = content.replace("import androidx.compose.ui.graphics.nativeCanvas\n", "")
    content = content.replace("import com.example.domain.NetworkDevice", "import com.example.domain.NetworkDevice\nimport androidx.compose.ui.graphics.drawscope.drawIntoCanvas\nimport androidx.compose.ui.graphics.nativeCanvas\nimport android.graphics.Paint")

content = content.replace("DashboardVisualizerHeader(isDarkTheme: Boolean, activeDeviceCount: Int)", "DashboardVisualizerHeader(isDarkTheme: Boolean, devices: List<NetworkDevice>)")
content = content.replace("activeDeviceCount Nodes Active", "${devices.size} Nodes Active")

new_orbit = '''                // Draw orbiting nodes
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
                        canvas.nativeCanvas.drawText(device.ip.substringAfterLast("."), x, y - 20f, paint)
                    }
                }'''

content = re.sub(r'                // Draw orbiting nodes.*?                }', new_orbit, content, flags=re.DOTALL)

with open('app/src/main/java/com/example/ui/DashboardVisualizerHeader.kt', 'w') as f:
    f.write(content)
