package com.example.compose_clean_architecture.presentation.screens.charades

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
import com.example.compose_clean_architecture.domain.repository.GameRepository
import com.example.compose_clean_architecture.presentation.components.AppText
import com.example.compose_clean_architecture.ui.theme.*
import org.koin.compose.koinInject

class CharadesWordsSettingsScreen : Screen {
    private fun readResolve(): Any = CharadesWordsSettingsScreen()

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val gameRepo: GameRepository = koinInject()

        var customPhrases by remember { mutableStateOf(gameRepo.getCustomCharadesPhrases()) }
        var phraseInput by remember { mutableStateOf("") }
        var showError by remember { mutableStateOf(false) }

        fun refreshPhrases() {
            customPhrases = gameRepo.getCustomCharadesPhrases()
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
                        text = "Custom Phrases",
                        color = Color.White,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    // --- ADD NEW PHRASE SECTION ---
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        SectionLabel(title = "Add Custom Phrase", icon = Icons.Default.Add)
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
                                    value = phraseInput,
                                    onValueChange = {
                                        phraseInput = it
                                        showError = false
                                    },
                                    label = {
                                        Text(
                                            "Phrase or Movie name",
                                            color = Color.White.copy(alpha = 0.5f),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    },
                                    singleLine = true,
                                    isError = showError && phraseInput.trim().isEmpty(),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Sentences,
                                        imeAction = ImeAction.Done
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = NeonOrange,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                        errorBorderColor = NeonRed,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        cursorColor = NeonOrange
                                    )
                                )

                                AnimatedVisibility(
                                    visible = showError,
                                    enter = fadeIn(),
                                    exit = fadeOut()
                                ) {
                                    AppText.BodySmall(
                                        text = "Phrase cannot be empty.",
                                        color = NeonRed
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (phraseInput.trim().isEmpty()) {
                                            showError = true
                                            return@Button
                                        }
                                        gameRepo.addCustomCharadesPhrase(phraseInput.trim())
                                        phraseInput = ""
                                        showError = false
                                        refreshPhrases()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonOrange),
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
                                    AppText.LabelLargeBold("Add Phrase", color = Color.White)
                                }
                            }
                        }
                    }

                    // --- CUSTOM PHRASES LIST SECTION ---
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SectionLabel(title = "Your Phrases", icon = Icons.Default.List)
                            if (customPhrases.isNotEmpty()) {
                                TextButton(
                                    onClick = {
                                        gameRepo.clearCustomCharadesPhrases()
                                        refreshPhrases()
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

                    if (customPhrases.isEmpty()) {
                        item {
                            EmptyPhrasesPlaceholder()
                        }
                    } else {
                        itemsIndexed(customPhrases) { _, phrase ->
                            CustomPhraseRow(
                                phrase = phrase,
                                onDelete = {
                                    gameRepo.removeCustomCharadesPhrase(phrase)
                                    refreshPhrases()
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
            tint = NeonOrange,
            modifier = Modifier.size(18.dp)
        )
        AppText.TitleSmallBold(text = title, color = Color.White)
    }
}

@Composable
private fun CustomPhraseRow(
    phrase: String,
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
        AppText.TitleSmallBold(
            text = phrase,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )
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
private fun EmptyPhrasesPlaceholder() {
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
                text = "No custom phrases yet.",
                color = Color.White.copy(alpha = 0.35f),
                textAlign = TextAlign.Center
            )
            AppText.BodySmall(
                text = "Add a phrase above to get started.",
                color = Color.White.copy(alpha = 0.25f),
                textAlign = TextAlign.Center
            )
        }
    }
}
