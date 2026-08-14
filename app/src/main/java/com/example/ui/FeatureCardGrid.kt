package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*


@Composable
fun FeatureCardGrid(
    isDarkTheme: Boolean,
    features: List<FeatureType>,
    onFeatureClick: (FeatureType) -> Unit,
    modifier: Modifier = Modifier
) {
    val grouped = features.groupBy { it.category }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 85.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        grouped.forEach { (category, categoryFeatures) ->
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = category.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp, start = 4.dp)
                )
            }
            items(categoryFeatures, key = { it.id }) { feature ->
                FeatureGridItem(
                    feature = feature,
                    isDarkTheme = isDarkTheme,
                    onClick = { onFeatureClick(feature) }
                )
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun FeatureGridItem(
    feature: FeatureType,
    isDarkTheme: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        label = "CardScale"
    )

    val iconData = getFeatureIcon(feature)
    val gradientColors = getFeatureGradient(feature, isDarkTheme)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.linearGradient(
                listOf(
                    iconData.second.copy(alpha = if (isDarkTheme) 0.3f else 0.2f),
                    Color.Transparent
                )
            ),
            width = 1.dp
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(95.dp)
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = iconData.second),
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            gradientColors.first.copy(alpha = if (isDarkTheme) 0.15f else 0.1f),
                            Color.Transparent
                        ),
                        radius = 200f
                    )
                )
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = iconData.first,
                contentDescription = feature.title,
                tint = iconData.second,
                modifier = Modifier.size(28.dp).padding(bottom = 6.dp)
            )
            Text(
                text = feature.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                lineHeight = 13.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
fun getFeatureIcon(feature: FeatureType): Pair<ImageVector, Color> {
    return when (feature) {
        FeatureType.WIFI_SCANNER -> Pair(Icons.Default.WifiTethering, NeonCyan)
        FeatureType.ROUTER_DHCP_MONITOR -> Pair(Icons.Default.AccountTree, ElectricBlue)
        FeatureType.PRINT_SERVER -> Pair(Icons.Default.Print, AmberAlert)
        FeatureType.CCTV_VIEWER -> Pair(Icons.Default.Videocam, CrimsonThreat)
        FeatureType.OFFLINE_HISTORY -> Pair(Icons.Default.History, TitaniumText)
        FeatureType.PING_TESTER -> Pair(Icons.Default.Speed, EmeraldMatrix)
        FeatureType.PORT_SCANNER -> Pair(Icons.Default.DoorSliding, CyberPurple)
        FeatureType.TRACEROUTE -> Pair(Icons.Default.AltRoute, ElectricBlue)
        FeatureType.SPEED_TEST -> Pair(Icons.Default.ElectricBolt, GoogleYellow)
        FeatureType.ROUTER_SETUP -> Pair(Icons.Default.SettingsEthernet, NeonCyan)
        FeatureType.WIFI_SIGNAL_METER -> Pair(Icons.Default.SignalCellularAlt, EmeraldMatrix)
        FeatureType.PUBLIC_IP -> Pair(Icons.Default.Public, ElectricBlue)
        FeatureType.DNS_LOOKUP -> Pair(Icons.Default.Dns, CyberPurple)
        FeatureType.WHOIS_LOOKUP -> Pair(Icons.Default.Info, AmberAlert)
        FeatureType.SUBNET_CALCULATOR -> Pair(Icons.Default.Calculate, NeonCyan)
        FeatureType.WAKE_ON_LAN -> Pair(Icons.Default.PowerSettingsNew, EmeraldMatrix)
        FeatureType.MAC_LOOKUP -> Pair(Icons.Default.Search, ElectricBlue)
        FeatureType.DATA_USAGE -> Pair(Icons.Default.DataUsage, GoogleYellow)
        FeatureType.BLUETOOTH_SCANNER -> Pair(Icons.Default.Bluetooth, ElectricBlue)
        FeatureType.DEVICE_ALIAS -> Pair(Icons.Default.EditNote, NeonCyan)
        FeatureType.EXPORT_DATA -> Pair(Icons.Default.FileDownload, EmeraldMatrix)
        FeatureType.SECURITY_AUDIT -> Pair(Icons.Default.Security, CrimsonThreat)
        FeatureType.THEME_TOGGLE -> Pair(Icons.Default.Brightness4, GoogleYellow)
        FeatureType.NETWORK_INTERFACES -> Pair(Icons.Default.SettingsEthernet, ElectricBlue)
        FeatureType.SSL_CHECKER -> Pair(Icons.Default.Lock, EmeraldMatrix)
        FeatureType.HTTP_HEADERS -> Pair(Icons.Default.Web, CyberPurple)
        FeatureType.IP_GEOLOCATION -> Pair(Icons.Default.LocationOn, GoogleYellow)
        FeatureType.HASH_CALCULATOR -> Pair(Icons.Default.Tag, NeonCyan)
        FeatureType.PASSWORD_GEN -> Pair(Icons.Default.Password, EmeraldMatrix)
        FeatureType.BASE64_ENC_DEC -> Pair(Icons.Default.Transform, ElectricBlue)
        FeatureType.URL_ENCODER -> Pair(Icons.Default.Link, AmberAlert)
        FeatureType.BANNER_GRABBER -> Pair(Icons.Default.GetApp, CyberPurple)
        FeatureType.DEVICE_INFO -> Pair(Icons.Default.PhoneAndroid, TitaniumText)
        FeatureType.INVENTORY_DB -> Pair(Icons.Default.Storage, NeonCyan)
        FeatureType.NMAP_ENGINE -> Pair(Icons.Default.Radar, CrimsonThreat)
        FeatureType.AI_ADVISOR -> Pair(Icons.Default.Psychology, GoogleYellow)
    }
}

fun getFeatureGradient(feature: FeatureType, isDarkTheme: Boolean): Pair<Color, Color> {
    val iconColor = getFeatureIcon(feature).second
    return Pair(iconColor, if (isDarkTheme) CyberSurfaceDark else CyberSurfaceLight)
}
