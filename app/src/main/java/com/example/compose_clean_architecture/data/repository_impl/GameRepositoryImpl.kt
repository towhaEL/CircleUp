package com.example.compose_clean_architecture.data.repository_impl

import android.content.Context
import com.example.compose_clean_architecture.domain.entity.Game
import com.example.compose_clean_architecture.domain.entity.LastConfig
import com.example.compose_clean_architecture.domain.entity.LastCharadesConfig
import com.example.compose_clean_architecture.domain.entity.Pack
import com.example.compose_clean_architecture.domain.entity.CharadesPack
import com.example.compose_clean_architecture.domain.entity.WordPair
import com.example.compose_clean_architecture.domain.repository.GameRepository
import com.example.compose_clean_architecture.ui.theme.*
import com.example.compose_clean_architecture.core.remote_config.RemoteConfigManager
import com.example.compose_clean_architecture.data.models.PackDto
import com.example.compose_clean_architecture.data.models.CharadesPackDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.koin.core.annotation.Single

@Single
class GameRepositoryImpl(
    private val context: Context,
    private val gson: Gson,
    private val remoteConfigManager: RemoteConfigManager
) : GameRepository {

    private val sharedPrefs = context.getSharedPreferences("circleup_prefs", Context.MODE_PRIVATE)

    private val gamesList = listOf(
        Game(
            id = "imposter",
            name = "Imposter",
            description = "All players receive the same word except imposters. Discuss, blend in, and vote them out!",
            minPlayers = 3,
            maxPlayers = 20,
            primaryColor = NeonPurple,
            secondaryColor = NeonPink
        ),
        Game(
            id = "spy",
            name = "Spy / Undercover",
            description = "Find the undercover agent who got a slightly different word than the rest!",
            minPlayers = 3,
            maxPlayers = 20,
            primaryColor = NeonBlue,
            secondaryColor = NeonCyan,
            isComingSoon = true
        ),
        Game(
            id = "mafia",
            name = "Mafia / Werewolf",
            description = "Uncover the hidden mafia in your group before they take over the town!",
            minPlayers = 5,
            maxPlayers = 18,
            primaryColor = NeonRed,
            secondaryColor = DarkBGStart,
            isComingSoon = true
        ),
        Game(
            id = "charades",
            name = "Charades",
            description = "Act out movies and phrases without speaking. Absolute chaos!",
            minPlayers = 2,
            maxPlayers = 20,
            primaryColor = NeonOrange,
            secondaryColor = NeonYellow,
            isComingSoon = false
        ),
        Game(
            id = "spin_bottle",
            name = "Spin the Bottle",
            description = "Spin the bottle and let fate decide! The bottle points to your destiny.",
            minPlayers = 2,
            maxPlayers = 10,
            primaryColor = NeonGreen,
            secondaryColor = NeonCyan,
            isComingSoon = false
        )
    )

    private fun getRemotePacks(): List<Pack> {
        return try {
            val json = remoteConfigManager.imposterWordPacksJson.value
            val type = object : TypeToken<List<PackDto>>() {}.type
            val packDtos: List<PackDto> = gson.fromJson(json, type)
            packDtos.map { it.toDomain() }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override fun getGames(): List<Game> = gamesList

    override fun getPacks(): List<Pack> {
        val customWords = getCustomWordPairs()
        val customPack = Pack(
            id = "custom_pack",
            name = "Custom Words",
            description = "Your own hand-crafted custom secret word pool.",
            wordPairs = customWords
        )
        return getRemotePacks() + customPack
    }

    override fun getPackById(id: String): Pack? {
        if (id == "custom_pack") {
            val customWords = getCustomWordPairs()
            return Pack(
                id = "custom_pack",
                name = "Custom Words",
                description = "Your own hand-crafted custom secret word pool.",
                wordPairs = customWords
            )
        }
        return getRemotePacks().firstOrNull { it.id == id }
    }

    override fun addCustomWordPair(citizenWord: String, imposterWord: String) {
        val currentWords = getCustomWordPairs().toMutableList()
        currentWords.add(WordPair(citizenWord, imposterWord))
        val json = gson.toJson(currentWords)
        sharedPrefs.edit().putString("custom_words", json).apply()
    }

    override fun removeCustomWordPair(citizenWord: String) {
        val currentWords = getCustomWordPairs().toMutableList()
        currentWords.removeAll { it.citizenWord == citizenWord }
        val json = gson.toJson(currentWords)
        sharedPrefs.edit().putString("custom_words", json).apply()
    }

    override fun getCustomWordPairs(): List<WordPair> {
        val json = sharedPrefs.getString("custom_words", null) ?: return emptyList()
        val type = object : TypeToken<List<WordPair>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun clearCustomWordPairs() {
        sharedPrefs.edit().remove("custom_words").apply()
    }

    override fun saveLastConfig(config: LastConfig) {
        val json = gson.toJson(config)
        sharedPrefs.edit().putString("last_config", json).apply()
    }

    override fun getLastConfig(): LastConfig {
        val json = sharedPrefs.getString("last_config", null) ?: return LastConfig()
        return try {
            gson.fromJson(json, LastConfig::class.java) ?: LastConfig()
        } catch (e: Exception) {
            LastConfig()
        }
    }

    private fun getRemoteCharadesPacks(): List<CharadesPack> {
        return try {
            val json = remoteConfigManager.charadesWordPacksJson.value
            val type = object : TypeToken<List<CharadesPackDto>>() {}.type
            val packDtos: List<CharadesPackDto> = gson.fromJson(json, type)
            packDtos.map { it.toDomain() }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override fun getCharadesPacks(): List<CharadesPack> {
        val customPhrases = getCustomCharadesPhrases()
        val customPack = CharadesPack(
            id = "custom_charades",
            name = "Custom Phrases",
            description = "Your own hand-crafted custom phrases.",
            phrases = customPhrases
        )
        return getRemoteCharadesPacks() + customPack
    }

    override fun getCharadesPackById(id: String): CharadesPack? {
        if (id == "custom_charades") {
            val customPhrases = getCustomCharadesPhrases()
            return CharadesPack(
                id = "custom_charades",
                name = "Custom Phrases",
                description = "Your own hand-crafted custom phrases.",
                phrases = customPhrases
            )
        }
        return getRemoteCharadesPacks().firstOrNull { it.id == id }
    }

    override fun addCustomCharadesPhrase(phrase: String) {
        val currentPhrases = getCustomCharadesPhrases().toMutableList()
        currentPhrases.add(phrase)
        val json = gson.toJson(currentPhrases)
        sharedPrefs.edit().putString("custom_charades_phrases", json).apply()
    }

    override fun removeCustomCharadesPhrase(phrase: String) {
        val currentPhrases = getCustomCharadesPhrases().toMutableList()
        currentPhrases.remove(phrase)
        val json = gson.toJson(currentPhrases)
        sharedPrefs.edit().putString("custom_charades_phrases", json).apply()
    }

    override fun getCustomCharadesPhrases(): List<String> {
        val json = sharedPrefs.getString("custom_charades_phrases", null) ?: return emptyList()
        val type = object : TypeToken<List<String>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun clearCustomCharadesPhrases() {
        sharedPrefs.edit().remove("custom_charades_phrases").apply()
    }

    override fun saveLastCharadesConfig(config: LastCharadesConfig) {
        val json = gson.toJson(config)
        sharedPrefs.edit().putString("last_charades_config", json).apply()
    }

    override fun getLastCharadesConfig(): LastCharadesConfig {
        val json = sharedPrefs.getString("last_charades_config", null) ?: return LastCharadesConfig()
        return try {
            gson.fromJson(json, LastCharadesConfig::class.java) ?: LastCharadesConfig()
        } catch (e: Exception) {
            LastCharadesConfig()
        }
    }
}
