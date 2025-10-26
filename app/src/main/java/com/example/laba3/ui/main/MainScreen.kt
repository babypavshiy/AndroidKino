package com.example.laba3.ui.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.example.laba3.ui.movies.MovieListScreen
import com.example.laba3.ui.movies.MovieDetailsScreen
import com.example.laba3.ui.profile.ProfileScreen
import com.example.laba3.ui.settings.SettingsScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.laba3.network.MovieRepository
import com.example.laba3.network.createMovieApi
import com.example.laba3.ui.movies.MovieViewModel
import com.example.laba3.ui.movies.MovieViewModelFactory

@Composable
fun MainScreen() {
    val navController = rememberNavController()

    val api = createMovieApi()
    val repository = MovieRepository(
        api, "R144ZJX-KAGMCR6-QZH3SPD-E7V6NRZ")
    val viewModel: MovieViewModel = viewModel(
        factory = MovieViewModelFactory(repository)
    )

    Scaffold(
        bottomBar = {
            BottomNavigation(
                backgroundColor = Color.White,
                contentColor = Color.Gray
            ) {
                val items = listOf(
                    BottomNavItem.Movies,
                    BottomNavItem.Profile,
                    BottomNavItem.Settings
                )

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route?.substringBefore("/")

                items.forEach { item ->
                    BottomNavigationItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            when (item) {
                                BottomNavItem.Movies -> {
                                    navController.navigate(Screen.Movies.route) {
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                                else -> {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        },
                        label = { Text(item.title) },
                        icon = {
                            when (item) {
                                BottomNavItem.Movies -> Icon(Icons.Default.Home, contentDescription = item.title)
                                BottomNavItem.Profile -> Icon(Icons.Default.Person, contentDescription = item.title)
                                BottomNavItem.Settings -> Icon(Icons.Default.Settings, contentDescription = item.title)
                            }
                        },
                        selectedContentColor = Color(0xFF1E88E5),
                        unselectedContentColor = Color.Gray
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Movies.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Movies.route) {
                MovieListScreen(navController, viewModel)
            }
            composable(
                Screen.MovieDetails.route,
                arguments = listOf(navArgument("movieId") { type = NavType.IntType })
            ) { backStackEntry ->
                val movieId = backStackEntry.arguments?.getInt("movieId") ?: 0
                MovieDetailsScreen(movieId, viewModel)
            }
            composable(Screen.Profile.route) { ProfileScreen() }
            composable(Screen.Settings.route) { SettingsScreen() }
        }
    }
}
