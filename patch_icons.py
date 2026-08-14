import re
with open('app/src/main/java/com/example/ui/FeatureCardGrid.kt', 'r') as f:
    content = f.read()

new_icons = '''        FeatureType.SECURITY_AUDIT -> Pair(Icons.Default.Security, CrimsonThreat)
        FeatureType.THEME_TOGGLE -> Pair(Icons.Default.Brightness4, GoogleYellow)
        FeatureType.NETWORK_INTERFACES -> Pair(Icons.Default.SettingsEthernet, ElectricBlue)
        FeatureType.SSL_CHECKER -> Pair(Icons.Default.Lock, EmeraldMatrix)
        FeatureType.HTTP_HEADERS -> Pair(Icons.Default.Web, CyberPurple)
        FeatureType.IP_GEOLOCATION -> Pair(Icons.Default.LocationOn, GoogleYellow)
        FeatureType.HASH_CALCULATOR -> Pair(Icons.Default.Tag, NeonCyan)
        FeatureType.PASSWORD_GEN -> Pair(Icons.Default.Password, EmeraldMatrix)
        FeatureType.BASE64_ENC_DEC -> Pair(Icons.Default.Transform, ElectricBlue)
        FeatureType.URL_ENCODER -> Pair(Icons.Default.Link, AmberAlert)
        FeatureType.BANNER_GRABBER -> Pair(Icons.Default.GetApp, CyberPurple)
        FeatureType.DEVICE_INFO -> Pair(Icons.Default.PhoneAndroid, TitaniumText)'''

content = re.sub(r'        FeatureType\.SECURITY_AUDIT -> Pair\(Icons\.Default\.Security, CrimsonThreat\)\s*FeatureType\.THEME_TOGGLE -> Pair\(Icons\.Default\.Brightness4, GoogleYellow\)', new_icons, content)

with open('app/src/main/java/com/example/ui/FeatureCardGrid.kt', 'w') as f:
    f.write(content)
