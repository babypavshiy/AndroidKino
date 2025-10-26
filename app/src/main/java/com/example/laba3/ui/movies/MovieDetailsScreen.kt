package com.example.laba3.ui.movies

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.laba3.model.Movie

@Composable
fun MovieDetailsScreen(movieId: Int, viewModel: MovieViewModel) {
    val movie = viewModel.movies.value.find { it.id == movieId }

    if (movie != null) {
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = movie.title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            AsyncImage(
                model = movie.posterUrl,
                contentDescription = movie.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
            )
            Text(text = "Год: ${movie.year}")
            Text(text = "Рейтинг: ${movie.rating}")
            Text(text = "Описание: " + movie.description ?: "Описание недоступно")
        }
    } else {
        Text(text = "Фильм не найден", modifier = Modifier.padding(16.dp))
    }
}

