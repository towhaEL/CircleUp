package com.example.compose_clean_architecture.presentation.screens.charades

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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwipeDown
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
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
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import com.example.compose_clean_architecture.domain.entity.CharadesSession
import com.example.compose_clean_architecture.presentation.components.AppText
import com.example.compose_clean_architecture.presentation.screens.dashboard.tabs.SettingsTab
import com.example.compose_clean_architecture.ui.theme.*

class CharadesRevealScreen(
    private val session: CharadesSession,
    private val currentPlayerIndex: Int
) : Screen {
    private fun readResolve(): Any = CharadesRevealScreen(session, currentPlayerIndex)

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val context = LocalContext.current

        var showPhrase by remember(currentPlayerIndex) { mutableStateOf(false) }

        val currentPlayer = session.players.getOrNull(currentPlayerIndex)

        // Pre-safety check
        if (currentPlayer == null) {
            LaunchedEffect(Unit) {
                // If somehow index is out of bounds, pop to root
                navigator?.popUntilRoot()
            }
            return
        }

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
            targetValue = if (showPhrase) 180f else 0f,
            animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
            label = "cardFlip",
            finishedListener = {
                if (!showPhrase) {
                    val isLastPlayer = currentPlayerIndex == session.players.size - 1
                    if (isLastPlayer) {
                        navigator?.replace(CharadesGameplayScreen(session))
                    } else {
                        navigator?.replace(CharadesRevealScreen(session, currentPlayerIndex + 1))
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
                            tint = NeonOrange,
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
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(320.dp) // Larger height for phrases
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        }
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            if (isFlipped) {
                                Brush.verticalGradient(
                                    listOf(NeonOrange.copy(alpha = 0.2f), Color(0xFF1E1E2C))
                                )
                            } else {
                                SolidColor(Color(0xFF5D04E9))
                            }
                        )
                        .border(
                            2.dp,
                            if (isFlipped) {
                                NeonOrange
                            } else {
                                Color.White.copy(alpha = 0.25f)
                            },
                            RoundedCornerShape(32.dp)
                        )
                        .clickable {
                            triggerVibration()
                            showPhrase = !showPhrase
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
                            AppText.BodySmall(
                                text = "YOUR PHRASE",
                                color = Color.White.copy(alpha = 0.55f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            AppText.HeadlineLargeBold(
                                text = currentPlayer.phrase,
                                color = NeonOrange,
                                textAlign = TextAlign.Center
                            )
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
                    imageVector = if (showPhrase) Icons.Default.TouchApp else Icons.Default.SwipeDown,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(28.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                AppText.BodyMedium(
                    text = if (showPhrase) "Tap the card again to hide." else "Tap the card to reveal your phrase.",
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        }
    }
}
