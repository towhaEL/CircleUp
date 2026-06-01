package com.example.compose_clean_architecture.data.models

import com.example.compose_clean_architecture.domain.entity.Pack
import com.example.compose_clean_architecture.domain.entity.WordPair

data class WordPairDto(
    val citizenWord: String,
    val imposterWord: String = "Imposter"
) {
    fun toDomain(): WordPair = WordPair(
        citizenWord = citizenWord,
        imposterWord = imposterWord
    )
}

data class PackDto(
    val id: String,
    val name: String,
    val description: String,
    val wordPairs: List<WordPairDto>
) {
    fun toDomain(): Pack {
        return Pack(
            id = id,
            name = name,
            description = description,
            wordPairs = wordPairs.map { it.toDomain() }
        )
    }
}
