import re
with open('app/src/main/java/com/example/ui/FeatureCardGrid.kt', 'r') as f:
    content = f.read()

content = content.replace("import androidx.compose.material.icons.filled.*", "import androidx.compose.material.icons.filled.*")

with open('app/src/main/java/com/example/ui/FeatureCardGrid.kt', 'w') as f:
    f.write(content)
