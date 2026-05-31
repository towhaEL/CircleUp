package com.example.compose_clean_architecture.data.repository_impl

import android.content.Context
import com.example.compose_clean_architecture.domain.entity.Game
import com.example.compose_clean_architecture.domain.entity.LastConfig
import com.example.compose_clean_architecture.domain.entity.Pack
import com.example.compose_clean_architecture.domain.entity.WordPair
import com.example.compose_clean_architecture.domain.repository.GameRepository
import com.example.compose_clean_architecture.ui.theme.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.koin.core.annotation.Single

@Single
class GameRepositoryImpl(
    private val context: Context,
    private val gson: Gson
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
            minPlayers = 4,
            maxPlayers = 20,
            primaryColor = NeonOrange,
            secondaryColor = NeonYellow,
            isComingSoon = true
        )
    )

    private val packsList = listOf(
        Pack(
            id = "food",
            name = "Food & Snacks",
            description = "Delicacies of Bengal — Fuchka, Biryani, Pitha, and street goodies!",
            primaryColor = NeonOrange,
            secondaryColor = NeonRed,
            wordPairs = listOf(
                WordPair("Fuchka", "Chotpoti"),
                WordPair("Kacchi Biryani", "Tehari"),
                WordPair("Shami Kabab", "Tikka Kabab"),
                WordPair("Singara", "Samosa"),
                WordPair("Doi Fuchka", "Halim"),
                WordPair("Rasgulla", "Sandesh"),
                WordPair("Bhapa Pitha", "Chitoi Pitha"),
                WordPair("Hilsa Fish", "Rui Fish"),
                WordPair("Beef Kala Bhuna", "Chicken Roast"),
                WordPair("Jhalmuri", "Bhelpuri")
            )
        ),
        Pack(
            id = "places",
            name = "Famous Places",
            description = "From local landmarks to top tourist spots.",
            primaryColor = NeonBlue,
            secondaryColor = NeonCyan,
            wordPairs = listOf(
                WordPair("Cox's Bazar", "Kuakata"),
                WordPair("Sundarbans", "Bhawal National Park"),
                WordPair("Lalbagh Fort", "Ahsan Manzil"),
                WordPair("Sylhet", "Sreemangal"),
                WordPair("Saint Martin", "Sonadia Island"),
                WordPair("Sajek Valley", "Bandarban"),
                WordPair("Jaflong", "Bichanakandi"),
                WordPair("Shahbagh", "Farmgate"),
                WordPair("Uttara", "Dhanmondi"),
                WordPair("Parliament House", "National Memorial")
            )
        ),
        Pack(
            id = "culture",
            name = "Culture & Life",
            description = "Items, transport, and quirks that define everyday life.",
            primaryColor = NeonPurple,
            secondaryColor = NeonPink,
            wordPairs = listOf(
                WordPair("Lungi", "Gamcha"),
                WordPair("Rickshaw", "CNG"),
                WordPair("Tong er Cha", "Clay Pot Tea"),
                WordPair("Umbrella", "Raincoat"),
                WordPair("Hand Fan", "Electric Fan"),
                WordPair("Mosquito Net", "Mosquito Coil"),
                WordPair("Piggy Bank", "Wallet"),
                WordPair("Water Pump", "Well"),
                WordPair("Tuktuk", "Leguna"),
                WordPair("Kanta Blanket", "Chador Sheet")
            )
        ),
        Pack(
            id = "pop",
            name = "Pop Icons",
            description = "Local media, viral sensations, legends, and iconic figures.",
            primaryColor = NeonYellow,
            secondaryColor = NeonOrange,
            wordPairs = listOf(
                WordPair("Shakib Al Hasan", "Tamim Iqbal"),
                WordPair("Humayun Ahmed", "Muhammad Zafar Iqbal"),
                WordPair("Hero Alom", "Zayed Khan"),
                WordPair("Chanchal Chowdhury", "Mosharraf Karim"),
                WordPair("Arnob", "Tahsan Khan"),
                WordPair("Hasan Masood", "Kabila"),
                WordPair("Shabnur", "Moushumi"),
                WordPair("Solaiman Shukhon", "Ayman Sadiq"),
                WordPair("Bappa Mazumder", "James"),
                WordPair("NTV", "Channel i")
            )
        ),
        Pack(
            id = "animals",
            name = "Animals",
            description = "From household pets to wild creatures — can you bluff as the imposter?",
            primaryColor = NeonGreen,
            secondaryColor = NeonCyan,
            wordPairs = listOf(
                WordPair("Tiger", "Lion"),
                WordPair("Elephant", "Rhinoceros"),
                WordPair("Dolphin", "Shark"),
                WordPair("Eagle", "Falcon"),
                WordPair("Parrot", "Cockatoo"),
                WordPair("Snake", "Lizard"),
                WordPair("Rabbit", "Squirrel"),
                WordPair("Crocodile", "Alligator"),
                WordPair("Penguin", "Seal"),
                WordPair("Cheetah", "Leopard")
            )
        ),
        Pack(
            id = "sports",
            name = "Sports",
            description = "Cricket, football, and beyond — sports the whole group knows.",
            primaryColor = NeonCyan,
            secondaryColor = NeonBlue,
            wordPairs = listOf(
                WordPair("Cricket", "Baseball"),
                WordPair("Football", "Rugby"),
                WordPair("Basketball", "Volleyball"),
                WordPair("Swimming", "Diving"),
                WordPair("Tennis", "Badminton"),
                WordPair("Chess", "Carrom"),
                WordPair("Boxing", "Wrestling"),
                WordPair("Cycling", "Running"),
                WordPair("Archery", "Javelin"),
                WordPair("Kabaddi", "Wrestling")
            )
        ),
        Pack(
            id = "movies",
            name = "Movies & Shows",
            description = "Blockbusters, cult classics, and binge-worthy series.",
            primaryColor = NeonPink,
            secondaryColor = NeonPurple,
            wordPairs = listOf(
                WordPair("Avengers", "Justice League"),
                WordPair("Breaking Bad", "Better Call Saul"),
                WordPair("The Dark Knight", "The Joker"),
                WordPair("Titanic", "The Notebook"),
                WordPair("Stranger Things", "Dark"),
                WordPair("Game of Thrones", "House of the Dragon"),
                WordPair("Inception", "Interstellar"),
                WordPair("Money Heist", "Squid Game"),
                WordPair("Friends", "How I Met Your Mother"),
                WordPair("Parasite", "Oldboy")
            )
        ),
        Pack(
            id = "tech",
            name = "Tech & Gadgets",
            description = "Devices, apps, and platforms from the digital world.",
            primaryColor = NeonBlue,
            secondaryColor = NeonPurple,
            wordPairs = listOf(
                WordPair("iPhone", "Samsung Galaxy"),
                WordPair("YouTube", "TikTok"),
                WordPair("WhatsApp", "Telegram"),
                WordPair("Laptop", "Tablet"),
                WordPair("Bluetooth", "Wi-Fi"),
                WordPair("Google", "Bing"),
                WordPair("Netflix", "Disney+"),
                WordPair("USB Drive", "SD Card"),
                WordPair("Headphones", "Earbuds"),
                WordPair("Keyboard", "Mouse")
            )
        )
    )

    override fun getGames(): List<Game> = gamesList

    override fun getPacks(): List<Pack> {
        val customWords = getCustomWordPairs()
        val customPack = Pack(
            id = "custom_pack",
            name = "Custom Words",
            description = "Your own hand-crafted custom secret word pool.",
            primaryColor = NeonPurple,
            secondaryColor = NeonPink,
            wordPairs = customWords
        )
        return packsList + customPack
    }

    override fun getPackById(id: String): Pack? {
        if (id == "custom_pack") {
            val customWords = getCustomWordPairs()
            return Pack(
                id = "custom_pack",
                name = "Custom Words",
                description = "Your own hand-crafted custom secret word pool.",
                primaryColor = NeonPurple,
                secondaryColor = NeonPink,
                wordPairs = customWords
            )
        }
        return packsList.firstOrNull { it.id == id }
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
}
