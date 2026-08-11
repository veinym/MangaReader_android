package com.zhaiyk.mangareader.dto

data class UserCreationDTO(
    val username: String,
    val password:  String,
    val email: String,
    val dob: String, // Передаем строкой "yyyy-MM-dd"
    val phoneNumber: String,
    val country: String
)