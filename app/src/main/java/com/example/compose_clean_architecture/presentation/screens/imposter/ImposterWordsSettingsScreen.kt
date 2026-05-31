package com.example.compose_clean_architecture.presentation.screens.imposter

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import com.example.compose_clean_architecture.domain.entity.WordPair
import com.example.compose_clean_architecture.domain.repository.GameRepository
import com.example.compose_clean_architecture.presentation.components.AppText
import com.example.compose_clean_architecture.ui.theme.*
import org.koin.compose.koinInject

class ImposterWordsSettingsScreen : Screen {
    private fun readResolve(): Any = ImposterWordsSettingsScreen()

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val gameRepo: GameRepository = koinInject()

        var customWords by remember { mutableStateOf(gameRepo.getCustomWordPairs()) }
        var citizenWordInput by remember { mutableStateOf("") }
        var imposterWordInput by remember { mutableStateOf("") }
        var showError by remember { mutableStateOf(false) }

        fun refreshWords() {
            customWords = gameRepo.getCustomWordPairs()
        }

        AddaGamesBackground {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Top Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    IconButton(
                        onClick = { navigator?.pop() },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .align(Alignment.CenterStart)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    AppText.TitleLargeBold(
                        text = "Word Settings",
                        color = Color.White,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    // --- ADD NEW WORD SECTION ---
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        SectionLabel(title = "Add Custom Word", icon = Icons.Default.Add)
                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(alpha = 0.04f))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = citizenWordInput,
                                    onValueChange = {
                                        citizenWordInput = it
                                        showError = false
                                    },
                                    label = {
                                        Text(
                                            "Citizen Word",
                                            color = Color.White.copy(alpha = 0.5f),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    },
                                    singleLine = true,
                                    isError = showError && citizenWordInput.trim().isEmpty(),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Words,
                                        imeAction = ImeAction.Next
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = NeonPurple,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                        errorBorderColor = NeonRed,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        cursorColor = NeonPurple
                                    )
                                )

                                OutlinedTextField(
                                    value = imposterWordInput,
                                    onValueChange = { imposterWordInput = it },
                                    label = {
                                        Text(
                                            "Imposter Word (optional)",
                                            color = Color.White.copy(alpha = 0.5f),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Words,
                                        imeAction = ImeAction.Done
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = NeonPurple,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        cursorColor = NeonPurple
                                    )
                                )

                                AnimatedVisibility(
                                    visible = showError,
                                    enter = fadeIn(),
                                    exit = fadeOut()
                                ) {
                                    AppText.BodySmall(
                                        text = "Citizen word cannot be empty.",
                                        color = NeonRed
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (citizenWordInput.trim().isEmpty()) {
                                            showError = true
                                            return@Button
                                        }
                                        val impWord = imposterWordInput.trim().ifEmpty { "Imposter" }
                                        gameRepo.addCustomWordPair(citizenWordInput.trim(), impWord)
                                        citizenWordInput = ""
                                        imposterWordInput = ""
                                        showError = false
                                        refreshWords()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    AppText.LabelLargeBold("Add Word", color = Color.White)
                                }
                            }
                        }
                    }

                    // --- CUSTOM WORDS LIST SECTION ---
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SectionLabel(title = "Custom Words", icon = Icons.Default.List)
                            if (customWords.isNotEmpty()) {
                                TextButton(
                                    onClick = {
                                        gameRepo.clearCustomWordPairs()
                                        refreshWords()
                                    }
                                ) {
                                    AppText.LabelSmall(
                                        text = "Clear All",
                                        color = NeonRed.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }

                    if (customWords.isEmpty()) {
                        item {
                            EmptyWordsPlaceholder()
                        }
                    } else {
                        itemsIndexed(customWords) { _, pair ->
                            CustomWordRow(
                                pair = pair,
                                onDelete = {
                                    gameRepo.removeCustomWordPair(pair.citizenWord)
                                    refreshWords()
                                }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = NeonPurple,
            modifier = Modifier.size(18.dp)
        )
        AppText.TitleSmallBold(text = title, color = Color.White)
    }
}

@Composable
private fun CustomWordRow(
    pair: WordPair,
    onDelete: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            AppText.TitleSmallBold(
                text = pair.citizenWord,
                color = Color.White
            )
            AppText.BodySmall(
                text = "Imposter sees: ${pair.imposterWord}",
                color = Color.White.copy(alpha = 0.45f)
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(100.dp))
                .background(NeonRed.copy(alpha = 0.1f))
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete",
                tint = NeonRed.copy(alpha = 0.8f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun EmptyWordsPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(20.dp))
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.EditNote,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.25f),
                modifier = Modifier.size(40.dp)
            )
            AppText.BodyMedium(
                text = "No custom words yet.",
                color = Color.White.copy(alpha = 0.35f),
                textAlign = TextAlign.Center
            )
            AppText.BodySmall(
                text = "Add a word above to get started.",
                color = Color.White.copy(alpha = 0.25f),
                textAlign = TextAlign.Center
            )
        }
    }
}
