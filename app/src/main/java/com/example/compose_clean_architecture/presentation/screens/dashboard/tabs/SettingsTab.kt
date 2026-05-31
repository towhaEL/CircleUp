package com.example.compose_clean_architecture.presentation.screens.dashboard.tabs

import android.content.Context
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.example.compose_clean_architecture.presentation.components.AppText
import com.example.compose_clean_architecture.presentation.screens.imposter.ImposterWordsSettingsScreen
import com.example.compose_clean_architecture.ui.theme.*

object SettingsTab : Tab {
    private fun readResolve(): Any = SettingsTab

    var isVibrationEnabled by mutableStateOf(true)
    var isSoundEnabled by mutableStateOf(true)

    override val options: TabOptions
        @Composable
        get() {
            return TabOptions(
                index = 1u,
                title = "Settings",
                icon = null
            )
        }

    @Composable
    override fun Content() {
        val context = LocalContext.current
        val parentNavigator = LocalNavigator.current?.parent
        val prefs = remember { context.getSharedPreferences("circleup_prefs", Context.MODE_PRIVATE) }

        // Load persisted values on first composition
        LaunchedEffect(Unit) {
            isSoundEnabled = prefs.getBoolean("sound_enabled", true)
            isVibrationEnabled = prefs.getBoolean("vibration_enabled", true)
        }

        AddaGamesBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                AppText.HeadlineLargeBold(
                    text = "Settings",
                    color = Color.White
                )
                AppText.BodyMedium(
                    text = "App preferences and configuration",
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // --- GAMEPLAY SECTION ---
                SectionHeader(text = "Gameplay")
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ToggleSettingRow(
                        title = "Sound Effects",
                        subtitle = "Suspenseful clock ticks and buzzer",
                        icon = Icons.Default.VolumeUp,
                        checked = isSoundEnabled,
                        onCheckedChange = {
                            isSoundEnabled = it
                            prefs.edit().putBoolean("sound_enabled", it).apply()
                        }
                    )

                    ToggleSettingRow(
                        title = "Haptic Vibration",
                        subtitle = "Feedback on card reveal",
                        icon = Icons.Default.Vibration,
                        checked = isVibrationEnabled,
                        onCheckedChange = {
                            isVibrationEnabled = it
                            prefs.edit().putBoolean("vibration_enabled", it).apply()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // --- IMPOSTER GAME SECTION ---
                SectionHeader(text = "Imposter Game")
                Spacer(modifier = Modifier.height(10.dp))

                NavigableSettingRow(
                    title = "Word Settings",
                    subtitle = "Manage custom words for Imposter",
                    icon = Icons.Default.Tune,
                    iconTint = NeonPurple
                ) {
                    parentNavigator?.push(ImposterWordsSettingsScreen())
                }

                Spacer(modifier = Modifier.height(24.dp))

                // --- ABOUT SECTION ---
                SectionHeader(text = "About")
                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = NeonCyan.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp)
                            )
                            AppText.TitleSmallBold(
                                text = "CircleUp v1.0",
                                color = Color.White
                            )
                        }
                        AppText.BodySmall(
                            text = "A party game platform built with Jetpack Compose and clean architecture.",
                            color = Color.White.copy(alpha = 0.55f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                        Spacer(modifier = Modifier.height(4.dp))
                        AppText.LabelSmall(
                            text = "Developed by Towha Elahi",
                            color = Color.White.copy(alpha = 0.35f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    AppText.LabelMediumBold(
        text = text.uppercase(),
        color = Color.White.copy(alpha = 0.35f)
    )
}

@Composable
fun ToggleSettingRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.07f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.75f),
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            AppText.TitleSmallBold(text = title, color = Color.White)
            AppText.BodySmall(text = subtitle, color = Color.White.copy(alpha = 0.45f))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = NeonPurple,
                uncheckedThumbColor = Color.White.copy(alpha = 0.4f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.1f)
            )
        )
    }
}

@Composable
fun NavigableSettingRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color = Color.White.copy(alpha = 0.75f),
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            AppText.TitleSmallBold(text = title, color = Color.White)
            AppText.BodySmall(text = subtitle, color = Color.White.copy(alpha = 0.45f))
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.3f),
            modifier = Modifier.size(20.dp)
        )
    }
}
