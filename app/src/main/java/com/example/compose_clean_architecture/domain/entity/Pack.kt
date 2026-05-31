package com.example.compose_clean_architecture.domain.entity

import androidx.compose.ui.graphics.Color

data class WordPair(
    val citizenWord: String,
    val imposterWord: String = "Imposter"
)

data class Pack(
    val id: String,
    val name: String,
    val description: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val wordPairs: List<WordPair>
)
