package com.zhaiyk.mangareader.network

import com.zhaiyk.mangareader.dto.*
import retrofit2.Response
import retrofit2.http.*


interface MangaReaderApiService {

    // ==========================================
    // 🔐 AUTH CONTROLLER (/api/auth)
    // ==========================================

    @POST("api/auth/login")
    suspend fun login(
        @Body dto: LoginRequestDTO
    ): Response<JWTResponseDTO>

    // На бэке возвращается ResponseEntity<UserResponseDTO>, так что ловим объект пользователя
    @POST("api/auth/register")
    suspend fun registerUser(
        @Body dto: UserCreationDTO
    ): Response<UserResponseDTO>


    // ==========================================
    // 👤 USER CONTROLLER (/api/user)
    // ==========================================

    @GET("api/user/{id}")
    suspend fun getUser(
        @Path("id") id: Long
    ): Response<UserResponseDTO>

    @GET("api/user/all")
    suspend fun getAllUsers(): Response<List<UserResponseDTO>>

    @DELETE("api/user/{id}/delete")
    suspend fun deleteUser(
        @Path("id") id: Long
    ): Response<Unit> // void на бэкенде мапится в Unit в Kotlin

    // Для всех PUT-запросов ниже токен подставится автоматически,
    // и Spring на сервере успешно считает объект Authentication auth

    @PUT("api/user/profile")
    suspend fun updateProfile(
        @Body dto: UserUpdateDTO
    ): Response<Unit>

    @PUT("api/user/security/password")
    suspend fun changePassword(
        @Body dto: ChangePasswordDTO
    ): Response<Unit>

    @PUT("api/user/security/email")
    suspend fun changeEmail(
        @Body dto: ChangeEmailDTO
    ): Response<Unit>

    @PUT("api/user/username")
    suspend fun changeUsername(
        @Body dto: ChangeUsernameDTO
    ): Response<Unit>


    // ==========================================
    // 📚 MANGA DEX CONTROLLER (/api/manga)
    // ==========================================

    @GET("api/manga/all/{n}") // Путь к твоему списку манги
    suspend fun getAllManga(@Path("n") n: Int): Response<List<MangaDexResponseDTO>>

    @GET("api/manga/{id}")
    suspend fun getMangaById(@Path("id") id: String): Response<MangaDexResponseDTO>

    // 1. Получение списка глав
    @GET("api/manga/{id}/chapters")
    suspend fun getMangaChapters(
        @Path("id") id: String,
        @Query("lang") lang: String = "ru"
    ): Response<List<ChapterResponseDTO>>

    @GET("api/manga/{id}/chapters/summary")
    suspend fun getChapterSummary(
        @Path("id") id: String,
        @Query("lang") lang: String
    ): Response<ChapterSummaryDTO>
    // 2. Получение прямых ссылок на страницы главы
    @GET("api/manga/chapters/{chapterId}/pages")
    suspend fun getChapterPages(
        @Path("chapterId") chapterId: String,
        @Query("dataSaver") dataSaver: Boolean = false
    ): Response<List<String>>
}
