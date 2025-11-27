package com.example.laba3.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoriteRepository(private val dao: FavoriteMovieDao) {

    fun getFavorites(): Flow<List<FavoriteMovie>> = dao.getAllFavorites()

    suspend fun addToFavorites(movie: FavoriteMovie) = dao.insert(movie)

    suspend fun removeFromFavorites(movie: FavoriteMovie) = dao.delete(movie)

    fun isFavoriteFlow(id: Int) = dao.getAllFavorites()
        .map { list -> list.any { it.id == id } }
}
