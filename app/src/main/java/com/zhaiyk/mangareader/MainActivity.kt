package com.zhaiyk.mangareader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.zhaiyk.mangareader.network.TokenManager
import com.zhaiyk.mangareader.ui.auth.AuthViewModel
import com.zhaiyk.mangareader.ui.auth.LoginScreen
import com.zhaiyk.mangareader.ui.auth.RegisterScreen
import com.zhaiyk.mangareader.ui.manga.MangaDetailScreen
import com.zhaiyk.mangareader.ui.manga.MangaListScreen
import com.zhaiyk.mangareader.ui.manga.MangaReadScreen
import com.zhaiyk.mangareader.ui.manga.MangaViewModel
import com.zhaiyk.mangareader.ui.theme.MangaReaderTheme
class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val mangaViewModel: MangaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MangaReaderTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        // 1. Создаем контроллер навигации
                        val navController = rememberNavController()

                        // 2. Определяем стартовый экран (если токен есть — сразу на главную)
                        val startDestination = if (TokenManager.token != null) "main" else "login"

                        // 3. Создаем карту навигации
                        NavHost(
                            navController = navController,
                            startDestination = startDestination
                        ) {
                            // --- ЭКРАН 1: Логин ---
                            composable("login") {
                                LoginScreen(
                                    viewModel = authViewModel,
                                    onNavigateToRegister = {
                                        authViewModel.resetState()
                                        navController.navigate("register")
                                    },
                                    onLoginSuccess = {
                                        // Переходим на главный экран и ЧИСТИМ стек,
                                        // чтобы нельзя было с главного экрана по "Назад" вернуться на Логин
                                        navController.navigate("main") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    }
                                )
                            }

                            // --- ЭКРАН 2: Регистрация ---
                            composable("register") {
                                RegisterScreen(
                                    viewModel = authViewModel,
                                    onNavigateToLogin = {
                                        authViewModel.resetState()
                                        navController.popBackStack() // Просто возвращаемся назад на логин
                                    }
                                )
                            }

                            // --- ЭКРАН 3: Список Манги ---
                            composable("main") {
                                MangaListScreen(
                                    viewModel = mangaViewModel,
                                    onMangaClick = { selected ->
                                        mangaViewModel.selectManga(selected)
                                        navController.navigate("detail") // Переходим в детали
                                    }
                                )
                            }

                            // --- ЭКРАН 4: Детали Манги ---
                            composable("detail") {
                                val selected by mangaViewModel.selectedManga.collectAsState()
                                val chapters by mangaViewModel.chapters.collectAsState()
                                val chapterSummary by mangaViewModel.chapterSummary.collectAsState()
                                val chaptersLoading by mangaViewModel.isLoadingChapters.collectAsState()
                                val chaptersError by mangaViewModel.chaptersError.collectAsState()
                                val selectedLanguage by mangaViewModel.selectedLanguage.collectAsState()

                                selected?.let { manga ->
                                    MangaDetailScreen(
                                        manga = manga,
                                        chapters = chapters,
                                        summary = chapterSummary,
                                        isLoading = chaptersLoading,
                                        error = chaptersError,
                                        onRetry = mangaViewModel::retryChapters,
                                        selectedLanguage = selectedLanguage,
                                        onLanguageSelected = { newLang ->
                                            mangaViewModel.setChapterLanguage(manga.data.id, newLang)
                                        },
                                        onChapterClick = { chapter ->
                                            mangaViewModel.loadChapterPages(chapter.id)
                                            navController.navigate("read")
                                        },
                                        onBackClick = {
                                            navController.popBackStack()
                                        }
                                    )
                                }
                            }

                            // --- ЭКРАН 5: Чтение ---
                            composable("read") {
                                val pages by mangaViewModel.pages.collectAsState()
                                val isLoading by mangaViewModel.isLoadingPages.collectAsState()
                                val pagesError by mangaViewModel.pagesError.collectAsState()

                                MangaReadScreen(
                                    pages = pages,
                                    isLoading = isLoading,
                                    error = pagesError,
                                    onRetry = mangaViewModel::retryPages,
                                    onBackClick = {
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
