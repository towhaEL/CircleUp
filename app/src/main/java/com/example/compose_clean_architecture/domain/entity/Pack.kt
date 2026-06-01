package com.example.compose_clean_architecture.domain.entity

data class WordPair(
    val citizenWord: String,
    val imposterWord: String = "Imposter"
)

data class Pack(
    val id: String,
    val name: String,
    val description: String,
    val wordPairs: List<WordPair>
)
