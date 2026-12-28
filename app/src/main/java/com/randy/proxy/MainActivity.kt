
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
    var running by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("PROXY OFFLINE") }
    var server by remember { mutableStateOf("mco.lbsg.net") }

    var proxy by remember { mutableStateOf<BedrockProxy?>(null) }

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
            Spacer(Modifier.height(25.dp))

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

            Spacer(Modifier.height(35.dp))

            Text(
                "PROXY CONTROL",
                color = White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(15.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF171113)
                ),
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("STATUS", color = Grey, fontSize = 11.sp)

                    Spacer(Modifier.height(8.dp))

                    Text(
                        status,
                        color = if (running) BrightRed else Grey,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            Text(
                "SERVER",
                color = Grey,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(7.dp))

            OutlinedTextField(
                value = server,
                onValueChange = { server = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !running,
                label = { Text("Bedrock server") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = White,
                    unfocusedTextColor = White,
                    focusedBorderColor = BrightRed,
                    unfocusedBorderColor = Grey
                )
            )

            Spacer(Modifier.height(22.dp))

            Button(
                onClick = {
                    if (!running) {
                        val newProxy = BedrockProxy(
                            listenPort = 19132,
                            targetHost = server.trim(),
                            targetPort = 19132
                        ) { message ->
                            status = message
                        }

                        proxy = newProxy
                        newProxy.start()

                        running = true
                        status = "UDP PROXY GESTART"
                    } else {
                        proxy?.stop()
                        proxy = null
                        running = false
                        status = "PROXY OFFLINE"
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (running) Color(0xFF333333) else Red
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    if (running) "STOP PROXY" else "START PROXY",
                    color = White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(22.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF171113)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(17.dp)) {
                    Text(
                        "NETWORK",
                        color = BrightRed,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(10.dp))

                    Text("Local port: 19132", color = White)
                    Text("Target: $server:19132", color = White)
                    Text("Mode: UDP forwarding test", color = Grey)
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
