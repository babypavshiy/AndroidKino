package com.example.laba3.ui.movies

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.laba3.data.toFavorite
import com.example.laba3.model.Movie

@Composable
fun MovieDetailsScreen(
    movieId: Int,
    movieViewModel: MovieViewModel,
    favoriteViewModel: FavoriteViewModel
) {
    val movies by movieViewModel.movies.observeAsState(emptyList())
    var movie = movies.find { it.id == movieId }

    if (movie == null) {
        val favList by favoriteViewModel.favorites.collectAsState(initial = emptyList())
        val favMovie = favList.find { it.id == movieId }
        if (favMovie != null) {
            movie = Movie(
                id = favMovie.id,
                title = favMovie.title,
                year = favMovie.year,
                rating = favMovie.rating,
                posterUrl = favMovie.posterUrl,
                description = favMovie.description,
                genres = emptyList(),
                countries = emptyList()
            )
        }
    }

    if (movie == null) {
        Text("Фильм не найден", modifier = Modifier.padding(16.dp))
        return
    }

    val isFav by favoriteViewModel.isFavoriteFlow(movie.id).collectAsState(initial = false)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(movie.title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        AsyncImage(
            model = movie.posterUrl,
            contentDescription = movie.title,
            modifier = Modifier.fillMaxWidth().height(400.dp)
        )
        Text("Год: ${movie.year}")
        Text("Рейтинг: ${movie.rating}")

        Text("Описание: ${movie.description}")

        Button(onClick = {
            if (isFav) favoriteViewModel.removeFavorite(movie!!.toFavorite())
            else favoriteViewModel.addFavorite(movie!!.toFavorite())
        }) {
            Text(if (isFav) "Удалить из избранного" else "В избранное")
        }
    }
}


