package com.example.practice.data.remote.mapper

import com.example.practice.data.remote.dto.MovieDto
import com.example.practice.model.MediaItem

fun MovieDto.toDomain(): MediaItem? {
    val safeId = id ?: return null
    val actors = persons
        ?.filter { it.profession == "actor" || it.profession == "актер" }
        ?.mapNotNull { it.name }
        .orEmpty()
        .take(6)
    val category = genres?.firstOrNull { !it.name.isNullOrBlank() }?.name ?: "Жанр"
    return MediaItem(
        id = safeId,
        title = title ?: "Без названия",
        category = category,
        year = year ?: 0,
        durationMinutes = duration ?: 0,
        rating = rating?.kp ?: 0.0,
        ratingImdb = rating?.imdb,
        description = description ?: "",
        posterUrl = poster?.url.orEmpty(),
        actors = actors,
        type = type.orEmpty()
    )
}

