package com.flashlearn.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "flashlearn_prefs")

class TokenDataStore(private val context: Context) {

    private val tokenKey = stringPreferencesKey("jwt_token")
    private val userIdKey = longPreferencesKey("user_id")
    private val usernameKey = stringPreferencesKey("username")

    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[tokenKey] }
    val userIdFlow: Flow<Long?> = context.dataStore.data.map { it[userIdKey] }

    suspend fun getToken(): String? = context.dataStore.data.first()[tokenKey]

    suspend fun getUserId(): Long? = context.dataStore.data.first()[userIdKey]

    suspend fun saveSession(token: String, userId: Long, username: String) {
        context.dataStore.edit { prefs ->
            prefs[tokenKey] = token
            prefs[userIdKey] = userId
            prefs[usernameKey] = username
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
