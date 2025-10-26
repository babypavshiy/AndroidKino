package com.example.laba3.network

import android.util.Log
import com.example.laba3.model.Movie
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.HttpException

class MovieRepository(private val api: MovieApi, private val apiKey: String) {

    suspend fun getMovies(): List<Movie> {
        return try {
            val response = api.getTopMovies(
                apiKey = apiKey,
                page = 1,
                limit = 20,
                rating = "8-10",
                fields = listOf(
                    "id",
                    "name",
                    "alternativeName",
                    "year",
                    "description",
                    "rating",
                    "poster",
                    "genres",
                    "countries"
                )
            )

            val jsonArray = JSONArray()
            response.docs.forEach { dto ->
                val obj = JSONObject()
                obj.put("id", dto.id)
                obj.put("title", dto.name ?: dto.alternativeName ?: "Без названия")
                obj.put("year", dto.year)
                obj.put("description", dto.description ?: "Описание отсутствует")
                obj.put("rating_kp", dto.rating?.kp)
                obj.put("rating_imdb", dto.rating?.imdb)
                obj.put("poster", dto.poster?.url)
                obj.put("genres", JSONArray(dto.genres?.map { it.name }))
                obj.put("countries", JSONArray(dto.countries?.map { it.name }))
                jsonArray.put(obj)
            }
            Log.d("API_JSON", jsonArray.toString(2))

            response.docs.map { it.toMovie() }

        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            Log.e("API_ERROR", "HTTP ${e.code()}: $errorBody")
            emptyList()
        } catch (e: Exception) {
            Log.e("API_ERROR", "Ошибка: ${e.message}", e)
            emptyList()
        }
    }
}
