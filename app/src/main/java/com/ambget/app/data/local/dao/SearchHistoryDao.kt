package com.ambget.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ambget.app.data.local.entity.SearchHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SearchHistoryDao {
    @Query("SELECT * FROM search_history WHERE userId = :userId ORDER BY searchedAt DESC LIMIT :limit")
    fun getSearchHistoryByUserId(userId: Long, limit: Int = 4): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchHistory(searchHistory: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE userId = :userId AND keyword = :keyword")
    suspend fun deleteSearchHistory(userId: Long, keyword: String)

    @Query("DELETE FROM search_history WHERE userId = :userId AND LOWER(keyword) = LOWER(:keyword)")
    suspend fun deleteSearchHistoryCaseInsensitive(userId: Long, keyword: String)

    @Query("DELETE FROM search_history WHERE userId = :userId AND keyword NOT IN (SELECT keyword FROM search_history WHERE userId = :userId ORDER BY searchedAt DESC LIMIT :limit)")
    suspend fun trimSearchHistory(userId: Long, limit: Int = 4)

    @Query("DELETE FROM search_history WHERE userId = :userId")
    suspend fun clearSearchHistoryByUserId(userId: Long)
}
