package com.example.practice.feature.home

import androidx.lifecycle.ViewModel
import com.example.practice.data.FakeMediaRepository
import com.example.practice.model.MediaItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ItemsViewModel(
    private val repository: FakeMediaRepository = FakeMediaRepository()
): ViewModel() {

    private val _items = MutableStateFlow(repository.getItems())
    val items: StateFlow<List<MediaItem>> = _items.asStateFlow()

    fun findById(id: String): MediaItem? = repository.findById(id)
}

