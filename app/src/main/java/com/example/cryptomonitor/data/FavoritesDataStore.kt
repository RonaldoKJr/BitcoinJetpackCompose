package com.example.cryptomonitor.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "favorites_prefs")

object FavoritesDataStore {
    private val FAVORITES_KEY = stringSetPreferencesKey("favorites_ids")

    fun getFavoritesFlow(context: Context): Flow<Set<String>> =
        context.dataStore.data.map { prefs ->
            prefs[FAVORITES_KEY] ?: emptySet()
        }

    suspend fun saveFavorites(context: Context, favorites: Set<String>) {
        context.dataStore.edit { prefs ->
            prefs[FAVORITES_KEY] = favorites
        }
    }
}
