package com.example.laba3.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.laba3.model.Movie

@Entity(tableName = "favorites")
data class FavoriteMovie(
    @PrimaryKey val id: Int,
    val title: String,
    val year: Int,
    val rating: Double,
    val posterUrl: String,
    val description: String
)

fun Movie.toFavorite(): FavoriteMovie {
    return FavoriteMovie(
        id = this.id,
        title = this.title,
        year = this.year,
        rating = this.rating,
        posterUrl = this.posterUrl,
        description = this.description
    )
}
