package com.example.compose_clean_architecture.presentation.screens.imposter

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import com.example.compose_clean_architecture.domain.entity.ImposterSession
import com.example.compose_clean_architecture.domain.entity.Player
import com.example.compose_clean_architecture.presentation.components.AppText
import com.example.compose_clean_architecture.ui.theme.*

class ImposterVotingScreen(private val session: ImposterSession) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        
        var currentSession by remember { mutableStateOf(session) }
        var selectedPlayerForElimination by remember { mutableStateOf<Player?>(null) }
        
        var showRevealDialog by remember { mutableStateOf(false) }
        var revealedPlayer by remember { mutableStateOf<Player?>(null) }

        val alivePlayers = currentSession.players.filter { it.isAlive }

        fun handleElimination(player: Player) {
            // Update player state to isAlive = false
            val updatedPlayers = currentSession.players.map {
                if (it.id == player.id) it.copy(isAlive = false) else it
            }
            
            // Check win conditions
            val remainingAlivePlayers = updatedPlayers.filter { it.isAlive }
            val remainingImposters = remainingAlivePlayers.filter { it.isImposter }.size
            val remainingCitizens = remainingAlivePlayers.size - remainingImposters
            
            var isGameOver = false
            var winnerSide: String? = null
            
            if (remainingImposters == 0) {
                isGameOver = true
                winnerSide = "CITIZENS"
            } else if (remainingImposters >= remainingCitizens) {
                isGameOver = true
                winnerSide = "IMPOSTERS"
            }
            
            val updatedSession = currentSession.copy(
                players = updatedPlayers,
                isGameOver = isGameOver,
                winnerSide = winnerSide
            )
            
            revealedPlayer = player
            currentSession = updatedSession
            showRevealDialog = true
        }

        AddaGamesBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(20.dp))
                
                AppText.HeadlineLargeBold(
                    text = "Cast Your Vote",
                    color = Color.White
                )
                AppText.BodyMedium(
                    text = "Which player is acting suspicious? Tap to eliminate them.",
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Grids of Alive Players
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(alivePlayers) { player ->
                        VoteCard(player = player) {
                            selectedPlayerForElimination = player
                        }
                    }
                }
            }

            // Elimination Confirmation dialog
            selectedPlayerForElimination?.let { player ->
                AlertDialog(
                    onDismissRequest = { selectedPlayerForElimination = null },
                    title = {
                        AppText.TitleLargeBold("Eliminate Player?", color = Color.White)
                    },
                    text = {
                        AppText.BodyMedium(
                            text = "Are you absolutely sure you want to eliminate ${player.name}? This will reveal their secret role.",
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                selectedPlayerForElimination = null
                                handleElimination(player)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonRed)
                        ) {
                            AppText.LabelLargeBold("ELIMINATE", color = Color.White)
                        }
                    },
                    dismissButton = {
                        Button(
                            onClick = { selectedPlayerForElimination = null },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f))
                        ) {
                            AppText.LabelLargeBold("CANCEL", color = Color.White)
                        }
                    },
                    containerColor = DarkCardSurface,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                )
            }

            // Dramatic Reveal Dialog
            if (showRevealDialog && revealedPlayer != null) {
                val player = revealedPlayer!!
                Dialog(onDismissRequest = {}) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .background(DarkCardSurface)
                            .border(
                                2.dp,
                                if (player.isImposter) NeonRed else NeonPurple,
                                RoundedCornerShape(32.dp)
                            )
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            AppText.HeadlineLargeBold(
                                text = player.name.uppercase(),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            AppText.TitleMedium(
                                text = "was revealed to be...",
                                color = Color.White.copy(alpha = 0.6f)
                            )
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            if (player.isImposter) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(NeonRed.copy(alpha = 0.15f))
                                        .border(1.dp, NeonRed, RoundedCornerShape(16.dp))
                                        .padding(horizontal = 24.dp, vertical = 12.dp)
                                ) {
                                    AppText.DisplaySmallBold(
                                        text = "AN IMPOSTER",
                                        color = NeonRed,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(NeonPurple.copy(alpha = 0.15f))
                                        .border(1.dp, NeonPurple, RoundedCornerShape(16.dp))
                                        .padding(horizontal = 24.dp, vertical = 12.dp)
                                ) {
                                    AppText.DisplaySmallBold(
                                        text = "A CITIZEN",
                                        color = NeonPurple,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(32.dp))
                            
                            Button(
                                onClick = {
                                    showRevealDialog = false
                                    if (currentSession.isGameOver) {
                                        navigator?.push(ImposterResultScreen(session = currentSession))
                                    } else {
                                        // Push another round of gameplay
                                        navigator?.push(ImposterGameplayScreen(session = currentSession))
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (player.isImposter) NeonRed else NeonPurple
                                ),
                                shape = RoundedCornerShape(100.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                AppText.TitleMediumBold(
                                    text = if (currentSession.isGameOver) "SEE GAME RESULTS" else "CONTINUE NEXT ROUND",
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VoteCard(player: Player, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(
                1.dp,
                Color.White.copy(alpha = 0.1f),
                RoundedCornerShape(24.dp)
            )
            .clickable { onClick() }
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                AppText.TitleMediumBold(
                    text = player.name.firstOrNull()?.toString()?.uppercase() ?: "",
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            AppText.TitleSmallBold(
                text = player.name,
                color = Color.White
            )
        }
    }
}
