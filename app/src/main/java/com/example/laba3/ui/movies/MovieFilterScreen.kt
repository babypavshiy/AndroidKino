package com.example.laba3.ui.movies

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.laba3.data.MovieFilterPreferences
import com.example.laba3.model.MovieFilters
import kotlinx.coroutines.launch

@Composable
fun MovieFilterScreen(
    navController: NavController,
    filterPrefs: MovieFilterPreferences
) {
    val scope = rememberCoroutineScope()
    var genre by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var minRating by remember { mutableStateOf(0.0) }

    LaunchedEffect(Unit) {
        filterPrefs.filtersFlow.collect { filters ->
            genre = filters.genre
            country = filters.country
            minRating = filters.minRating
        }
    }

    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = genre,
            onValueChange = { genre = it },
            label = { Text("Жанр") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = country,
            onValueChange = { country = it },
            label = { Text("Страна") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = if (minRating == 0.0) "" else minRating.toString(),
            onValueChange = { minRating = it.toDoubleOrNull() ?: 0.0 },
            label = { Text("Минимальный рейтинг") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                scope.launch {
                    filterPrefs.saveFilters(MovieFilters(genre, country, minRating))
                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Применить фильтры")
        }
    }
}
