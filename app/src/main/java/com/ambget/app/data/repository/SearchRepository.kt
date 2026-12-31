package com.ambget.app.data.repository

import com.ambget.app.data.local.dao.SearchHistoryDao
import com.ambget.app.data.local.entity.SearchHistoryEntity
import kotlinx.coroutines.flow.Flow

class SearchRepository(private val searchHistoryDao: SearchHistoryDao) {
    fun getSearchHistory(userId: Long, limit: Int = 4): Flow<List<SearchHistoryEntity>> =
        searchHistoryDao.getSearchHistoryByUserId(userId, limit)

    suspend fun addSearchHistory(userId: Long, keyword: String) {
        val trimmed = keyword.trim()
        if (trimmed.isBlank()) return
        searchHistoryDao.deleteSearchHistoryCaseInsensitive(userId, trimmed)
        val searchHistory = SearchHistoryEntity(
            userId = userId,
            keyword = trimmed,
            searchedAt = System.currentTimeMillis()
        )
        searchHistoryDao.insertSearchHistory(searchHistory)
        searchHistoryDao.trimSearchHistory(userId, 4)
    }

    suspend fun removeSearchHistory(userId: Long, keyword: String) {
        searchHistoryDao.deleteSearchHistory(userId, keyword)
    }

    suspend fun clearSearchHistory(userId: Long) {
        searchHistoryDao.clearSearchHistoryByUserId(userId)
    }
}
