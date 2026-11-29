package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "dhamma_live_settings")

data class UserSettings(
    val wsUrl: String = "ws://localhost:21213/",
    val chimeEnabled: Boolean = true,
    val autoReconnect: Boolean = true
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val WS_URL = stringPreferencesKey("ws_url")
        val CHIME_ENABLED = booleanPreferencesKey("chime_enabled")
        val AUTO_RECONNECT = booleanPreferencesKey("auto_reconnect")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            wsUrl = prefs[Keys.WS_URL] ?: "ws://localhost:21213/",
            chimeEnabled = prefs[Keys.CHIME_ENABLED] ?: true,
            autoReconnect = prefs[Keys.AUTO_RECONNECT] ?: true
        )
    }

    suspend fun saveWsUrl(url: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.WS_URL] = url.trim()
        }
    }

    suspend fun saveChimeEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CHIME_ENABLED] = enabled
        }
    }

    suspend fun saveAutoReconnect(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTO_RECONNECT] = enabled
        }
    }
}
