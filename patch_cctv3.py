import re
with open('app/src/main/java/com/example/ui/FeatureDialogsInfrastructure.kt', 'r') as f:
    content = f.read()

# Make sure imports are there
if "import kotlinx.coroutines.launch" not in content:
    content = content.replace("import kotlinx.coroutines.withContext", "import kotlinx.coroutines.withContext\nimport kotlinx.coroutines.launch\nimport kotlinx.coroutines.Dispatchers")

new_cctv = '''fun CctvViewerDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    var cctvIp by remember { mutableStateOf("192.168.1.100") }
    var diagResult by remember { mutableStateOf("") }
    var isDiagnosing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .windowInsetsPadding(WindowInsets.navigationBars),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("CCTV Diagnostic Tool", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text("Mendiagnosis koneksi real-time ke Kamera IP CCTV di jaringan Anda.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = cctvIp,
                    onValueChange = { cctvIp = it },
                    label = { Text("IP Kamera CCTV") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                Button(
                    onClick = {
                        isDiagnosing = true
                        scope.launch {
                            diagResult = "Menghubungkan ke $cctvIp...\n"
                            withContext(Dispatchers.IO) {
                                val pingOk = com.example.domain.NetworkEngine.checkPort(cctvIp, 80, 1000) || com.example.domain.NetworkEngine.pingHost(cctvIp, 1000) > 0
                                val rtspOpen = com.example.domain.NetworkEngine.checkPort(cctvIp, 554, 1000)
                                val httpOpen = com.example.domain.NetworkEngine.checkPort(cctvIp, 80, 1000)
                                val httpsOpen = com.example.domain.NetworkEngine.checkPort(cctvIp, 443, 1000)
                                
                                if (!pingOk && !rtspOpen && !httpOpen && !httpsOpen) {
                                    diagResult += "Status: OFFLINE / MATI TOTAL.\nKamera tidak merespons di IP ini. Cek kabel power atau NVR."
                                } else {
                                    diagResult += "Status: ONLINE\n"
                                    if (rtspOpen) diagResult += "Port 554 (RTSP) TERBUKA: Kamera memancarkan live stream.\n"
                                    else diagResult += "Port 554 (RTSP) TERTUTUP: Gagal menarik live video.\n"
                                    
                                    if (httpOpen || httpsOpen) diagResult += "Web Config (HTTP/HTTPS) TERBUKA: Panel admin bisa diakses.\n"
                                }
                            }
                            isDiagnosing = false
                        }
                    },
                    enabled = !isDiagnosing,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonThreat, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Diagnosa")
                }
            }
            
            if (diagResult.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = diagResult,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}'''

content = re.sub(r'fun CctvViewerDialog.*?\}\n    \}\n\}', new_cctv, content, flags=re.DOTALL)

with open('app/src/main/java/com/example/ui/FeatureDialogsInfrastructure.kt', 'w') as f:
    f.write(content)
