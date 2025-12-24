package com.example.practice.data

import com.example.practice.data.remote.PoiskKinoApi
import com.example.practice.data.remote.mapper.toDomain
import com.example.practice.data.remote.DEFAULT_FIELDS
import com.example.practice.data.remote.DEFAULT_NOT_NULL
import com.example.practice.model.MediaItem

class NetworkMediaRepository(
    private val api: PoiskKinoApi
) : MediaRepository {

    private var cached: List<MediaItem> = emptyList()

    override suspend fun getMovies(
        sortField: String,
        sortType: String,
        yearRange: String?,
        query: String?,
        genre: String?,
        minRating: Double?,
        minRatingImdb: Double?,
        type: String?
    ): List<MediaItem> {
        val response = if (!query.isNullOrBlank()) {
            api.searchMovies(
                query = query,
                selectFields = DEFAULT_FIELDS,
                notNullFields = DEFAULT_NOT_NULL
            )
        } else {
            api.getMovies(
                sortField = sortField,
                sortType = sortType,
                year = yearRange?.let { listOf(it) },
                genre = genre?.takeIf { it.isNotBlank() }?.let { listOf(it) },
                rating = minRating?.takeIf { it > 0 }?.let { listOf("${it}-10") },
                ratingImdb = minRatingImdb?.takeIf { it > 0 }?.let { listOf("${it}-10") },
                type = type?.takeIf { it.isNotBlank() }?.let { listOf(it) }
            )
        }
        val movies = response.docs.mapNotNull { it.toDomain() }
            .filter { movie ->
                val genreOk = genre.isNullOrBlank() || movie.category.contains(genre, ignoreCase = true)
                val ratingOk = minRating == null || movie.rating >= minRating
                val ratingImdbOk = minRatingImdb == null || (movie.ratingImdb ?: 0.0) >= minRatingImdb
                val typeOk = type.isNullOrBlank() || movie.type.isBlank() || movie.type.equals(type, ignoreCase = true)
                genreOk && ratingOk && ratingImdbOk && typeOk
            }
        cached = movies
        return movies
    }

    override suspend fun getMovie(id: String): MediaItem? {
        return cached.firstOrNull { it.id == id } ?: getMovies(
            sortField = "rating.kp",
            sortType = "-1",
            yearRange = null,
            query = null,
            genre = null,
            minRating = null,
            type = null
        ).firstOrNull { it.id == id }
    }
}

