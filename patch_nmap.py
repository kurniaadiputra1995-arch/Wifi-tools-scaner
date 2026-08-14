import re
with open('app/src/main/java/com/example/ui/FeatureDialogsAdvanced.kt', 'r') as f:
    content = f.read()

new_nmap = '''@Composable
fun NmapEngineDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    var isScanning by remember { mutableStateOf(false) }
    var targetIp by remember { mutableStateOf("192.168.1.1") }
    var logText by remember { mutableStateOf("Ready to initiate REAL TCP Connect Scan...\n") }
    val scope = rememberCoroutineScope()
    
    GenericDialogLayout("Network Mapper (Nmap Engine)", onDismiss) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, contentDescription = "Warning", tint = CrimsonThreat)
            Spacer(Modifier.width(8.dp))
            Text("PERINGATAN: Pemindaian TCP Port ini adalah operasi jaringan NYATA. Gunakan hanya untuk audit resmi.", fontSize = 10.sp, color = CrimsonThreat, lineHeight = 12.sp)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = targetIp,
            onValueChange = { targetIp = it },
            label = { Text("Target IP Address") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                if (isScanning) return@Button
                isScanning = true
                logText = "Starting REAL TCP Port Scan on $targetIp...\n\n"
                scope.launch {
                    val portsToScan = listOf(21, 22, 23, 53, 80, 139, 443, 445, 554, 3389, 8080, 9100)
                    withContext(Dispatchers.IO) {
                        for (port in portsToScan) {
                            try {
                                val socket = java.net.Socket()
                                socket.connect(java.net.InetSocketAddress(targetIp, port), 500)
                                socket.close()
                                logText += "[OPEN] Port $port\n"
                            } catch (e: Exception) {
                                // Port closed or timeout
                            }
                        }
                    }
                    logText += "\nScan Completed."
                    isScanning = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonThreat)
        ) {
            Text(if (isScanning) "Scanning Ports..." else "RUN REAL TCP SCAN")
        }
        Spacer(Modifier.height(12.dp))
        Surface(
            modifier = Modifier.fillMaxWidth().height(200.dp),
            color = Color.Black,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, CrimsonThreat)
        ) {
            Text(
                text = logText,
                color = Color.Green,
                fontSize = 11.sp,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}'''

content = re.sub(r'@Composable\nfun NmapEngineDialog.*?\}\n\}\n\}', new_nmap, content, flags=re.DOTALL)

with open('app/src/main/java/com/example/ui/FeatureDialogsAdvanced.kt', 'w') as f:
    f.write(content)
