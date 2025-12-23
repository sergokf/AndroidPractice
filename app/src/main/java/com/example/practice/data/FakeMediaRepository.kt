package com.example.practice.data

import com.example.practice.model.MediaItem

class FakeMediaRepository {
    private val items = listOf(
        MediaItem(
            id = "1",
            title = "Дюна: Часть вторая",
            category = "Фантастика",
            year = 2024,
            durationMinutes = 166,
            rating = 4.7,
            description = "Пол Атрейдес объединяет силы с фрименами, чтобы отомстить за семью и защитить Арракис.",
            posterUrl = "android.resource://com.example.practice/drawable/dune_part2",
            actors = listOf("Тимоти Шаламе", "Зендая", "Ребекка Фергюсон")
        ),
        MediaItem(
            id = "2",
            title = "Оппенгеймер",
            category = "Драма",
            year = 2023,
            durationMinutes = 180,
            rating = 4.8,
            description = "История создания ядерной бомбы и тяжелых последствий для ее создателя.",
            posterUrl = "android.resource://com.example.practice/drawable/oppenheimer",
            actors = listOf("Киллиан Мёрфи", "Эмили Блант")
        ),
        MediaItem(
            id = "3",
            title = "Бегущий по лезвию 2049",
            category = "Нео-нуар",
            year = 2017,
            durationMinutes = 163,
            rating = 4.6,
            description = "Офицер Кей раскрывает тайну, которая может изменить равновесие сил между людьми и репликантами.",
            posterUrl = "android.resource://com.example.practice/drawable/blade_runner_2049",
            actors = listOf("Райан Гослинг", "Харрисон Форд")
        ),
        MediaItem(
            id = "4",
            title = "На западном фронте без перемен",
            category = "Военный",
            year = 2022,
            durationMinutes = 147,
            rating = 4.5,
            description = "Юный солдат оказывается в мясорубке Первой мировой и быстро теряет иллюзии о героизме.",
            posterUrl = "android.resource://com.example.practice/drawable/all_quiet",
            actors = listOf("Феликс Каммерер", "Альбрехт Шух")
        ),
        MediaItem(
            id = "5",
            title = "Быстрее пули",
            category = "Экшен",
            year = 2022,
            durationMinutes = 127,
            rating = 4.2,
            description = "На борту скоростного поезда сталкиваются несколько киллеров, чьи задачи неожиданно связаны.",
            posterUrl = "android.resource://com.example.practice/drawable/bullet_train",
            actors = listOf("Брэд Питт", "Аарон Тейлор-Джонсон")
        )
    )

    fun getItems(): List<MediaItem> = items

    fun findById(id: String): MediaItem? = items.firstOrNull { it.id == id }
}

