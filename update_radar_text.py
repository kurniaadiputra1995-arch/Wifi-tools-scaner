import re
with open('app/src/main/java/com/example/ui/DashboardVisualizerHeader.kt', 'r') as f:
    content = f.read()

content = content.replace('canvas.nativeCanvas.drawText(device.ip.substringAfterLast("."), x, y - 20f, paint)',
                         'val displayName = if (device.vendor != "Unknown" && device.vendor.isNotEmpty()) device.vendor.take(10) else device.ip.substringAfterLast(".")\n                        canvas.nativeCanvas.drawText(displayName, x, y - 20f, paint)')

with open('app/src/main/java/com/example/ui/DashboardVisualizerHeader.kt', 'w') as f:
    f.write(content)
