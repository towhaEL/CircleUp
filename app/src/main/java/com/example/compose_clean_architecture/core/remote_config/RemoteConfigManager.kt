package com.example.compose_clean_architecture.core.remote_config

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.core.annotation.Single

@Single
class RemoteConfigManager(private val context: Context) {
    private var isFirebaseAvailable = false
    private var remoteConfig: FirebaseRemoteConfig? = null

    private val _isUnderMaintenance = MutableStateFlow(false)
    val isUnderMaintenance: StateFlow<Boolean> = _isUnderMaintenance.asStateFlow()

    private val _minAppVersion = MutableStateFlow(1)
    val minAppVersion: StateFlow<Int> = _minAppVersion.asStateFlow()

    private val _maintenanceMessage = MutableStateFlow("CircleUp is currently under maintenance. Please check back later!")
    val maintenanceMessage: StateFlow<String> = _maintenanceMessage.asStateFlow()

    private val _imposterWordPacksJson = MutableStateFlow(DefaultPacksJson.json)
    val imposterWordPacksJson: StateFlow<String> = _imposterWordPacksJson.asStateFlow()

    private val _charadesWordPacksJson = MutableStateFlow(DefaultCharadesPacksJson.json)
    val charadesWordPacksJson: StateFlow<String> = _charadesWordPacksJson.asStateFlow()

    init {
        try {
            // Attempt to initialize Firebase. If google-services.json is missing, this will throw an exception.
            FirebaseApp.initializeApp(context)
            val config = FirebaseRemoteConfig.getInstance()
            
            // Set default values
            val defaults = mapOf(
                "is_under_maintenance" to false,
                "min_app_version" to 1,
                "maintenance_message" to "CircleUp is currently under maintenance. Please check back later!",
                "imposter_word_packs" to DefaultPacksJson.json,
                "charades_word_packs" to DefaultCharadesPacksJson.json
            )
            config.setDefaultsAsync(defaults)

            val configSettings = FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(0) // Set to 0 for instant refresh during testing
                .build()
            config.setConfigSettingsAsync(configSettings)
            
            remoteConfig = config
            isFirebaseAvailable = true
            Log.d("RemoteConfigManager", "Firebase Remote Config initialized successfully!")
            fetchRemoteConfig()
        } catch (e: Exception) {
            Log.w("RemoteConfigManager", "Firebase is not available. Falling back to local default configurations. Error: ${e.message}")
            isFirebaseAvailable = false
        }
    }

    fun fetchRemoteConfig() {
        if (!isFirebaseAvailable || remoteConfig == null) return

        remoteConfig?.fetchAndActivate()
            ?.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val updated = task.result
                    Log.d("RemoteConfigManager", "Remote Config fetch successful! Config updated: $updated")
                    updateValues()
                } else {
                    Log.w("RemoteConfigManager", "Remote Config fetch failed. Using last cached or default values.")
                }
            }
    }

    private fun updateValues() {
        remoteConfig?.let { config ->
            _isUnderMaintenance.value = config.getBoolean("is_under_maintenance")
            _minAppVersion.value = config.getLong("min_app_version").toInt()
            _maintenanceMessage.value = config.getString("maintenance_message")
            
            val fetchedImposterJson = config.getString("imposter_word_packs")
            if (fetchedImposterJson.isNotBlank()) {
                _imposterWordPacksJson.value = fetchedImposterJson
            }

            val fetchedCharadesJson = config.getString("charades_word_packs")
            if (fetchedCharadesJson.isNotBlank()) {
                _charadesWordPacksJson.value = fetchedCharadesJson
            }
        }
    }
}
