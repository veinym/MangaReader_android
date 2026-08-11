package com.zhaiyk.mangareader.ui.manga

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.zhaiyk.mangareader.dto.ChapterResponseDTO
import com.zhaiyk.mangareader.dto.MangaDexResponseDTO

@Composable
fun MangaDetailScreen(
    manga: MangaDexResponseDTO,
    chapters: List<ChapterResponseDTO>,
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit,
    onChapterClick: (ChapterResponseDTO) -> Unit,
    onBackClick: () -> Unit
) {
    val coverUrl = manga.data.attributes.coverUrl
    val title = manga.data.attributes.title.values.firstOrNull() ?: if(selectedLanguage == "en") "No title" else "Без названия"
    val description = manga.data.attributes.description[selectedLanguage]
        ?: manga.data.attributes.description.values.firstOrNull()
        ?: if(selectedLanguage == "en") "No description" else "Описание отсутствует."

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        item {
            // Кнопка назад
            IconButton(onClick = onBackClick) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if(selectedLanguage == "en") "Return" else "Назад")
            }

            Spacer(modifier = Modifier.height(8.dp))

            SubcomposeAsyncImage(
                model = coverUrl,
                contentDescription = if(selectedLanguage == "en") "Cover $title" else "Обложка $title",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.75f),
                contentScale = ContentScale.Crop,
                loading = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Gray.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color.Gray,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                error = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Gray.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = if(selectedLanguage == "en") "No Cover" else "Нет Обложки", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Переключатель языка глав
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedLanguage == "ru",
                    onClick = { onLanguageSelected("ru") },
                    label = { Text("🇷🇺 Русский") }
                )
                FilterChip(
                    selected = selectedLanguage == "en",
                    onClick = { onLanguageSelected("en") },
                    label = { Text("🇬🇧 English") }
                )
            }

            Text(
                text = if (selectedLanguage == "en") "Chapter List" else "Список Глав",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Вывод элементов списка глав
        if (chapters.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selectedLanguage == "en") "No chapters" else "Загрузка глав или на этом языке глав нет",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(chapters) { chapter ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onChapterClick(chapter) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedLanguage == "en") "Chapter ${chapter.chapter ?: "?"} ${chapter.title?.let {" - $it" } ?: ""}" else "Глава ${chapter.chapter ?: "?"} ${chapter.title?.let { " - $it" } ?: ""}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}