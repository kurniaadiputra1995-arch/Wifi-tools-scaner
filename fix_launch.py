import re
with open('app/src/main/java/com/example/ui/FeatureDialogsInfrastructure.kt', 'r') as f:
    content = f.read()

if "import kotlinx.coroutines.launch" not in content:
    content = content.replace("package com.example.ui", "package com.example.ui\nimport kotlinx.coroutines.launch\nimport kotlinx.coroutines.withContext\nimport kotlinx.coroutines.Dispatchers")

with open('app/src/main/java/com/example/ui/FeatureDialogsInfrastructure.kt', 'w') as f:
    f.write(content)
