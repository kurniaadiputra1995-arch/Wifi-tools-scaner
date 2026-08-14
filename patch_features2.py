import re
with open('app/src/main/java/com/example/ui/MainViewModel.kt', 'r') as f:
    content = f.read()

new_features = '''    BANNER_GRABBER(33, "Banner Grabber", "Grab Server Banner Info", FeatureCategory.SECURITY),
    DEVICE_INFO(34, "Device Info", "Info Hardware Android", FeatureCategory.DIAGNOSTICS),
    INVENTORY_DB(35, "Inventory Database", "Manajemen Perangkat Room DB", FeatureCategory.TOOLS, "PRO"),
    NMAP_ENGINE(36, "Network Mapper", "Deep TCP/ICMP Port Engine", FeatureCategory.SECURITY, "ULTIMATE"),
    AI_ADVISOR(37, "AI Security Advisor", "Analisis Cerdas Jaringan (Heuristic)", FeatureCategory.SECURITY, "AI")'''

content = re.sub(r'    BANNER_GRABBER\(33,.*?FeatureCategory\.DIAGNOSTICS\)', new_features, content, flags=re.DOTALL)

with open('app/src/main/java/com/example/ui/MainViewModel.kt', 'w') as f:
    f.write(content)
