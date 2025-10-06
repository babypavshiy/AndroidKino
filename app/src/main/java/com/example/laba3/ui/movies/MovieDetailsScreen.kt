package com.example.laba3.ui.movies

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun MovieDetailsScreen(movieId: Int) {
    val movie = MovieMockData.movies.find { it.id == movieId }

    movie?.let {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            AsyncImage(
                model = it.posterUrl,
                contentDescription = it.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(it.title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Год: ${it.year}")
            Text("Рейтинг: ${it.rating}")
            Spacer(modifier = Modifier.height(8.dp))
            Text(it.description)
        }
    }
}
