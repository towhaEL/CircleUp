package com.example.compose_clean_architecture.presentation.screens.charades

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import com.example.compose_clean_architecture.domain.entity.CharadesSession
import com.example.compose_clean_architecture.domain.entity.LastCharadesConfig
import com.example.compose_clean_architecture.domain.entity.CharadesPlayer
import com.example.compose_clean_architecture.domain.repository.GameRepository
import com.example.compose_clean_architecture.presentation.components.AppText
import com.example.compose_clean_architecture.ui.theme.*
import org.koin.compose.koinInject
import kotlin.random.Random

class CharadesSetupScreen : Screen {
    private fun readResolve(): Any = CharadesSetupScreen()

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val gameRepo: GameRepository = koinInject()

        // Configuration States
        var playerCount by remember { mutableIntStateOf(4) }
        val allPacks = remember { gameRepo.getCharadesPacks() }
        var selectedPackIds by remember { mutableStateOf<Set<String>>(emptySet()) }

        // Restore last config on first load
        LaunchedEffect(Unit) {
            val last = gameRepo.getLastCharadesConfig()
            playerCount = last.playerCount
            val validIds = last.selectedPackIds.filter { id ->
                allPacks.any { it.id == id }
            }.toSet()
            selectedPackIds = if (validIds.isEmpty()) {
                setOf(allPacks.first().id)
            } else {
                validIds
            }
        }

        // Calculate total phrases available
        val totalPhrases = remember(selectedPackIds, allPacks) {
            allPacks.filter { it.id in selectedPackIds }.sumOf { it.phrases.size }
        }

        val isValid = totalPhrases >= playerCount

        AddaGamesBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Top Bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = { navigator?.pop() },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    AppText.TitleLargeBold(text = "Charades Setup", color = Color.White)
                    
                    IconButton(
                        onClick = { navigator?.push(CharadesWordsSettingsScreen()) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Players Selection
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Group,
                                contentDescription = null,
                                tint = NeonOrange,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                AppText.TitleMediumBold("Players", color = Color.White)
                                AppText.BodySmall("Total playing", color = Color.White.copy(alpha = 0.5f))
                            }
                        }
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (playerCount > 2) playerCount-- },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            ) {
                                Icon(Icons.Default.Remove, "Decrease", tint = Color.White)
                            }
                            
                            AppText.TitleLargeBold(
                                text = playerCount.toString(),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            
                            IconButton(
                                onClick = { if (playerCount < 20) playerCount++ },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            ) {
                                Icon(Icons.Default.Add, "Increase", tint = Color.White)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Categories Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Category,
                        contentDescription = null,
                        tint = NeonOrange,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        AppText.TitleMediumBold("Categories", color = Color.White)
                        AppText.BodySmall("Select one or more", color = Color.White.copy(alpha = 0.5f))
                    }
                }

                // Categories Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(allPacks) { pack ->
                        val isSelected = selectedPackIds.contains(pack.id)
                        val isCustom = pack.id == "custom_charades"
                        val count = pack.phrases.size

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isSelected) NeonOrange.copy(alpha = 0.2f)
                                    else Color.White.copy(alpha = 0.04f)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) NeonOrange else Color.White.copy(alpha = 0.1f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    selectedPackIds = if (isSelected) {
                                        if (selectedPackIds.size > 1) selectedPackIds - pack.id else selectedPackIds
                                    } else {
                                        selectedPackIds + pack.id
                                    }
                                }
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AppText.BodyMediumBold(
                                    text = pack.name,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                AppText.LabelSmall(
                                    text = "$count phrases",
                                    color = if (isSelected) NeonOrange else Color.White.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }

                // Error message if invalid
                AnimatedVisibility(
                    visible = !isValid,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(NeonRed.copy(alpha = 0.1f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = NeonRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        AppText.BodySmall(
                            text = "Not enough phrases ($totalPhrases) for $playerCount players. Select more categories.",
                            color = NeonRed
                        )
                    }
                }

                // Start Button
                Button(
                    onClick = {
                        gameRepo.saveLastCharadesConfig(
                            LastCharadesConfig(
                                playerCount = playerCount,
                                selectedPackIds = selectedPackIds
                            )
                        )

                        // Collect all selected phrases
                        val allSelectedPhrases = allPacks
                            .filter { it.id in selectedPackIds }
                            .flatMap { it.phrases }
                            .shuffled(Random(System.currentTimeMillis()))
                            .take(playerCount) // ensure we only take exactly what we need
                        
                        // Create Players
                        val playersList = (1..playerCount).map { index ->
                            CharadesPlayer(
                                id = "P$index",
                                name = "Player $index",
                                phrase = allSelectedPhrases[index - 1]
                            )
                        }

                        val session = CharadesSession(players = playersList)
                        navigator?.push(CharadesRevealScreen(session, 0))
                    },
                    enabled = isValid,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonOrange,
                        disabledContainerColor = Color.White.copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                        .height(56.dp)
                ) {
                    AppText.TitleMediumBold(
                        text = "START GAME",
                        color = if (isValid) Color.White else Color.White.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }
}
