package com.example.practice.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.practice.model.MediaItem
import com.example.practice.feature.home.HomeUiState
import com.example.practice.feature.home.MoviesFilter
import com.example.practice.ui.theme.PracticeTheme

@Composable
fun HomeScreen(
    state: HomeUiState,
    onItemClick: (MediaItem) -> Unit,
    onRetry: () -> Unit,
    onFilterSelected: (MoviesFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        FiltersRow(
            selected = state.filter,
            onSelect = onFilterSelected,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.error != null -> {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Не удалось загрузить фильмы", style = MaterialTheme.typography.titleMedium)
                    Text(text = state.error, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    Button(onClick = onRetry) {
                        Text("Повторить")
                    }
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.items, key = { it.id }) { item ->
                        MediaCard(item = item, onClick = { onItemClick(item) })
                    }
                }
            }
        }
    }
}

@Composable
private fun FiltersRow(
    selected: MoviesFilter,
    onSelect: (MoviesFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val filters = listOf(
        MoviesFilter.YEAR to "Год",
        MoviesFilter.RATING_KP to "Рейтинг КП",
        MoviesFilter.RATING_IMDB to "Рейтинг IMDB"
    )
    androidx.compose.foundation.layout.Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        filters.forEach { (filter, label) ->
            FilterChip(
                selected = filter == selected,
                onClick = { onSelect(filter) },
                label = { Text(label) }
            )
        }
    }
}

@Composable
private fun MediaCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            AsyncImage(
                model = item.posterUrl,
                contentDescription = item.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.padding(top = 6.dp))
                Text(
                    text = "${item.category} · ${item.year}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.padding(top = 4.dp))
                Text(
                    text = "Оценка: ${item.rating} · ${item.durationMinutes} мин",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (item.actors.isNotEmpty()) {
                    Spacer(modifier = Modifier.padding(top = 6.dp))
                    Text(
                        text = "Актеры: ${item.actors.joinToString()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.padding(top = 8.dp))
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    val items = listOf(
        MediaItem("1", "Dune Part 2", "Sci-Fi", 2024, 166, 4.7, "desc", "", listOf("Timothée Chalamet", "Zendaya")),
        MediaItem("2", "Oppenheimer", "Drama", 2023, 180, 4.8, "desc", "", listOf("Cillian Murphy", "Emily Blunt"))
    )
    PracticeTheme {
        HomeScreen(
            state = HomeUiState(items = items),
            onItemClick = {},
            onRetry = {},
            onFilterSelected = {}
        )
    }
}

