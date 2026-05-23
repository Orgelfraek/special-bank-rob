package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.ActiveScreen
import com.example.viewmodel.HeistViewModel

@Composable
fun HomeScreen(
    viewModel: HeistViewModel,
    modifier: Modifier = Modifier
) {
    val progress by viewModel.progressState.collectAsState()
    val musicEnabled by viewModel.musicEnabled.collectAsState()
    val lastOutcome by viewModel.lastGameOutcomeMessage.collectAsState()

    val currentVehicle = viewModel.currentVehicleItem
    val currentSkin = viewModel.currentSkinItem
    val currentPet = viewModel.currentPetItem

    val heistTargets = listOf(
        Triple("Kleiner Kiosk", "Geringes Risiko. Perfekt zum Ausprobieren.", "\$800 - \$1.500"),
        Triple("Stadtsparkasse", "Mittlere Wachen. Standard-Alarmsystem.", "\$3.500 - \$8.000"),
        Triple("Zentral-Tresordepot", "Hochsicherheitstrakt, Laserschranken, Hubschrauber-Gefahr.", "\$15.000 - \$45.000")
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // MAIN CINEMATIC HERO HEADER
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(0.3f), RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1E2429),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "WILLKOMMEN IM HQ",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = "Diebe am Werk",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        
                        // SOUNDTRACK BACKGROUND MUSIC SWITCHER
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(30.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { viewModel.toggleMusic() }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = if (musicEnabled) Icons.Default.PlayArrow else Icons.Default.PlayArrow,
                                contentDescription = "Musik",
                                tint = if (musicEnabled) MaterialTheme.colorScheme.primary else Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (musicEnabled) "Sound On" else "Sound Off",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (musicEnabled) MaterialTheme.colorScheme.primary else Color.Gray,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.primary.copy(0.15f), thickness = 1.dp)

                    // CLEAN CASH PILE CONTAINER (GLOWING CONTROLLER)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "DEIN ERSTEHLTES VERMÖGEN:",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "\$${progress.cash}",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.secondary, // Golden wealth
                                modifier = Modifier.testTag("cash_display")
                            )
                        }
                        Text(
                            text = "💰",
                            fontSize = 38.sp
                        )
                    }

                    // Stat summary mini-row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Coups gesamt", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text("${progress.totalHeists}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Erfolgreich", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text("${progress.successfulHeists}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // BUSTED OR PAYOUT BANNER (if screen finished recently)
        lastOutcome?.let { outcome ->
            item {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (outcome.startsWith("ERFOLG")) Color(0xFF1E3A24) else Color(0xFF3B1E1E)
                        ),
                        border = BorderStroke(1.dp, if (outcome.startsWith("ERFOLG")) Color(0xFF4CAF50) else Color(0xFFF44336)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (outcome.startsWith("ERFOLG")) "🎉 SENSATIONELLER COUP!" else "🚨 WEGGESPERRT!",
                                fontWeight = FontWeight.Bold,
                                color = if (outcome.startsWith("ERFOLG")) Color(0xFF81C784) else Color(0xFFE57373),
                                fontSize = 16.sp
                            )
                            Text(
                                text = outcome,
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // HEIST SETUP DOCK (Skins & Vehicles status summary)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "AKTIVES RAID-SETUP",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Vehicle Dock Card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.navigateTo(ActiveScreen.GARAGE) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(currentVehicle.icon, fontSize = 28.sp)
                            Column {
                                Text("Fahrzeug", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                Text(currentVehicle.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }

                    // Skin & Pet Dock Card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.navigateTo(ActiveScreen.CLOTHES) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (currentPet.id != "none") currentPet.icon else currentSkin.icon,
                                fontSize = 28.sp
                            )
                            Column {
                                Text("Skins & Tier", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                Text(
                                    text = if (currentPet.id != "none") currentPet.name else currentSkin.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // CONTRACTS LIST SELECTOR
        item {
            Text(
                text = "HEIST AUFTRÄGE (RUNDENBASIERT)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(heistTargets) { target ->
            val (title, info, payoutRange) = target
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("heist_target_${title.replace(" ", "_")}")
                    .border(
                        1.dp,
                        if (title == "Zentral-Tresordepot") MaterialTheme.colorScheme.error.copy(0.2f) else MaterialTheme.colorScheme.primary.copy(0.1f),
                        RoundedCornerShape(16.dp)
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title.uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = if (title == "Zentral-Tresordepot") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = info,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }

                        // Difficulty level indicators
                        Row {
                            (1..3).forEach { index ->
                                val activeCount = when (title) {
                                    "Kleiner Kiosk" -> 1
                                    "Stadtsparkasse" -> 2
                                    else -> 3
                                }
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (index <= activeCount) MaterialTheme.colorScheme.error else Color.DarkGray,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Mögliche Beute: ", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            Text(payoutRange, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        }

                        Button(
                            onClick = { viewModel.startCampaignHeist(title, isMultiplayer = false) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (title == "Zentral-Tresordepot") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                contentColor = if (title == "Zentral-Tresordepot") Color.White else MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("start_heist_button_${title.replace(" ", "_")}")
                        ) {
                            Text("Einbrechen", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
