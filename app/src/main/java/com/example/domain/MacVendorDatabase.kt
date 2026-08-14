package com.example.domain

object MacVendorDatabase {
    private val vendorPrefixMap = mapOf(
        "00:50:56" to "VMware, Inc.",
        "00:0C:29" to "VMware, Inc.",
        "00:1A:11" to "Google LLC",
        "00:1A:2B" to "Ayecom Technology",
        "00:1B:44" to "SanDisk Corporation",
        "00:1E:68" to "Honeywell",
        "00:24:D7" to "Intel Corporate",
        "00:25:90" to "Super Micro Computer",
        "00:26:08" to "Apple, Inc.",
        "00:26:BB" to "Apple, Inc.",
        "28:CF:E9" to "Apple, Inc.",
        "3C:06:30" to "Apple, Inc.",
        "AC:DE:48" to "Apple, Inc.",
        "F0:18:98" to "Apple, Inc.",
        "00:15:5D" to "Microsoft Corporation",
        "00:1D:D8" to "Microsoft Mobile",
        "00:04:96" to "Extreme Networks",
        "00:08:E3" to "Cisco Systems",
        "00:10:07" to "Cisco Systems",
        "00:1B:D5" to "Cisco Systems",
        "00:1F:6C" to "Cisco Systems",
        "24:B6:57" to "Cisco Systems",
        "00:04:56" to "Cambium Networks",
        "00:1F:D0" to "GIGA-BYTE Technology",
        "00:25:B3" to "Hewlett Packard Enterprise",
        "00:1E:0B" to "HP Inc.",
        "00:23:7D" to "HP Inc.",
        "94:57:A5" to "HP Inc.",
        "00:14:22" to "Dell Inc.",
        "00:1E:4F" to "Dell Inc.",
        "18:66:DA" to "Dell Inc.",
        "D4:BE:D9" to "Dell Inc.",
        "00:09:B0" to "Onkyo Corporation",
        "00:11:32" to "Synology Incorporated",
        "00:14:D1" to "Trendnet",
        "00:18:E7" to "Cameo Communications",
        "00:1D:AA" to "D-Link International",
        "00:26:5A" to "D-Link Corporation",
        "14:D6:4D" to "D-Link Corporation",
        "00:19:E0" to "TP-Link Corporation",
        "50:C7:BF" to "TP-Link Corporation",
        "E8:48:B8" to "TP-Link Corporation",
        "00:27:22" to "Ubiquiti Networks",
        "24:A4:3C" to "Ubiquiti Networks",
        "74:83:C2" to "Ubiquiti Inc.",
        "B4:FB:E4" to "Ubiquiti Inc.",
        "00:0C:42" to "MikroTik",
        "48:8F:5A" to "MikroTik",
        "CC:2D:E0" to "MikroTik",
        "D4:01:C3" to "MikroTik",
        "B8:27:EB" to "Raspberry Pi Foundation",
        "DC:A6:32" to "Raspberry Pi Trading Ltd",
        "E4:5F:01" to "Raspberry Pi Ltd",
        "24:62:AB" to "Espressif Systems",
        "30:AE:A4" to "Espressif Systems",
        "84:CC:A8" to "Espressif Systems",
        "00:1A:E8" to "Uniview Technologies (CCTV)",
        "00:18:AE" to "Hikvision Digital Technology",
        "BC:54:51" to "Hikvision Digital Technology",
        "3C:EF:8C" to "Dahua Technology (CCTV)",
        "A4:14:37" to "Dahua Technology (CCTV)",
        "00:00:85" to "Canon Inc. (Printer)",
        "00:1B:A9" to "Epson Corporation (Printer)",
        "00:80:77" to "Brother Industries (Printer)",
        "00:21:B7" to "Lexmark International (Printer)"
    )

    fun lookupVendor(mac: String): String {
        val cleanMac = mac.uppercase().replace("-", ":").trim()
        if (cleanMac.length >= 8) {
            val prefix = cleanMac.substring(0, 8)
            val vendor = vendorPrefixMap[prefix]
            if (vendor != null) return vendor
        }
        return when {
            cleanMac.startsWith("00:50:56") || cleanMac.startsWith("00:0C:29") -> "VMware Virtual Host"
            cleanMac.startsWith("00:15:5D") -> "Hyper-V Virtual Adapter"
            cleanMac.startsWith("B8:27:EB") || cleanMac.startsWith("DC:A6:32") -> "Raspberry Pi Server"
            cleanMac.startsWith("00:11:32") -> "Synology NAS"
            cleanMac.startsWith("00:0C:42") || cleanMac.startsWith("48:8F:5A") -> "MikroTik RouterOS"
            cleanMac.startsWith("00:27:22") || cleanMac.startsWith("74:83:C2") -> "Ubiquiti UniFi"
            cleanMac.startsWith("00:18:AE") || cleanMac.startsWith("3C:EF:8C") -> "IP Security Camera"
            cleanMac.startsWith("00:00:85") || cleanMac.startsWith("00:1B:A9") -> "Network Printer"
            cleanMac.isEmpty() || cleanMac == "00:00:00:00:00:00" -> "Loopback / Virtual Interface"
            else -> "Standard Network Interface (${cleanMac.take(8)})"
        }
    }
}
