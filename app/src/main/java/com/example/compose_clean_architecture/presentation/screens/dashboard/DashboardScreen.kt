package com.example.compose_clean_architecture.presentation.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import com.example.compose_clean_architecture.presentation.components.AppText
import com.example.compose_clean_architecture.presentation.screens.dashboard.tabs.HomeTab
import com.example.compose_clean_architecture.presentation.screens.dashboard.tabs.SettingsTab
import com.example.compose_clean_architecture.ui.theme.DarkBGEnd
import com.example.compose_clean_architecture.ui.theme.NeonPurple

class DashboardScreen : Screen {
    private fun readResolve(): Any = DashboardScreen()

    @Composable
    override fun Content() {
        TabNavigator(HomeTab) {
            Scaffold(
                modifier = Modifier.fillMaxSize().background(DarkBGEnd),
                bottomBar = {
                    BottomNavBar()
                },
                containerColor = Color.Transparent
            ) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    CurrentTab()
                }
            }
        }
    }
}

@Composable
fun BottomNavBar() {
    val tabNavigator = LocalTabNavigator.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 32.dp, vertical = 12.dp)
            .height(64.dp)
            .clip(RoundedCornerShape(100.dp))
            .background(DarkBGEnd.copy(alpha = 0.92f))
            .border(
                1.dp,
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.12f),
                        Color.White.copy(alpha = 0.04f)
                    )
                ),
                RoundedCornerShape(100.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TabItem(
                tab = HomeTab,
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                label = "Games",
                isSelected = tabNavigator.current == HomeTab
            ) { tabNavigator.current = HomeTab }

            TabItem(
                tab = SettingsTab,
                selectedIcon = Icons.Filled.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                label = "Settings",
                isSelected = tabNavigator.current == SettingsTab
            ) { tabNavigator.current = SettingsTab }
        }
    }
}

@Composable
fun RowScope.TabItem(
    tab: Tab,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickableNoRipple(onClick = onClick),
        contentAlignment = Alignment.Center,

    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .then(
                        if (isSelected) Modifier.background(NeonPurple.copy(alpha = 0.15f))
                        else Modifier
                    )
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSelected) selectedIcon else unselectedIcon,
                    contentDescription = label,
                    tint = if (isSelected) NeonPurple else Color.White.copy(alpha = 0.45f),
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            AppText.LabelSmall(
                text = label,
                color = if (isSelected) NeonPurple else Color.White.copy(alpha = 0.4f)
            )
        }
    }
}

@Composable
fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier {
    return this.clickable(
        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
        indication = null,
        onClick = onClick
    )
}
