package com.randy.proxy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RandyProxyApp()
        }
    }
}

@Composable
fun RandyProxyApp() {
    val modules = remember {
        mutableStateMapOf(
            "Target HUD" to false,
            "AutoSprint" to false,
            "Jesus" to false,
            "Item ESP" to false,
            "Ore ESP" to false,
            "Storage ESP" to false,
            "Tracers" to false,
            "Player ESP" to false,
            "Coordinates HUD" to false,
            "Waypoints" to false
        )
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Color(0xFF080808),
            surface = Color(0xFF171717),
            primary = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF080808))
                .padding(20.dp)
        ) {
            Text(
                "RANDY PROXY",
                color = Color.White,
                fontSize = 25.sp
            )

            Text(
                "BEDROCK CLIENT",
                color = Color.Gray,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF171717)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("NETWORK STATUS", color = Color.Gray)
                    Spacer(Modifier.height(8.dp))
                    Text("NOT CONNECTED", color = Color.White)
                    Text(
                        "Proxy connection not configured",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            Text("MODULES", color = Color.White, fontSize = 18.sp)

            Spacer(Modifier.height(10.dp))

            LazyColumn {
                items(modules.keys.toList()) { name ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {
                        Text(name, color = Color.White)
                        Switch(
                            checked = modules[name] ?: false,
                            onCheckedChange = {
                                modules[name] = it
                            }
                        )
                    }
                }
            }
        }
    }
}