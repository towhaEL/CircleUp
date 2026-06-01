package com.example.compose_clean_architecture.domain.entity

data class LastCharadesConfig(
    val playerCount: Int = 4,
    val selectedPackIds: Set<String> = emptySet()
)
