package com.example.practice.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practice.data.MediaRepository
import com.example.practice.data.NetworkMediaRepository
import com.example.practice.domain.GetMoviesUseCase
import com.example.practice.model.MediaItem
import com.example.practice.network.ApiClient
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val items: List<MediaItem> = emptyList(),
    val error: String? = null,
    val filter: MoviesFilter = MoviesFilter.RATING_KP
)

enum class MoviesFilter(val sortField: String) {
    YEAR("year"),
    RATING_KP("rating.kp"),
    RATING_IMDB("rating.imdb")
}

class ItemsViewModel(
    repository: MediaRepository = NetworkMediaRepository(ApiClient.api)
) : ViewModel() {

    private val getMovies = GetMoviesUseCase(repository)

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load(filter: MoviesFilter = _uiState.value.filter) {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null, filter = filter)
        viewModelScope.launch {
            val yearRange = if (filter == MoviesFilter.YEAR) currentYearRange() else null
            runCatching { getMovies(filter.sortField, "-1", yearRange) }
                .onSuccess { movies ->
                    _uiState.value = HomeUiState(
                        isLoading = false,
                        items = movies,
                        filter = filter
                    )
                }
                .onFailure { throwable ->
                    _uiState.value = HomeUiState(
                        isLoading = false,
                        items = emptyList(),
                        error = toMessage(throwable),
                        filter = filter
                    )
                }
        }
    }

    fun onFilterSelected(filter: MoviesFilter) {
        if (filter == _uiState.value.filter) return
        load(filter)
    }

    fun findById(id: String): MediaItem? = _uiState.value.items.firstOrNull { it.id == id }

    private fun toMessage(error: Throwable): String = when (error) {
        is UnknownHostException, is SocketTimeoutException -> "Нет соединения. Проверьте интернет и попробуйте еще раз."
        else -> error.message ?: "Ошибка загрузки"
    }

    private fun currentYearRange(): String {
        val current = Calendar.getInstance().get(Calendar.YEAR)
        val upper = minOf(current, 2050)
        return "1874-$upper"
    }
}

