package com.example.practice.data

import com.example.practice.data.remote.PoiskKinoApi
import com.example.practice.data.remote.mapper.toDomain
import com.example.practice.model.MediaItem

class NetworkMediaRepository(
    private val api: PoiskKinoApi
) : MediaRepository {

    private var cached: List<MediaItem> = emptyList()

    override suspend fun getMovies(
        sortField: String,
        sortType: String,
        yearRange: String?
    ): List<MediaItem> {
        val response = api.getMovies(
            sortField = sortField,
            sortType = sortType,
            year = yearRange?.let { listOf(it) }
        )
        val movies = response.docs.mapNotNull { it.toDomain() }
        cached = movies
        return movies
    }

    override suspend fun getMovie(id: String): MediaItem? {
        return cached.firstOrNull { it.id == id } ?: getMovies(
            sortField = "rating.kp",
            sortType = "-1",
            yearRange = null
        ).firstOrNull { it.id == id }
    }
}

