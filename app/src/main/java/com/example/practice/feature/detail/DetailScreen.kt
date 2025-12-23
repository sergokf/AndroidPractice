package com.example.practice.feature.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import coil.compose.AsyncImage
import com.example.practice.model.MediaItem
import com.example.practice.ui.theme.PracticeTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    item: MediaItem?,
    onBackClick: () -> Unit,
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
                )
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

        ConstraintLayout(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            val (poster, title, meta, rating, actors, description, button) = createRefs()

            AsyncImage(
                model = item.posterUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .constrainAs(poster) {
                        top.linkTo(parent.top)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                        height = Dimension.value(240.dp)
                    }
            )

            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.constrainAs(title) {
                    top.linkTo(poster.bottom, margin = 16.dp)
                    start.linkTo(parent.start)
                }
            )

            Text(
                text = "${item.category} · ${item.year}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.constrainAs(meta) {
                    top.linkTo(title.bottom, margin = 8.dp)
                    start.linkTo(parent.start)
                }
            )

            Text(
                text = "Оценка: ${item.rating} | Длительность: ${item.durationMinutes} мин",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.constrainAs(rating) {
                    top.linkTo(meta.bottom, margin = 8.dp)
                    start.linkTo(parent.start)
                }
            )

            if (item.actors.isNotEmpty()) {
                Text(
                    text = "Актеры: ${item.actors.joinToString()}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.constrainAs(actors) {
                        top.linkTo(rating.bottom, margin = 8.dp)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                    }
                )
            }

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .constrainAs(description) {
                        top.linkTo(if (item.actors.isNotEmpty()) actors.bottom else rating.bottom, margin = 12.dp)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                    }
            )

            Button(
                onClick = onBackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .constrainAs(button) {
                        bottom.linkTo(parent.bottom)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                    }
            ) {
                Text(text = "Вернуться к списку")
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
            onBackClick = {}
        )
    }
}

