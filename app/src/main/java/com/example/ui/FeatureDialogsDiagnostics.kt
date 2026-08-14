package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.NetworkDevice
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WifiScannerDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val devices by viewModel.scannedDevices.collectAsState()
    val isScanning by viewModel.isScanningWifi.collectAsState()
    val progress by viewModel.wifiScanProgress.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CyberSurfaceDark else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .windowInsetsPadding(WindowInsets.navigationBars),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Wi-Fi Subnet Scanner",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${devices.size} Perangkat Ditemukan di Subnet",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { viewModel.startWifiScan() },
                    enabled = !isScanning,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.Black, strokeWidth = 2.dp)
                    } else {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Scan", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mulai Scan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (isScanning) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = NeonCyan,
                    trackColor = CyberSurfaceVariantDark,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp))
                )
            }

            // Devices List
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(devices) { device ->
                    DeviceRowItem(device = device, isDark = isDark)
                }
            }
        }
    }
}

@Composable
fun DeviceRowItem(device: NetworkDevice, isDark: Boolean) {
    val clipboard = LocalClipboardManager.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(listOf(NeonCyan.copy(alpha = 0.2f), Color.Transparent)),
            width = 1.dp
        ),
        modifier = Modifier.fillMaxWidth().clickable {
            clipboard.setText(AnnotatedString(device.ip))
        }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (device.isOnline) EmeraldMatrix.copy(alpha = 0.15f) else CrimsonThreat.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (device.deviceType.name) {
                        "ROUTER" -> Icons.Default.Router
                        "PRINTER" -> Icons.Default.Print
                        "CCTV" -> Icons.Default.Videocam
                        "SERVER" -> Icons.Default.Dns
                        else -> Icons.Default.Computer
                    },
                    contentDescription = null,
                    tint = if (device.isOnline) EmeraldMatrix else CrimsonThreat,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = device.alias ?: device.hostname,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (device.alias != null) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = NeonCyan.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "ALIAS",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonCyan,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "IP: ${device.ip} • MAC: ${device.mac}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Vendor: ${device.vendor}",
                    fontSize = 10.sp,
                    color = TitaniumText
                )
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (device.isOnline) EmeraldMatrix.copy(alpha = 0.15f) else CrimsonThreat.copy(alpha = 0.15f)
            ) {
                Text(
                    text = if (device.isOnline) "${device.latencyMs}ms" else "Offline",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (device.isOnline) EmeraldMatrix else CrimsonThreat,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PingTesterDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val target by viewModel.pingTarget.collectAsState()
    val isPinging by viewModel.isPinging.collectAsState()
    val history by viewModel.pingHistoryList.collectAsState()
    val avgMs by viewModel.pingAvgMs.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CyberSurfaceDark else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .windowInsetsPadding(WindowInsets.navigationBars),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Ping Latency Tester", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = target,
                    onValueChange = { viewModel.pingTarget.value = it },
                    label = { Text("Target IP / Host") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                Button(
                    onClick = {
                        if (isPinging) viewModel.stopPing() else viewModel.startPingTest(target)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPinging) CrimsonThreat else EmeraldMatrix,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text(if (isPinging) "Stop" else "Ping", fontWeight = FontWeight.Bold)
                }
            }

            // Stat Summary Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f).padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Rata-Rata Latensi", fontSize = 10.sp, color = TitaniumText)
                        Text("${"%.1f".format(avgMs)} ms", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EmeraldMatrix)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f).padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Packet Loss", fontSize = 10.sp, color = TitaniumText)
                        Text("0.0%", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
                    }
                }
            }

            // Ping Log
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(history) { item ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isDark) CyberCardDark.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Seq #${item.sequence} -> ${item.host}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text("${"%.1f".format(item.timeMs)} ms", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldMatrix)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortScannerDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val target by viewModel.portScanTarget.collectAsState()
    val isScanning by viewModel.isPortScanning.collectAsState()
    val results by viewModel.portScanResults.collectAsState()
    val progress by viewModel.portScanProgress.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CyberSurfaceDark else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .windowInsetsPadding(WindowInsets.navigationBars),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Enterprise Port Scanner", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = target,
                    onValueChange = { viewModel.portScanTarget.value = it },
                    label = { Text("Target IP (cth: 192.168.1.1)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                Button(
                    onClick = { viewModel.startPortScan(target) },
                    enabled = !isScanning,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberPurple, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text(if (isScanning) "Scanning..." else "Scan Ports", fontWeight = FontWeight.Bold)
                }
            }

            if (isScanning) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = CyberPurple,
                    trackColor = CyberSurfaceVariantDark,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp))
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 340.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(results) { port ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (port.isHighRisk) CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(CrimsonThreat, Color.Transparent))) else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("Port ${port.port} (${port.serviceName})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                    if (port.isHighRisk) {
                                        Surface(shape = RoundedCornerShape(4.dp), color = CrimsonThreat.copy(alpha = 0.2f)) {
                                            Text("VULNERABLE", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = CrimsonThreat, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                        }
                                    }
                                }
                                Text(port.banner, fontSize = 11.sp, color = TitaniumText)
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (port.isOpen) EmeraldMatrix.copy(alpha = 0.15f) else TitaniumText.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = if (port.isOpen) "OPEN" else "CLOSED",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (port.isOpen) EmeraldMatrix else TitaniumText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeedTestDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val isTesting by viewModel.isSpeedTesting.collectAsState()
    val dlSpeed by viewModel.downloadSpeed.collectAsState()
    val ulSpeed by viewModel.uploadSpeed.collectAsState()
    val ping by viewModel.speedTestPing.collectAsState()
    val phase by viewModel.speedTestPhase.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CyberSurfaceDark else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .windowInsetsPadding(WindowInsets.navigationBars),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Enterprise Internet Speed Test", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

            // Speedometer Gauge Visualizer
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .background(if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant)
                    .border(2.dp, Brush.sweepGradient(listOf(ElectricBlue, NeonCyan, EmeraldMatrix, ElectricBlue)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "%.1f".format(dlSpeed),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NeonCyan
                    )
                    Text("Mbps Download", fontSize = 11.sp, color = TitaniumText)
                }
            }

            Text(text = phase, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GoogleYellow)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Upload Speed", fontSize = 11.sp, color = TitaniumText)
                        Text("${"%.1f".format(ulSpeed)} Mbps", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EmeraldMatrix)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Ping Latency", fontSize = 11.sp, color = TitaniumText)
                        Text("$ping ms", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ElectricBlue)
                    }
                }
            }

            Button(
                onClick = { viewModel.startSpeedTest() },
                enabled = !isTesting,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(if (isTesting) "Menguji Kecepatan..." else "Mulai Uji Kecepatan", fontWeight = FontWeight.Bold)
            }
        }
    }
}
