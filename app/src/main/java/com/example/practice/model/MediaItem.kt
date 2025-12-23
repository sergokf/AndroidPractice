package com.example.practice.model

data class MediaItem(
    val id: String,
    val title: String,
    val category: String,
    val year: Int,
    val durationMinutes: Int,
    val rating: Double,
    val ratingImdb: Double? = null,
    val description: String,
    val posterUrl: String,
    val actors: List<String> = emptyList(),
    val type: String = ""
)

