package com.example.compose_clean_architecture.domain.entity

import java.io.Serializable

data class CharadesPlayer(
    val id: String,
    val name: String,
    val phrase: String = ""
) : Serializable

data class CharadesSession(
    val players: List<CharadesPlayer> = emptyList(),
    val isGameOver: Boolean = false
) : Serializable
