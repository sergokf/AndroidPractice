package com.example.practice.data.remote

import com.example.practice.data.remote.dto.MoviesResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface PoiskKinoApi {
    @GET("v1.4/movie")
    suspend fun getMovies(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("sortField") sortField: String = "rating.kp",
        @Query("sortType") sortType: String = "-1",
        @Query("selectFields") selectFields: List<String> = DEFAULT_FIELDS,
        @Query("notNullFields") notNullFields: List<String> = DEFAULT_NOT_NULL,
        @Query("year") year: List<String>? = null,
        @Query("genres.name") genre: List<String>? = null,
        @Query("rating.kp") rating: List<String>? = null,
        @Query("rating.imdb") ratingImdb: List<String>? = null,
        @Query("type") type: List<String>? = null
    ): MoviesResponseDto

    @GET("v1.4/movie/search")
    suspend fun searchMovies(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("query") query: String,
        @Query("selectFields") selectFields: List<String> = DEFAULT_FIELDS,
        @Query("notNullFields") notNullFields: List<String> = DEFAULT_NOT_NULL
    ): MoviesResponseDto
}

val DEFAULT_FIELDS = listOf(
    "id",
    "name",
    "description",
    "year",
    "movieLength",
    "rating",
    "genres",
    "poster",
    "persons",
    "type"
)

val DEFAULT_NOT_NULL = listOf(
    "name",
    "rating.kp",
    "poster.url"
)

