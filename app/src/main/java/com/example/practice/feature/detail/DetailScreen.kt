package com.example.practice.feature.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.practice.model.MediaItem
import com.example.practice.ui.theme.PracticeTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    item: MediaItem?,
    onBackClick: () -> Unit,
    onToggleFavorite: (() -> Unit)? = null,
    isFavorite: Boolean = false,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = item?.title ?: "Не найдено") },
                navigationIcon = {},
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                windowInsets = WindowInsets(0.dp)
            )
        }
    ) { padding ->
        if (item == null) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Элемент не найден",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.padding(top = 8.dp))
                Button(
                    onClick = onBackClick,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text("Назад")
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = item.posterUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            )

            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${item.category} · ${item.year}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Оценка KP: ${item.rating} | Длительность: ${item.durationMinutes} мин",
                style = MaterialTheme.typography.bodyMedium
            )
            if (item.ratingImdb != null) {
                Text(
                    text = "IMDB: ${String.format("%.1f", item.ratingImdb)}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (item.type.isNotBlank()) {
                Text(
                    text = "Тип: ${item.type}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (item.actors.isNotEmpty()) {
                Text(
                    text = "Актеры: ${item.actors.joinToString()}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Вернуться к списку")
            }
            if (onToggleFavorite != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onToggleFavorite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isFavorite) "Убрать из избранного" else "В избранное")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailPreview() {
    PracticeTheme {
        DetailScreen(
            item = MediaItem(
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
            onBackClick = {},
            onToggleFavorite = {},
            isFavorite = true
        )
    }
}

