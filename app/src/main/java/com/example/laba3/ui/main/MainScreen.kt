package com.example.laba3.ui.main

import android.app.Application
import androidx.compose.foundation.layout.padding
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.laba3.data.MovieFilterPreferences
import com.example.laba3.network.MovieRepository
import com.example.laba3.network.createMovieApi
import com.example.laba3.ui.movies.*
import com.example.laba3.ui.profile.ProfileScreen
import com.example.laba3.ui.settings.SettingsScreen
import com.example.laba3.ui.profile.*

@Composable
fun MainScreen(application: Application) {
    val navController = rememberNavController()

    val api = createMovieApi()
    val repository = MovieRepository(api, "R144ZJX-KAGMCR6-QZH3SPD-E7V6NRZ")

    val movieViewModel: MovieViewModel = viewModel(
        factory = MovieViewModelFactory(repository)
    )
    LaunchedEffect(Unit) {
        movieViewModel.loadMovies()
    }

    val favoriteViewModel: FavoriteViewModel = viewModel(
        factory = FavoriteViewModelFactory(application)
    )

    val profileViewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(application)
    )

    val filterPrefs = MovieFilterPreferences(application)

    Scaffold(
        bottomBar = {
            BottomNavigation(backgroundColor = Color.White, contentColor = Color.Gray) {
                val items = listOf(
                    BottomNavItem.Movies,
                    BottomNavItem.Favorites,
                    BottomNavItem.Profile,
                    BottomNavItem.Settings
                )

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route?.substringBefore("/")

                items.forEach { item ->
                    BottomNavigationItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        label = { Text(item.title) },
                        icon = {
                            when (item) {
                                BottomNavItem.Movies -> Icon(Icons.Default.Home, contentDescription = item.title)
                                BottomNavItem.Favorites -> Icon(Icons.Default.Favorite, contentDescription = item.title)
                                BottomNavItem.Profile -> Icon(Icons.Default.Person, contentDescription = item.title)
                                BottomNavItem.Settings -> Icon(Icons.Default.Settings, contentDescription = item.title)
                            }
                        },
                        selectedContentColor = Color.Blue,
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
                MovieListScreen(navController, movieViewModel, filterPrefs)
            }

            composable(Screen.Favorites.route) {
                FavoriteScreen(favoriteViewModel, navController)
            }

            composable(Screen.Profile.route) {
                ProfileScreen(navController, profileViewModel)
            }

            composable(Screen.EditProfile.route) {
                EditProfileScreen(navController, profileViewModel)
            }
            composable(Screen.Settings.route) { SettingsScreen() }

            composable(
                "${Screen.MovieDetails.route}/{movieId}",
                arguments = listOf(navArgument("movieId") { type = NavType.IntType })
            ) { backStackEntry ->
                val movieId = backStackEntry.arguments?.getInt("movieId") ?: 0
                MovieDetailsScreen(
                    movieId = movieId,
                    movieViewModel = movieViewModel,
                    favoriteViewModel = favoriteViewModel
                )
            }

            composable(Screen.MovieFilters.route) {
                MovieFilterScreen(navController, filterPrefs)
            }
        }
    }
}
