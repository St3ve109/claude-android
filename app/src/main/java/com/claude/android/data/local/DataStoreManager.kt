package com.claude.android.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "claude_prefs")

class DataStoreManager private constructor(private val ctx: Context) {
    companion object {
        val API_KEY             = stringPreferencesKey("api_key")
        val DARK_THEME          = booleanPreferencesKey("dark_theme")
        val MODEL               = stringPreferencesKey("model")
        val LAST_SEEN_RELEASE   = stringPreferencesKey("last_seen_release")
        val USER_EMAIL          = stringPreferencesKey("user_email")
        val USER_NAME           = stringPreferencesKey("user_name")
        val CUSTOM_INSTRUCTIONS = stringPreferencesKey("custom_instructions")
        val NOTIFICATIONS_ON    = booleanPreferencesKey("notifications_on")
        val HAPTICS_ON          = booleanPreferencesKey("haptics_on")
        val VOICE_NAME          = stringPreferencesKey("voice_name")
        val THEME_MODE          = stringPreferencesKey("theme_mode") // "system" | "light" | "dark"

        @Volatile private var instance: DataStoreManager? = null
        fun get(context: Context) = instance ?: synchronized(this) {
            instance ?: DataStoreManager(context.applicationContext).also { instance = it }
        }
    }

    val apiKeyFlow: Flow<String?>             = ctx.dataStore.data.map { it[API_KEY] }
    val darkThemeFlow: Flow<Boolean>          = ctx.dataStore.data.map { it[DARK_THEME] ?: false }
    val modelFlow: Flow<String>               = ctx.dataStore.data.map { it[MODEL] ?: "claude-sonnet-4-6" }
    val themeModeFlow: Flow<String>           = ctx.dataStore.data.map { it[THEME_MODE] ?: "system" }
    val lastSeenReleaseFlow: Flow<String?>    = ctx.dataStore.data.map { it[LAST_SEEN_RELEASE] }
    val userEmailFlow: Flow<String?>          = ctx.dataStore.data.map { it[USER_EMAIL] }
    val userNameFlow: Flow<String?>           = ctx.dataStore.data.map { it[USER_NAME] }
    val customInstructionsFlow: Flow<String>  = ctx.dataStore.data.map { it[CUSTOM_INSTRUCTIONS] ?: "" }
    val notificationsOnFlow: Flow<Boolean>    = ctx.dataStore.data.map { it[NOTIFICATIONS_ON] ?: true }
    val hapticsOnFlow: Flow<Boolean>          = ctx.dataStore.data.map { it[HAPTICS_ON] ?: true }
    val voiceNameFlow: Flow<String>           = ctx.dataStore.data.map { it[VOICE_NAME] ?: "Aria" }

    suspend fun saveApiKey(key: String)                = ctx.dataStore.edit { it[API_KEY]             = key }
    suspend fun clearApiKey()                          = ctx.dataStore.edit { it.remove(API_KEY) }
    suspend fun saveDarkTheme(dark: Boolean)           = ctx.dataStore.edit { it[DARK_THEME]          = dark }
    suspend fun saveModel(model: String)               = ctx.dataStore.edit { it[MODEL]               = model }
    suspend fun saveLastSeenRelease(tag: String)       = ctx.dataStore.edit { it[LAST_SEEN_RELEASE]   = tag }
    suspend fun saveUserEmail(email: String)           = ctx.dataStore.edit { it[USER_EMAIL]          = email }
    suspend fun saveUserName(name: String)             = ctx.dataStore.edit { it[USER_NAME]           = name }
    suspend fun saveCustomInstructions(text: String)   = ctx.dataStore.edit { it[CUSTOM_INSTRUCTIONS] = text }
    suspend fun saveNotifications(on: Boolean)         = ctx.dataStore.edit { it[NOTIFICATIONS_ON]    = on }
    suspend fun saveHaptics(on: Boolean)               = ctx.dataStore.edit { it[HAPTICS_ON]          = on }
    suspend fun saveVoiceName(name: String)            = ctx.dataStore.edit { it[VOICE_NAME]          = name }
    suspend fun saveThemeMode(mode: String)            = ctx.dataStore.edit { it[THEME_MODE]          = mode }

    suspend fun clearAll() = ctx.dataStore.edit { it.clear() }
}
