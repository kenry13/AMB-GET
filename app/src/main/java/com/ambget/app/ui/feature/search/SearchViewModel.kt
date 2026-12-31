package com.ambget.app.ui.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambget.app.data.repository.SearchRepository
import com.ambget.app.data.session.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val searchHistory: List<String> = emptyList(),
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val searchRepository: SearchRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _query = MutableStateFlow("")

    val uiState: StateFlow<SearchUiState> = combine(
        _query,
        sessionManager.userId.flatMapLatest { userId ->
            if (userId != null) {
                searchRepository.getSearchHistory(userId, 4)
            } else {
                flowOf(emptyList())
            }
        }
    ) { query, historyEntities ->
        SearchUiState(
            query = query,
            searchHistory = historyEntities.map { it.keyword },
            isLoading = false
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SearchUiState(isLoading = true)
        )

    fun onQueryChanged(newQuery: String) {
        _query.value = newQuery
    }

    fun clearQuery() {
        _query.value = ""
    }

    fun submitSearch(keyword: String, onNavigate: (String) -> Unit) {
        val trimmed = keyword.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            val userId = sessionManager.userId.first()
            if (userId != null) {
                searchRepository.addSearchHistory(userId, trimmed)
            }
            onNavigate(trimmed)
        }
    }

    fun onHistoryItemClicked(keyword: String, onNavigate: (String) -> Unit) {
        viewModelScope.launch {
            val userId = sessionManager.userId.first()
            if (userId != null) {
                searchRepository.addSearchHistory(userId, keyword)
            }
            onNavigate(keyword)
        }
    }

    fun removeHistoryItem(keyword: String) {
        viewModelScope.launch {
            val userId = sessionManager.userId.first()
            if (userId != null) {
                searchRepository.removeSearchHistory(userId, keyword)
            }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            val userId = sessionManager.userId.first()
            if (userId != null) {
                searchRepository.clearSearchHistory(userId)
            }
        }
    }
}
