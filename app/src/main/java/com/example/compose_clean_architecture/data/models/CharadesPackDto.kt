package com.example.compose_clean_architecture.data.models

import com.example.compose_clean_architecture.domain.entity.CharadesPack

data class CharadesPackDto(
    val id: String,
    val name: String,
    val description: String,
    val phrases: List<String>
) {
    fun toDomain(): CharadesPack {
        return CharadesPack(
            id = id,
            name = name,
            description = description,
            phrases = phrases
        )
    }
}
