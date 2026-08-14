import re
with open('app/src/main/java/com/example/ui/MainViewModel.kt', 'r') as f:
    content = f.read()

replacement = '''    SECURITY_AUDIT(23, "Security Audit", "Audit Keamanan & Kerentanan", FeatureCategory.SECURITY),
    THEME_TOGGLE(24, "Dark / Light Mode", "Ganti Tema Tampilan Mulus", FeatureCategory.TOOLS),
    NETWORK_INTERFACES(25, "Network Interfaces", "Info Detail Interface", FeatureCategory.DIAGNOSTICS),
    SSL_CHECKER(26, "SSL Checker", "Cek Sertifikat & Expired Date", FeatureCategory.SECURITY),
    HTTP_HEADERS(27, "HTTP Headers", "Lihat Respon Header Server", FeatureCategory.DIAGNOSTICS),
    IP_GEOLOCATION(28, "IP Geolocation", "Lacak Lokasi Fisik IP", FeatureCategory.TOOLS),
    HASH_CALCULATOR(29, "Hash Calculator", "Hitung MD5, SHA1, SHA256", FeatureCategory.TOOLS),
    PASSWORD_GEN(30, "Password Gen", "Buat Kata Sandi Kuat", FeatureCategory.TOOLS),
    BASE64_ENC_DEC(31, "Base64 Utility", "Encode / Decode Base64", FeatureCategory.TOOLS),
    URL_ENCODER(32, "URL Encoder", "Encode / Decode URI", FeatureCategory.TOOLS),
    BANNER_GRABBER(33, "Banner Grabber", "Grab Server Banner Info", FeatureCategory.SECURITY),
    DEVICE_INFO(34, "Device Info", "Info Hardware Android", FeatureCategory.DIAGNOSTICS)'''

content = re.sub(r'    SECURITY_AUDIT\(23,.*?FeatureCategory\.TOOLS\)', replacement, content, flags=re.DOTALL)

with open('app/src/main/java/com/example/ui/MainViewModel.kt', 'w') as f:
    f.write(content)
