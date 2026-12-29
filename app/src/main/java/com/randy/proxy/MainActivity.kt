
package com.randy.proxy

import android.os.Bundle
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Black = Color(0xFF080808)
private val Red = Color(0xFFB00020)
private val BrightRed = Color(0xFFFF3030)
private val White = Color(0xFFF5F5F5)
private val Grey = Color(0xFF999999)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RBClientApp()
        }
    }
}

@Composable
fun RBClientApp() {
    var proxyRunning by remember { mutableStateOf(false) }
    var discoveryRunning by remember { mutableStateOf(false) }

    var proxyStatus by remember { mutableStateOf("PROXY OFFLINE") }
    var discoveryStatus by remember { mutableStateOf("DISCOVERY OFFLINE") }

    var server by remember { mutableStateOf("mco.lbsg.net") }

    var proxy by remember { mutableStateOf<BedrockProxy?>(null) }
    var discovery by remember { mutableStateOf<BedrockDiscovery?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            proxy?.stop()
            discovery?.stop()
        }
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
                            Color(0xFF50000E),
                            Color(0xFF190609),
                            Black
                        )
                    )
                )
                .padding(22.dp)
        ) {
            Spacer(Modifier.height(20.dp))

            Text(
                "RB CLIENT",
                color = White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp
            )

            Text(
                "BEDROCK NETWORK CLIENT",
                color = BrightRed,
                fontSize = 11.sp,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(28.dp))

            Text(
                "SERVER",
                color = Grey,
                fontSize = 11.sp
            )

            OutlinedTextField(
                value = server,
                onValueChange = { server = it },
                enabled = !proxyRunning,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Bedrock server") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = White,
                    unfocusedTextColor = White,
                    focusedBorderColor = BrightRed,
                    unfocusedBorderColor = Grey
                )
            )

            Spacer(Modifier.height(20.dp))

            StatusCard("PROXY STATUS", proxyStatus)

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = {
                    if (!proxyRunning) {
                        val newProxy = BedrockProxy(
                            listenPort = 19132,
                            targetHost = server.trim(),
                            targetPort = 19132
                        ) {
                            proxyStatus = it
                        }

                        proxy = newProxy
                        newProxy.start()
                        proxyRunning = true
                        proxyStatus = "UDP RELAY STARTING"
                    } else {
                        proxy?.stop()
                        proxy = null
                        proxyRunning = false
                        proxyStatus = "PROXY OFFLINE"
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (proxyRunning) Color.DarkGray else Red
                )
            ) {
                Text(
                    if (proxyRunning) "STOP PROXY" else "START PROXY",
                    color = White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(20.dp))

            StatusCard("LAN DISCOVERY", discoveryStatus)

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = {
                    if (!discoveryRunning) {
                        val newDiscovery = BedrockDiscovery(
                            port = 19132
                        ) {
                            discoveryStatus = it
                        }

                        discovery = newDiscovery
                        newDiscovery.start()
                        discoveryRunning = true
                        discoveryStatus = "DISCOVERY STARTING"
                    } else {
                        discovery?.stop()
                        discovery = null
                        discoveryRunning = false
                        discoveryStatus = "DISCOVERY OFFLINE"
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (discoveryRunning) Color.DarkGray else Red
                )
            ) {
                Text(
                    if (discoveryRunning) "STOP DISCOVERY" else "START DISCOVERY",
                    color = White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF171113)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("NETWORK INFO", color = BrightRed, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Local port: 19132", color = White)
                    Text("Target: $server:19132", color = White)
                    Text("Protocol: UDP test relay", color = Grey)
                }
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

@Composable
private fun StatusCard(title: String, status: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF171113)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Grey, fontSize = 11.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                status,
                color = BrightRed,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}
