package com.example.practice.data

import com.example.practice.model.MediaItem

interface MediaRepository {
    suspend fun getMovies(
        sortField: String,
        sortType: String = "-1",
        yearRange: String? = null
    ): List<MediaItem>
    suspend fun getMovie(id: String): MediaItem?
}

