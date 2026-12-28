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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF090909)
private val SurfaceDark = Color(0xFF151515)
private val SurfaceLight = Color(0xFF202020)
private val White = Color(0xFFF5F5F5)
private val Grey = Color(0xFF858585)

private val moduleCategories = linkedMapOf(
    "Combat" to listOf(
        "MultiKillAura", "AimAssist", "AutoWeapon",
        "AutoTotem", "Velocity", "NoKnockback",
        "Hitbox Viewer", "Target HUD"
    ),
    "Movement" to listOf(
        "Fly", "AutoSprint", "Jesus", "Speed",
        "Step", "Spider", "AirJump", "Phase", "NoFall"
    ),
    "ESP & Finder" to listOf(
        "Player ESP", "Item ESP", "Ore ESP",
        "Storage ESP", "Mob ESP", "Tracers",
        "BaseFinder", "ChestFinder", "BlockFinder",
        "PlayerFinder", "Radar", "Nametags", "Chunk Borders"
    ),
    "Utility" to listOf(
        "Freecam", "AutoMiner", "Scaffold",
        "FastBreak", "AutoTool", "Inventory Manager",
        "Waypoints", "Coordinates HUD", "Death Coordinates"
    )
)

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
    var selectedCategory by remember { mutableStateOf("Combat") }
    val enabledModules = remember {
        mutableStateMapOf<String, Boolean>()
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Background,
            surface = SurfaceDark,
            primary = White,
            onBackground = White,
            onSurface = White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(horizontal = 18.dp)
        ) {
            Spacer(Modifier.height(24.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "RB CLIENT",
                        color = White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        "BEDROCK EDITION",
                        color = Grey,
                        fontSize = 10.sp,
                        letterSpacing = 2.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .background(SurfaceLight, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text(
                        "V1.0",
                        color = Grey,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = SurfaceDark
                )
            ) {
                Column(Modifier.padding(17.dp)) {
                    Text(
                        "NETWORK STATUS",
                        color = Grey,
                        fontSize = 10.sp,
                        letterSpacing = 1.5.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .background(
                                    Color(0xFF777777),
                                    RoundedCornerShape(50)
                                )
                        )
                        Spacer(Modifier.width(9.dp))
                        Text(
                            "NOT CONNECTED",
                            color = White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(Modifier.height(5.dp))

                    Text(
                        "Proxy connection not configured",
                        color = Grey,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                "MODULES",
                color = White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(Modifier.height(13.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                moduleCategories.keys.forEach { category ->
                    val selected = selectedCategory == category

                    Surface(
                        onClick = { selectedCategory = category },
                        shape = RoundedCornerShape(9.dp),
                        color = if (selected) White else SurfaceDark,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.padding(
                                horizontal = 3.dp,
                                vertical = 11.dp
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (category) {
                                    "ESP & Finder" -> "ESP"
                                    else -> category
                                },
                                color = if (selected) Background else Grey,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(15.dp))

            val modules = moduleCategories[selectedCategory] ?: emptyList()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    selectedCategory.uppercase(),
                    color = Grey,
                    fontSize = 10.sp,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${modules.size} MODULES",
                    color = Grey,
                    fontSize = 10.sp
                )
            }

            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(modules) { module ->
                    ModuleRow(
                        name = module,
                        enabled = enabledModules[module] ?: false,
                        onToggle = {
                            enabledModules[module] = it
                        }
                    )
                }
            }

            Text(
                "RB CLIENT  •  DEVELOPMENT BUILD",
                color = Color(0xFF555555),
                fontSize = 9.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 12.dp)
            )
        }
    }
}

@Composable
fun ModuleRow(
    name: String,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                SurfaceDark,
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 15.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            color = White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )

        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Background,
                checkedTrackColor = White,
                uncheckedThumbColor = Grey,
                uncheckedTrackColor = Color(0xFF303030),
                uncheckedBorderColor = Color(0xFF454545)
            )
        )
    }
}