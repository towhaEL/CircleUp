package com.example.compose_clean_architecture.domain.entity

data class LastConfig(
    val playerCount: Int = 4,
    val imposterCount: Int = 1,
    val timerMinutes: Int = 4,
    val selectedPackIds: List<String> = emptyList()
)
