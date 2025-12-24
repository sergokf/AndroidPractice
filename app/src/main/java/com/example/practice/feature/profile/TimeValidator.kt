package com.example.practice.feature.profile

object TimeValidator {
    private val TIME_PATTERN = Regex("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")

    fun isValid(time: String): Boolean {
        return time.isNotBlank() && TIME_PATTERN.matches(time.trim())
    }

    fun validate(time: String): String? {
        return when {
            time.isBlank() -> null
            !isValid(time) -> "Неверный формат времени. Используйте формат HH:mm"
            else -> null
        }
    }
}

