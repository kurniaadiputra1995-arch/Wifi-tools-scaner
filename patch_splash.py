import re
with open('app/src/main/java/com/example/ui/SplashScreen.kt', 'r') as f:
    content = f.read()

content = content.replace('"NetScanner Pro"', '"Net Hunter Extreme"')
content = content.replace('"DEVELOPED BY LEGACY CODE INC."', '""')
content = content.replace('"Legacy Code Inc. Shield"', '"Net Hunter Extreme"')

with open('app/src/main/java/com/example/ui/SplashScreen.kt', 'w') as f:
    f.write(content)
