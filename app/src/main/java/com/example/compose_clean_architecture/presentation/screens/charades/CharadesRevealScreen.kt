package com.example.compose_clean_architecture.presentation.screens.charades

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import com.example.compose_clean_architecture.presentation.components.AppText
import com.example.compose_clean_architecture.ui.theme.*
import kotlinx.coroutines.delay

class CharadesRevealScreen(
    private val session: CharadesSession,
    private val currentPlayerIndex: Int
) : Screen {
    private fun readResolve(): Any = CharadesRevealScreen(session, currentPlayerIndex)

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        var showPhrase by remember { mutableStateOf(false) }
        var hasRevealed by remember { mutableStateOf(false) }

        val currentPlayer = session.players.getOrNull(currentPlayerIndex)

        // Pre-safety check
        if (currentPlayer == null) {
            LaunchedEffect(Unit) {
                // If somehow index is out of bounds, pop to root
                navigator?.popUntilRoot()
            }
            return
        }

        AddaGamesBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))

                // Progress Indicator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppText.BodyMediumBold(
                        text = "PLAYER ${currentPlayerIndex + 1} OF ${session.players.size}",
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Pass Device Banner
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(NeonOrange.copy(alpha = 0.15f))
                        .border(1.dp, NeonOrange.copy(alpha = 0.3f), RoundedCornerShape(100.dp))
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    AppText.TitleSmallBold(
                        text = "Pass device to ${currentPlayer.name}",
                        color = NeonOrange
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Phrase Reveal Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(32.dp))
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AnimatedVisibility(
                            visible = !showPhrase,
                            enter = fadeIn(animationSpec = tween(300)),
                            exit = fadeOut(animationSpec = tween(300))
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.4f),
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                AppText.TitleMedium(
                                    text = "Tap below to reveal your phrase",
                                    color = Color.White.copy(alpha = 0.6f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = showPhrase,
                            enter = fadeIn(animationSpec = tween(300)),
                            exit = fadeOut(animationSpec = tween(300))
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AppText.LabelSmall(
                                    text = "YOUR PHRASE",
                                    color = NeonOrange
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                AppText.HeadlineLargeBold(
                                    text = currentPlayer.phrase,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Action Button
                val isLastPlayer = currentPlayerIndex == session.players.size - 1

                Button(
                    onClick = {
                        if (!showPhrase && !hasRevealed) {
                            showPhrase = true
                            hasRevealed = true
                        } else if (showPhrase) {
                            showPhrase = false
                        } else {
                            if (isLastPlayer) {
                                navigator?.replace(CharadesGameplayScreen(session))
                            } else {
                                navigator?.replace(CharadesRevealScreen(session, currentPlayerIndex + 1))
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!showPhrase && hasRevealed) NeonBlue else NeonOrange
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (!showPhrase) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        AppText.TitleMediumBold(
                            text = when {
                                !showPhrase && !hasRevealed -> "SHOW PHRASE"
                                showPhrase -> "HIDE PHRASE"
                                else -> if (isLastPlayer) "FINISH & PLAY" else "NEXT PLAYER"
                            },
                            color = Color.White
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
