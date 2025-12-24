package com.example.practice.domain

data class UserProfile(
    val fullName: String = "",
    val avatarUri: String? = null,
    val resumeUrl: String? = null,
    val position: String? = null,
    val favoritePairTime: String? = null
) {
    val isEmpty: Boolean
        get() = fullName.isBlank() && avatarUri == null && resumeUrl == null && position.isNullOrBlank() && favoritePairTime.isNullOrBlank()
}

