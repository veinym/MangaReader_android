package com.zhaiyk.mangareader.dto

data class MangaDexResponseDTO(
    val result: String,
    val data: MangaData
) {
    data class MangaData(
        val id: String,
        val type: String,
        val attributes: MangaAttributes
    )

    data class MangaAttributes(
        val title: Map<String, String>,
        val description: Map<String, String>,
        val coverUrl: String?
    )
}