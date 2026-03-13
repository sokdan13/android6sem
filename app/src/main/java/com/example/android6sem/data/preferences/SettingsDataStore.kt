package com.example.android6sem.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsDataStore(private val context: Context) {

    private val Context.dataStore by preferencesDataStore("settings")

    private val COLOR_KEY = booleanPreferencesKey("completed_color")

    val colorEnabled: Flow<Boolean> =
        context.dataStore.data.map {
            it[COLOR_KEY] ?: true
        }

    suspend fun setColor(enabled: Boolean) {
        context.dataStore.edit {
            it[COLOR_KEY] = enabled
        }
    }
}