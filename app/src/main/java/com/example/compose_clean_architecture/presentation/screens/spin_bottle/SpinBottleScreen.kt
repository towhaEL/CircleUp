package com.example.compose_clean_architecture.presentation.screens.spin_bottle

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import com.example.compose_clean_architecture.presentation.components.AppText
import com.example.compose_clean_architecture.presentation.screens.dashboard.tabs.SettingsTab
import com.example.compose_clean_architecture.ui.theme.*
import kotlin.math.*
import kotlin.random.Random

class SpinBottleScreen : Screen {
    private fun readResolve(): Any = SpinBottleScreen()

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val context = LocalContext.current
        val textMeasurer = rememberTextMeasurer()

        var playerCount by remember { mutableIntStateOf(4) }
        var isSpinning by remember { mutableStateOf(false) }
        var winnerIndex by remember { mutableIntStateOf(-1) }
        var targetAngle by remember { mutableFloatStateOf(0f) }

        // Pulse animation for the winner wedge
        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val pulseAlpha by infiniteTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.7f,
            animationSpec = infiniteRepeatable(
                animation = tween(800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseAlpha"
        )

        val bottleRotation by animateFloatAsState(
            targetValue = targetAngle,
            animationSpec = tween(
                durationMillis = 2800,
                easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
            ),
            label = "bottleRotation",
            finishedListener = {
                if (isSpinning) {
                    isSpinning = false
                    val normalizedAngle = ((it % 360f) + 360f) % 360f
                    val sectionAngle = 360f / playerCount
                    // The bottle tip points at 0° (top). We offset by 90° since canvas 0° is right.
                    // Wedges start at -90° (top). Player 1 occupies [-90°, -90° + sectionAngle], etc.
                    val adjustedAngle = (normalizedAngle + 90f) % 360f
                    winnerIndex = (adjustedAngle / sectionAngle).toInt() % playerCount
                    // Vibrate on stop
                    if (SettingsTab.isVibrationEnabled) {
                        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                        vibrator?.let {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                it.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE))
                            } else {
                                @Suppress("DEPRECATION")
                                it.vibrate(120)
                            }
                        }
                    }
                }
            }
        )

        fun spin() {
            if (isSpinning) return
            isSpinning = true
            winnerIndex = -1
            // Random extra spin: 3–6 full rotations plus a random sub-section landing
            val extraRotations = (3 + Random.nextInt(4)) * 360f
            val randomOffset = Random.nextFloat() * 360f
            targetAngle += extraRotations + randomOffset
        }

        AddaGamesBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    IconButton(
                        onClick = { navigator?.pop() },
                        modifier = Modifier
                            .align(Alignment.CenterStart)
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
                    AppText.TitleLargeBold(
                        text = "Spin the Bottle",
                        color = Color.White,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                // Winner announcement
                Box(
                    modifier = Modifier
                        .height(52.dp)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AnimatedVisibility(
                            visible = winnerIndex >= 0 && !isSpinning,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(NeonGreen.copy(alpha = 0.15f))
                                    .border(1.dp, NeonGreen.copy(alpha = 0.5f), RoundedCornerShape(100.dp))
                                    .padding(horizontal = 24.dp, vertical = 10.dp)
                            ) {
                                AppText.TitleMediumBold(
                                    text = "Player ${winnerIndex + 1}'s turn!",
                                    color = NeonGreen
                                )
                            }
                        }
                        AnimatedVisibility(
                            visible = winnerIndex < 0 && !isSpinning,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            AppText.BodyMedium(
                                text = "Set players and tap the bottle",
                                color = Color.White.copy(alpha = 0.4f)
                            )
                        }
                        AnimatedVisibility(
                            visible = isSpinning,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            AppText.BodyMediumBold(
                                text = "Spinning...",
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Wheel + Bottle
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Wheel behind the bottle
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                    ) {
                        drawSpinWheel(
                            playerCount = playerCount,
                            winnerIndex = winnerIndex,
                            isSpinning = isSpinning,
                            pulseAlpha = pulseAlpha,
                            textMeasurer = textMeasurer
                        )
                    }

                    // Bottle overlay — tappable, rotates
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .aspectRatio(1f)
                            .graphicsLayer {
                                rotationZ = bottleRotation
                            }
                            .pointerInput(isSpinning) {
                                detectTapGestures {
                                    spin()
                                }
                            }
                    ) {
                        drawBottle(center = center, radius = size.minDimension / 2)
                    }

                    // Idle hint overlay
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AnimatedVisibility(
                            visible = !isSpinning && winnerIndex < 0,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                AppText.LabelSmall(
                                    text = "Tap on the bottle to spin",
                                    color = Color.White.copy(alpha = 0.75f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Player counter
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AppText.TitleMediumBold(text = "Players", color = Color.White)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (playerCount > 2) {
                                        playerCount--
                                        winnerIndex = -1
                                    }
                                },
                                enabled = !isSpinning,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.1f))
                            ) {
                                AppText.TitleLargeBold("−", color = Color.White)
                            }

                            AppText.HeadlineLargeBold(
                                text = playerCount.toString(),
                                color = NeonGreen
                            )

                            IconButton(
                                onClick = {
                                    if (playerCount < 10) {
                                        playerCount++
                                        winnerIndex = -1
                                    }
                                },
                                enabled = !isSpinning,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.1f))
                            ) {
                                AppText.TitleLargeBold("+", color = Color.White)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

private fun DrawScope.drawSpinWheel(
    playerCount: Int,
    winnerIndex: Int,
    isSpinning: Boolean,
    pulseAlpha: Float,
    textMeasurer: androidx.compose.ui.text.TextMeasurer
) {
    val radius = size.minDimension / 2f
    val cx = size.width / 2f
    val cy = size.height / 2f
    val sectionAngle = 360f / playerCount

    // Section colors — alternating subtle tones
    val sectionColors = listOf(
        Color(0xFF1E293B),
        Color(0xFF0F172A)
    )

    for (i in 0 until playerCount) {
        val startAngle = -90f + i * sectionAngle
        val isWinner = i == winnerIndex && !isSpinning

        // Wedge fill
        val fillColor = when {
            isWinner -> NeonGreen.copy(alpha = pulseAlpha)
            else -> sectionColors[i % 2]
        }

        drawArc(
            color = fillColor,
            startAngle = startAngle,
            sweepAngle = sectionAngle,
            useCenter = true,
            topLeft = Offset(cx - radius, cy - radius),
            size = Size(radius * 2, radius * 2)
        )

        // Border ring
        drawArc(
            color = if (isWinner) NeonGreen else Color.White.copy(alpha = 0.12f),
            startAngle = startAngle,
            sweepAngle = sectionAngle,
            useCenter = true,
            topLeft = Offset(cx - radius, cy - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = if (isWinner) 2.dp.toPx() else 1.dp.toPx())
        )

        // Player number text
        val midAngleDeg = startAngle + sectionAngle / 2f
        val midAngleRad = Math.toRadians(midAngleDeg.toDouble())
        val textRadius = radius * 0.68f
        val textX = cx + (textRadius * cos(midAngleRad)).toFloat()
        val textY = cy + (textRadius * sin(midAngleRad)).toFloat()

        val label = "${i + 1}"
        val textStyle = TextStyle(
            fontSize = (radius * 0.13f).sp,
            fontWeight = FontWeight.Bold,
            color = if (isWinner) NeonGreen else Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )
        val measured = textMeasurer.measure(label, textStyle)
        drawText(
            textLayoutResult = measured,
            topLeft = Offset(textX - measured.size.width / 2f, textY - measured.size.height / 2f)
        )
    }

    // Outer ring
    drawCircle(
        color = Color.White.copy(alpha = 0.15f),
        radius = radius,
        center = Offset(cx, cy),
        style = Stroke(width = 2.dp.toPx())
    )

    // Center dot to clean up the wheel
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFF2D3A4A), Color(0xFF1E293B)),
            center = Offset(cx, cy),
            radius = radius * 0.12f
        ),
        radius = radius * 0.12f,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.18f),
        radius = radius * 0.12f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.5.dp.toPx())
    )
}

private fun DrawScope.drawBottle(center: Offset, radius: Float) {
    val cx = center.x
    val cy = center.y

    // --- Bottle geometry (all relative to center, pointing UP = 0°) ---
    val bottleBodyHalfW = radius * 0.14f
    val bottleBodyTop = cy - radius * 0.62f
    val bottleBodyBot = cy + radius * 0.35f

    val neckHalfW = radius * 0.065f
    val neckTop = cy - radius * 0.88f
    val neckBot = bottleBodyTop

    val capHalfW = radius * 0.09f
    val capTop = cy - radius * 0.96f
    val capBot = neckTop

    // Body
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF4CAF50), Color(0xFF2E7D32)),
            startY = bottleBodyTop,
            endY = bottleBodyBot
        ),
        topLeft = Offset(cx - bottleBodyHalfW, bottleBodyTop),
        size = Size(bottleBodyHalfW * 2, bottleBodyBot - bottleBodyTop),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(bottleBodyHalfW * 0.8f)
    )

    // Body outline
    drawRoundRect(
        color = Color.White.copy(alpha = 0.2f),
        topLeft = Offset(cx - bottleBodyHalfW, bottleBodyTop),
        size = Size(bottleBodyHalfW * 2, bottleBodyBot - bottleBodyTop),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(bottleBodyHalfW * 0.8f),
        style = Stroke(width = 1.5.dp.toPx())
    )

    // Neck
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF388E3C), Color(0xFF4CAF50)),
            startY = neckTop,
            endY = neckBot
        ),
        topLeft = Offset(cx - neckHalfW, neckTop),
        size = Size(neckHalfW * 2, neckBot - neckTop),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(neckHalfW * 0.5f)
    )

    // Cap
    drawRoundRect(
        color = Color(0xFFB0BEC5),
        topLeft = Offset(cx - capHalfW, capTop),
        size = Size(capHalfW * 2, capBot - capTop),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(capHalfW * 0.4f)
    )

    // Highlight glint
    drawRoundRect(
        color = Color.White.copy(alpha = 0.25f),
        topLeft = Offset(cx - bottleBodyHalfW * 0.55f, bottleBodyTop + (bottleBodyBot - bottleBodyTop) * 0.1f),
        size = Size(bottleBodyHalfW * 0.3f, (bottleBodyBot - bottleBodyTop) * 0.45f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(bottleBodyHalfW * 0.15f)
    )

    // Bottom rounded base indicator
    drawLine(
        color = Color.White.copy(alpha = 0.15f),
        start = Offset(cx - bottleBodyHalfW * 0.7f, bottleBodyBot - 4.dp.toPx()),
        end = Offset(cx + bottleBodyHalfW * 0.7f, bottleBodyBot - 4.dp.toPx()),
        strokeWidth = 1.5.dp.toPx(),
        cap = StrokeCap.Round
    )
}
