package com.example.laba3.ui.movies

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.laba3.data.MovieFilterPreferences
import com.example.laba3.model.Movie
import com.example.laba3.model.MovieFilters
import com.example.laba3.ui.main.Screen
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color

@Composable
fun MovieListScreen(
    navController: NavController,
    viewModel: MovieViewModel,
    filterPrefs: MovieFilterPreferences
) {
    val movies by viewModel.movies.observeAsState(emptyList())
    val isLoading by viewModel.isLoading.observeAsState(false)
    val error by viewModel.error.observeAsState()
    val filters by filterPrefs.filtersFlow.collectAsState(initial = MovieFilters())

    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(filters) {
        viewModel.loadMoviesWithFilters(filters)
    }

    val filteredMovies = movies.filter {
        it.title.contains(searchQuery, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize()) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Поиск по названию") },
                modifier = Modifier
                    .padding(8.dp)
            )
            IconButton(onClick = { navController.navigate(Screen.MovieFilters.route) }) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "Фильтры",
                    tint = Color(0xFF1E88E5)
                )
            }
            FilterStatusDots(filters)
        }

        if (isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        if (error != null) {
            Text(
                text = error ?: "",
                color = MaterialTheme.colors.error,
                modifier = Modifier.padding(8.dp)
            )
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(filteredMovies) { movie ->
                MovieItem(movie) {
                    navController.navigate(Screen.MovieDetails.createRoute(movie.id))
                }
            }
        }
    }
}

@Composable
fun FilterStatusDots(filters: MovieFilters) {
    Row(modifier = Modifier.padding(start = 8.dp)) {
        val dotSize = 10.dp
        val spacing = 4.dp

        Box(
            modifier = Modifier
                .size(dotSize)
                .background(
                    if (filters.genre.isNotEmpty()) Color.Blue else Color.Gray,
                    shape = CircleShape
                )
        )
        Spacer(modifier = Modifier.width(spacing))

        Box(
            modifier = Modifier
                .size(dotSize)
                .background(
                    if (filters.country.isNotEmpty()) Color.Blue else Color.Gray,
                    shape = CircleShape
                )
        )
        Spacer(modifier = Modifier.width(spacing))

        Box(
            modifier = Modifier
                .size(dotSize)
                .background(
                    if (filters.minRating > 0) Color.Blue else Color.Gray,
                    shape = CircleShape
                )
        )
    }
}

@Composable
fun MovieItem(movie: Movie, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick() },
        elevation = 4.dp
    ) {
        Row(modifier = Modifier.padding(8.dp)) {
            AsyncImage(
                model = movie.posterUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(100.dp)
                    .padding(end = 8.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Column {
                Text(movie.title, style = MaterialTheme.typography.h6)
                Text("Год: ${movie.year}")
                Text("Рейтинг: ${movie.rating}")
                if (movie.genres.isNotEmpty()) {
                    Text("Жанры: ${movie.genres.joinToString(", ")}")
                }
                if (movie.countries.isNotEmpty()) {
                    Text("Страна: ${movie.countries.joinToString(", ")}")
                }
            }
        }
    }
}
