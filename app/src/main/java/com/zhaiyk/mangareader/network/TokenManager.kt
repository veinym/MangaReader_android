package com.zhaiyk.mangareader.network

import android.content.Context

object TokenManager {
    private const val PREFS_NAME = "manga_reader_prefs"
    private const val KEY_TOKEN = "jwt_token"

    var token: String? = null

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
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