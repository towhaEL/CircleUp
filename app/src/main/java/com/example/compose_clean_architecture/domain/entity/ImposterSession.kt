package com.example.compose_clean_architecture.domain.entity

import java.io.Serializable

data class Player(
    val id: String,
    val name: String,
    val isAlive: Boolean = true,
    val isImposter: Boolean = false,
    val word: String = ""
) : Serializable

data class ImposterSession(
    val players: List<Player> = emptyList(),
    val citizenWord: String = "",
    val imposterCount: Int = 1,
    val packId: String = "",
    val timerDurationMinutes: Int = 4,
    val isGameOver: Boolean = false,
    val winnerSide: String? = null // "CITIZENS" or "IMPOSTERS"
) : Serializable
