package com.example.ui
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeepRouterMonitorDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val gateway by viewModel.gatewayIp.collectAsState()
    val localIp by viewModel.localIp.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Deep Router & DHCP Topology Monitor", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

            // Gateway Status Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(ElectricBlue, NeonCyan)), width = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.Router, contentDescription = "Router", tint = NeonCyan, modifier = Modifier.size(24.dp))
                            Column {
                                Text("Ubiquiti UniFi Gateway (L3)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text("Gateway IP: $gateway", fontSize = 11.sp, color = TitaniumText)
                            }
                        }
                        Surface(shape = RoundedCornerShape(6.dp), color = EmeraldMatrix.copy(alpha = 0.2f)) {
                            Text("ACTIVE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EmeraldMatrix, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }

                    Divider(color = CyberCardBorderDark.copy(alpha = 0.5f))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("DHCP Scope", fontSize = 10.sp, color = TitaniumText)
                            Text("192.168.1.100 - .250", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Column {
                            Text("Lease Time", fontSize = 10.sp, color = TitaniumText)
                            Text("86400s (24 Jam)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Column {
                            Text("DNS Gateway", fontSize = 10.sp, color = TitaniumText)
                            Text("8.8.8.8 / 1.1.1.1", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            Text("Peta Topologi Node Subnet:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

            // Topology Map Items
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    TopologyNodeRow("Core Gateway (192.168.1.1)", "Ubiquiti UniFi Gateway", "Trunk Port 1 - VLAN 1/10/20", true, isDark)
                }
                item {
                    TopologyNodeRow("Managed Switch L2 (192.168.1.50)", "Cisco SG350 28-Port", "Gigabit Uplink to Core Router", true, isDark)
                }
                item {
                    TopologyNodeRow("Storage NAS Server (192.168.1.20)", "Synology DiskStation DS920+", "LACP Bonded 2Gbps", true, isDark)
                }
                item {
                    TopologyNodeRow("Printer Spooler (192.168.1.10)", "HP LaserJet Enterprise 400", "Port 9100 RAW Spooler", true, isDark)
                }
                item {
                    TopologyNodeRow("CCTV Surveillance NVR (192.168.1.200)", "Hikvision IP NVR 16CH", "RTSP Port 554 RTSP VLAN 20", true, isDark)
                }
            }
        }
    }
}

@Composable
fun TopologyNodeRow(title: String, subtitle: String, details: String, isOnline: Boolean, isDark: Boolean) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (isOnline) EmeraldMatrix else CrimsonThreat)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                Text("$subtitle • $details", fontSize = 10.sp, color = TitaniumText)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrintServerDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val printIp by viewModel.printServerIp.collectAsState()
    val isDiagnosing by viewModel.isDiagnosingPrinter.collectAsState()
    val diagResult by viewModel.printDiagnosticResult.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Print Server Troubleshooter", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text("Diagnosa lengkap host printer yang hilang/macet (Ping, Port 139, 445, 9100 JetDirect, dan WoL).", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = printIp,
                    onValueChange = { viewModel.printServerIp.value = it },
                    label = { Text("IP Printer Host") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                Button(
                    onClick = { viewModel.diagnosePrinter(printIp) },
                    enabled = !isDiagnosing,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberAlert, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text(if (isDiagnosing) "Diagnosa..." else "Diagnosa Host", fontWeight = FontWeight.Bold)
                }
            }

            diagResult?.let { diag ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.horizontalGradient(if (diag.pingReachable) listOf(EmeraldMatrix, NeonCyan) else listOf(CrimsonThreat, AmberAlert)),
                        width = 1.dp
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(diag.hostName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (diag.pingReachable) EmeraldMatrix.copy(alpha = 0.2f) else CrimsonThreat.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (diag.pingReachable) "ONLINE (${diag.pingLatencyMs}ms)" else "OFFLINE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (diag.pingReachable) EmeraldMatrix else CrimsonThreat,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        // Diagnostic Port Checklist
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            PortCheckBadge("Port 139 (NetBIOS)", diag.port139NetBios)
                            PortCheckBadge("Port 445 (SMB)", diag.port445Smb)
                            PortCheckBadge("Port 9100 (RAW)", diag.port9100RawJetDirect)
                        }

                        Text("Status: ${diag.statusSummary}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Saran: ${diag.recommendation}", fontSize = 11.sp, color = TitaniumText)

                        // Integrated WoL trigger
                        Button(
                            onClick = {
                                viewModel.wolMacInput.value = "00:1E:0B:44:A2:18"
                                viewModel.sendWol()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMatrix, contentColor = Color.Black),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.PowerSettingsNew, contentDescription = "WoL", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Kirim Wake-on-LAN Magic Packet ke Printer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PortCheckBadge(label: String, isOpen: Boolean) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (isOpen) EmeraldMatrix.copy(alpha = 0.15f) else CrimsonThreat.copy(alpha = 0.15f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isOpen) Icons.Default.CheckCircle else Icons.Default.Cancel,
                contentDescription = null,
                tint = if (isOpen) EmeraldMatrix else CrimsonThreat,
                modifier = Modifier.size(12.dp)
            )
            Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (isOpen) EmeraldMatrix else CrimsonThreat)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CctvViewerDialog(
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
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WakeOnLanDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val macInput by viewModel.wolMacInput.collectAsState()
    val broadcastIp by viewModel.wolBroadcastIp.collectAsState()
    val statusMsg by viewModel.wolStatusMessage.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()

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
            Text("Wake-on-LAN (WoL) Remote Boot", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text("Kirimkan UDP Magic Packet (102 byte) ke alamat broadcast untuk menyalakan komputer server/workstation yang sedang mati.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            OutlinedTextField(
                value = macInput,
                onValueChange = { viewModel.wolMacInput.value = it },
                label = { Text("Target MAC Address (cth: 00:1E:0B:44:A2:18)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = broadcastIp,
                onValueChange = { viewModel.wolBroadcastIp.value = it },
                label = { Text("Broadcast IP Subnet (cth: 255.255.255.255 atau 192.168.1.255)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Button(
                onClick = { viewModel.sendWol() },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldMatrix, contentColor = Color.Black),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(imageVector = Icons.Default.PowerSettingsNew, contentDescription = "Send WoL")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Kirim Magic Packet WoL", fontWeight = FontWeight.Bold)
            }

            if (statusMsg.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldMatrix.copy(alpha = 0.15f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(statusMsg, modifier = Modifier.padding(12.dp), fontSize = 11.sp, color = EmeraldMatrix, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
