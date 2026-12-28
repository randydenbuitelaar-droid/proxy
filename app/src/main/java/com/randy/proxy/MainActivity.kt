package com.randy.proxy

import android.os.Bundle
import android.content.Context
import android.net.wifi.WifiManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

private val Black = Color(0xFF080808)
private val Red = Color(0xFFB00020)
private val BrightRed = Color(0xFFFF3030)
private val White = Color(0xFFF5F5F5)
private val Grey = Color(0xFF929292)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RBClientScanner() }
    }
}

@Composable
fun RBClientScanner() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var status by remember { mutableStateOf("KLAAR OM TE SCANNEN") }
    var result by remember { mutableStateOf("Nog geen apparaten gevonden") }
    var scanning by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = darkColorScheme(primary = BrightRed)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF45000B),
                            Color(0xFF180609),
                            Black
                        )
                    )
                )
                .padding(22.dp)
        ) {
            Spacer(Modifier.height(25.dp))

            Text(
                "RB CLIENT",
                color = White,
                fontSize = 31.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )

            Text(
                "MINECRAFT BEDROCK",
                color = BrightRed,
                fontSize = 11.sp,
                letterSpacing = 3.sp
            )

            Spacer(Modifier.height(35.dp))

            Text(
                "NETWORK SCANNER",
                color = White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "ZOEK NAAR APPARATEN OP JE WIFI",
                color = Grey,
                fontSize = 10.sp
            )

            Spacer(Modifier.height(25.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF171113)
                ),
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("SCANSTATUS", color = Grey, fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        status,
                        color = BrightRed,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    scanning = true
                    status = "NETWERK WORDT GESCAND..."
                    result = "Bezig met zoeken..."

                    scope.launch {
                        result = scanNetwork(context)
                        status = "SCAN VOLTOOID"
                        scanning = false
                    }
                },
                enabled = !scanning,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Red
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    if (scanning) "SCANNEN..." else "SCAN NETWORK",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(25.dp))

            Text(
                "SCANRESULTAAT",
                color = White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Spacer(Modifier.height(10.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF171113)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    result,
                    color = White,
                    modifier = Modifier.padding(18.dp),
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.weight(1f))

            Text(
                "RB CLIENT / NETWORK DEVELOPMENT",
                color = Grey,
                fontSize = 9.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

private suspend fun scanNetwork(context: Context): String =
    withContext(Dispatchers.IO) {
        try {
            val wifi = context.applicationContext
                .getSystemService(Context.WIFI_SERVICE) as WifiManager

            @Suppress("DEPRECATION")
            val ip = wifi.connectionInfo.ipAddress

            if (ip == 0) {
                return@withContext "Geen wifi-verbinding gevonden."
            }

            val localIp = InetAddress.getByAddress(
                byteArrayOf(
                    (ip and 0xff).toByte(),
                    (ip shr 8 and 0xff).toByte(),
                    (ip shr 16 and 0xff).toByte(),
                    (ip shr 24 and 0xff).toByte()
                )
            )

            val parts = localIp.hostAddress!!.split(".")
            val broadcast = InetAddress.getByName(
                "${parts[0]}.${parts[1]}.${parts[2]}.255"
            )

            val ping = byteArrayOf(
                0x01, 0x00, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00
            )

            DatagramSocket().use { socket ->
                socket.broadcast = true
                socket.soTimeout = 1200

                val packet = DatagramPacket(
                    ping,
                    ping.size,
                    broadcast,
                    19132
                )

                socket.send(packet)

                val buffer = ByteArray(2048)
                val response = DatagramPacket(buffer, buffer.size)

                try {
                    socket.receive(response)
                    return@withContext (
                        "UDP-respons van ${response.address.hostAddress}"
                    )
                } catch (_: Exception) {
                    return@withContext (
                        "Geen Bedrock-respons ontvangen. " +
                        "Controleer of beide apparaten op hetzelfde netwerk zitten."
                    )
                }
            }
        } catch (e: Exception) {
            "Scannerfout: ${e.message}"
        }
    }