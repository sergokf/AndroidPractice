package com.example.practice.feature.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.practice.data.ProfileDataSource
import com.example.practice.domain.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val isLoading: Boolean = true
)

class ProfileViewModel(
    application: Application,
    private val profileDataSource: ProfileDataSource
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        profileDataSource.profileFlow.onEach { profile ->
            _uiState.value = ProfileUiState(profile = profile, isLoading = false)
        }.launchIn(viewModelScope)
    }

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch {
            profileDataSource.saveProfile(profile)
            
            val context = getApplication<Application>()
            AlarmScheduler.cancelNotification(context)
            
            if (!profile.favoritePairTime.isNullOrBlank() && TimeValidator.isValid(profile.favoritePairTime)) {
                val userName = profile.fullName.takeIf { it.isNotBlank() } ?: "Студент"
                AlarmScheduler.scheduleNotification(context, profile.favoritePairTime, userName)
            }
        }
    }
}

