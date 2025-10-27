package com.example.laba3.ui.movies

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.laba3.data.AppDatabase
import com.example.laba3.data.FavoriteMovie
import com.example.laba3.data.FavoriteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoriteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FavoriteRepository

    val favorites = AppDatabase.getDatabase(application).favoriteMovieDao()
        .let { FavoriteRepository(it) }
        .getFavorites()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        repository = FavoriteRepository(AppDatabase.getDatabase(application).favoriteMovieDao())
    }

    fun addFavorite(movie: FavoriteMovie) {
        viewModelScope.launch {
            repository.addToFavorites(movie)
        }
    }

    fun removeFavorite(movie: FavoriteMovie) {
        viewModelScope.launch {
            repository.removeFromFavorites(movie)
        }
    }

    fun isFavoriteFlow(id: Int) = repository.isFavoriteFlow(id)
}
