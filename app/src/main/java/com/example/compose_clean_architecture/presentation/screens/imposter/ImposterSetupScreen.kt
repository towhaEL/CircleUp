package com.example.compose_clean_architecture.presentation.screens.imposter

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import com.example.compose_clean_architecture.domain.entity.ImposterSession
import com.example.compose_clean_architecture.domain.entity.LastConfig
import com.example.compose_clean_architecture.domain.entity.Player
import com.example.compose_clean_architecture.domain.repository.GameRepository
import com.example.compose_clean_architecture.presentation.components.AppText
import com.example.compose_clean_architecture.ui.theme.*
import org.koin.compose.koinInject
import kotlin.random.Random

class ImposterSetupScreen : Screen {
    private fun readResolve(): Any = ImposterSetupScreen()

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val gameRepo: GameRepository = koinInject()

        // Configuration States
        var playerCount by remember { mutableIntStateOf(4) }
        var imposterCount by remember { mutableIntStateOf(1) }
        var gameDurationMinutes by remember { mutableIntStateOf(4) }

        val allPacks = remember { gameRepo.getPacks() }
        // Multi-select: set of selected pack IDs
        var selectedPackIds by remember { mutableStateOf<Set<String>>(emptySet()) }

        // Dialog Visibility States
        var showPlayersSheet by remember { mutableStateOf(false) }
        var showImpostersSheet by remember { mutableStateOf(false) }
        var showTimerSheet by remember { mutableStateOf(false) }
        var showSectionsSheet by remember { mutableStateOf(false) }

        // Restore last config on first load
        LaunchedEffect(Unit) {
            val last = gameRepo.getLastConfig()
            playerCount = last.playerCount
            imposterCount = last.imposterCount.coerceAtMost(last.playerCount / 2).coerceAtLeast(1)
            gameDurationMinutes = last.timerMinutes
            val validIds = last.selectedPackIds.filter { id ->
                allPacks.any { it.id == id }
            }.toSet()
            selectedPackIds = if (validIds.isEmpty()) {
                setOf(allPacks.first().id)
            } else {
                validIds
            }
        }

        val selectedCount = selectedPackIds.size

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

                    AppText.TitleLargeBold(
                        text = "Configuration",
                        color = Color.White
                    )

                    IconButton(
                        onClick = { navigator?.push(ImposterWordsSettingsScreen()) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Word Settings",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Four Config Tiles Grid
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ConfigTile(
                            title = "Players",
                            value = playerCount.toString(),
                            icon = Icons.Default.Group,
                            gradientStart = Color(0xFFD904E9),
                            gradientEnd = Color(0xFF86029B),
                            modifier = Modifier.weight(1f)
                        ) { showPlayersSheet = true }

                        ConfigTile(
                            title = "Imposters",
                            value = imposterCount.toString(),
                            icon = Icons.Default.PersonSearch,
                            gradientStart = Color(0xFF5D04E9),
                            gradientEnd = Color(0xFF38029B),
                            modifier = Modifier.weight(1f)
                        ) { showImpostersSheet = true }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ConfigTile(
                            title = "Timer",
                            value = "${gameDurationMinutes}m",
                            icon = Icons.Default.Timer,
                            gradientStart = Color(0xFF5D04E9),
                            gradientEnd = Color(0xFF38029B),
                            modifier = Modifier.weight(1f)
                        ) { showTimerSheet = true }

                        ConfigTile(
                            title = "Categories",
                            value = if (selectedCount == 0) "0" else selectedCount.toString(),
                            icon = Icons.Default.Category,
                            gradientStart = Color(0xFFD904E9),
                            gradientEnd = Color(0xFF86029B),
                            modifier = Modifier.weight(1f)
                        ) { showSectionsSheet = true }
                    }
                }

                // PLAY BUTTON
                Button(
                    onClick = {
                        val activePacks = allPacks.filter { selectedPackIds.contains(it.id) }
                        val mergedWordPairs = activePacks.flatMap { it.wordPairs }
                        if (mergedWordPairs.isEmpty()) {
                            showSectionsSheet = true
                            return@Button
                        }

                        // Save config for next session
                        gameRepo.saveLastConfig(
                            LastConfig(
                                playerCount = playerCount,
                                imposterCount = imposterCount,
                                timerMinutes = gameDurationMinutes,
                                selectedPackIds = selectedPackIds.toList()
                            )
                        )

                        val randomPair = mergedWordPairs[Random.nextInt(mergedWordPairs.size)]
                        val targetWord = randomPair.citizenWord

                        val listPlayers = List(playerCount) { index ->
                            Player(
                                id = index.toString(),
                                name = "Player ${index + 1}",
                                isImposter = false,
                                word = targetWord
                            )
                        }

                        val shuffledPlayers = listPlayers.toMutableList()
                        val imposterIndices = mutableSetOf<Int>()
                        while (imposterIndices.size < imposterCount) {
                            imposterIndices.add(Random.nextInt(playerCount))
                        }

                        val finalizedPlayers = shuffledPlayers.mapIndexed { index, player ->
                            val isImposter = imposterIndices.contains(index)
                            player.copy(
                                isImposter = isImposter,
                                word = if (isImposter) "Imposter" else targetWord
                            )
                        }

                        val session = ImposterSession(
                            players = finalizedPlayers,
                            citizenWord = targetWord,
                            imposterCount = imposterCount,
                            packId = selectedPackIds.joinToString(","),
                            timerDurationMinutes = gameDurationMinutes
                        )

                        navigator?.push(ImposterRevealScreen(session = session))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF86029B)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp)
                        .height(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    AppText.TitleMediumBold("Start Game", color = Color.White)
                }
            }
        }

        // Players Bottom Sheet
        if (showPlayersSheet) {
            BottomSheetDialog(onDismiss = { showPlayersSheet = false }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = null,
                        tint = NeonPurple,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AppText.TitleLargeBold("Number of Players", color = Color.White)
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StepperButton(icon = Icons.Default.Remove) {
                            if (playerCount > 3) {
                                playerCount--
                                val maxAllowed = playerCount / 2
                                if (imposterCount > maxAllowed) imposterCount = maxAllowed.coerceAtLeast(1)
                            }
                        }
                        AppText.DisplayMediumBold(
                            text = playerCount.toString(),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                        StepperButton(icon = Icons.Default.Add) {
                            if (playerCount < 20) playerCount++
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    AppText.LabelSmall(
                        "Player names default to Player 1, Player 2 …",
                        color = Color.White.copy(alpha = 0.4f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Imposters Bottom Sheet
        if (showImpostersSheet) {
            BottomSheetDialog(onDismiss = { showImpostersSheet = false }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.PersonSearch,
                        contentDescription = null,
                        tint = NeonPurple,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AppText.TitleLargeBold("Number of Imposters", color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    AppText.BodySmall(
                        text = "Must be at most 50% of total players.",
                        color = Color.White.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    val maxAllowed = playerCount / 2
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StepperButton(icon = Icons.Default.Remove) {
                            if (imposterCount > 1) imposterCount--
                        }
                        AppText.DisplayMediumBold(
                            text = imposterCount.toString(),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                        StepperButton(icon = Icons.Default.Add) {
                            if (imposterCount < maxAllowed) imposterCount++
                        }
                    }
                }
            }
        }

        // Timer Bottom Sheet
        if (showTimerSheet) {
            BottomSheetDialog(onDismiss = { showTimerSheet = false }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = NeonPurple,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AppText.TitleLargeBold("Game Duration", color = Color.White)
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StepperButton(icon = Icons.Default.Remove) {
                            if (gameDurationMinutes > 1) gameDurationMinutes--
                        }
                        AppText.DisplayMediumBold(
                            text = "$gameDurationMinutes min",
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                        StepperButton(icon = Icons.Default.Add) {
                            if (gameDurationMinutes < 15) gameDurationMinutes++
                        }
                    }
                }
            }
        }

        // Sections / Categories Multi-Select Bottom Sheet
        if (showSectionsSheet) {
            BottomSheetDialog(onDismiss = { showSectionsSheet = false }) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Category,
                                contentDescription = null,
                                tint = NeonPurple,
                                modifier = Modifier.size(22.dp)
                            )
                            AppText.TitleLargeBold(
                                text = "Select Categories",
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        AppText.BodySmall(
                            text = "Select one or more categories. Words are pulled from all selected packs.",
                            color = Color.White.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    items(allPacks.size) { index ->
                        val pack = allPacks[index]
                        val isSelected = selectedPackIds.contains(pack.id)
                        val isEmpty = pack.wordPairs.isEmpty()

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) pack.primaryColor.copy(alpha = 0.12f)
                                    else Color.White.copy(alpha = 0.03f)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) pack.primaryColor.copy(alpha = 0.6f)
                                    else Color.White.copy(alpha = 0.08f),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    selectedPackIds = if (isSelected) {
                                        selectedPackIds - pack.id
                                    } else {
                                        selectedPackIds + pack.id
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = {
                                    selectedPackIds = if (isSelected) {
                                        selectedPackIds - pack.id
                                    } else {
                                        selectedPackIds + pack.id
                                    }
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = pack.primaryColor,
                                    uncheckedColor = Color.White.copy(alpha = 0.3f),
                                    checkmarkColor = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                AppText.TitleSmallBold(text = pack.name, color = Color.White)
                                AppText.BodySmall(
                                    text = if (isEmpty) "No words yet — add via Word Settings"
                                    else "${pack.wordPairs.size} word pairs",
                                    color = if (isEmpty) NeonOrange.copy(alpha = 0.7f)
                                    else Color.White.copy(alpha = 0.45f)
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
fun ConfigTile(
    title: String,
    value: String,
    icon: ImageVector,
    gradientStart: Color,
    gradientEnd: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(colors = listOf(gradientStart, gradientEnd))
            )
            .clickable { onClick() }
            .padding(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(28.dp)
                )
                AppText.DisplayMediumBold(
                    text = value,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            AppText.TitleSmallBold(
                text = title,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun StepperButton(
    icon: ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(RoundedCornerShape(100.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun BottomSheetDialog(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .clip(RoundedCornerShape(28.dp))
                .background(DarkCardSurface)
                .border(1.5.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(28.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}
