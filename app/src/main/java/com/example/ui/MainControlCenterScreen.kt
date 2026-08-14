package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

@Composable
fun MainControlCenterScreen(
    viewModel: MainViewModel
) {
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val activeDialog by viewModel.activeDialog.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val wifiSsid by viewModel.wifiSsid.collectAsState()
    val localIp by viewModel.localIp.collectAsState()
    val gatewayIp by viewModel.gatewayIp.collectAsState()
    val publicIp by viewModel.publicIpAddress.collectAsState()
    val securityScore by viewModel.securityScore.collectAsState()
    val scannedDevices by viewModel.scannedDevices.collectAsState()

    // Filter 24 features based on search query and category
    val allFeatures = remember { FeatureType.values().toList() }
    val filteredFeatures = remember(selectedCategory, searchQuery) {
        allFeatures.filter { feat ->
            val matchCategory = selectedCategory == FeatureCategory.ALL || feat.category == selectedCategory
            val matchSearch = searchQuery.isBlank() ||
                    feat.title.contains(searchQuery, ignoreCase = true) ||
                    feat.subtitle.contains(searchQuery, ignoreCase = true)
            matchCategory && matchSearch
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top Enterprise Telemetry & Controls
            DashboardVisualizerHeader(isDarkTheme = isDarkTheme, devices = scannedDevices)
            
            // Grid of Feature Cards
            FeatureCardGrid(
                isDarkTheme = isDarkTheme,
                features = filteredFeatures,
                onFeatureClick = { feat ->
                    viewModel.openDialog(feat)
                },
                modifier = Modifier.weight(1f)
            )
        }

        // Active Feature Dialog Router
        activeDialog?.let { type ->
            when (type) {
                FeatureType.WIFI_SCANNER -> WifiScannerDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.ROUTER_DHCP_MONITOR -> DeepRouterMonitorDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.PRINT_SERVER -> PrintServerDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.CCTV_VIEWER -> CctvViewerDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.OFFLINE_HISTORY -> OfflineHistoryDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.PING_TESTER -> PingTesterDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.PORT_SCANNER -> PortScannerDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.TRACEROUTE -> TracerouteDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.SPEED_TEST -> SpeedTestDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.ROUTER_SETUP -> RouterSetupDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.WIFI_SIGNAL_METER -> WifiSignalMeterDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.PUBLIC_IP -> PublicIpDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.DNS_LOOKUP -> DnsLookupDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.WHOIS_LOOKUP -> WhoisLookupDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.SUBNET_CALCULATOR -> SubnetCalculatorDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.WAKE_ON_LAN -> WakeOnLanDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.MAC_LOOKUP -> MacLookupDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.DATA_USAGE -> DataUsageDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.BLUETOOTH_SCANNER -> BluetoothScannerDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.DEVICE_ALIAS -> DeviceAliasDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.EXPORT_DATA -> ExportDataDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.SECURITY_AUDIT -> SecurityAuditDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.THEME_TOGGLE -> { /* handled inline in viewModel */ }
                FeatureType.NETWORK_INTERFACES -> NetworkInterfacesDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.SSL_CHECKER -> SslCheckerDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.HTTP_HEADERS -> HttpHeadersDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.IP_GEOLOCATION -> IpGeoDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.HASH_CALCULATOR -> HashCalcDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.PASSWORD_GEN -> PasswordGenDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.BASE64_ENC_DEC -> Base64Dialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.URL_ENCODER -> UrlEncoderDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.BANNER_GRABBER -> BannerGrabberDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.DEVICE_INFO -> DeviceInfoDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.INVENTORY_DB -> InventoryDbDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.NMAP_ENGINE -> NmapEngineDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.AI_ADVISOR -> AiAdvisorDialog(viewModel, onDismiss = { viewModel.closeDialog() })
            }
        }
    }
}
