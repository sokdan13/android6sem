package com.example.android6sem.data.datastore

import android.content.Context

class TokenDataStore(context: Context) {

    private val dataStore = context.createDataStore("auth")

    companion object {
        val TOKEN_KEY = preferencesKey<String>("token")
    }

    suspend fun saveToken(token: String) {
        dataStore.edit {
            it[TOKEN_KEY] = token
        }
    }

    suspend fun getToken(): String {
        val prefs = dataStore.data.first()
        return prefs[TOKEN_KEY] ?: ""
    }

    suspend fun clearToken() {
        dataStore.edit {
            it.remove(TOKEN_KEY)
        }
    }
}