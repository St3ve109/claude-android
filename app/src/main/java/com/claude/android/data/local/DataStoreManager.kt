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
        val API_KEY            = stringPreferencesKey("api_key")
        val DARK_THEME         = booleanPreferencesKey("dark_theme")
        val MODEL              = stringPreferencesKey("model")
        val LAST_SEEN_RELEASE  = stringPreferencesKey("last_seen_release")

        @Volatile private var instance: DataStoreManager? = null
        fun get(context: Context) = instance ?: synchronized(this) {
            instance ?: DataStoreManager(context.applicationContext).also { instance = it }
        }
    }

    val apiKeyFlow: Flow<String?>          = ctx.dataStore.data.map { it[API_KEY] }
    val darkThemeFlow: Flow<Boolean>       = ctx.dataStore.data.map { it[DARK_THEME] ?: false }
    val modelFlow: Flow<String>            = ctx.dataStore.data.map { it[MODEL] ?: "claude-opus-4-7" }
    val lastSeenReleaseFlow: Flow<String?> = ctx.dataStore.data.map { it[LAST_SEEN_RELEASE] }

    suspend fun saveApiKey(key: String)          = ctx.dataStore.edit { it[API_KEY]           = key }
    suspend fun clearApiKey()                    = ctx.dataStore.edit { it.remove(API_KEY) }
    suspend fun saveDarkTheme(dark: Boolean)     = ctx.dataStore.edit { it[DARK_THEME]        = dark }
    suspend fun saveModel(model: String)         = ctx.dataStore.edit { it[MODEL]             = model }
    suspend fun saveLastSeenRelease(tag: String) = ctx.dataStore.edit { it[LAST_SEEN_RELEASE] = tag }
}
