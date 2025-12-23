package com.example.practice.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteMovieEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val year: Int,
    val durationMinutes: Int,
    val rating: Double,
    val ratingImdb: Double?,
    val description: String,
    val posterUrl: String,
    val actors: String,
    val type: String
)

