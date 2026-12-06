package com.zhaiyk.mangareader.ui.manga

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items // ВАЖНО: импорт именно из .lazy.grid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhaiyk.mangareader.dto.MangaDexResponseDTO
import coil.compose.SubcomposeAsyncImage

@Composable
fun MangaListScreen(
    viewModel: MangaViewModel,
    onMangaClick: (MangaDexResponseDTO) -> Unit
) {
    val mangaList by viewModel.mangaList.collectAsState()
    val isLoading by viewModel.isLoadingList.collectAsState()
    val error by viewModel.listError.collectAsState()

    val listState = rememberLazyGridState()

    // Отслеживаем прокрутку: если осталось меньше 3 карточек до конца — подгружаем новые
    val shouldLoadMore = remember {
        derivedStateOf {
            val totalItems = listState.layoutInfo.totalItemsCount
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisibleItem >= totalItems - 3
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && error == null) {
            viewModel.loadNextPage()
        }
    }


    LazyVerticalGrid(
        state = listState,
        columns = GridCells.Fixed(2), // Делаем сетку ровно в 2 колонки
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp), // Отступы по краям экрана
        verticalArrangement = Arrangement.spacedBy(12.dp), // Промежутки между строками
        horizontalArrangement = Arrangement.spacedBy(12.dp) // Промежутки между колонками
    ) {
        items(mangaList, key = { it.data.id }) { manga ->
            val title = manga.data.attributes.title.values.firstOrNull() ?: "Без названия"
            val coverUrl = manga.data.attributes.coverUrl
            MangaGridItem(
                title = title,
                coverUrl = coverUrl,
                onClick = { onMangaClick(manga) }
            )
        }
        if (isLoading || error != null || mangaList.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isLoading) CircularProgressIndicator()
                    else if (error != null) {
                        Text(error!!)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = viewModel::loadNextPage) { Text("Повторить") }
                    } else Text("В каталоге пока ничего нет")
                }
            }
        }
    }
}
@Composable
fun MangaGridItem(
    title: String,
    coverUrl: String?, // Передаем нашу ссылку из DTO
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Заменяем старый серый Box на умный загрузчик картинок
            SubcomposeAsyncImage(
                model = coverUrl,
                contentDescription = "Обложка $title",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.75f), // Фиксируем пропорции книги 3:4
                contentScale = ContentScale.Crop, // Красиво обрезаем по краям без растягивания

                // 1. Что показывать во время загрузки (плавный крутилятор)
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

                // 2. Что показать, если у манги вообще нет обложки или пропал интернет
                error = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Gray.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No Cover",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                }
            )

            // Название под обложкой
            Text(
                text = title,
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}
