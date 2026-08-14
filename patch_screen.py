import re
with open('app/src/main/java/com/example/ui/MainControlCenterScreen.kt', 'r') as f:
    content = f.read()

# Remove ControlCenterHeader call
content = re.sub(r'            // Top Enterprise Telemetry & Controls.*?            // Grid of 24 Feature Cards', '            // Grid of Feature Cards', content, flags=re.DOTALL)

with open('app/src/main/java/com/example/ui/MainControlCenterScreen.kt', 'w') as f:
    f.write(content)
