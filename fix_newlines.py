import re
with open('app/src/main/java/com/example/ui/FeatureDialogsInfrastructure.kt', 'r') as f:
    content = f.read()

# Fix literal newlines inside strings that broke it
content = content.replace('diagResult = "Menghubungkan ke $cctvIp...\n"', 'diagResult = "Menghubungkan ke $cctvIp...\\n"')
content = content.replace('diagResult += "Status: OFFLINE / MATI TOTAL.\nKamera tidak merespons di IP ini. Cek kabel power atau NVR."', 'diagResult += "Status: OFFLINE / MATI TOTAL.\\nKamera tidak merespons di IP ini. Cek kabel power atau NVR."')
content = content.replace('diagResult += "Status: ONLINE\n"', 'diagResult += "Status: ONLINE\\n"')
content = content.replace('diagResult += "Port 554 (RTSP) TERBUKA: Kamera memancarkan live stream.\n"', 'diagResult += "Port 554 (RTSP) TERBUKA: Kamera memancarkan live stream.\\n"')
content = content.replace('diagResult += "Port 554 (RTSP) TERTUTUP: Gagal menarik live video.\n"', 'diagResult += "Port 554 (RTSP) TERTUTUP: Gagal menarik live video.\\n"')
content = content.replace('diagResult += "Web Config (HTTP/HTTPS) TERBUKA: Panel admin bisa diakses.\n"', 'diagResult += "Web Config (HTTP/HTTPS) TERBUKA: Panel admin bisa diakses.\\n"')

with open('app/src/main/java/com/example/ui/FeatureDialogsInfrastructure.kt', 'w') as f:
    f.write(content)
