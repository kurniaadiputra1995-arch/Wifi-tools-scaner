import re
with open('app/src/main/java/com/example/ui/MainControlCenterScreen.kt', 'r') as f:
    content = f.read()

new_header = '''            // Top Enterprise Telemetry & Controls
            DashboardVisualizerHeader(isDarkTheme = isDarkTheme, activeDeviceCount = scannedDevices.size)
            
            // Grid of Feature Cards'''

content = re.sub(r'            // Grid of Feature Cards', new_header, content)

with open('app/src/main/java/com/example/ui/MainControlCenterScreen.kt', 'w') as f:
    f.write(content)
