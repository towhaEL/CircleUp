package com.example.compose_clean_architecture.presentation.screens.imposter

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lint.kotlin.metadata.Visibility
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import com.example.compose_clean_architecture.domain.entity.ImposterSession
import com.example.compose_clean_architecture.presentation.components.AppText
import com.example.compose_clean_architecture.presentation.screens.dashboard.tabs.SettingsTab
import com.example.compose_clean_architecture.ui.theme.*

class ImposterRevealScreen(private val session: ImposterSession) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val context = LocalContext.current

        var currentPlayerIndex by remember { mutableIntStateOf(0) }
        var isWordRevealed by remember { mutableStateOf(false) }

        val currentPlayer = session.players[currentPlayerIndex]

        fun triggerVibration() {
            if (SettingsTab.isVibrationEnabled) {
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                vibrator?.let {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        it.vibrate(VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        it.vibrate(80)
                    }
                }
            }
        }

        val rotation by animateFloatAsState(
            targetValue = if (isWordRevealed) 180f else 0f,
            animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
            label = "cardFlip",
            finishedListener = {
                if (!isWordRevealed) {
                    if (currentPlayerIndex < session.players.size - 1) {
                        currentPlayerIndex++
                    } else {
                        navigator?.push(ImposterGameplayScreen(session = session))
                    }
                }
            }
        )

        AddaGamesBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(40.dp))

                // Player indicator
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color.White.copy(alpha = 0.07f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(100.dp))
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = NeonPurple,
                            modifier = Modifier.size(16.dp)
                        )
                        AppText.TitleSmallBold(
                            text = currentPlayer.name,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress indicator
                AppText.BodySmall(
                    text = "${currentPlayerIndex + 1} of ${session.players.size}",
                    color = Color.White.copy(alpha = 0.4f)
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Flippable Card
                val isFlipped = rotation > 90f
                Box(
                    modifier = Modifier
                        .size(260.dp)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        }
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            if (isFlipped) {
                                if (currentPlayer.isImposter) {
                                    Brush.verticalGradient(
                                        listOf(NeonRed.copy(alpha = 0.2f), Color(0xFF1E1E2C))
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        listOf(NeonPurple.copy(alpha = 0.2f), Color(0xFF1E1E2C))
                                    )
                                }
                            } else {
                                SolidColor(Color(0xFF5D04E9))
                            }
                        )
                        .border(
                            2.dp,
                            if (isFlipped) {
                                if (currentPlayer.isImposter) NeonRed else NeonPurple
                            } else {
                                Color.White.copy(alpha = 0.25f)
                            },
                            RoundedCornerShape(32.dp)
                        )
                        .clickable {
                            triggerVibration()
                            isWordRevealed = !isWordRevealed
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isFlipped) {
                        // Revealed back
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationY = 180f }
                                .padding(24.dp)
                        ) {
                            if (currentPlayer.isImposter) {
                                Icon(
                                    imageVector = Icons.Default.Dangerous,
                                    contentDescription = "Imposter",
                                    tint = NeonRed,
                                    modifier = Modifier.size(52.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                AppText.TitleSmallBold(
                                    text = "YOU ARE THE",
                                    color = NeonRed.copy(alpha = 0.8f),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                AppText.HeadlineLargeBold(
                                    text = "IMPOSTER",
                                    color = NeonRed,
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                AppText.BodySmall(
                                    text = "YOUR SECRET WORD",
                                    color = Color.White.copy(alpha = 0.55f),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                AppText.HeadlineLargeBold(
                                    text = currentPlayer.word,
                                    color = NeonCyan,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        // Hidden front
                        Box(modifier = Modifier.fillMaxSize()) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 2.5.dp.toPx()
                                val bracketLength = 22.dp.toPx()
                                val margin = 18.dp.toPx()
                                val bracketsColor = Color.White.copy(alpha = 0.5f)

                                drawLine(bracketsColor, Offset(margin, margin), Offset(margin + bracketLength, margin), strokeWidth)
                                drawLine(bracketsColor, Offset(margin, margin), Offset(margin, margin + bracketLength), strokeWidth)
                                drawLine(bracketsColor, Offset(size.width - margin, margin), Offset(size.width - margin - bracketLength, margin), strokeWidth)
                                drawLine(bracketsColor, Offset(size.width - margin, margin), Offset(size.width - margin, margin + bracketLength), strokeWidth)
                                drawLine(bracketsColor, Offset(margin, size.height - margin), Offset(margin + bracketLength, size.height - margin), strokeWidth)
                                drawLine(bracketsColor, Offset(margin, size.height - margin), Offset(margin, size.height - margin - bracketLength), strokeWidth)
                                drawLine(bracketsColor, Offset(size.width - margin, size.height - margin), Offset(size.width - margin - bracketLength, size.height - margin), strokeWidth)
                                drawLine(bracketsColor, Offset(size.width - margin, size.height - margin), Offset(size.width - margin, size.height - margin - bracketLength), strokeWidth)
                            }

                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Visibility,
                                    contentDescription = "Tap to reveal",
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(64.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))

                // Tap indicator icon
                Icon(
                    imageVector = if (isWordRevealed) Icons.Default.TouchApp else Icons.Default.SwipeDown,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(28.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                AppText.BodyMedium(
                    text = if (isWordRevealed) "Tap the card again to hide." else "Tap the card to reveal your role.",
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        }
    }
}
