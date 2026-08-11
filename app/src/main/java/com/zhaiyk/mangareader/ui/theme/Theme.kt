package com.zhaiyk.mangareader.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    background = OLEDBlack,       // 👈 Чистый черный фон
    surface = OLEDSurface,         // 👈 Очень темные карточки
    onBackground = OLEDOnColor,   // Белый текст на черном фоне
    onSurface = OLEDOnColor       // Белый текст на карточках
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6750A4),
    secondary = Color(0xFF625B71),
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFF3EDF7),
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F)
)

@Composable
fun MangaReaderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // По умолчанию слушает настройки системы
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    // МАГИЯ ДЛЯ СТАТУС-БАРА 🪄
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window

            // 1. Задаем цвет подложки (на всякий случай дублируем цвет фона)
            window.statusBarColor = colorScheme.background.toArgb()

            // 2. Управляем цветом иконок:
            // Если darkTheme = true (темная тема) -> нам НЕ нужны темные иконки (isAppearanceLightStatusBars = false) -> они станут белыми!
            // Если darkTheme = false (светлая тема) -> иконки должны быть темными (isAppearanceLightStatusBars = true)
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}