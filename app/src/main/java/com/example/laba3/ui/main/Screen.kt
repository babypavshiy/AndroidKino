package com.example.laba3.ui.main

sealed class Screen(val route: String) {
    object Movies : Screen("movies")
    object MovieDetails : Screen("movie_details") {
        fun createRoute(movieId: Int) = "movie_details/$movieId"
    }
    object Profile : Screen("profile")
    object Settings : Screen("settings")
    object MovieFilters : Screen("movieFilters")
    object Favorites : Screen("favorites")
    object EditProfile : Screen("edit_profile")
}
