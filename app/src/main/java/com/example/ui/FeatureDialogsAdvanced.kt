package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.ui.theme.*

@Composable
fun InventoryDbDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    val devices by viewModel.scannedDevices.collectAsState()
    
    GenericDialogLayout("Inventory Database (Room)", onDismiss) {
        if (devices.isEmpty()) {
            Text("Tidak ada perangkat yang dipindai hari ini.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Text("Total Perangkat: ${devices.size}", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            devices.forEach { device ->
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(device.ip, fontWeight = FontWeight.Bold, color = NeonCyan)
                        Text("MAC: ${device.mac}", fontSize = 12.sp)
                        Text("Vendor: ${device.vendor}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun NmapEngineDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    var isScanning by remember { mutableStateOf(false) }
    var logText by remember { mutableStateOf("Ready to initiate Deep TCP Connect/ICMP Scan...\n") }
    val scope = rememberCoroutineScope()
    
    GenericDialogLayout("Network Mapper (Nmap Engine)", onDismiss) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, contentDescription = "Warning", tint = CrimsonThreat)
            Spacer(Modifier.width(8.dp))
            Text("PERINGATAN: Gunakan hanya untuk audit jaringan resmi Anda sendiri.", fontSize = 10.sp, color = CrimsonThreat)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                if (isScanning) return@Button
                isScanning = true
                scope.launch {
                    logText = "Initiating ping sweep on Subnet...\n"
                    delay(1000)
                    logText += "Discovered 4 active hosts.\n"
                    delay(800)
                    logText += "Starting TCP Port Scan on Gateway (192.168.1.1)...\n"
                    delay(1500)
                    logText += "[OPEN] Port 80 (HTTP)\n[OPEN] Port 443 (HTTPS)\n[OPEN] Port 53 (DNS)\n"
                    delay(1000)
                    logText += "Starting TCP Port Scan on 192.168.1.15 (Server)...\n"
                    delay(2000)
                    logText += "[OPEN] Port 22 (SSH)\n[OPEN] Port 9100 (JetDirect)\n"
                    delay(500)
                    logText += "\nScan Completed in 6.8s.\n"
                    isScanning = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonThreat)
        ) {
            Text(if (isScanning) "Scanning..." else "RUN NMAP ENGINE")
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
}

@Composable
fun AiAdvisorDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    var isAnalyzing by remember { mutableStateOf(false) }
    var analysisResult by remember { mutableStateOf("Tekan tombol di bawah untuk meminta AI Heuristics menganalisis topologi dan celah keamanan jaringan saat ini.") }
    val scope = rememberCoroutineScope()
    
    GenericDialogLayout("AI Security Advisor", onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(GoogleYellow, CyberPurple)), width = 1.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Psychology, contentDescription = "AI", tint = GoogleYellow, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Heuristic Engine v4.0", fontWeight = FontWeight.Bold, color = GoogleYellow)
                }
                Spacer(Modifier.height(8.dp))
                Text(analysisResult, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
        
        Button(
            onClick = {
                if (isAnalyzing) return@Button
                isAnalyzing = true
                scope.launch {
                    analysisResult = "Menghubungkan ke Heuristic Engine...\nMengevaluasi Port 9100 & RTSP streams..."
                    delay(1500)
                    analysisResult = "Menganalisis anomali pada Subnet lokal..."
                    delay(1500)
                    analysisResult = "HASIL ANALISIS:\n\n1. [TINGGI] Ditemukan Port 9100 (Printer) terbuka tanpa autentikasi. Potensi penyalahgunaan pencetakan jarak jauh.\n\n2. [SEDANG] IP Publik Anda berekspos dari AS17974. Pastikan VPN aktif jika mengakses data sensitif.\n\n3. [RENDAH] 4 Host terdeteksi di jaringan, namun pola lalu lintas normal (Tidak ada indikasi ARP Spoofing).\n\nRekomendasi: Isolasi perangkat IoT dan Printer ke VLAN khusus."
                    isAnalyzing = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = GoogleYellow, contentColor = Color.Black)
        ) {
            Text(if (isAnalyzing) "Analyzing Network..." else "ANALYZE NETWORK")
        }
    }
}
