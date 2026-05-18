package com.matthew.lab3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.matthew.lab3.ui.NewsUiState
import com.matthew.lab3.ui.NewsViewModel
import com.matthew.lab3.ui.components.ArticleDetailDialog
import com.matthew.lab3.ui.components.NewsItem
import com.matthew.lab3.ui.components.SearchBar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
/**
 * Главный экран новостного приложения.
 * Есть фича автоскролла каждые 3 сек
 */
@Composable
fun NewsScreen(
    viewModel: NewsViewModel = viewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            val state = viewModel.newsState.value
            if (state is NewsUiState.Success) {
                if (listState.layoutInfo.visibleItemsInfo.isNotEmpty()) {
                    val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.last().index
                    if (lastVisibleItem < state.articles.size - 1) {
                        coroutineScope.launch {
                            listState.animateScrollToItem(lastVisibleItem + 1)
                        }
                    }
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            onSearch = { viewModel.searchNews(it) }
        )

        when (val state = viewModel.newsState.collectAsState().value) {
            is NewsUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is NewsUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.Error,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.fetchTopHeadlines() }) {
                        Text("Retry")
                    }
                }
            }

            is NewsUiState.Success -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.articles.size) { index ->
                        NewsItem(
                            article = state.articles[index],
                            onClick = { viewModel.selectArticle(state.articles[index]) }
                        )
                    }
                }
            }
        }

        viewModel.selectedArticle.collectAsState().value?.let { article ->
            ArticleDetailDialog(
                article = article,
                onDismiss = { viewModel.clearSelectedArticle() }
            )
        }
    }
}
