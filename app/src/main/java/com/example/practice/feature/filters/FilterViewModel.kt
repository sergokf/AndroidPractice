package com.example.practice.feature.filters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FilterScreenState(
    val genre: String = "",
    val minRatingKp: Double = 0.0,
    val minRatingImdb: Double = 0.0,
    val type: String = "",
    val yearFrom: String = ""
)

class FilterViewModel(
    private val prefs: FilterPreferencesDataSource,
    private val badgeCache: FilterBadgeCache
) : ViewModel() {

    private val _state = MutableStateFlow(FilterScreenState())
    val state: StateFlow<FilterScreenState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.flow.collect { saved ->
                _state.value = FilterScreenState(
                    genre = saved.genre,
                    minRatingKp = saved.minRatingKp,
                    minRatingImdb = saved.minRatingImdb,
                    type = saved.type,
                    yearFrom = saved.yearFrom?.toString() ?: ""
                )
                badgeCache.setVisible(saved.hasCustomFilters)
            }
        }
    }

    fun updateGenre(value: String) {
        _state.value = _state.value.copy(genre = value)
    }

    fun updateMinRating(value: Double) {
        _state.value = _state.value.copy(minRatingKp = value)
    }

    fun updateMinRatingImdb(value: Double) {
        _state.value = _state.value.copy(minRatingImdb = value)
    }

    fun updateType(value: String) {
        _state.value = _state.value.copy(type = value)
    }

    fun updateYearFrom(value: String) {
        _state.value = _state.value.copy(yearFrom = value.filter { it.isDigit() }.take(4))
    }

    fun save(onSaved: () -> Unit) {
        val filters = buildFilters()
        viewModelScope.launch {
            prefs.save(filters)
            badgeCache.setVisible(filters.hasCustomFilters)
            onSaved()
        }
    }

    fun reset() {
        viewModelScope.launch {
            val cleared = FilterPreferences()
            prefs.save(cleared)
            badgeCache.setVisible(false)
        }
    }

    private fun buildFilters() = FilterPreferences(
        genre = _state.value.genre.trim(),
        minRatingKp = _state.value.minRatingKp,
        minRatingImdb = _state.value.minRatingImdb,
        type = _state.value.type,
        yearFrom = _state.value.yearFrom.toIntOrNull()
    )
}

