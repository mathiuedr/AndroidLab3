package com.matthew.lab3.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matthew.lab3.data.Article
import com.matthew.lab3.network.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
/**
 * ViewModel для управления состоянием новостного приложения.
 * Отвечает за загрузку новостей, поиск и управление выбранной статьёй.
 */
class NewsViewModel : ViewModel() {
    private val newsApi = RetrofitInstance.api

    private val _newsState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val newsState: StateFlow<NewsUiState> = _newsState

    private val _selectedArticle = MutableStateFlow<Article?>(null)
    val selectedArticle: StateFlow<Article?> = _selectedArticle

    init {
        fetchTopHeadlines()
    }

    fun fetchTopHeadlines() {
        viewModelScope.launch {
            _newsState.value = NewsUiState.Loading
            try {
                val response = newsApi.getTopHeadlines()
                _newsState.value = NewsUiState.Success(response.articles)
            } catch (e: Exception) {
                _newsState.value = NewsUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun searchNews(query: String) {
        viewModelScope.launch {
            _newsState.value = NewsUiState.Loading
            try {
                val response = newsApi.searchNews(query)
                _newsState.value = NewsUiState.Success(response.articles)
            } catch (e: Exception) {
                _newsState.value = NewsUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun selectArticle(article: Article) {
        _selectedArticle.value = article
    }

    fun clearSelectedArticle() {
        _selectedArticle.value = null
    }
}

sealed class NewsUiState {
    object Loading : NewsUiState()
    data class Success(val articles: List<Article>) : NewsUiState()
    data class Error(val message: String) : NewsUiState()
}