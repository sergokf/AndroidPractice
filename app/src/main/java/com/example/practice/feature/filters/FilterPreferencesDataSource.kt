package com.example.practice.feature.filters

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FilterPreferencesDataSource(
    private val dataStore: DataStore<Preferences>
) {
    private val keyQuery = stringPreferencesKey("query")
    private val keyGenre = stringPreferencesKey("genre")
    private val keyType = stringPreferencesKey("type")
    private val keyMinRatingKp = doublePreferencesKey("min_rating_kp")
    private val keyMinRatingImdb = doublePreferencesKey("min_rating_imdb")
    private val keyYearFrom = stringPreferencesKey("year_from")

    val flow: Flow<FilterPreferences> = dataStore.data.map { prefs ->
        FilterPreferences(
            query = prefs[keyQuery].orEmpty(),
            genre = prefs[keyGenre].orEmpty(),
            minRatingKp = prefs[keyMinRatingKp] ?: 0.0,
            minRatingImdb = prefs[keyMinRatingImdb] ?: 0.0,
            type = prefs[keyType].orEmpty(),
            yearFrom = prefs[keyYearFrom]?.toIntOrNull()
        )
    }

    suspend fun save(filters: FilterPreferences) {
        dataStore.edit { prefs ->
            prefs[keyQuery] = filters.query
            prefs[keyGenre] = filters.genre
            prefs[keyType] = filters.type
            prefs[keyMinRatingKp] = filters.minRatingKp
            prefs[keyMinRatingImdb] = filters.minRatingImdb
            if (filters.yearFrom != null) {
                prefs[keyYearFrom] = filters.yearFrom.toString()
            } else {
                prefs.remove(keyYearFrom)
            }
        }
    }
}

