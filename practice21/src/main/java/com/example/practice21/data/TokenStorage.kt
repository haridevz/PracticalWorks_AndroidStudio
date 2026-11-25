package com.example.practice21.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

class TokenStorage(context: Context) {

    private val dataStore = context.applicationContext.authDataStore

    val tokenFlow: Flow<String?> = dataStore.data.map { it[TOKEN_KEY] }

    val emailFlow: Flow<String?> = dataStore.data.map { it[EMAIL_KEY] }

    suspend fun getToken(): String? = tokenFlow.first()

    suspend fun getEmail(): String? = emailFlow.first()

    suspend fun saveSession(token: String, email: String) {
        dataStore.edit {
            it[TOKEN_KEY] = token
            it[EMAIL_KEY] = email
        }
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("token")
        private val EMAIL_KEY = stringPreferencesKey("email")
    }
}
