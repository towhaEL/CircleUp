package com.example.compose_clean_architecture.domain.entity

import androidx.compose.ui.graphics.Color

data class Game(
    val id: String,
    val name: String,
    val description: String,
    val minPlayers: Int,
    val maxPlayers: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val isComingSoon: Boolean = false
)
