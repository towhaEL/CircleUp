package com.example.compose_clean_architecture.domain.repository

import com.example.compose_clean_architecture.domain.entity.Game
import com.example.compose_clean_architecture.domain.entity.LastConfig
import com.example.compose_clean_architecture.domain.entity.LastCharadesConfig
import com.example.compose_clean_architecture.domain.entity.Pack
import com.example.compose_clean_architecture.domain.entity.CharadesPack
import com.example.compose_clean_architecture.domain.entity.WordPair

interface GameRepository {
    fun getGames(): List<Game>
    fun getPacks(): List<Pack>
    fun getPackById(id: String): Pack?

    fun getCharadesPacks(): List<CharadesPack>
    fun getCharadesPackById(id: String): CharadesPack?

    fun addCustomWordPair(citizenWord: String, imposterWord: String)
    fun removeCustomWordPair(citizenWord: String)
    fun getCustomWordPairs(): List<WordPair>
    fun clearCustomWordPairs()

    fun addCustomCharadesPhrase(phrase: String)
    fun removeCustomCharadesPhrase(phrase: String)
    fun getCustomCharadesPhrases(): List<String>
    fun clearCustomCharadesPhrases()

    fun saveLastConfig(config: LastConfig)
    fun getLastConfig(): LastConfig

    fun saveLastCharadesConfig(config: LastCharadesConfig)
    fun getLastCharadesConfig(): LastCharadesConfig
}
