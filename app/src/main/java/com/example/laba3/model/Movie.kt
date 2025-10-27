package com.example.laba3.model

data class Movie(
    val id: Int,
    val title: String,
    val year: Int,
    val rating: Double,
    val posterUrl: String,
    val description: String,
    val genres: List<String> = emptyList(),
    val countries: List<String> = emptyList()
)
