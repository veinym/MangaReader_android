package com.zhaiyk.mangareader.ui.manga

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.request.ImageRequest
import me.saket.telephoto.zoomable.coil.ZoomableAsyncImage
import me.saket.telephoto.zoomable.rememberZoomableImageState
import me.saket.telephoto.zoomable.rememberZoomableState
import okhttp3.OkHttpClient

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MangaReadScreen(
    pages: List<String>,
    isLoading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    // ImageLoader c заголовками для MangaDex CDN
    val imageLoader = remember(context) {
        ImageLoader.Builder(context)
            .okHttpClient {
                OkHttpClient.Builder()
                    .addInterceptor { chain ->
                        val request = chain.request().newBuilder()
                            .header("User-Agent", "MangaReaderApp/1.0")
                            .header("Referer", "https://mangadex.org/")
                            .build()
                        chain.proceed(request)
                    }
                    .build()
            }
            .build()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        when {
            isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.White
                )
            }
            pages.isEmpty() -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = error ?: "В этой главе нет страниц",
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    if (error != null) Button(onClick = onRetry) { Text("Повторить") }
                }
            }
            else -> {
                val pagerState = rememberPagerState(pageCount = { pages.size })

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { pageIndex ->

                    val zoomableState = rememberZoomableState()

                    val imageRequest = remember(pages[pageIndex]) {
                        ImageRequest.Builder(context)
                            .data(pages[pageIndex])
                            .crossfade(true)
                            .build()
                    }

                    // ZoomableAsyncImage из библиотеки Telephoto
                    ZoomableAsyncImage(
                        model = imageRequest,
                        imageLoader = imageLoader,
                        contentDescription = "Страница ${pageIndex + 1}",
                        modifier = Modifier.fillMaxSize(),
                        state = rememberZoomableImageState(zoomableState)
                    )
                }

                // Индикатор страниц "1 / 38"
                Text(
                    text = "${pagerState.currentPage + 1} / ${pages.size}",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp)
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        // Кнопка Назад
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Назад",
                tint = Color.White
            )
        }
    }
}
