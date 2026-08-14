import re
with open('app/src/main/java/com/example/ui/FeatureCardGrid.kt', 'r') as f:
    content = f.read()

new_icons = '''        FeatureType.BANNER_GRABBER -> Pair(Icons.Default.GetApp, CyberPurple)
        FeatureType.DEVICE_INFO -> Pair(Icons.Default.PhoneAndroid, TitaniumText)
        FeatureType.INVENTORY_DB -> Pair(Icons.Default.Storage, NeonCyan)
        FeatureType.NMAP_ENGINE -> Pair(Icons.Default.Radar, CrimsonThreat)
        FeatureType.AI_ADVISOR -> Pair(Icons.Default.Psychology, GoogleYellow)'''

content = re.sub(r'        FeatureType\.BANNER_GRABBER -> Pair\(Icons\.Default\.GetApp, CyberPurple\)\s*FeatureType\.DEVICE_INFO -> Pair\(Icons\.Default\.PhoneAndroid, TitaniumText\)', new_icons, content)

with open('app/src/main/java/com/example/ui/FeatureCardGrid.kt', 'w') as f:
    f.write(content)
