package com.example.laba3.ui.movies

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MovieViewModel : ViewModel() {
    private val _movies = MutableLiveData(MovieMockData.movies)
    val movies: LiveData<List<Movie>> = _movies
}
