package com.example.domain

data class NetworkDevice(
    val ip: String,
    val mac: String = "00:00:00:00:00:00",
    val hostname: String = "Unknown Host",
    val vendor: String = "Generic Device",
    val isOnline: Boolean = true,
    val latencyMs: Long = 0,
    val openPorts: List<Int> = emptyList(),
    val alias: String? = null,
    val deviceType: DeviceType = DeviceType.WORKSTATION
)

enum class DeviceType(val label: String) {
    ROUTER("Router / Gateway"),
    SERVER("Enterprise Server"),
    PRINTER("Network Printer"),
    CCTV("IP Camera / CCTV"),
    WORKSTATION("Desktop / Laptop"),
    MOBILE("Mobile / Tablet"),
    IOT("IoT / Embedded"),
    SWITCH("Managed Switch"),
    OTHER("Network Device")
}

data class PortScanResult(
    val port: Int,
    val serviceName: String,
    val isOpen: Boolean,
    val banner: String = "",
    val isHighRisk: Boolean = false
)

data class PingResult(
    val host: String,
    val ip: String,
    val sequence: Int,
    val timeMs: Double,
    val isSuccess: Boolean,
    val ttl: Int = 64
)

data class TracerouteHop(
    val hopNumber: Int,
    val ip: String,
    val hostname: String,
    val latencyMs: Long,
    val location: String = "Internal / Internet Gateway"
)

data class SubnetDetails(
    val ipAddress: String,
    val cidrPrefix: Int,
    val subnetMask: String,
    val wildcardMask: String,
    val networkAddress: String,
    val broadcastAddress: String,
    val firstUsableIp: String,
    val lastUsableIp: String,
    val totalHosts: Long,
    val usableHosts: Long,
    val ipBinary: String,
    val maskBinary: String
)

data class SecurityAuditReport(
    val overallScore: Int,
    val securityLevel: String, // "SECURE", "WARNING", "CRITICAL"
    val wifiSsid: String,
    val isEncrypted: Boolean,
    val encryptionType: String,
    val gatewayIp: String,
    val gatewayReachable: Boolean,
    val dnsSecure: Boolean,
    val rogueDhcpDetected: Boolean,
    val recommendations: List<String>,
    val auditTimestamp: Long = System.currentTimeMillis()
)

data class PrintServerDiagnostic(
    val hostIp: String,
    val hostName: String,
    val pingReachable: Boolean,
    val pingLatencyMs: Long,
    val port139NetBios: Boolean,
    val port445Smb: Boolean,
    val port9100RawJetDirect: Boolean,
    val wolSupported: Boolean,
    val statusSummary: String,
    val recommendation: String
)

data class CctvCameraFeed(
    val id: String,
    val name: String,
    val location: String,
    val streamUrl: String,
    val protocol: String = "RTSP",
    val resolution: String = "1080p Full HD",
    val fps: Int = 30,
    val bitrateKbps: Int = 2048,
    val isOnline: Boolean = true
)

