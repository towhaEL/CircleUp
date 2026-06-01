package com.example.compose_clean_architecture.presentation.screens.dashboard.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.example.compose_clean_architecture.domain.entity.Game
import com.example.compose_clean_architecture.domain.repository.GameRepository
import com.example.compose_clean_architecture.presentation.components.AppText
import com.example.compose_clean_architecture.presentation.screens.imposter.ImposterSetupScreen
import com.example.compose_clean_architecture.presentation.screens.charades.CharadesSetupScreen
import com.example.compose_clean_architecture.presentation.screens.spin_bottle.SpinBottleScreen
import com.example.compose_clean_architecture.ui.theme.AddaGamesBackground
import org.koin.compose.koinInject

object HomeTab : Tab {
    private fun readResolve(): Any = HomeTab

    override val options: TabOptions
        @Composable
        get() {
            return TabOptions(
                index = 0u,
                title = "Games",
                icon = null
            )
        }

    @Composable
    override fun Content() {
        val gameRepo: GameRepository = koinInject()
        val games = gameRepo.getGames()
        val parentNavigator = LocalNavigator.current?.parent

        AddaGamesBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                AppText.HeadlineLargeBold(
                    text = "CircleUp",
                    color = Color.White
                )
                AppText.BodyMedium(
                    text = "Party games for your group",
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 100.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(games) { game ->
                        GameCard(game = game) {
                            if (game.id == "imposter") {
                                parentNavigator?.push(ImposterSetupScreen())
                            } else if (game.id == "charades") {
                                parentNavigator?.push(CharadesSetupScreen())
                            } else if (game.id == "spin_bottle") {
                                parentNavigator?.push(SpinBottleScreen())
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GameCard(game: Game, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        game.primaryColor.copy(alpha = 0.4f),
                        game.secondaryColor.copy(alpha = 0.1f)
                    )
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.2f),
                        Color.White.copy(alpha = 0.04f)
                    )
                ),
                RoundedCornerShape(20.dp)
            )
            .clickable(enabled = !game.isComingSoon) { onClick() }
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                AppText.TitleMediumBold(
                    text = game.name,
                    color = Color.White
                )

                if (game.isComingSoon) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            AppText.BodySmall(
                text = game.description,
                color = Color.White.copy(alpha = 0.6f),
                maxLines = 3
            )

            Spacer(modifier = Modifier.weight(1f))

            if (!game.isComingSoon) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.size(13.dp)
                    )
                    AppText.LabelSmall(
                        text = "${game.minPlayers}–${game.maxPlayers} Players",
                        color = Color.White.copy(alpha = 0.75f),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                AppText.LabelSmall(
                    text = "COMING SOON",
                    color = Color.White.copy(alpha = 0.35f),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
