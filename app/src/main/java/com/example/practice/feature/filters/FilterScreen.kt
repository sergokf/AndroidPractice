package com.example.practice.feature.filters

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.practice.feature.home.MoviesFilter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(
    state: FilterScreenState,
    onGenreChange: (String) -> Unit,
    onTypeChange: (String) -> Unit,
    onMinRatingChange: (Double) -> Unit,
    onMinRatingImdbChange: (Double) -> Unit,
    onYearFromChange: (String) -> Unit,
    onApply: () -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scroll = rememberScrollState()
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Фильтры") },
            navigationIcon = {},
            colors = TopAppBarDefaults.topAppBarColors(),
            windowInsets = WindowInsets(0.dp)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = "Жанр", fontWeight = FontWeight.SemiBold)
            TextField(
                value = state.genre,
                onValueChange = onGenreChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("драма, комедия ...") }
            )

            Text(text = "Минимальный рейтинг KP", fontWeight = FontWeight.SemiBold)
            Column {
                Slider(
                    value = state.minRatingKp.toFloat(),
                    onValueChange = { onMinRatingChange(it.toDouble()) },
                    valueRange = 0f..10f,
                    steps = 9
                )
                Text(text = String.format("%.1f+", state.minRatingKp))
            }

            Text(text = "Минимальный рейтинг IMDB", fontWeight = FontWeight.SemiBold)
            Column {
                Slider(
                    value = state.minRatingImdb.toFloat(),
                    onValueChange = { onMinRatingImdbChange(it.toDouble()) },
                    valueRange = 0f..10f,
                    steps = 9
                )
                Text(text = String.format("%.1f+", state.minRatingImdb))
            }

            Text(text = "Год (от)", fontWeight = FontWeight.SemiBold)
            TextField(
                value = state.yearFrom,
                onValueChange = onYearFromChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("например, 2000") }
            )

            Text(text = "Тип", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val types = listOf(
                    "" to "Любой",
                    "movie" to "Фильм",
                    "tv-series" to "Сериал",
                    "cartoon" to "Мультфильм",
                    "animated-series" to "Аним. сериал",
                    "anime" to "Аниме"
                )
                types.forEach { (value, label) ->
                    FilterChip(
                        selected = state.type == value,
                        onClick = { onTypeChange(value) },
                        label = { Text(label) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onApply,
                modifier = Modifier.weight(1f)
            ) {
                Text("Готово")
            }
            TextButton(
                onClick = onReset,
                modifier = Modifier.weight(1f)
            ) {
                Text("Сбросить")
            }
        }
    }
}

