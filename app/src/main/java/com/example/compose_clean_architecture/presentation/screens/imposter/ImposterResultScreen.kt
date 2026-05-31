package com.example.compose_clean_architecture.presentation.screens.imposter

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import com.example.compose_clean_architecture.domain.entity.ImposterSession
import com.example.compose_clean_architecture.presentation.components.AppText
import com.example.compose_clean_architecture.presentation.screens.dashboard.DashboardScreen
import com.example.compose_clean_architecture.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.random.Random

class ImposterResultScreen(private val session: ImposterSession) : Screen {

    // Simple custom particle model for confetti
    private data class ConfettiParticle(
        var x: Float,
        var y: Float,
        val color: Color,
        val size: Float,
        val speed: Float,
        val angle: Float
    )

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        
        val isCitizensWin = session.winnerSide == "CITIZENS"
        
        // Dynamic confetti state
        val particles = remember { mutableStateListOf<ConfettiParticle>() }
        
        // Spawn particles
        LaunchedEffect(Unit) {
            val colors = listOf(NeonPurple, NeonPink, NeonCyan, NeonYellow, NeonOrange, NeonGreen)
            for (i in 0..60) {
                particles.add(
                    ConfettiParticle(
                        x = Random.nextFloat() * 1000f,
                        y = Random.nextFloat() * -500f,
                        color = colors[Random.nextInt(colors.size)],
                        size = Random.nextFloat() * 12f + 8f,
                        speed = Random.nextFloat() * 8f + 5f,
                        angle = Random.nextFloat() * 0.2f - 0.1f
                    )
                )
            }
            
            // Continuous update tick
            while (true) {
                delay(16)
                particles.forEach { p ->
                    p.y += p.speed
                    p.x += p.angle * p.speed
                    // Reset if fallen off screen
                    if (p.y > 2000f) {
                        p.y = -50f
                        p.x = Random.nextFloat() * 1000f
                    }
                }
            }
        }

        AddaGamesBackground {
            // Draw Confetti Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                particles.forEach { p ->
                    drawCircle(
                        color = p.color,
                        radius = p.size,
                        center = Offset(p.x, p.y)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(30.dp))
                
                // Winner Side Glow Header
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            if (isCitizensWin) NeonPurple.copy(alpha = 0.15f) else NeonRed.copy(alpha = 0.15f)
                        )
                        .border(
                            2.dp,
                            if (isCitizensWin) NeonPurple else NeonRed,
                            RoundedCornerShape(32.dp)
                        )
                        .padding(horizontal = 32.dp, vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AppText.TitleMediumBold(
                            text = "GAME OVER",
                            color = Color.White.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        AppText.DisplaySmallBold(
                            text = if (isCitizensWin) "CITIZENS WIN!" else "IMPOSTERS WIN!",
                            color = if (isCitizensWin) NeonCyan else NeonRed,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                AppText.TitleMedium(
                    text = "Secret word was: ${session.citizenWord}",
                    color = NeonYellow,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Players List Overview Header
                AppText.TitleMediumBold(
                    text = "Full Player Roles Overview",
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable List of players
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(session.players) { player ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                                .padding(16.dp)
                        ) {
                            Column {
                                AppText.TitleSmallBold(
                                    text = player.name,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                AppText.LabelSmall(
                                    text = if (player.isImposter) "Imposter" else "Citizen",
                                    color = if (player.isImposter) NeonRed else NeonPurple
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(
                                        if (player.isAlive) NeonGreen.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                AppText.LabelSmall(
                                    text = if (player.isAlive) "ALIVE" else "ELIMINATED",
                                    color = if (player.isAlive) NeonGreen else Color.White.copy(alpha = 0.5f),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Play Again / Main Menu buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Main Menu Button
                    Button(
                        onClick = {
                            navigator?.popUntil { it is DashboardScreen }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(100.dp))
                    ) {
                        AppText.TitleMediumBold("MAIN MENU", color = Color.White)
                    }

                    // Play Again Button
                    Button(
                        onClick = {
                            navigator?.popUntil { it is ImposterSetupScreen }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                    ) {
                        AppText.TitleMediumBold("PLAY AGAIN", color = Color.White)
                    }
                }
            }
        }
    }
}
