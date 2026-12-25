package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.HistoryCategory
import com.example.domain.HistorySurprise
import com.example.domain.formatYear
import com.example.domain.toEraLabel

@Entity(tableName = "history_surprises")
data class HistorySurpriseEntity(
    @PrimaryKey val id: String,
    val month: Int,
    val day: Int,
    val dateKey: String,
    val year: Int?,
    val category: String,
    val headline: String,
    val summary: String,
    val imageUrl: String?,
    val articleUrl: String?,
    val relatedTitlesEncoded: String,
    val isCurated: Boolean,
    val isBookmarked: Boolean = false,
    val bookmarkedAt: Long? = null,
    val isRevealed: Boolean = false,
    val revealedAt: Long? = null,
    val isFeaturedForDay: Boolean = false,
    val sortOrder: Int = 0,
) {
    fun toDomain(): HistorySurprise = HistorySurprise(
        id = id,
        month = month,
        day = day,
        dateKey = dateKey,
        year = year,
        yearLabel = formatYear(year),
        eraLabel = toEraLabel(year),
        category = HistoryCategory.fromStorageKey(category),
        headline = headline,
        summary = summary,
        imageUrl = imageUrl,
        articleUrl = articleUrl,
        relatedTitles = relatedTitlesEncoded
            .split("||")
            .map { it.trim() }
            .filter { it.isNotEmpty() },
        isCurated = isCurated,
        isBookmarked = isBookmarked,
        bookmarkedAt = bookmarkedAt,
        isRevealed = isRevealed,
        revealedAt = revealedAt,
        isFeaturedForDay = isFeaturedForDay,
    )
}
