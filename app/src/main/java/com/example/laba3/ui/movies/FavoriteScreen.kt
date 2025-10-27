package com.example.laba3.ui.movies

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.laba3.data.FavoriteMovie
import com.example.laba3.ui.main.Screen

@Composable
fun FavoriteScreen(favoriteViewModel: FavoriteViewModel, navController: NavController) {
    val favoritesState: List<FavoriteMovie> = favoriteViewModel.favorites.collectAsState(initial = emptyList()).value

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(favoritesState) { movie ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clickable {
                        navController.navigate("${Screen.MovieDetails.route}/${movie.id}")
                    },
                elevation = 4.dp
            ) {
                Row(modifier = Modifier.padding(8.dp)) {
                    AsyncImage(
                        model = movie.posterUrl,
                        contentDescription = movie.title,
                        modifier = Modifier
                            .size(100.dp)
                            .padding(end = 8.dp)
                    )
                    Column {
                        Text(movie.title)
                        Text("Год: ${movie.year}")
                        Text("Рейтинг: ${movie.rating}")
                    }
                }
            }
        }
    }
}


