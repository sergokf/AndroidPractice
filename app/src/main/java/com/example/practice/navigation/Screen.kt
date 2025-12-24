package com.example.practice.navigation

sealed class Screen(val route: String, val label: String) {
    data object Home : Screen("home", "Главная")
    data object Favorites : Screen("favorites", "Избранное")
    data object Profile : Screen("profile", "Профиль")
    data object EditProfile : Screen("edit_profile", "Редактирование профиля")
    data object Filters : Screen("filters", "Фильтры")
    data object Detail : Screen("detail/{itemId}", "Детали") {
        const val ITEM_ID = "itemId"
        fun createRoute(id: String) = "detail/$id"
    }
}

