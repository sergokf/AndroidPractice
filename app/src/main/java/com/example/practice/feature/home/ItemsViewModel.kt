package com.example.practice.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practice.data.MediaRepository
import com.example.practice.data.NetworkMediaRepository
import com.example.practice.data.local.FavoritesRepository
import com.example.practice.di.AppContainer
import com.example.practice.domain.GetMoviesUseCase
import com.example.practice.feature.filters.FilterBadgeCache
import com.example.practice.feature.filters.FilterPreferences
import com.example.practice.feature.filters.FilterPreferencesDataSource
import com.example.practice.model.MediaItem
import com.example.practice.network.ApiClient
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val items: List<MediaItem> = emptyList(),
    val error: String? = null,
    val filter: MoviesFilter = MoviesFilter.RATING_KP,
    val filters: FilterPreferences = FilterPreferences(),
    val favorites: Set<String> = emptySet()
)

enum class MoviesFilter(val sortField: String) {
    YEAR("year"),
    RATING_KP("rating.kp"),
    RATING_IMDB("rating.imdb")
}

class ItemsViewModel(
    repository: MediaRepository = AppContainer.mediaRepository,
    private val favoritesRepository: FavoritesRepository = AppContainer.favoritesRepository,
    private val prefs: FilterPreferencesDataSource = FilterPreferencesDataSource(AppContainer.filtersDataStore),
    private val badgeCache: FilterBadgeCache = AppContainer.badgeCache
) : ViewModel() {

    private val getMovies = GetMoviesUseCase(repository)

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeFilters()
        observeFavorites()
        load()
    }

    fun load(filter: MoviesFilter = _uiState.value.filter) {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null, filter = filter)
        viewModelScope.launch {
            val prefs = _uiState.value.filters
            val yearRange = when {
                prefs.yearFrom != null -> "${prefs.yearFrom}-${currentUpperYear()}"
                filter == MoviesFilter.YEAR -> currentYearRange()
                else -> null
            }
            badgeCache.setVisible(prefs.hasCustomFilters)
            runCatching {
                getMovies(
                    filter.sortField,
                    "-1",
                    yearRange,
                    query = prefs.query.takeIf { it.isNotBlank() },
                    genre = prefs.genre.takeIf { it.isNotBlank() },
                    minRating = prefs.minRatingKp.takeIf { it > 0 },
                    minRatingImdb = prefs.minRatingImdb.takeIf { it > 0 },
                    type = prefs.type.takeIf { it.isNotBlank() }
                )
            }
                .onSuccess { movies ->
                    _uiState.value = HomeUiState(
                        isLoading = false,
                        items = movies,
                        filter = filter,
                        filters = prefs,
                        favorites = _uiState.value.favorites
                    )
                }
                .onFailure { throwable ->
                    _uiState.value = HomeUiState(
                        isLoading = false,
                        items = emptyList(),
                        error = toMessage(throwable),
                        filter = filter,
                        filters = prefs,
                        favorites = _uiState.value.favorites
                    )
                }
        }
    }

    suspend fun findById(id: String): MediaItem? {
        return _uiState.value.items.firstOrNull { it.id == id }
            ?: favoritesRepository.getById(id)
    }

    fun toggleFavorite(item: MediaItem) {
        viewModelScope.launch {
            favoritesRepository.toggle(item)
        }
    }

    private fun toMessage(error: Throwable): String = when (error) {
        is UnknownHostException, is SocketTimeoutException -> "Нет соединения. Проверьте интернет и попробуйте еще раз."
        else -> error.message ?: "Ошибка загрузки"
    }

    private fun currentYearRange(): String {
        val current = Calendar.getInstance().get(Calendar.YEAR)
        val upper = minOf(current, 2050)
        return "1874-$upper"
    }

    private fun currentUpperYear(): Int {
        val current = Calendar.getInstance().get(Calendar.YEAR)
        return minOf(current, 2050)
    }

    private fun observeFilters() {
        prefs.flow.onEach { filters ->
            _uiState.value = _uiState.value.copy(filters = filters)
            load(_uiState.value.filter)
        }.launchIn(viewModelScope)
    }

    private fun observeFavorites() {
        favoritesRepository.observeFavorites().onEach { items ->
            _uiState.value = _uiState.value.copy(favorites = items.map { it.id }.toSet())
        }.launchIn(viewModelScope)
    }

    fun updateQuery(query: String) {
        viewModelScope.launch {
            val current = _uiState.value.filters
            prefs.save(current.copy(query = query))
        }
    }
}

