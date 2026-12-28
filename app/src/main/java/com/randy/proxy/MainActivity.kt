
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
import java.net.SocketTimeoutException
import java.nio.ByteBuffer

private val Black = Color(0xFF080808)
private val Red = Color(0xFFB00020)
private val BrightRed = Color(0xFFFF3030)
private val White = Color(0xFFF5F5F5)
private val Grey = Color(0xFF929292)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RBClientScanner()
        }
    }
}

@Composable
fun RBClientScanner() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var status by remember {
        mutableStateOf("KLAAR OM TE SCANNEN")
    }

    var result by remember {
        mutableStateOf("Nog geen scan uitgevoerd.")
    }

    var scanning by remember {
        mutableStateOf(false)
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = BrightRed,
            background = Black,
            surface = Color(0xFF171113)
        )
    ) {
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
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "ZOEK NAAR BEDROCK-APPARATEN OP JE WIFI",
                color = Grey,
                fontSize = 10.sp
            )

            Spacer(Modifier.height(25.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF171113)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        "SCANSTATUS",
                        color = Grey,
                        fontSize = 11.sp
                    )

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
                    result = "Zoeken naar Minecraft Bedrock..."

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
                    if (scanning) "SCANNEN..."
                    else "SCAN NETWORK",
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
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF171113)
                )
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
                modifier = Modifier.align(
                    Alignment.CenterHorizontally
                )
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
            val dhcp = wifi.dhcpInfo

            val ip = dhcp.ipAddress
            val mask = dhcp.netmask

            if (ip == 0 || mask == 0) {
                return@withContext "Geen wifi-verbinding gevonden. Verbind je telefoon met wifi."
            }

            val broadcastIp = (ip and mask) or mask.inv()

            val broadcast = InetAddress.getByAddress(
                byteArrayOf(
                    (broadcastIp and 0xff).toByte(),
                    (broadcastIp shr 8 and 0xff).toByte(),
                    (broadcastIp shr 16 and 0xff).toByte(),
                    (broadcastIp shr 24 and 0xff).toByte()
                )
            )

            val magic = byteArrayOf(
                0x00,
                0xFF.toByte(),
                0xFF.toByte(),
                0x00,
                0xFE.toByte(),
                0xFE.toByte(),
                0xFE.toByte(),
                0xFE.toByte(),
                0xFD.toByte(),
                0xFD.toByte(),
                0xFD.toByte(),
                0xFD.toByte(),
                0x12,
                0x34,
                0x56,
                0x78
            )

            val ping = ByteBuffer.allocate(33)
                .put(0x01.toByte())
                .putLong(System.currentTimeMillis())
                .put(magic)
                .putLong(System.nanoTime())
                .array()

            DatagramSocket().use { socket ->
                socket.broadcast = true
                socket.soTimeout = 2500

                val packet = DatagramPacket(
                    ping,
                    ping.size,
                    broadcast,
                    19132
                )

                socket.send(packet)

                val buffer = ByteArray(2048)
                val response = DatagramPacket(
                    buffer,
                    buffer.size
                )

                try {
                    socket.receive(response)

                    if (response.length > 0 &&
                        response.data[0] == 0x1c.toByte()
                    ) {
                        return@withContext (
                            "BEDROCK-RESPONS GEVONDEN!\n" +
                            "IP-adres: ${response.address.hostAddress}\n" +
                            "UDP-poort: ${response.port}"
                        )
                    }

                    return@withContext (
                        "Een apparaat reageerde op UDP.\n" +
                        "IP-adres: ${response.address.hostAddress}\n" +
                        "Bedrock-server nog niet bevestigd."
                    )

                } catch (_: SocketTimeoutException) {
                    return@withContext (
                        "Geen Bedrock-respons ontvangen.\n\n" +
                        "Controleer of je PS5 en telefoon op hetzelfde wifi-netwerk zitten, " +
                        "en of je Minecraft-wereld openstaat."
                    )
                }
            }

        } catch (e: Exception) {
            "SCANNERFOUT:\n${e.message ?: "Onbekende fout"}"
        }
    }