package com.matthew.lab3.data
/**
 * Ответ от News API.
 * Для десериализации JSON-ответа от сервера.
 */
data class NewsResponse(
    val status: String,
    val totalResults: Int,
    val articles: List<Article>
)


data class Article(
    val source: Source,
    val author: String?,
    val title: String,
    val description: String?,
    val url: String,
    val urlToImage: String?,
    val publishedAt: String,
    val content: String?
)

data class Source(
    val id: String?,
    val name: String
)