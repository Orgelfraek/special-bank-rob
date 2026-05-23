package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.viewmodel.HeistViewModel

@Composable
fun CasinoScreen(
    viewModel: HeistViewModel,
    modifier: Modifier = Modifier
) {
    val progress by viewModel.progressState.collectAsState()
    val reels by viewModel.slotReels.collectAsState()
    val spinning by viewModel.isSlotSpinning.collectAsState()
    val resultText by viewModel.slotResultText.collectAsState()
    val currentBet by viewModel.currentBet.collectAsState()
    val equippedPet = viewModel.currentPetItem

    val hasLuckyCat = equippedPet.id == "cat"

    // Glowing border pulses for jackpot feeling
    val infiniteTransition = rememberInfiniteTransition(label = "JackpotGlow")
    val glowColor by infiniteTransition.animateColor(
        initialValue = MaterialTheme.colorScheme.primary,
        targetValue = MaterialTheme.colorScheme.secondary,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Glow"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // HEADER
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 4.dp)
        ) {
            Text(
                text = "UNDERGROUND CASINO",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text(
                text = "Einarmiger Bandit",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Vervielfache dein Beutegeld oder verliere alles an das Haus!",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }

        // PLAYER CURRENT BALANCE TICKER
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Dein Guthaben", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text("\$${progress.cash}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                }
                
                if (hasLuckyCat) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(0.15f))
                            .padding(8.dp)
                    ) {
                        Text("🐱 Glückskatze aktiv: +15% Chance!", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // SLOT MACHINE ENGINE FRAME (THE PHYSICAL CASINO CABINET)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .border(BorderStroke(3.dp, glowColor), RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF260033), // Purple casino velvet
                            Color(0xFF0D0214)
                        )
                    )
                )
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // FLICKERING BANNER
                Text(
                    text = "🎰 MULTI-PAYOUTS 🎰",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.secondary,
                    letterSpacing = 3.sp
                )

                // THE REELS CONTAINERS (Row of 3 separate windows with depth shadows)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    reels.forEachIndexed { index, symbol ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(120.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xFF15181C),
                                            Color(0xFF2D323B),
                                            Color(0xFF15181C)
                                        )
                                    )
                                )
                                .border(1.dp, Color.DarkGray, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedContent(
                                targetState = symbol,
                                label = "ReelSpin_$index"
                            ) { targetSymbol ->
                                Text(
                                    text = targetSymbol,
                                    fontSize = 48.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.testTag("reel_${index}_symbol")
                                )
                            }
                        }
                    }
                }

                // DIGITIZED RESULTS AND WINNINGS CHASSIS
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    color = Color.Black.copy(0.6f)
                ) {
                    Text(
                        text = resultText,
                        color = if (resultText.startsWith("L") || resultText.startsWith("Z")) Color.LightGray else MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(12.dp)
                            .testTag("slot_result_box")
                    )
                }
            }
        }

        // BET CONTROLS SECTION AND SPIN TRIGGER BUTTON
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "EINSATZ WÄHLEN",
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(50, 200, 1000).forEach { amount ->
                    val isSelected = currentBet == amount
                    Button(
                        onClick = { viewModel.selectBetAmount(amount) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bet_button_$amount"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (isSelected) Color.Black else Color.White
                        ),
                        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.secondary else Color.Transparent),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("\$$amount", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }

            // MAIN DRAW / SPIN LEVER TRIGGER
            Button(
                onClick = { viewModel.spinSlotMachine() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("spin_lever_button"),
                enabled = !spinning,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (spinning) {
                    CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                } else {
                    Text("HEBEL ZIEHEN 🎰", fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
            }
        }
    }
}
