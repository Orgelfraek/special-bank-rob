package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.HeistViewModel
import com.example.viewmodel.VehicleItem

@Composable
fun GarageScreen(
    viewModel: HeistViewModel,
    modifier: Modifier = Modifier
) {
    val progress by viewModel.progressState.collectAsState()
    val unlockedList = remember(progress.unlockedVehicles) {
        progress.unlockedVehicles.split(",")
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // SCREEN TITLE
        item {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(
                    text = "FAHRZEUG-FLOTTE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Deine Flucht-Garage",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Wähle das perfekte Transportmittel für den Getaway. Schnellere Wagen weichen Cops aus, stärkere rammen Barrikaden.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }

        items(viewModel.vehicles) { vehicle ->
            val isUnlocked = unlockedList.contains(vehicle.id)
            val isEquipped = progress.currentVehicle == vehicle.id

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vehicle_card_${vehicle.id}")
                    .border(
                        width = if (isEquipped) 2.dp else 1.dp,
                        color = if (isEquipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(20.dp)
                    ),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isEquipped) MaterialTheme.colorScheme.surfaceVariant.copy(0.7f) else MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header: Icon, Name and Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(vehicle.icon, fontSize = 32.sp)
                            }

                            Column {
                                Text(
                                    text = vehicle.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isEquipped) "AKTIV AUSGERÜSTET" else if (isUnlocked) "FREIGESCHALTET" else "VERFÜGBAR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isEquipped) MaterialTheme.colorScheme.primary else if (isUnlocked) Color.LightGray else Color.Gray,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Buy/Equip button or Price tag
                        if (!isUnlocked) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "\$${vehicle.price}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Button(
                                    onClick = { viewModel.selectVehicle(vehicle) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (progress.cash >= vehicle.price) MaterialTheme.colorScheme.secondary else Color.DarkGray,
                                        contentColor = if (progress.cash >= vehicle.price) Color.Black else Color.Gray
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("buy_vehicle_button_${vehicle.id}")
                                ) {
                                    Text("Anschaffen", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Button(
                                onClick = { viewModel.selectVehicle(vehicle) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isEquipped) MaterialTheme.colorScheme.primary else Color.DarkGray,
                                    contentColor = if (isEquipped) Color.Black else Color.White
                                ),
                                enabled = !isEquipped,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("equip_vehicle_button_${vehicle.id}")
                            ) {
                                Text(
                                    text = if (isEquipped) "Aktiv" else "Ausrüsten",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Description text
                    Text(
                        text = vehicle.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )

                    // Stats meters (Speed/Armor/Stealth indicators)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        VehicleStatBar("TOP SPEED (Tempo)", vehicle.speed, MaterialTheme.colorScheme.primary)
                        VehicleStatBar("ABWEHR (Rüstung)", vehicle.armor, MaterialTheme.colorScheme.error)
                        VehicleStatBar("TARNUNG (Stealth)", vehicle.stealth, MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }
    }
}

@Composable
fun VehicleStatBar(
    label: String,
    value: Int,
    barColor: Color
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontSize = 9.sp)
            Text("$value / 100", style = MaterialTheme.typography.labelSmall, color = barColor, fontWeight = FontWeight.Bold, fontSize = 9.sp)
        }
        Spacer(modifier = Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = { value / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = barColor,
            trackColor = Color(0xFF222830)
        )
    }
}
