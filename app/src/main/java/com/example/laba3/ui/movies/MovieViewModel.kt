package com.example.laba3.ui.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.laba3.model.Movie
import com.example.laba3.model.MovieFilters
import com.example.laba3.network.MovieRepository
import kotlinx.coroutines.launch

class MovieViewModel(private val repository: MovieRepository) : ViewModel() {

    private val _movies = MutableLiveData<List<Movie>>()
    val movies: LiveData<List<Movie>> = _movies

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun loadMovies() {
        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                val result = repository.getMovies()
                _movies.value = result
            } catch (e: Exception) {
                _error.value = e.message ?: "Ошибка загрузки"
            } finally {
                _isLoading.value = false
            }
        }
    }
    fun loadMoviesWithFilters(filters: MovieFilters) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val allMovies = repository.getMovies()
                val filtered = allMovies.filter { movie ->
                    (filters.genre.isEmpty() || movie.genres.any { it.contains(filters.genre, ignoreCase = true) }) &&
                            (filters.country.isEmpty() || movie.countries.any { it.contains(filters.country, ignoreCase = true) }) &&
                            movie.rating >= filters.minRating
                }
                _movies.value = filtered
            } catch (e: Exception) {
                _error.value = e.message ?: "Ошибка загрузки"
            } finally {
                _isLoading.value = false
            }
        }
    }

}
