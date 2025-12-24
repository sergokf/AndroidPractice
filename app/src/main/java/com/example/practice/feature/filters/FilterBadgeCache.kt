package com.example.practice.feature.filters

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FilterBadgeCache(
    private val badgeState: MutableStateFlow<Boolean>
) {
    val isBadgeVisible: StateFlow<Boolean> = badgeState.asStateFlow()
    fun setVisible(visible: Boolean) {
        badgeState.value = visible
    }
}

