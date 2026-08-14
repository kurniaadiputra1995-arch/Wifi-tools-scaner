package com.example.domain

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.pow

object NetworkEngine {

    val COMMON_ENTERPRISE_PORTS = listOf(
        PortInfo(21, "FTP", "File Transfer Protocol", isRisk = true),
        PortInfo(22, "SSH", "Secure Shell Remote Access", isRisk = false),
        PortInfo(23, "Telnet", "Unencrypted Remote Terminal", isRisk = true),
        PortInfo(25, "SMTP", "Simple Mail Transfer Protocol", isRisk = false),
        PortInfo(53, "DNS", "Domain Name System", isRisk = false),
        PortInfo(80, "HTTP", "Web Server (Cleartext)", isRisk = true),
        PortInfo(110, "POP3", "Post Office Protocol v3", isRisk = false),
        PortInfo(139, "NetBIOS-SSN", "Windows NetBIOS Session", isRisk = true),
        PortInfo(443, "HTTPS", "Secure Web Server (TLS/SSL)", isRisk = false),
        PortInfo(445, "SMB / CIFS", "Microsoft Server Message Block", isRisk = true),
        PortInfo(554, "RTSP", "Real-Time Streaming Protocol (CCTV)", isRisk = false),
        PortInfo(1433, "MSSQL", "Microsoft SQL Server Database", isRisk = false),
        PortInfo(3306, "MySQL", "MySQL / MariaDB Database", isRisk = false),
        PortInfo(3389, "RDP", "Remote Desktop Protocol", isRisk = true),
        PortInfo(5432, "PostgreSQL", "PostgreSQL Database", isRisk = false),
        PortInfo(8080, "HTTP-Proxy", "Web Proxy / Alternate Web", isRisk = false),
        PortInfo(8443, "HTTPS-Alt", "Alternative Secure Web", isRisk = false),
        PortInfo(9100, "JetDirect/RAW", "Direct Network Print Server Stream", isRisk = false)
    )

    data class PortInfo(val port: Int, val name: String, val description: String, val isRisk: Boolean)

    fun getLocalIpAddress(): String {
        try {
            val interfaces = java.net.NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                if (iface.isLoopback || !iface.isUp) continue
                val addresses = iface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val addr = addresses.nextElement()
                    if (!addr.isLoopbackAddress && addr is java.net.Inet4Address) {
                        return addr.hostAddress ?: "192.168.1.100"
                    }
                }
            }
        } catch (_: Exception) {}
        return "192.168.1.100"
    }

    fun getGatewayIp(localIp: String): String {
        val parts = localIp.split(".")
        return if (parts.size == 4) "${parts[0]}.${parts[1]}.${parts[2]}.1" else "192.168.1.1"
    }

    suspend fun pingHost(host: String, timeoutMs: Int = 1000): Long = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        try {
            val address = InetAddress.getByName(host)
            if (address.isReachable(timeoutMs)) {
                return@withContext (System.currentTimeMillis() - start).coerceAtLeast(1)
            }
            // Fallback: Test TCP socket on port 80/443/7/53
            val socket = Socket()
            socket.connect(InetSocketAddress(address, 80), timeoutMs.coerceAtMost(600))
            socket.close()
            return@withContext (System.currentTimeMillis() - start).coerceAtLeast(1)
        } catch (_: Exception) {
            try {
                val socket = Socket()
                socket.connect(InetSocketAddress(host, 443), timeoutMs.coerceAtMost(600))
                socket.close()
                return@withContext (System.currentTimeMillis() - start).coerceAtLeast(1)
            } catch (_: Exception) {
                return@withContext -1L
            }
        }
    }

    suspend fun checkPort(host: String, port: Int, timeoutMs: Int = 500): Boolean = withContext(Dispatchers.IO) {
        try {
            val socket = Socket()
            socket.connect(InetSocketAddress(host, port), timeoutMs)
            socket.close()
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun scanWifiSubnet(localIp: String, onProgress: (Float, NetworkDevice?) -> Unit): List<NetworkDevice> = withContext(Dispatchers.IO) {
        val devices = mutableListOf<NetworkDevice>()
        val prefix = localIp.substringBeforeLast(".")
        if (prefix.isEmpty() || prefix == localIp) return@withContext emptyList()
        
        val totalHosts = 254f
        var scannedHosts = 0
        
        kotlinx.coroutines.coroutineScope {
            val jobs = (1..254).map { i ->
                async {
                    val ip = "$prefix.$i"
                    try {
                        val address = InetAddress.getByName(ip)
                        val startTime = System.currentTimeMillis()
                        if (address.isReachable(300)) {
                            val latency = System.currentTimeMillis() - startTime
                            val device = NetworkDevice(
                                ip = ip,
                                mac = "Unknown",
                                hostname = address.canonicalHostName ?: ip,
                                vendor = "Unknown",
                                isOnline = true,
                                latencyMs = latency,
                                openPorts = emptyList(),
                                alias = "",
                                deviceType = if (i == 1) com.example.domain.DeviceType.ROUTER else com.example.domain.DeviceType.WORKSTATION
                            )
                            scannedHosts++
                            onProgress(scannedHosts / totalHosts, device)
                            device
                        } else {
                            scannedHosts++
                            onProgress(scannedHosts / totalHosts, null)
                            null
                        }
                    } catch (e: Exception) {
                        scannedHosts++
                        onProgress(scannedHosts / totalHosts, null)
                        null
                    }
                }
            }
            
            devices.addAll(kotlinx.coroutines.awaitAll(*jobs.toTypedArray()).filterNotNull())
        }
        devices
    }

    suspend fun sendWakeOnLan(macAddress: String, broadcastIp: String = "255.255.255.255"): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanMac = macAddress.replace(":", "").replace("-", "").trim()
            if (cleanMac.length != 12) {
                return@withContext Result.failure(IllegalArgumentException("Invalid MAC format. Expected 12 hex digits (e.g. AA:BB:CC:DD:EE:FF)"))
            }
            val macBytes = ByteArray(6)
            for (i in 0 until 6) {
                macBytes[i] = cleanMac.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }

            val magicPacket = ByteArray(6 + 16 * 6)
            for (i in 0 until 6) {
                magicPacket[i] = 0xFF.toByte()
            }
            for (i in 6 until magicPacket.size) {
                magicPacket[i] = macBytes[i % 6]
            }

            val address = InetAddress.getByName(broadcastIp)
            val packet = DatagramPacket(magicPacket, magicPacket.size, address, 9)
            val socket = DatagramSocket()
            socket.broadcast = true
            socket.send(packet)
            socket.close()

            Result.success("Magic Packet (102 bytes) broadcasted to $broadcastIp:9 for MAC $macAddress successfully.")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun calculateSubnet(ip: String, cidr: Int): SubnetDetails {
        val clampedCidr = cidr.coerceIn(1, 32)
        val ipParts = ip.split(".").mapNotNull { it.toIntOrNull() }
        val safeIp = if (ipParts.size == 4) ip else "192.168.1.1"

        var ipNum = 0L
        for (part in safeIp.split(".")) {
            ipNum = (ipNum shl 8) or (part.toLong() and 0xFF)
        }

        val maskNum = if (clampedCidr == 0) 0L else (-1L shl (32 - clampedCidr)) and 0xFFFFFFFFL
        val wildcardNum = maskNum.inv() and 0xFFFFFFFFL
        val netNum = ipNum and maskNum
        val bcastNum = netNum or wildcardNum

        fun longToIp(num: Long): String {
            return "${(num shr 24) and 0xFF}.${(num shr 16) and 0xFF}.${(num shr 8) and 0xFF}.${num and 0xFF}"
        }

        fun toBinaryString(num: Long): String {
            return String.format("%32s", java.lang.Long.toBinaryString(num)).replace(' ', '0')
                .chunked(8).joinToString(".")
        }

        val totalHosts = 2.0.pow((32 - clampedCidr).toDouble()).toLong()
        val usableHosts = if (clampedCidr >= 31) 0L else (totalHosts - 2).coerceAtLeast(0L)

        val firstUsable = if (usableHosts > 0) longToIp(netNum + 1) else longToIp(netNum)
        val lastUsable = if (usableHosts > 0) longToIp(bcastNum - 1) else longToIp(bcastNum)

        return SubnetDetails(
            ipAddress = safeIp,
            cidrPrefix = clampedCidr,
            subnetMask = longToIp(maskNum),
            wildcardMask = longToIp(wildcardNum),
            networkAddress = longToIp(netNum),
            broadcastAddress = longToIp(bcastNum),
            firstUsableIp = firstUsable,
            lastUsableIp = lastUsable,
            totalHosts = totalHosts,
            usableHosts = usableHosts,
            ipBinary = toBinaryString(ipNum),
            maskBinary = toBinaryString(maskNum)
        )
    }

    suspend fun diagnosePrintServer(ip: String, hostname: String = "Printer Host"): PrintServerDiagnostic = withContext(Dispatchers.IO) {
        val pingLatency = pingHost(ip, 800)
        val isPingOk = pingLatency > 0

        val p139 = checkPort(ip, 139, 600)
        val p445 = checkPort(ip, 445, 600)
        val p9100 = checkPort(ip, 9100, 600)

        val statusSummary = when {
            !isPingOk -> "Host Offline / Unreachable (Timeout)"
            p9100 -> "Direct JetDirect RAW Print Server Active & Ready"
            p445 || p139 -> "Windows SMB Shared Print Spooler Active"
            else -> "Host Online but Print Spooler Ports (139/445/9100) are Closed/Filtered"
        }

        val recommendation = when {
            !isPingOk -> "Check printer power cable, ethernet link lights, and send Wake-on-LAN."
            p9100 -> "RAW port 9100 is fully functional. Spooling jobs can proceed without SMB dependency."
            p445 -> "SMB Port 445 is open. Ensure Print Spooler service on Windows Host is in 'Running' state."
            else -> "Printer is reachable via ICMP. Verify if Windows Firewall or JetDirect RAW port 9100 is disabled."
        }

        PrintServerDiagnostic(
            hostIp = ip,
            hostName = hostname,
            pingReachable = isPingOk,
            pingLatencyMs = pingLatency,
            port139NetBios = p139,
            port445Smb = p445,
            port9100RawJetDirect = p9100,
            wolSupported = true,
            statusSummary = statusSummary,
            recommendation = recommendation
        )
    }
}
