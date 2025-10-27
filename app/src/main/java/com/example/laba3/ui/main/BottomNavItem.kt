package com.example.laba3.ui.main

sealed class BottomNavItem(val route: String, val title: String) {
    object Movies : BottomNavItem("movies", "Фильмы")
    object Profile : BottomNavItem("profile", "Профиль")
    object Settings : BottomNavItem("settings", "Настройки")
    object Favorites : BottomNavItem("favorites", "Избранное")
}
