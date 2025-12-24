package com.example.practice.data.local

import com.example.practice.model.MediaItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritesRepository(
    private val dao: FavoritesDao
) {
    fun observeFavorites(): Flow<List<MediaItem>> = dao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun toggle(item: MediaItem) {
        val existing = dao.getById(item.id)
        if (existing == null) {
            dao.upsert(item.toEntity())
        } else {
            dao.delete(existing)
        }
    }

    suspend fun isFavorite(id: String): Boolean = dao.getById(id) != null

    suspend fun getById(id: String): MediaItem? = dao.getById(id)?.toDomain()
}

private fun FavoriteMovieEntity.toDomain() = MediaItem(
    id = id,
    title = title,
    category = category,
    year = year,
    durationMinutes = durationMinutes,
    rating = rating,
    ratingImdb = ratingImdb,
    description = description,
    posterUrl = posterUrl,
    actors = actors.split("|").filter { it.isNotBlank() },
    type = type
)

private fun MediaItem.toEntity() = FavoriteMovieEntity(
    id = id,
    title = title,
    category = category,
    year = year,
    durationMinutes = durationMinutes,
    rating = rating,
    ratingImdb = ratingImdb,
    description = description,
    posterUrl = posterUrl,
    actors = actors.joinToString("|"),
    type = type
)

