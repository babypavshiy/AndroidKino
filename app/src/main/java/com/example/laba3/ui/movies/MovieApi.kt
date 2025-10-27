package com.example.laba3.network

import com.example.laba3.model.Movie
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query
import okhttp3.OkHttpClient

private const val BASE_URL = "https://api.kinopoisk.dev/"

data class MovieResponse(
    val docs: List<MovieDto>
)

data class MovieDto(
    val id: Int,
    val name: String?,
    val alternativeName: String?,
    val year: Int?,
    val description: String?,
    val rating: RatingDto?,
    val poster: PosterDto?,
    val genres: List<GenreDto>?,
    val countries: List<CountryDto>?
)

data class RatingDto(
    val kp: Double?,
    val imdb: Double?,
    val filmCritics: Double?,
    val russianFilmCritics: Double?,
    val await: Double?
)

data class PosterDto(val url: String?)
data class GenreDto(val name: String?)
data class CountryDto(val name: String?)

fun MovieDto.toMovie(): Movie = Movie(
    id = id,
    title = name ?: alternativeName ?: "Без названия",
    year = year ?: 0,
    rating = rating?.kp ?: rating?.imdb ?: 0.0,
    posterUrl = poster?.url ?: "",
    description = description ?: "Описание отсутствует",
    genres = genres?.mapNotNull { it.name } ?: emptyList(),
    countries = countries?.mapNotNull { it.name } ?: emptyList()
)

interface MovieApi {
    @GET("v1.4/movie")
    suspend fun getTopMovies(
        @Header("X-API-KEY") apiKey: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("rating.kp") rating: String? = "8-10",
        @Query("selectFields") fields: List<String> = listOf(
            "id",
            "name",
            "alternativeName",
            "year",
            "description",
            "rating",
            "poster",
            "genres",
            "countries"
        )
    ): MovieResponse
}

fun createMovieApi(): MovieApi {
    val client = OkHttpClient.Builder().build()

    return Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()
        .create(MovieApi::class.java)
}
