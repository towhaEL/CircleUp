package com.example.compose_clean_architecture.domain.entity

data class CharadesPack(
    val id: String,
    val name: String,
    val description: String,
    val phrases: List<String>
)
