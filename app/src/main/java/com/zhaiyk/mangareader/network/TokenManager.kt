package com.zhaiyk.mangareader.network

import android.content.Context
import android.util.Base64
import org.json.JSONObject

object TokenManager {
    private const val PREFS_NAME = "manga_reader_prefs"
    private const val KEY_TOKEN = "jwt_token"

    var token: String? = null

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedToken = prefs.getString(KEY_TOKEN, null)
        token = savedToken?.takeIf { isNotExpired(it) }
        if (savedToken != null && token == null) prefs.edit().remove(KEY_TOKEN).apply()
    }

    // Проверка нужна только для выбора стартового экрана; подпись проверяет сервер.
    private fun isNotExpired(value: String): Boolean = try {
        val payload = value.split('.')[1]
        val json = String(Base64.decode(payload, Base64.URL_SAFE or Base64.NO_WRAP), Charsets.UTF_8)
        JSONObject(json).getLong("exp") > System.currentTimeMillis() / 1000
    } catch (_: Exception) {
        false
    }

    fun saveToken(context: Context, newToken: String) {
        token = newToken
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_TOKEN, newToken).apply()
    }

    fun clearToken(context: Context) {
        token = null
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_TOKEN).apply()
    }
}
