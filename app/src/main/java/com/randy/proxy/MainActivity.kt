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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Black = Color(0xFF080808)
private val Dark = Color(0xFF151111)
private val Red = Color(0xFFB00020)
private val BrightRed = Color(0xFFFF3030)
private val Grey = Color(0xFF929292)
private val White = Color(0xFFF5F5F5)

private val categories = linkedMapOf(
    "Combat" to listOf(
        "MultiKillAura", "AimAssist", "AutoWeapon",
        "AutoTotem", "Velocity", "NoKnockback",
        "Hitbox Viewer", "Target HUD"
    ),
    "Movement" to listOf(
        "Fly", "AutoSprint", "Jesus", "Speed",
        "Step", "Spider", "AirJump", "Phase", "NoFall"
    ),
    "ESP" to listOf(
        "Player ESP", "Item ESP", "Ore ESP",
        "Storage ESP", "Mob ESP", "Tracers",
        "BaseFinder", "ChestFinder", "BlockFinder",
        "PlayerFinder", "Radar", "Nametags",
        "Chunk Borders"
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
    var selected by remember { mutableStateOf("Combat") }

    val enabled = remember {
        mutableStateMapOf<String, Boolean>()
    }

    val modules = categories[selected] ?: emptyList()
    val activeCount = enabled.values.count { it }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Black,
            surface = Dark,
            primary = BrightRed
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF45000B),
                            Color(0xFF25070D),
                            Color(0xFF10090A),
                            Black
                        )
                    )
                )
                .padding(horizontal = 18.dp)
        ) {
            Spacer(Modifier.height(28.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "RB CLIENT",
                        color = White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )

                    Text(
                        text = "MINECRAFT BEDROCK",
                        color = BrightRed,
                        fontSize = 10.sp,
                        letterSpacing = 3.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .background(
                            Color(0xFF380A10),
                            RoundedCornerShape(9.dp)
                        )
                        .padding(
                            horizontal = 13.dp,
                            vertical = 9.dp
                        )
                ) {
                    Text(
                        text = "V2.0",
                        color = BrightRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF171113)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(9.dp)
                            .background(
                                Grey,
                                RoundedCornerShape(50)
                            )
                    )

                    Spacer(Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "VERBINDINGSSTATUS",
                            color = Grey,
                            fontSize = 10.sp,
                            letterSpacing = 1.5.sp
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = "NIET VERBONDEN",
                            color = White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "$activeCount ACTIEF",
                        color = BrightRed,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(25.dp))

            Text(
                text = "MODULES",
                color = White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )

            Text(
                text = "KIES EEN CATEGORIE",
                color = Grey,
                fontSize = 9.sp,
                letterSpacing = 1.5.sp
            )

            Spacer(Modifier.height(15.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                categories.keys.forEach { category ->
                    val isSelected = selected == category

                    Surface(
                        onClick = { selected = category },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(9.dp),
                        color = if (isSelected) Red
                        else Color(0xFF1B1517)
                    ) {
                        Box(
                            modifier = Modifier.padding(
                                vertical = 12.dp,
                                horizontal = 2.dp
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = category,
                                color = if (isSelected) White
                                else Grey,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(19.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selected.uppercase(),
                    color = BrightRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "${modules.size} MODULES",
                    color = Grey,
                    fontSize = 10.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(modules) { module ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF211416),
                                        Color(0xFF151112)
                                    )
                                ),
                                RoundedCornerShape(11.dp)
                            )
                            .padding(
                                horizontal = 15.dp,
                                vertical = 9.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .width(3.dp)
                                .height(25.dp)
                                .background(
                                    if (enabled[module] == true)
                                        BrightRed
                                    else Color(0xFF403033),
                                    RoundedCornerShape(5.dp)
                                )
                        )

                        Spacer(Modifier.width(12.dp))

                        Text(
                            text = module,
                            color = White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )

                        Switch(
                            checked = enabled[module] ?: false,
                            onCheckedChange = {
                                enabled[module] = it
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = White,
                                checkedTrackColor = Red,
                                uncheckedThumbColor = Grey,
                                uncheckedTrackColor = Color(0xFF30282A),
                                uncheckedBorderColor = Color(0xFF514347)
                            )
                        )
                    }
                }
            }

            Text(
                text = "RB CLIENT  /  DEVELOPMENT BUILD",
                color = Color(0xFF80666B),
                fontSize = 9.sp,
                letterSpacing = 1.5.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 13.dp)
            )
        }
    }
}