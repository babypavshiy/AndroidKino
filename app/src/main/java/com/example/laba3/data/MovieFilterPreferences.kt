package com.example.laba3.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.example.laba3.model.MovieFilters

private val Context.dataStore by preferencesDataStore("movie_filters")

class MovieFilterPreferences(context: Context) {

    private val dataStore = context.dataStore

    companion object {
        val GENRE = stringPreferencesKey("genre")
        val COUNTRY = stringPreferencesKey("country")
        val MIN_RATING = doublePreferencesKey("min_rating")
    }

    val filtersFlow: Flow<MovieFilters> = dataStore.data.map { prefs ->
        MovieFilters(
            genre = prefs[GENRE] ?: "",
            country = prefs[COUNTRY] ?: "",
            minRating = prefs[MIN_RATING] ?: 0.0
        )
    }

    suspend fun saveFilters(filters: MovieFilters) {
        dataStore.edit { prefs ->
            prefs[GENRE] = filters.genre
            prefs[COUNTRY] = filters.country
            prefs[MIN_RATING] = filters.minRating
        }
    }
}
