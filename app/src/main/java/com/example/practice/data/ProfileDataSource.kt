package com.example.practice.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.practice.domain.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProfileDataSource(
    private val dataStore: DataStore<Preferences>
) {
    private val keyFullName = stringPreferencesKey("profile_full_name")
    private val keyAvatarUri = stringPreferencesKey("profile_avatar_uri")
    private val keyResumeUrl = stringPreferencesKey("profile_resume_url")
    private val keyPosition = stringPreferencesKey("profile_position")
    private val keyFavoritePairTime = stringPreferencesKey("profile_favorite_pair_time")

    val profileFlow: Flow<UserProfile> = dataStore.data.map { prefs ->
        UserProfile(
            fullName = prefs[keyFullName] ?: "",
            avatarUri = prefs[keyAvatarUri],
            resumeUrl = prefs[keyResumeUrl],
            position = prefs[keyPosition],
            favoritePairTime = prefs[keyFavoritePairTime]
        )
    }

    suspend fun saveProfile(profile: UserProfile) {
        dataStore.edit { prefs ->
            if (profile.fullName.isNotBlank()) {
                prefs[keyFullName] = profile.fullName
            } else {
                prefs.remove(keyFullName)
            }
            profile.avatarUri?.let {
                prefs[keyAvatarUri] = it
            } ?: prefs.remove(keyAvatarUri)
            profile.resumeUrl?.let {
                prefs[keyResumeUrl] = it
            } ?: prefs.remove(keyResumeUrl)
            profile.position?.let {
                if (it.isNotBlank()) {
                    prefs[keyPosition] = it
                } else {
                    prefs.remove(keyPosition)
                }
            } ?: prefs.remove(keyPosition)
            profile.favoritePairTime?.let {
                if (it.isNotBlank()) {
                    prefs[keyFavoritePairTime] = it
                } else {
                    prefs.remove(keyFavoritePairTime)
                }
            } ?: prefs.remove(keyFavoritePairTime)
        }
    }
}

