package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ActiveScreen
import com.example.viewmodel.HeistViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge to edge immersive design
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                val viewModel: HeistViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()
                val heistActive by viewModel.heistActive.collectAsState()

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("main_scaffold"),
                    bottomBar = {
                        // Collapse bottom navigation completely during Heist gameplay for full immersion
                        if (!heistActive) {
                            HeistBottomNavigation(
                                currentScreen = currentScreen,
                                onTabSelected = { screen ->
                                    viewModel.navigateTo(screen)
                                }
                            )
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (heistActive) {
                            // Active turn-based campaign game
                            HeistGameScreen(viewModel = viewModel)
                        } else {
                            // Swapping normal screen tabs
                            AnimatedContent(
                                targetState = currentScreen,
                                label = "ScreenTransition"
                            ) { screen ->
                                when (screen) {
                                    ActiveScreen.HOME -> HomeScreen(viewModel = viewModel)
                                    ActiveScreen.GARAGE -> GarageScreen(viewModel = viewModel)
                                    ActiveScreen.CLOTHES -> ClothesScreen(viewModel = viewModel)
                                    ActiveScreen.CASINO -> CasinoScreen(viewModel = viewModel)
                                    ActiveScreen.MULTIPLAYER -> MultiplayerScreen(viewModel = viewModel)
                                    ActiveScreen.HEIST_GAME -> {} // Handled by outer branch
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// STYLISH CUSTOM HEIST BOTTOM NAVIGATION
@Composable
fun HeistBottomNavigation(
    currentScreen: ActiveScreen,
    onTabSelected: (ActiveScreen) -> Unit
) {
    val items = listOf(
        Triple(ActiveScreen.HOME, "HQ", "🏠"),
        Triple(ActiveScreen.GARAGE, "Garage", "🏎️"),
        Triple(ActiveScreen.CLOTHES, "Wardrobe", "👤"),
        Triple(ActiveScreen.CASINO, "Casino", "🎰"),
        Triple(ActiveScreen.MULTIPLAYER, "Syndikat", "👥")
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        tonalElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (screen, label, emoji) ->
                val isSelected = currentScreen == screen
                val activeColor = MaterialTheme.colorScheme.primary
                val inactiveColor = Color.Gray

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onTabSelected(screen) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("nav_tab_${screen.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = emoji,
                        fontSize = 20.sp,
                        color = if (isSelected) Color.White else Color.Gray
                    )
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                        color = if (isSelected) activeColor else inactiveColor
                    )
                }
            }
        }
    }
}
