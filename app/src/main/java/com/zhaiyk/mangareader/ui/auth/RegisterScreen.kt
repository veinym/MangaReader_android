package com.zhaiyk.mangareader.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.zhaiyk.mangareader.dto.UserCreationDTO

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("2000-01-01") } // формат yyyy-MM-dd
    var phoneNumber by remember { mutableStateOf("+7") }
    var country by remember { mutableStateOf("KZ") }

    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()), // Чтобы экран можно было скроллить, если полей много
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Регистрация", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("Date of Birth (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(value = phoneNumber, onValueChange = { phoneNumber = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country Code (e.g., KZ)") }, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(24.dp))

        when (state) {
            is AuthState.Loading -> CircularProgressIndicator()
            is AuthState.RegisterSuccess -> {
                Text("Регистрация успешна! Теперь войдите.", color = Color(0xFF388E3C))
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onNavigateToLogin, modifier = Modifier.fillMaxWidth()) {
                    Text("Перейти ко входу")
                }
            }
            else -> {
                Button(
                    onClick = {
                        viewModel.register(UserCreationDTO(username, password, email, dob, phoneNumber, country))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Создать аккаунт")
                }
            }
        }

        if (state is AuthState.Error) {
            Spacer(modifier = Modifier.height(16.dp))
            Text((state as AuthState.Error).message, color = Color.Red)
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onNavigateToLogin) {
            Text("Уже есть аккаунт? Войти")
        }
    }
}