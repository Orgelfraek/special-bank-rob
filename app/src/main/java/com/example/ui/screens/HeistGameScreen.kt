package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.ActiveScreen
import com.example.viewmodel.HeistViewModel

@Composable
fun HeistGameScreen(
    viewModel: HeistViewModel,
    modifier: Modifier = Modifier
) {
    val isGetaway by viewModel.isGetaway.collectAsState()
    val heistTarget by viewModel.heistTarget.collectAsState()
    val lootStolen by viewModel.lootStolen.collectAsState()
    val alarmPercent by viewModel.alarmPercent.collectAsState()
    val currentTurn by viewModel.heistTurn.collectAsState()

    val isCoop by viewModel.isMultiplayerMode.collectAsState()
    val activePTurn by viewModel.activePlayerTurn.collectAsState()

    // Getaway telemetry stats
    val escapeDistanceLeft by viewModel.escapeDistanceLeft.collectAsState()
    val policeDistanceBehind by viewModel.policeDistanceBehind.collectAsState()
    val vehicleArmorLeft by viewModel.vehicleArmorLeft.collectAsState()
    val roadblockActive by viewModel.roadblockActive.collectAsState()

    val heistLogs = viewModel.heistLogs

    val currentVehicle = viewModel.currentVehicleItem
    val currentSkin = viewModel.currentSkinItem
    val currentPet = viewModel.currentPetItem

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // SCREEN TOP PANEL: TARGET & MULTIPLAYER ROSTER
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (!isGetaway) "🔴 EINBRUCH IN GANGE" else "🚨 FLUCHTPHASE AKTIV",
                        fontWeight = FontWeight.Bold,
                        color = if (!isGetaway) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = heistTarget.uppercase(),
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Runde $currentTurn", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    
                    if (isCoop) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.secondary.copy(0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "SPIELER $activePTurn IST AM ZUG",
                                color = MaterialTheme.colorScheme.secondary,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }

        // CONDITIONAL HEIST VIEWPORT
        if (!isGetaway) {
            // PHASE 1: VAULT BURGLARIZING VIEW
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // STAT CHASSIS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Stolen Cash Pot Display
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(0.2f), RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("ERBEUTETE SUMME", style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontSize = 9.sp)
                            Text("\$$lootStolen", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                            Text("inkl. Skin/Pet Boni", style = MaterialTheme.typography.labelSmall, color = Color.DarkGray, fontSize = 8.sp)
                        }
                    }

                    // Security Alarm Progress Meter
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, MaterialTheme.colorScheme.error.copy(0.2f), RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("ALARMSTATUS", style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontSize = 9.sp)
                            Text("$alarmPercent%", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.error)
                            
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { alarmPercent / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = MaterialTheme.colorScheme.error,
                                trackColor = Color(0xFF231E1E)
                            )
                        }
                    }
                }

                // CONTROLLABLE INTERACTIVE MOVES FOR PHASE 1
                Text(
                    text = "DEINE TAKTISCHEN BEWEGUNGEN (RUNDENBASIERT)",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.LightGray,
                    fontWeight = FontWeight.Bold
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { viewModel.executeHeistAction("VAULT") },
                            modifier = Modifier
                                .weight(1.1f)
                                .height(52.dp)
                                .testTag("action_vault"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Safe knacken 🔑", fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                        }

                        Button(
                            onClick = { viewModel.executeHeistAction("PLUNDER") },
                            modifier = Modifier
                                .weight(0.9f)
                                .height(52.dp)
                                .testTag("action_plunder"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Locker räubern 👜", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { viewModel.executeHeistAction("HACK") },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("action_hack"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("System hacken 💾", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        Button(
                            onClick = { viewModel.executeHeistAction("HOSTAGE") },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("action_hostage"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Geiseln bedrohen 🗣️", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    // TRIGGER GETAWAY PREEMPTIVELY
                    Button(
                        onClick = { viewModel.startGetawayPhase() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                            .testTag("action_getaway_trigger"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("FLUCHT ANTRETTEN (BEUTE SICHERN)🏃💨", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }
        } else {
            // PHASE 2: SPEKTACULAR ESCAPE CHASE VIEW
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // THE ROAD RADAR TRACKER
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.Black),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("👮 Cops (Hinter dir)", style = MaterialTheme.typography.labelSmall, color = Color.Red, fontSize = 9.sp)
                            Text("🏁 Versteck (Ziel)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontSize = 9.sp)
                        }

                        // Physical distance layout track
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(24.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF15181C))
                        ) {
                            // Calculate proportions
                            // Start = police, Middle = current getaway, Right = Goal
                            val copOffsetFraction = 0.05f
                            val playerOffsetFraction = minOf(0.95f, maxOf(0.1f, 1f - (escapeDistanceLeft / 1000f)))

                            Text(
                                text = "🏍️",
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = (playerOffsetFraction * 260).dp)
                            )
                            
                            Text(
                                text = "🚔",
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = ((maxOf(0f, playerOffsetFraction - (policeDistanceBehind / 1000f))) * 260).dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Cops: ${policeDistanceBehind}m hinter dir", style = MaterialTheme.typography.bodySmall, color = Color.Red)
                            Text("Noch ${escapeDistanceLeft}m", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // SHIELD INTERACTION METER
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("AUTOPANZER / SCHUTZSCHILD", style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontSize = 9.sp)
                            Text("$vehicleArmorLeft%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (vehicleArmorLeft < 35) Color.Red else MaterialTheme.colorScheme.primary)
                        }

                        Box(modifier = Modifier.width(180.dp)) {
                            LinearProgressIndicator(
                                progress = { vehicleArmorLeft / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (vehicleArmorLeft < 35) Color.Red else MaterialTheme.colorScheme.primary,
                                trackColor = Color(0xFF252C33)
                            )
                        }
                    }
                }

                // ROADBLOCK WARNING BANNER
                if (roadblockActive) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.Red, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF3F1313))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = Color.Red)
                            Text(
                                text = "NAGELSPERRE VORAUS! Ramm sie ('RAMMEN!'), um freie Bahn zu schaffen!",
                                fontSize = 10.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // ACTIONS FOR PHASE 2
                Text(
                    text = "GETAWAY BEWEGUNGEN (RUNDENBASIERT)",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.LightGray,
                    fontWeight = FontWeight.Bold
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { viewModel.executeGetawayTurn("GAS") },
                            modifier = Modifier
                                .weight(1.1f)
                                .height(52.dp)
                                .testTag("getaway_gas"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Vollgas geben 🏎️💨", fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }

                        Button(
                            onClick = { viewModel.executeGetawayTurn("DRIFT") },
                            modifier = Modifier
                                .weight(0.9f)
                                .height(52.dp)
                                .testTag("getaway_drift"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Driften ↪️", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { viewModel.executeGetawayTurn("RAM") },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("getaway_ram"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (roadblockActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (roadblockActive) "Barrikade rammen! 💥" else "Cops rammen! 🛡️",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        Button(
                            onClick = { viewModel.executeGetawayTurn("DISTRACT") },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("getaway_distract"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Polizei ablenken 📱", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // SCROLLABLE TELEMETRY HEIST LOG WINDOW (Very thematic and engaging!)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(0.7f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "HEIST-TELEMETRIE LOGBUCH",
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    reverseLayout = true,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(heistLogs.asReversed()) { log ->
                        Text(
                            text = log,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            fontSize = 9.sp,
                            color = Color.LightGray,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // GIVE UP BUTTON
        TextButton(
            onClick = { viewModel.navigateTo(ActiveScreen.HOME) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("abort_heist_button")
        ) {
            Text("MISSION ABBRECHEN (Im Stich lassen)", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}
