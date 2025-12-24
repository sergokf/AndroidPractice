package com.example.practice.domain

import com.example.practice.data.MediaRepository

class GetMoviesUseCase(
    private val repository: MediaRepository
) {
    suspend operator fun invoke(
        sortField: String,
        sortType: String = "-1",
        yearRange: String? = null,
        query: String? = null,
        genre: String? = null,
        minRating: Double? = null,
        minRatingImdb: Double? = null,
        type: String? = null
    ) = repository.getMovies(sortField, sortType, yearRange, query, genre, minRating, minRatingImdb, type)
}

