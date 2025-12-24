package com.example.practice.data.remote.dto

import com.squareup.moshi.Json

data class MoviesResponseDto(
    @Json(name = "docs") val docs: List<MovieDto> = emptyList()
)

data class MovieDto(
    @Json(name = "id") val id: String?,
    @Json(name = "name") val title: String?,
    @Json(name = "description") val description: String?,
    @Json(name = "year") val year: Int?,
    @Json(name = "genres") val genres: List<NameDto>?,
    @Json(name = "rating") val rating: RatingDto?,
    @Json(name = "movieLength") val duration: Int?,
    @Json(name = "poster") val poster: PosterDto?,
    @Json(name = "persons") val persons: List<PersonDto>?,
    @Json(name = "type") val type: String?
)

data class NameDto(
    @Json(name = "name") val name: String?
)

data class RatingDto(
    @Json(name = "kp") val kp: Double?,
    @Json(name = "imdb") val imdb: Double?
)

data class PosterDto(
    @Json(name = "url") val url: String?
)

data class PersonDto(
    @Json(name = "name") val name: String?,
    @Json(name = "profession") val profession: String?
)

