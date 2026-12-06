package com.zhaiyk.mangareader.dto

data class ChapterSummaryDTO(
    val chapters: List<ChapterResponseDTO>?,
    val expectedChapters: Int?,
    val availableChapters: Int,
    val incomplete: Boolean?,
    val publicationStatus: String?,
    val officialUrl: String?
)
