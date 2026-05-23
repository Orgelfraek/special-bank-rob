package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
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
import com.example.viewmodel.HeistViewModel

@Composable
fun MultiplayerScreen(
    viewModel: HeistViewModel,
    modifier: Modifier = Modifier
) {
    var multiplayerTab by remember { mutableStateOf("LOCAL") } // "LOCAL" or "ONLINE"
    var chatInput by remember { mutableStateOf("") }

    val chatMessages = viewModel.chatMessages
    val opponents = viewModel.onlineOpponents

    // Classes for local coop
    val p1Class by viewModel.p1Class.collectAsState()
    val p2Class by viewModel.p2Class.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // SCREEN TITLES
        item {
            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                Text(
                    text = "SYNDIKATS-NETZWERK",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Heist Multiplayer",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Arbeite mit Partnern zusammen! Teilt euch Aufgaben, lenkt die Polizei ab und flieht gemeinsam.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }

        // TABS FOR LOCAL VS ONLINE
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp)
            ) {
                Button(
                    onClick = { multiplayerTab = "LOCAL" },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("multiplayer_local_tab"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (multiplayerTab == "LOCAL") MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (multiplayerTab == "LOCAL") Color.Black else Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    elevation = null
                ) {
                    Icon(imageVector = Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Lokaler Ko-Op", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }

                Button(
                    onClick = { multiplayerTab = "ONLINE" },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("multiplayer_online_tab"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (multiplayerTab == "ONLINE") MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (multiplayerTab == "ONLINE") Color.Black else Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    elevation = null
                ) {
                    Icon(imageVector = Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Online-Sim", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        if (multiplayerTab == "LOCAL") {
            // RENDERING LOCAL PASS AND PLAY SCHEMATICS
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(0.2f), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "PASS & PLAY SPEZIFIKATIONEN",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Zwei Spieler teilen sich ein Telefon und agieren abwechselnd. Ein perfektes Team besteht aus einem Hacker und einem professionellen Fahrer/Sprengmeister.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray
                        )

                        Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

                        // PLAYER 1 SPEC CARD
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("SPIELER 1 (Lead Robber)", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                Text("🔓 Master-Hacker", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Badge(containerColor = MaterialTheme.colorScheme.tertiary) {
                                Text("SYSTEMS CONTROL", modifier = Modifier.padding(4.dp), fontWeight = FontWeight.Bold, fontSize = 8.sp, color = Color.Black)
                            }
                        }

                        // PLAYER 2 SPEC CARD
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("SPIELER 2 (Support Security)", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                Text("🚗 Flucht-Schnittstelle", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                                Text("GETAWAY SHIELD", modifier = Modifier.padding(4.dp), fontWeight = FontWeight.Bold, fontSize = 8.sp, color = Color.Black)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // START COMPACT COOP RAID BUTTON
                        Button(
                            onClick = { viewModel.startCampaignHeist("Stadtsparkasse", isMultiplayer = true) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("start_local_coop_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("LOKALE MISSION STARTEN 👥", fontWeight = FontWeight.Black, fontSize = 14.sp)
                        }
                    }
                }
            }
        } else {
            // RENDERING ONLINE CHATROOM INTERACTION LOGS
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "MATCHMAKING TERMINAL LOBBY #4090",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )

                        // ACTIVE LOBBY MEMBERS
                        Text("Verbundene Gangmitglieder:", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            opponents.forEach { bot ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(0.3f), RoundedCornerShape(8.dp))
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("👤", fontSize = 18.sp)
                                        Text(bot["name"].toString(), fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        Text("Rolle: ${bot["role"]}", fontSize = 8.sp, color = Color.LightGray)
                                    }
                                }
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))

                        // CHAT VIEWPORT CONTAINER
                        Text("Planungs-Chatroom:", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black)
                                .border(1.dp, Color.DarkGray, RoundedCornerShape(10.dp))
                                .padding(8.dp)
                        ) {
                            if (chatMessages.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Terminal initialisiert. Schreibe etwas im Chat...", fontSize = 11.sp, color = Color.DarkGray)
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(chatMessages) { msg ->
                                        val isMe = msg.startsWith("Du:")
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(if (isMe) MaterialTheme.colorScheme.primary.copy(0.15f) else MaterialTheme.colorScheme.surfaceVariant)
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = msg,
                                                    fontSize = 11.sp,
                                                    color = if (isMe) MaterialTheme.colorScheme.primary else Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // CHAT ENTRY INPUT
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = chatInput,
                                onValueChange = { chatInput = it },
                                placeholder = { Text("Tippe deine Taktik vor...", fontSize = 11.sp) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("chat_input_field"),
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = Color.DarkGray
                                ),
                                textStyle = LocalTextStyle.current.copy(fontSize = 11.sp)
                            )

                            IconButton(
                                onClick = {
                                    if (chatInput.isNotBlank()) {
                                        viewModel.submitMultiplayerChat(chatInput)
                                        chatInput = ""
                                    }
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                                    .size(48.dp)
                                    .testTag("send_chat_button")
                            ) {
                                Icon(imageVector = Icons.Default.Send, contentDescription = "Senden", tint = Color.Black, modifier = Modifier.size(16.dp))
                            }
                        }

                        // START COOP LOBBY HEIST TRIGGER
                        Button(
                            onClick = { viewModel.startCampaignHeist("Zentral-Tresordepot", isMultiplayer = true, onlineSimulated = true) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("start_sim_online_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("SIM MULTIPLAYER MASSEN-COUP SPEIEREN", fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
