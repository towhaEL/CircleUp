package com.example.compose_clean_architecture.domain.repository

import com.example.compose_clean_architecture.domain.entity.Game
import com.example.compose_clean_architecture.domain.entity.LastConfig
import com.example.compose_clean_architecture.domain.entity.Pack
import com.example.compose_clean_architecture.domain.entity.WordPair

interface GameRepository {
    fun getGames(): List<Game>
    fun getPacks(): List<Pack>
    fun getPackById(id: String): Pack?

    fun addCustomWordPair(citizenWord: String, imposterWord: String)
    fun removeCustomWordPair(citizenWord: String)
    fun getCustomWordPairs(): List<WordPair>
    fun clearCustomWordPairs()

    fun saveLastConfig(config: LastConfig)
    fun getLastConfig(): LastConfig
}
