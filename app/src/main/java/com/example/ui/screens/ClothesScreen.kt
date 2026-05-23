package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Face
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
import com.example.viewmodel.SkinItem
import com.example.viewmodel.PetItem

@Composable
fun ClothesScreen(
    viewModel: HeistViewModel,
    modifier: Modifier = Modifier
) {
    val progress by viewModel.progressState.collectAsState()
    
    val unlockedSkins = remember(progress.unlockedSkins) {
        progress.unlockedSkins.split(",")
    }
    val unlockedPets = remember(progress.unlockedPets) {
        progress.unlockedPets.split(",")
    }

    var selectedSection by remember { mutableStateOf("SKINS") } // "SKINS" or "PETS"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // HEADER
        item {
            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                Text(
                    text = "IDENTITÄT / HILFSTRUPPE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Skins & Helfertiere",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Schalte exklusive Verkleidungen und ausgebildete Tiere frei, um die Polizei auszutricksen und Extra-Beute zu kassieren.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }

        // TABS FOR SKINS VS PETS
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp)
            ) {
                // Skins button
                Button(
                    onClick = { selectedSection = "SKINS" },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_skins"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedSection == "SKINS") MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (selectedSection == "SKINS") Color.Black else Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    elevation = null
                ) {
                    Icon(imageVector = Icons.Default.Face, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Kostüme", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                // Pets button
                Button(
                    onClick = { selectedSection = "PETS" },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_pets"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedSection == "PETS") MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (selectedSection == "PETS") Color.Black else Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    elevation = null
                ) {
                    Icon(imageVector = Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tiere", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        if (selectedSection == "SKINS") {
            // RENDERING THE SKINS LIST
            items(viewModel.skins) { skin ->
                val isUnlocked = unlockedSkins.contains(skin.id)
                val isEquipped = progress.currentSkin == skin.id

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("skin_card_${skin.id}")
                        .border(
                            width = if (isEquipped) 2.dp else 1.dp,
                            color = if (isEquipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp)
                        ),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(skin.colorHex), RoundedCornerShape(12.dp))
                                    .background(Color(skin.colorHex).copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(skin.icon, fontSize = 32.sp)
                            }

                            Column {
                                Text(
                                    text = skin.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = skin.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Trigger button/state
                        if (!isUnlocked) {
                            Button(
                                onClick = { viewModel.selectSkin(skin) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("buy_skin_${skin.id}")
                            ) {
                                Text("\$${skin.price}", fontSize = 11.sp, fontWeight = FontWeight.Black)
                            }
                        } else {
                            Button(
                                onClick = { viewModel.selectSkin(skin) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isEquipped) MaterialTheme.colorScheme.primary else Color.DarkGray,
                                    contentColor = if (isEquipped) Color.Black else Color.White
                                ),
                                enabled = !isEquipped,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("equip_skin_${skin.id}")
                            ) {
                                Text(
                                    text = if (isEquipped) "Aktiv" else "Nutzen",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // RENDERING THE HELPER PETS / ANIMALS LIST
            items(viewModel.pets) { pet ->
                val isUnlocked = unlockedPets.contains(pet.id)
                val isEquipped = progress.currentPet == pet.id

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pet_card_${pet.id}")
                        .border(
                            width = if (isEquipped) 2.dp else 1.dp,
                            color = if (isEquipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp)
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(pet.icon, fontSize = 32.sp)
                                }

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = pet.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (pet.id != "none") {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Badge(containerColor = MaterialTheme.colorScheme.primary.copy(0.2f)) {
                                                Text(
                                                    text = "BONUS ACTIF",
                                                    fontSize = 8.sp,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = if (isEquipped) "Dich begleitend" else "Auf Abruf bereit",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isEquipped) MaterialTheme.colorScheme.primary else Color.Gray,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Trigger Button
                            if (!isUnlocked) {
                                Button(
                                    onClick = { viewModel.selectPet(pet) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = Color.Black
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("buy_pet_${pet.id}")
                                ) {
                                    Text("\$${pet.price}", fontSize = 11.sp, fontWeight = FontWeight.Black)
                                }
                            } else {
                                Button(
                                    onClick = { viewModel.selectPet(pet) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isEquipped) MaterialTheme.colorScheme.primary else Color.DarkGray,
                                        contentColor = if (isEquipped) Color.Black else Color.White
                                    ),
                                    enabled = !isEquipped,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("equip_pet_${pet.id}")
                                ) {
                                    Text(
                                        text = if (isEquipped) "Aktiv" else "Rufen",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

                        // Description & Boost rating
                        Text(
                            text = pet.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray
                        )
                    }
                }
            }
        }
    }
}
