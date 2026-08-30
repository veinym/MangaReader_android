package com.zhaiyk.mangareader.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // 10.0.2.2 — это localhost твоего компьютера для эмулятора Android
    private const val BASE_URL = "https://mangareader.up.railway.app/"

    // Этот перехватчик автоматически берет сохраненный JWT-токен и добавляет его в заголовки
    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val token = TokenManager.token

        val requestBuilder = originalRequest.newBuilder()
        if (token != null) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        chain.proceed(requestBuilder.build())
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .build()

    // Вот эта переменная apiService теперь создается на основе твоего интерфейса!
    val apiService: MangaReaderApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MangaReaderApiService::class.java)
    }
}