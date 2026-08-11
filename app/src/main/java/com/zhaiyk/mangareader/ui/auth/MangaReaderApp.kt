package com.zhaiyk.mangareader.ui.auth

import android.app.Application
import com.zhaiyk.mangareader.network.TokenManager

class MangaReaderApp : Application() {
    override fun onCreate() {
        super.onCreate()
        TokenManager.init(this)
    }
}