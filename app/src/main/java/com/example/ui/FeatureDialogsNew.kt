package com.example.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.NetworkInterface
import java.net.Socket
import java.net.URL
import java.net.URLEncoder
import java.net.URLDecoder
import java.security.MessageDigest
import javax.net.ssl.HttpsURLConnection
import android.util.Base64
import org.json.JSONObject

@Composable
fun GenericDialogLayout(title: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tutup") } },
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                content()
            }
        }
    )
}

@Composable
fun DeviceInfoDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    GenericDialogLayout("Device Info", onDismiss) {
        Text("Manufacturer: ${Build.MANUFACTURER}")
        Text("Model: ${Build.MODEL}")
        Text("Device: ${Build.DEVICE}")
        Text("Board: ${Build.BOARD}")
        Text("Hardware: ${Build.HARDWARE}")
        Text("OS Version: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        Text("Brand: ${Build.BRAND}")
        Text("User: ${Build.USER}")
        Text("Host: ${Build.HOST}")
    }
}

@Composable
fun NetworkInterfacesDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    var interfacesInfo by remember { mutableStateOf("Memuat...") }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val sb = StringBuilder()
            try {
                val interfaces = NetworkInterface.getNetworkInterfaces()
                for (intf in interfaces) {
                    if (intf.isUp) {
                        sb.append("Interface: ${intf.name}\n")
                        sb.append("  Mac: ${intf.hardwareAddress?.joinToString(":") { String.format("%02X", it) } ?: "N/A"}\n")
                        for (addr in intf.inetAddresses) {
                            if (!addr.isLoopbackAddress) {
                                sb.append("  IP: ${addr.hostAddress}\n")
                            }
                        }
                        sb.append("\n")
                    }
                }
                interfacesInfo = sb.toString().trim()
            } catch (e: Exception) {
                interfacesInfo = "Gagal memuat: ${e.message}"
            }
        }
    }
    GenericDialogLayout("Network Interfaces", onDismiss) {
        Text(interfacesInfo, fontSize = 12.sp)
    }
}

@Composable
fun HashCalcDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    var input by remember { mutableStateOf("") }
    var md5 by remember { mutableStateOf("") }
    var sha1 by remember { mutableStateOf("") }
    var sha256 by remember { mutableStateOf("") }
    
    fun calculate() {
        if (input.isEmpty()) {
            md5 = ""; sha1 = ""; sha256 = ""
            return
        }
        val bytes = input.toByteArray()
        md5 = MessageDigest.getInstance("MD5").digest(bytes).joinToString("") { "%02x".format(it) }
        sha1 = MessageDigest.getInstance("SHA-1").digest(bytes).joinToString("") { "%02x".format(it) }
        sha256 = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }
    
    GenericDialogLayout("Hash Calculator", onDismiss) {
        OutlinedTextField(value = input, onValueChange = { input = it; calculate() }, label = { Text("Input Text") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Text("MD5:", fontWeight = FontWeight.Bold)
        Text(md5, fontSize = 10.sp)
        Spacer(Modifier.height(4.dp))
        Text("SHA-1:", fontWeight = FontWeight.Bold)
        Text(sha1, fontSize = 10.sp)
        Spacer(Modifier.height(4.dp))
        Text("SHA-256:", fontWeight = FontWeight.Bold)
        Text(sha256, fontSize = 10.sp)
    }
}

@Composable
fun Base64Dialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var isEncode by remember { mutableStateOf(true) }
    
    fun process() {
        try {
            if (isEncode) {
                result = Base64.encodeToString(input.toByteArray(), Base64.NO_WRAP)
            } else {
                result = String(Base64.decode(input, Base64.NO_WRAP))
            }
        } catch (e: Exception) {
            result = "Error: Invalid input"
        }
    }
    
    GenericDialogLayout("Base64 Utility", onDismiss) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            FilterChip(selected = isEncode, onClick = { isEncode = true; process() }, label = { Text("Encode") })
            FilterChip(selected = !isEncode, onClick = { isEncode = false; process() }, label = { Text("Decode") })
        }
        OutlinedTextField(value = input, onValueChange = { input = it; process() }, label = { Text("Input") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = result, onValueChange = {}, label = { Text("Result") }, readOnly = true, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun UrlEncoderDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var isEncode by remember { mutableStateOf(true) }
    
    fun process() {
        try {
            if (isEncode) {
                result = URLEncoder.encode(input, "UTF-8")
            } else {
                result = URLDecoder.decode(input, "UTF-8")
            }
        } catch (e: Exception) {
            result = "Error"
        }
    }
    
    GenericDialogLayout("URL Encoder", onDismiss) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            FilterChip(selected = isEncode, onClick = { isEncode = true; process() }, label = { Text("Encode") })
            FilterChip(selected = !isEncode, onClick = { isEncode = false; process() }, label = { Text("Decode") })
        }
        OutlinedTextField(value = input, onValueChange = { input = it; process() }, label = { Text("Input") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = result, onValueChange = {}, label = { Text("Result") }, readOnly = true, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun PasswordGenDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    var length by remember { mutableStateOf(16f) }
    var password by remember { mutableStateOf("") }
    
    fun generate() {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+"
        password = (1..length.toInt()).map { chars.random() }.joinToString("")
    }
    LaunchedEffect(Unit) { generate() }
    
    GenericDialogLayout("Password Generator", onDismiss) {
        Text("Panjang: ${length.toInt()}", fontWeight = FontWeight.Bold)
        Slider(value = length, onValueChange = { length = it; generate() }, valueRange = 8f..64f, steps = 55)
        Spacer(Modifier.height(16.dp))
        Text(password, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)).padding(16.dp))
        Spacer(Modifier.height(8.dp))
        Button(onClick = { generate() }, modifier = Modifier.fillMaxWidth()) { Text("Regenerate") }
    }
}

@Composable
fun SslCheckerDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    var host by remember { mutableStateOf("google.com") }
    var result by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    GenericDialogLayout("SSL Checker", onDismiss) {
        OutlinedTextField(value = host, onValueChange = { host = it }, label = { Text("Hostname") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    withContext(Dispatchers.IO) {
                        try {
                            val url = URL("https://$host")
                            val conn = url.openConnection() as HttpsURLConnection
                            conn.connectTimeout = 5000
                            conn.connect()
                            val certs = conn.serverCertificates
                            if (certs.isNotEmpty()) {
                                val cert = certs[0] as java.security.cert.X509Certificate
                                result = "Subject: ${cert.subjectDN.name}\n\nIssuer: ${cert.issuerDN.name}\n\nValid From: ${cert.notBefore}\n\nValid Until: ${cert.notAfter}\n\nAlgorithm: ${cert.sigAlgName}"
                            } else {
                                result = "No certificates found"
                            }
                            conn.disconnect()
                        } catch (e: Exception) {
                            result = "Error: ${e.message}"
                        }
                    }
                    isLoading = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) { Text(if (isLoading) "Checking..." else "Check SSL") }
        Spacer(Modifier.height(8.dp))
        Text(result, fontSize = 12.sp)
    }
}

@Composable
fun HttpHeadersDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    var urlStr by remember { mutableStateOf("https://google.com") }
    var result by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    GenericDialogLayout("HTTP Headers", onDismiss) {
        OutlinedTextField(value = urlStr, onValueChange = { urlStr = it }, label = { Text("URL") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    withContext(Dispatchers.IO) {
                        try {
                            val url = URL(if (urlStr.startsWith("http")) urlStr else "http://$urlStr")
                            val conn = url.openConnection() as HttpURLConnection
                            conn.requestMethod = "HEAD"
                            conn.connectTimeout = 5000
                            conn.connect()
                            val sb = StringBuilder()
                            sb.append("HTTP ${conn.responseCode} ${conn.responseMessage}\n\n")
                            conn.headerFields.forEach { (key, values) ->
                                if (key != null) sb.append("$key: ${values.joinToString(", ")}\n")
                            }
                            result = sb.toString()
                            conn.disconnect()
                        } catch (e: Exception) {
                            result = "Error: ${e.message}"
                        }
                    }
                    isLoading = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) { Text(if (isLoading) "Fetching..." else "Get Headers") }
        Spacer(Modifier.height(8.dp))
        Text(result, fontSize = 12.sp)
    }
}

@Composable
fun IpGeoDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    var ip by remember { mutableStateOf("8.8.8.8") }
    var result by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    GenericDialogLayout("IP Geolocation", onDismiss) {
        OutlinedTextField(value = ip, onValueChange = { ip = it }, label = { Text("IP Address") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    withContext(Dispatchers.IO) {
                        try {
                            val url = URL("http://ip-api.com/json/$ip")
                            val conn = url.openConnection() as HttpURLConnection
                            conn.connectTimeout = 5000
                            val jsonString = conn.inputStream.bufferedReader().use { it.readText() }
                            val json = JSONObject(jsonString)
                            if (json.optString("status") == "success") {
                                result = "Country: ${json.optString("country")}\nRegion: ${json.optString("regionName")}\nCity: ${json.optString("city")}\nISP: ${json.optString("isp")}\nORG: ${json.optString("org")}\nLat/Lon: ${json.optDouble("lat")}, ${json.optDouble("lon")}"
                            } else {
                                result = "Failed: ${json.optString("message")}"
                            }
                        } catch (e: Exception) {
                            result = "Error: ${e.message}"
                        }
                    }
                    isLoading = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) { Text(if (isLoading) "Locating..." else "Locate IP") }
        Spacer(Modifier.height(8.dp))
        Text(result, fontSize = 12.sp)
    }
}

@Composable
fun BannerGrabberDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    var host by remember { mutableStateOf("scanme.nmap.org") }
    var port by remember { mutableStateOf("22") }
    var result by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    GenericDialogLayout("Banner Grabber", onDismiss) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = host, onValueChange = { host = it }, label = { Text("Host") }, modifier = Modifier.weight(0.7f))
            OutlinedTextField(value = port, onValueChange = { port = it }, label = { Text("Port") }, modifier = Modifier.weight(0.3f))
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    withContext(Dispatchers.IO) {
                        try {
                            val socket = Socket(host, port.toIntOrNull() ?: 22)
                            socket.soTimeout = 5000
                            val inputStream = socket.getInputStream()
                            val buffer = ByteArray(1024)
                            val read = inputStream.read(buffer)
                            if (read > 0) {
                                result = String(buffer, 0, read).trim()
                            } else {
                                result = "No banner received"
                            }
                            socket.close()
                        } catch (e: Exception) {
                            result = "Error: ${e.message}"
                        }
                    }
                    isLoading = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) { Text(if (isLoading) "Grabbing..." else "Grab Banner") }
        Spacer(Modifier.height(8.dp))
        Text(result, fontSize = 12.sp)
    }
}
