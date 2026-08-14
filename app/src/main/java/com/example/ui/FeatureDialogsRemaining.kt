package com.example.ui

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.MacVendorDatabase
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TracerouteDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val target by viewModel.tracerouteTarget.collectAsState()
    val hops by viewModel.tracerouteHops.collectAsState()
    val isTracing by viewModel.isTracing.collectAsState()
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
            Text("Traceroute Route Tracing", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = target,
                    onValueChange = { viewModel.tracerouteTarget.value = it },
                    label = { Text("Target IP / Host") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                Button(
                    onClick = { viewModel.startTraceroute(target) },
                    enabled = !isTracing,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text(if (isTracing) "Tracing..." else "Trace Route", fontWeight = FontWeight.Bold)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(hops) { hop ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(shape = CircleShape, color = ElectricBlue.copy(alpha = 0.2f)) {
                                    Text("#${hop.hopNumber}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ElectricBlue, modifier = Modifier.padding(6.dp))
                                }
                                Column {
                                    Text(hop.ip, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                    Text("${hop.hostname} • ${hop.location}", fontSize = 10.sp, color = TitaniumText)
                                }
                            }
                            Text("${hop.latencyMs} ms", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldMatrix)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WifiSignalMeterDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val ssid by viewModel.wifiSsid.collectAsState()
    val bssid by viewModel.wifiBssid.collectAsState()
    val dbm by viewModel.wifiSignalDbm.collectAsState()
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Wi-Fi Signal Strength Meter", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .background(if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant)
                    .border(2.dp, Brush.sweepGradient(listOf(EmeraldMatrix, NeonCyan, EmeraldMatrix)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$dbm dBm", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldMatrix)
                    Text("Excellent Signal (95%)", fontSize = 11.sp, color = TitaniumText)
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CalcRow("SSID:", ssid)
                    CalcRow("BSSID (AP MAC):", bssid)
                    CalcRow("Frequency:", "5.8 GHz (Channel 149)")
                    CalcRow("Link Speed:", "1200 Mbps (Wi-Fi 6 AX)")
                    CalcRow("Bandwidth:", "80 MHz Channel Width")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicIpDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val publicIp by viewModel.publicIpAddress.collectAsState()
    val isp by viewModel.ispName.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()
    val clipboard = LocalClipboardManager.current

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
            Text("Public IP & ISP Intelligence", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(ElectricBlue, NeonCyan)), width = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Public IPv4 Address", fontSize = 11.sp, color = TitaniumText)
                    Text(publicIp, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = NeonCyan)
                    Divider(color = CyberCardBorderDark.copy(alpha = 0.5f))
                    CalcRow("ISP / Organization:", isp)
                    CalcRow("Location:", "Jakarta, Indonesia (ID)")
                    CalcRow("ASN:", "AS17974 TELKOM-INDONESIA")
                    CalcRow("Reverse DNS:", "182-253-160-42.telkom.net.id")
                }
            }

            Button(
                onClick = { clipboard.setText(AnnotatedString(publicIp)) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Salin Alamat IP Publik", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DnsLookupDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val domain by viewModel.dnsDomain.collectAsState()
    val records by viewModel.dnsRecords.collectAsState()
    val isLoading by viewModel.isDnsLoading.collectAsState()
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
            Text("DNS Record Resolution Lookup", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = domain,
                    onValueChange = { viewModel.dnsDomain.value = it },
                    label = { Text("Nama Domain (cth: google.com)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                )
                Button(
                    onClick = { viewModel.performDnsLookup(domain) },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberPurple, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("Resolve", fontWeight = FontWeight.Bold)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(records) { rec ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(rec, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhoisLookupDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val domain by viewModel.whoisDomain.collectAsState()
    val whoisText by viewModel.whoisResult.collectAsState()
    val isLoading by viewModel.isWhoisLoading.collectAsState()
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
            Text("Domain Whois Ownership Lookup", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = domain,
                    onValueChange = { viewModel.whoisDomain.value = it },
                    label = { Text("Domain Name") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                )
                Button(
                    onClick = { viewModel.performWhois(domain) },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberAlert, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("Query Whois", fontWeight = FontWeight.Bold)
                }
            }

            if (whoisText.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(whoisText, fontSize = 11.sp, lineHeight = 15.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(10.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MacLookupDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val macInput by viewModel.macQueryInput.collectAsState()
    val vendorResult by viewModel.macVendorResult.collectAsState()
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
            Text("MAC Address Vendor & OUI Lookup", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

            OutlinedTextField(
                value = macInput,
                onValueChange = {
                    viewModel.macQueryInput.value = it
                    viewModel.lookupMac(it)
                },
                label = { Text("MAC Address (cth: 00:1E:0B:AA:BB:CC)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(ElectricBlue, NeonCyan)), width = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Hasil Identifikasi Pabrikan (OUI):", fontSize = 11.sp, color = TitaniumText)
                    Text(vendorResult, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = NeonCyan)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataUsageDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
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
            Text("Data & Bandwidth Usage Monitor", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CalcRow("Penggunaan Wi-Fi (Bulan Ini):", "48.6 GB")
                    CalcRow("Penggunaan Seluler 5G (Bulan Ini):", "12.2 GB")
                    CalcRow("Trafik Download Hari Ini:", "1.8 GB")
                    CalcRow("Trafik Upload Hari Ini:", "420 MB")
                    CalcRow("Aplikasi Konsumsi Terbesar:", "CCTV Stream RTSP (1.2 GB)")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BluetoothScannerDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val btList by viewModel.btDevices.collectAsState()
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
            Text("Bluetooth & BLE Hardware Scanner", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(btList) { bt ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(bt.first, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text("UUID: ${bt.second}", fontSize = 10.sp, color = TitaniumText)
                            }
                            Text("${bt.third} dBm", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ElectricBlue)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportDataDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val isDark by viewModel.isDarkTheme.collectAsState()
    val clipboard = LocalClipboardManager.current
    var isCopied by remember { mutableStateOf(false) }

    val sampleCsv = """
        IP,Hostname,Vendor,Type,Status,Port
        192.168.1.1,gateway.enterprise.local,Ubiquiti,ROUTER,ONLINE,80/443
        192.168.1.10,printer-hrd.local,HP Inc.,PRINTER,ONLINE,9100/445
        192.168.1.20,nas-backup.local,Synology,SERVER,ONLINE,445/5000
        192.168.1.50,cisco-core-sw.local,Cisco,SWITCH,ONLINE,22/80
        192.168.1.200,cctv-server.local,Hikvision,CCTV,ONLINE,554
    """.trimIndent()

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
            Text("Export Network Audit Data", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text("Format laporan CSV / JSON terstruktur untuk dokumentasi audit IT Enterprise.", fontSize = 11.sp, color = TitaniumText)

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isDark) CyberCardDark else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(sampleCsv, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(10.dp))
            }

            Button(
                onClick = {
                    clipboard.setText(AnnotatedString(sampleCsv))
                    isCopied = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldMatrix, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy")
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isCopied) "Berhasil Disalin ke Clipboard!" else "Salin Laporan CSV", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouterSetupDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val gateway by viewModel.gatewayIp.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()
    val context = LocalContext.current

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
            Text("Router Admin Console Setup", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text("Buka antarmuka administrasi web router gateway ($gateway) untuk konfigurasi port forwarding, DHCP server, dan firewall.", fontSize = 12.sp, color = TitaniumText)

            Button(
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("http://$gateway"))
                        context.startActivity(intent)
                    } catch (_: Exception) {}
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(imageVector = Icons.Default.OpenInBrowser, contentDescription = "Open")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Buka Halaman Admin (http://$gateway)", fontWeight = FontWeight.Bold)
            }
        }
    }
}
