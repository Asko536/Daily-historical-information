package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorySurpriseDao {

    @Query("SELECT * FROM history_surprises WHERE dateKey = :dateKey ORDER BY isFeaturedForDay DESC, isCurated DESC, sortOrder ASC")
    fun observeByDate(dateKey: String): Flow<List<HistorySurpriseEntity>>

    @Query("SELECT * FROM history_surprises WHERE dateKey = :dateKey ORDER BY isFeaturedForDay DESC, isCurated DESC, sortOrder ASC")
    suspend fun getByDate(dateKey: String): List<HistorySurpriseEntity>

    @Query("SELECT * FROM history_surprises WHERE isBookmarked = 1 ORDER BY bookmarkedAt DESC, year DESC")
    fun observeBookmarked(): Flow<List<HistorySurpriseEntity>>

    @Query("SELECT * FROM history_surprises WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<HistorySurpriseEntity?>

    @Query("SELECT * FROM history_surprises WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): HistorySurpriseEntity?

    @Query("SELECT COUNT(*) FROM history_surprises WHERE isRevealed = 1")
    fun observeUnlockedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM history_surprises WHERE isBookmarked = 1")
    fun observeBookmarkedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM history_surprises WHERE dateKey = :dateKey AND isCurated = 0")
    suspend fun countLiveForDate(dateKey: String): Int

    @Query("SELECT id FROM history_surprises WHERE isBookmarked = 1")
    suspend fun getBookmarkedIds(): List<String>

    @Query("SELECT id FROM history_surprises WHERE isRevealed = 1")
    suspend fun getRevealedIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<HistorySurpriseEntity>)

    @Query("UPDATE history_surprises SET isBookmarked = :bookmarked, bookmarkedAt = :timestamp WHERE id = :id")
    suspend fun updateBookmark(id: String, bookmarked: Boolean, timestamp: Long?)

    @Query("UPDATE history_surprises SET isRevealed = 1, revealedAt = :timestamp WHERE id = :id")
    suspend fun markRevealed(id: String, timestamp: Long)

    @Query("DELETE FROM history_surprises WHERE dateKey = :dateKey AND isCurated = 0 AND isBookmarked = 0 AND isRevealed = 0")
    suspend fun deleteRefreshableForDate(dateKey: String)

    @Query("DELETE FROM history_surprises WHERE isBookmarked = 0 AND isCurated = 0 AND dateKey != :keepDateKey")
    suspend fun clearCachedExcept(keepDateKey: String)
}
