package com.example.practice.feature.filters

data class FilterPreferences(
    val genre: String = "",
    val minRatingKp: Double = 0.0,
    val minRatingImdb: Double = 0.0,
    val type: String = "",
    val yearFrom: Int? = null,
    val query: String = "" // сохраняем, но редактируем на главном экране
) {
    val hasCustomFilters: Boolean
        get() = query.isNotBlank() || genre.isNotBlank() || minRatingKp > 0.0 || minRatingImdb > 0.0 || type.isNotBlank() || yearFrom != null
}

