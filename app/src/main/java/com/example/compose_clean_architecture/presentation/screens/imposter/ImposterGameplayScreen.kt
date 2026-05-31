package com.example.compose_clean_architecture.presentation.screens.imposter

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import com.example.compose_clean_architecture.domain.entity.ImposterSession
import com.example.compose_clean_architecture.presentation.components.AppText
import com.example.compose_clean_architecture.ui.theme.*
import kotlinx.coroutines.delay

class ImposterGameplayScreen(private val session: ImposterSession) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current

        var timeRemaining by remember { mutableIntStateOf(session.timerDurationMinutes * 60) }
        var isTimerRunning by remember { mutableStateOf(true) }

        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val scale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = if (isTimerRunning && timeRemaining <= 10) 1.15f else 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(if (timeRemaining <= 10) 500 else 1000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale"
        )

        LaunchedEffect(isTimerRunning, timeRemaining) {
            if (isTimerRunning && timeRemaining > 0) {
                delay(1000)
                timeRemaining--
            }
        }

        val timerColor = when {
            timeRemaining <= 10 -> NeonRed
            timeRemaining <= 30 -> NeonOrange
            else -> NeonPurple
        }

        AddaGamesBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                AppText.HeadlineLargeBold(
                    text = "Discuss & Identify",
                    color = Color.White
                )
                AppText.BodyMedium(
                    text = "Describe your word. The Imposter must blend in!",
                    color = Color.White.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(44.dp))

                // Timer Circle
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    timerColor.copy(alpha = 0.18f),
                                    Color.Transparent
                                )
                            )
                        )
                        .clickable { isTimerRunning = !isTimerRunning },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size((200 * scale).dp)
                            .clip(CircleShape)
                            .border(2.5.dp, timerColor, CircleShape)
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val minutes = timeRemaining / 60
                        val seconds = timeRemaining % 60
                        AppText.DisplayMediumBold(
                            text = "%02d:%02d".format(minutes, seconds),
                            color = if (timeRemaining <= 10) NeonRed else Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.45f),
                                modifier = Modifier.size(14.dp)
                            )
                            AppText.LabelSmall(
                                text = if (isTimerRunning) "TAP TO PAUSE" else "TAP TO RESUME",
                                color = Color.White.copy(alpha = 0.45f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))

                // Discussion Guidelines Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = NeonYellow.copy(alpha = 0.85f),
                                modifier = Modifier.size(18.dp)
                            )
                            AppText.TitleSmallBold(
                                text = "Discussion Guidelines",
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        BulletPoint("Each player describes their word in one sentence or word.")
                        Spacer(modifier = Modifier.height(6.dp))
                        BulletPoint("Never say the word itself or list its letters.")
                        Spacer(modifier = Modifier.height(6.dp))
                        BulletPoint("The Imposter doesn't know the word — they must guess and bluff!")
                        Spacer(modifier = Modifier.height(6.dp))
                        BulletPoint("After the timer ends, vote to eliminate the suspected imposter.")
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        isTimerRunning = false
                        navigator?.popUntil { it is ImposterSetupScreen }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    AppText.TitleMediumBold("Done", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun BulletPoint(text: String) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 7.dp)
                .size(4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.4f))
        )
        AppText.BodyMedium(
            text = text,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}
