package com.example.compose_clean_architecture.data.models

import androidx.compose.ui.graphics.Color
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
    val primaryColorHex: String,
    val secondaryColorHex: String,
    val wordPairs: List<WordPairDto>
) {
    fun toDomain(): Pack {
        return Pack(
            id = id,
            name = name,
            description = description,
            primaryColor = parseColor(primaryColorHex),
            secondaryColor = parseColor(secondaryColorHex),
            wordPairs = wordPairs.map { it.toDomain() }
        )
    }

    private fun parseColor(hex: String): Color {
        return try {
            val cleanHex = if (hex.startsWith("#")) hex else "#$hex"
            Color(android.graphics.Color.parseColor(cleanHex))
        } catch (e: Exception) {
            Color.Gray // Fallback color
        }
    }
}
