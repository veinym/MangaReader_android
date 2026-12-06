package com.zhaiyk.mangareader.ui.manga

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.zhaiyk.mangareader.dto.ChapterResponseDTO
import com.zhaiyk.mangareader.dto.ChapterSummaryDTO
import com.zhaiyk.mangareader.dto.MangaDexResponseDTO
import java.math.BigDecimal

@Composable
fun MangaDetailScreen(
    manga: MangaDexResponseDTO,
    chapters: List<ChapterResponseDTO>,
    summary: ChapterSummaryDTO?,
    isLoading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit,
    onChapterClick: (ChapterResponseDTO) -> Unit,
    onBackClick: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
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

            if (summary?.incomplete == true && summary.expectedChapters != null) {
                Text(
                    text = if (selectedLanguage == "en")
                        "About ${summary.availableChapters} of ~${summary.expectedChapters} chapters available"
                    else "Доступно примерно ${summary.availableChapters} из ~${summary.expectedChapters} глав",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (selectedLanguage == "en")
                        "Some chapters may be unavailable on MangaDex in this language. Counts are estimates."
                    else "На MangaDex на этом языке могут быть доступны не все главы. Число приблизительное; причины могут быть разными.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
            }
            val officialUrl = summary?.officialUrl?.takeIf { it.startsWith("https://") }
            if (officialUrl != null && summary.incomplete != false) {
                OutlinedButton(onClick = {
                    runCatching { uriHandler.openUri(officialUrl) }.onFailure {
                        Toast.makeText(context, "Не удалось открыть ссылку", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text(if (selectedLanguage == "en") "Read officially" else "Читать официально")
                }
            }

            Text(
                text = if (selectedLanguage == "en") "Chapter List" else "Список Глав",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Вывод элементов списка глав
        if (isLoading || error != null || chapters.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (isLoading) CircularProgressIndicator()
                        else if (error != null) {
                            Text(error)
                            Button(onClick = onRetry) { Text("Повторить") }
                        } else Text(if (selectedLanguage == "en") "No chapters" else "На этом языке глав нет")
                    }
                }
            }
        } else {
            val firstNumber = chapters.firstNotNullOfOrNull { it.chapterNumber }
            if (firstNumber != null && firstNumber > BigDecimal.ONE) {
                item {
                    Text(
                        text = if (selectedLanguage == "en")
                            "The first numbered chapter available in this language is $firstNumber. Try another language for earlier chapters."
                        else
                            "Первая пронумерованная глава на этом языке — $firstNumber. Для более ранних глав попробуйте другой язык.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
            items(chapters, key = { it.id }) { chapter ->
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
                        val number = chapter.chapter?.takeIf { it.isNotBlank() }
                            ?: chapter.chapterNumber?.toPlainString()
                        val prefix = if (selectedLanguage == "en") "Chapter" else "Глава"
                        val label = if (number != null) "$prefix $number"
                            else if (selectedLanguage == "en") "Unnumbered chapter" else "Глава без номера"
                        val volume = chapter.volume?.takeIf { it.isNotBlank() }?.let {
                            if (selectedLanguage == "en") "Vol. $it · " else "Том $it · "
                        }.orEmpty()
                        val titleSuffix = chapter.title?.takeIf { it.isNotBlank() }?.let { " — $it" }.orEmpty()
                        Text(
                            text = volume + label + titleSuffix,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}
