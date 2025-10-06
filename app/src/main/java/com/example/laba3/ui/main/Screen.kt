package com.example.laba3.ui.main

sealed class Screen(val route: String) {
    object Movies : Screen("movies")
    object MovieDetails : Screen("movie_details/{movieId}") {
        fun createRoute(movieId: Int) = "movie_details/$movieId"
    }
    object Profile : Screen("profile")
    object Settings : Screen("settings")
}
