package com.matthew.lab3.network

import com.matthew.lab3.data.NewsResponse
import retrofit2.http.GET
import retrofit2.http.Query
/**
 * Интерфейс для взаимодействия с News API (https://newsapi.org).
 * Содержит захардкоженый fallback apiKey
 * (знаю так нельзя но очень не хотелось заморачиваться с env файликами *-* простити *-*)
 */
interface NewsApiService {
    /**
     * Получает последние заголовки новостей из указанного источника.
     */
    @GET("top-headlines")
    suspend fun getTopHeadlines(
        @Query("country") country: String = "us",
        @Query("apiKey") apiKey: String = "12ffd56544004c63b5550f1911f1abd4"
    ): NewsResponse
    /**
     * Выполняет поиск новостей по заданному запросу.
     */
    @GET("everything")
    suspend fun searchNews(
        @Query("q") query: String,
        @Query("sortBy") sortBy: String = "publishedAt",
        @Query("apiKey") apiKey: String = "12ffd56544004c63b5550f1911f1abd4"
    ): NewsResponse
}