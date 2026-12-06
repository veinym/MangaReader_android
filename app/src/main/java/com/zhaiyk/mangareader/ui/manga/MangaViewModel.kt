package com.zhaiyk.mangareader.ui.manga

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zhaiyk.mangareader.dto.ChapterResponseDTO
import com.zhaiyk.mangareader.dto.ChapterSummaryDTO
import com.zhaiyk.mangareader.dto.MangaDexResponseDTO
import com.zhaiyk.mangareader.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MangaViewModel : ViewModel() {
    private val _mangaList = MutableStateFlow<List<MangaDexResponseDTO>>(emptyList())
    val mangaList = _mangaList.asStateFlow()
    private val _selectedManga = MutableStateFlow<MangaDexResponseDTO?>(null)
    val selectedManga = _selectedManga.asStateFlow()
    private val _selectedLanguage = MutableStateFlow("ru")
    val selectedLanguage = _selectedLanguage.asStateFlow()
    private val _chapters = MutableStateFlow<List<ChapterResponseDTO>>(emptyList())
    val chapters = _chapters.asStateFlow()
    private val _chapterSummary = MutableStateFlow<ChapterSummaryDTO?>(null)
    val chapterSummary = _chapterSummary.asStateFlow()
    private val _pages = MutableStateFlow<List<String>>(emptyList())
    val pages = _pages.asStateFlow()

    private val _isLoadingList = MutableStateFlow(false)
    val isLoadingList = _isLoadingList.asStateFlow()
    private val _listError = MutableStateFlow<String?>(null)
    val listError = _listError.asStateFlow()
    private val _isLoadingChapters = MutableStateFlow(false)
    val isLoadingChapters = _isLoadingChapters.asStateFlow()
    private val _chaptersError = MutableStateFlow<String?>(null)
    val chaptersError = _chaptersError.asStateFlow()
    private val _isLoadingPages = MutableStateFlow(false)
    val isLoadingPages = _isLoadingPages.asStateFlow()
    private val _pagesError = MutableStateFlow<String?>(null)
    val pagesError = _pagesError.asStateFlow()

    private var nextPage = 1
    private var hasMore = true
    private var chaptersJob: Job? = null
    private var pagesJob: Job? = null
    private var currentChapterId: String? = null

    init { loadNextPage() }

    fun loadNextPage() {
        if (_isLoadingList.value || !hasMore) return
        _isLoadingList.value = true
        _listError.value = null
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.getAllManga(nextPage)
                if (!response.isSuccessful) error("HTTP ${response.code()}")
                val received = response.body() ?: error("Пустой ответ сервера")
                val knownIds = _mangaList.value.map { it.data.id }.toSet()
                _mangaList.value += received.distinctBy { it.data.id }.filterNot { it.data.id in knownIds }
                hasMore = received.isNotEmpty() && nextPage < 1000
                nextPage++
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _listError.value = "Не удалось загрузить каталог. Проверьте соединение и повторите попытку."
            } finally {
                _isLoadingList.value = false
            }
        }
    }

    fun selectManga(manga: MangaDexResponseDTO) {
        _selectedManga.value = manga
        loadChapters(manga.data.id, _selectedLanguage.value)
    }

    fun setChapterLanguage(mangaId: String, lang: String) {
        _selectedLanguage.value = lang
        loadChapters(mangaId, lang)
    }

    fun retryChapters() {
        _selectedManga.value?.let { loadChapters(it.data.id, _selectedLanguage.value) }
    }

    private fun loadChapters(mangaId: String, lang: String) {
        chaptersJob?.cancel()
        _chapters.value = emptyList()
        _chapterSummary.value = null
        _chaptersError.value = null
        _isLoadingChapters.value = true
        chaptersJob = viewModelScope.launch {
            try {
                val summary = try {
                    RetrofitClient.apiService.getChapterSummary(mangaId, lang)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    null
                }
                if (summary?.code() == 422) {
                    _chaptersError.value = "Слишком много глав для одного запроса MangaDex. Попробуйте другой язык."
                    _isLoadingChapters.value = false
                    return@launch
                }
                val summaryBody = summary?.takeIf { it.isSuccessful }?.body()
                if (summaryBody?.chapters != null) {
                    _chapterSummary.value = summaryBody
                    _chapters.value = summaryBody.chapters
                    _isLoadingChapters.value = false
                    return@launch
                }
                // Older backends still return the original list endpoint.
                val response = RetrofitClient.apiService.getMangaChapters(mangaId, lang)
                if (response.code() == 422) {
                    _chaptersError.value = "Слишком много глав для одного запроса MangaDex. Попробуйте другой язык."
                    _isLoadingChapters.value = false
                    return@launch
                }
                if (!response.isSuccessful) error("HTTP ${response.code()}")
                _chapters.value = response.body() ?: error("Пустой ответ сервера")
                _isLoadingChapters.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _chaptersError.value = "Не удалось загрузить главы. Повторите попытку."
                _isLoadingChapters.value = false
            }
        }
    }

    fun retryPages() { currentChapterId?.let { loadChapterPages(it) } }

    fun loadChapterPages(chapterId: String) {
        pagesJob?.cancel()
        currentChapterId = chapterId
        _pages.value = emptyList()
        _pagesError.value = null
        _isLoadingPages.value = true
        pagesJob = viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.getChapterPages(chapterId)
                if (!response.isSuccessful) error("HTTP ${response.code()}")
                _pages.value = response.body() ?: error("Пустой ответ сервера")
                _isLoadingPages.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _pagesError.value = "Не удалось загрузить страницы. Повторите попытку."
                _isLoadingPages.value = false
            }
        }
    }
}
