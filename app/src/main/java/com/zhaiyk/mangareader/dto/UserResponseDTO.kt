package com.zhaiyk.mangareader.dto

data class UserResponseDTO(
    val id: Long,
    val username: String,
    val email: String,
    val dob: String, // Прилетает строкой "yyyy-MM-dd"
    val phoneNumber: String,
    val country: String
)
