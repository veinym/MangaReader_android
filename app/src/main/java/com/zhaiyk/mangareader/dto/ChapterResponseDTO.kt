package com.zhaiyk.mangareader.dto

import java.math.BigDecimal

data class ChapterResponseDTO(
    val id: String,
    val chapterNumber: BigDecimal?,
    val chapter: String?,
    val volume: String?,
    val title: String?
)
