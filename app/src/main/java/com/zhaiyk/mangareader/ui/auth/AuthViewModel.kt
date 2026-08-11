package com.zhaiyk.mangareader.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zhaiyk.mangareader.dto.LoginRequestDTO
import com.zhaiyk.mangareader.dto.UserCreationDTO
import com.zhaiyk.mangareader.network.RetrofitClient // Импорт клиента!
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state = _state.asStateFlow()

    fun resetState() {
        _state.value = AuthState.Idle
    }

    fun login(dto: LoginRequestDTO, onSaveToken: (String) -> Unit) {
        if (dto.username.isBlank() || dto.password.isBlank()) {
            _state.value = AuthState.Error("Заполните все поля!")
            return
        }

        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                // Теперь apiService загорится фиолетовым/желтым цветом — он найден!
                val response = RetrofitClient.apiService.login(dto)

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    // Теперь Котлин видит, что body — это JWTResponseDTO
                    onSaveToken(body.token)
                    _state.value = AuthState.LoginSuccess(body.username)
                } else {
                    _state.value = AuthState.Error("Неверный логин или пароль (${response.code()})")
                }
            } catch (e: Exception) {
                _state.value = AuthState.Error("Ошибка сети: ${e.localizedMessage}")
            }
        }
    }

    fun register(dto: UserCreationDTO) {
        if (dto.username.isBlank() || dto.password.isBlank() || dto.email.isBlank()) {
            _state.value = AuthState.Error("Имя, пароль и email обязательны!")
            return
        }

        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                val response = RetrofitClient.apiService.registerUser(dto)
                if (response.isSuccessful) {
                    _state.value = AuthState.RegisterSuccess
                } else {
                    _state.value = AuthState.Error("Ошибка регистрации. Код: ${response.code()}")
                }
            } catch (e: Exception) {
                _state.value = AuthState.Error("Ошибка сети: ${e.localizedMessage}")
            }
        }
    }
}