package com.zhaiyk.mangareader.ui.auth

sealed interface AuthState {
    object Idle : AuthState
    object Loading : AuthState
    object RegisterSuccess : AuthState
    data class LoginSuccess(val username: String) : AuthState
    data class Error(val message: String) : AuthState
}