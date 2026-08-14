package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ScanHistoryEntity
import com.example.ui.theme.*


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineHistoryDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val history by viewModel.allHistory.collectAsState()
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Offline History Database", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("${history.size} Hasil Scan Tersimpan di Room DB", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (history.isNotEmpty()) {
                    TextButton(onClick = { viewModel.clearHistory() }) {
                        Text("Hapus Semua", color = CrimsonThreat, fontSize = 12.sp)
                    }
                }
            }

            if (history.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Belum ada riwayat scan tersimpan.", color = TitaniumText, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(history) { item ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                    Text(item.summary, fontSize = 11.sp, color = TitaniumText)
                                }
                                IconButton(onClick = { viewModel.deleteHistoryItem(item.id) }) {
                                    Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Delete", tint = CrimsonThreat, modifier = Modifier.size(18.dp))
                                }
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
fun SubnetCalculatorDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val subnetIp by viewModel.subnetIpInput.collectAsState()
    val cidr by viewModel.subnetCidrInput.collectAsState()
    val details by viewModel.subnetResult.collectAsState()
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("IPv4 Subnet & CIDR Calculator", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = subnetIp,
                    onValueChange = { viewModel.updateSubnet(it, cidr) },
                    label = { Text("IP Address") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NeonCyan.copy(alpha = 0.2f),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Text("/$cidr", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NeonCyan, modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp))
                }
            }

            Text("Prefix Subnet Mask (CIDR /1 s/d /32):", fontSize = 11.sp, color = TitaniumText)
            Slider(
                value = cidr.toFloat(),
                onValueChange = { viewModel.updateSubnet(subnetIp, it.toInt()) },
                valueRange = 1f..32f,
                steps = 30,
                colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
            )

            // Calculation Results
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CalcRow("Subnet Mask:", details.subnetMask)
                    CalcRow("Wildcard Mask:", details.wildcardMask)
                    CalcRow("Network Address:", details.networkAddress)
                    CalcRow("Broadcast Address:", details.broadcastAddress)
                    CalcRow("Usable Range:", "${details.firstUsableIp} - ${details.lastUsableIp}")
                    CalcRow("Total Usable Hosts:", "${details.usableHosts} Hosts")
                }
            }
        }
    }
}

@Composable
fun CalcRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 11.sp, color = TitaniumText)
        Text(value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityAuditDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val report by viewModel.securityAuditReport.collectAsState()
    val isAuditing by viewModel.isAuditing.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()

    LaunchedEffect(Unit) {
        if (report == null) {
            viewModel.runSecurityAudit()
        }
    }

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
            Text("Network Security Posture Audit", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

            if (isAuditing) {
                Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(color = CrimsonThreat)
                        Text("Sedang mengaudit parameter keamanan Wi-Fi & Gateway...", fontSize = 12.sp, color = TitaniumText)
                    }
                }
            } else {
                report?.let { audit ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(EmeraldMatrix, NeonCyan)), width = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text("Skor Keamanan Jaringan", fontSize = 12.sp, color = TitaniumText)
                                    Text("${audit.overallScore}/100", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldMatrix)
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = EmeraldMatrix.copy(alpha = 0.2f)) {
                                    Text(audit.securityLevel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldMatrix, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                            }
                            Text("Tipe Enkripsi: ${audit.encryptionType}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Text("Rekomendasi Keamanan & Hardening:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(audit.recommendations) { rec ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isDark) CyberCardDark.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Shield, contentDescription = null, tint = EmeraldMatrix, modifier = Modifier.size(16.dp))
                                    Text(rec, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { viewModel.runSecurityAudit() },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Jalankan Ulang Audit Keamanan", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceAliasDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val aliases by viewModel.allAliases.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()
    var editIp by remember { mutableStateOf("192.168.1.10") }
    var editName by remember { mutableStateOf("Printer Host HRD") }
    var editCategory by remember { mutableStateOf("PRINTER") }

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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Device Alias (Ubah & Tag Nama Perangkat)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

            OutlinedTextField(
                value = editIp,
                onValueChange = { editIp = it },
                label = { Text("IP Address") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )

            OutlinedTextField(
                value = editName,
                onValueChange = { editName = it },
                label = { Text("Nama Kustom (cth: Server Database Oracle)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )

            Button(
                onClick = {
                    viewModel.saveDeviceAlias(editIp, "", editName, editCategory, "Custom tag by admin")
                    editIp = ""
                    editName = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan Alias ke Database", fontWeight = FontWeight.Bold)
            }

            Text("Daftar Alias Tersimpan:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(aliases) { item ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(item.customName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text("IP: ${item.ip} • ${item.category}", fontSize = 10.sp, color = TitaniumText)
                            }
                            IconButton(onClick = { viewModel.deleteDeviceAlias(item.ip) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonThreat, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
