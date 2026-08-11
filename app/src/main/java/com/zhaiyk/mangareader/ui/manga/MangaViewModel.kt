package com.zhaiyk.mangareader.ui.manga

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zhaiyk.mangareader.dto.ChapterResponseDTO
import com.zhaiyk.mangareader.dto.MangaDexResponseDTO
import com.zhaiyk.mangareader.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MangaViewModel : ViewModel() {
    private val _mangaList = MutableStateFlow<List<MangaDexResponseDTO>>(emptyList())
    val mangaList = _mangaList.asStateFlow()

    private val _selectedManga = MutableStateFlow<MangaDexResponseDTO?>(null)
    val selectedManga = _selectedManga.asStateFlow()

    // Храним выбранный язык глав ("ru" по умолчанию)
    private val _selectedLanguage = MutableStateFlow("ru")
    val selectedLanguage = _selectedLanguage.asStateFlow()

    // Главные состояния для ридера
    private val _chapters = MutableStateFlow<List<ChapterResponseDTO>>(emptyList())
    val chapters = _chapters.asStateFlow()

    private val _pages = MutableStateFlow<List<String>>(emptyList())
    val pages = _pages.asStateFlow()

    private val _isLoadingPages = MutableStateFlow(false)
    val isLoadingPages = _isLoadingPages.asStateFlow()

    private var currentPage = 1
    private var isLoadingMore = false

    init {
        loadMangaList()
    }

    fun loadMangaList() {
        viewModelScope.launch {
            val response = RetrofitClient.apiService.getAllManga(1)
            if (response.isSuccessful) {
                _mangaList.value = response.body() ?: emptyList()
            }
        }
    }

    fun loadNextPage() {
        if (isLoadingMore) return
        isLoadingMore = true

        viewModelScope.launch {
            val response = RetrofitClient.apiService.getAllManga(currentPage)
            if (response.isSuccessful) {
                val newManga = response.body() ?: emptyList()
                if (newManga.isNotEmpty()) {
                    _mangaList.value = _mangaList.value + newManga
                    currentPage++
                }
            }
            isLoadingMore = false
        }
    }

    fun selectManga(manga: MangaDexResponseDTO) {
        _selectedManga.value = manga
        _chapters.value = emptyList() // Сбрасываем старые главы
        loadChapters(manga.data.id, _selectedLanguage.value)
    }

    // Смена языка из UI
    fun setChapterLanguage(mangaId: String, lang: String) {
        _selectedLanguage.value = lang
        loadChapters(mangaId, lang)
    }

    // Загрузка списка глав с учетом языка
    fun loadChapters(mangaId: String, lang: String = _selectedLanguage.value) {
        viewModelScope.launch {
            _chapters.value = emptyList()
            try {
                val response = RetrofitClient.apiService.getMangaChapters(mangaId, lang)
                if (response.isSuccessful) {
                    _chapters.value = response.body() ?: emptyList()
                } else {
                    Log.e("MANGA_DEBUG", "Ошибка загрузки глав: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("MANGA_DEBUG", "Ошибка сети при загрузке глав", e)
            }
        }
    }

    // Загрузка страниц для конкретной главы
    fun loadChapterPages(chapterId: String) {
        viewModelScope.launch {
            _isLoadingPages.value = true
            _pages.value = emptyList()

            Log.d("MANGA_DEBUG", "1. Запрашиваем страницы для chapterId: $chapterId")

            try {
                val response = RetrofitClient.apiService.getChapterPages(chapterId)
                Log.d("MANGA_DEBUG", "2. HTTP Status Code: ${response.code()}")

                if (response.isSuccessful) {
                    val body = response.body()
                    Log.d("MANGA_DEBUG", "3. Получено страниц от бэкенда: ${body?.size ?: 0}")
                    Log.d("MANGA_DEBUG", "4. Ссылки: $body")
                    _pages.value = body ?: emptyList()
                } else {
                    Log.e("MANGA_DEBUG", " Ошибка сервера: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("MANGA_DEBUG", " Исключение сети", e)
            } finally {
                _isLoadingPages.value = false
            }
        }
    }
}