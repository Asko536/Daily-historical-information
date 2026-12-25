package com.example.domain

import java.util.Locale

enum class HistoryCategory(val storageKey: String, val displayLabel: String) {
    SELECTED("selected", "Featured"),
    EVENTS("events", "Events"),
    BIRTHS("births", "Births"),
    HOLIDAYS("holidays", "Observances"),
    DEATHS("deaths", "Passings"),
    CURATED("curated", "Curated");

    companion object {
        fun fromStorageKey(key: String): HistoryCategory =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: EVENTS
    }
}

data class HistorySurprise(
    val id: String,
    val month: Int,
    val day: Int,
    val dateKey: String,
    val year: Int?,
    val yearLabel: String,
    val eraLabel: String,
    val category: HistoryCategory,
    val headline: String,
    val summary: String,
    val imageUrl: String?,
    val articleUrl: String?,
    val relatedTitles: List<String>,
    val isCurated: Boolean,
    val isBookmarked: Boolean,
    val bookmarkedAt: Long?,
    val isRevealed: Boolean,
    val revealedAt: Long?,
    val isFeaturedForDay: Boolean,
)

data class MonthDay(val month: Int, val day: Int) {
    val dateKey: String
        get() = String.format(Locale.US, "%02d-%02d", month, day)

    val monthParam: String
        get() = String.format(Locale.US, "%02d", month)

    val dayParam: String
        get() = String.format(Locale.US, "%02d", day)
}

fun formatYear(year: Int?): String = when {
    year == null -> "Timeless"
    year < 0 -> "${-year} BCE"
    year == 0 -> "1 BCE"
    else -> year.toString()
}

fun toEraLabel(year: Int?): String = when {
    year == null -> "Timeless Custom"
    year < -500 -> "Ancient World"
    year < 500 -> "Classical Era"
    year < 1500 -> "Medieval Era"
    year < 1800 -> "Early Modern"
    year < 1900 -> "19th Century"
    year < 2000 -> "20th Century"
    else -> "21st Century"
}

sealed interface DataStatus {
    data object Loading : DataStatus
    data class Live(val updatedAtMillis: Long) : DataStatus
    data class OfflineFallback(val message: String) : DataStatus
    data class Error(val message: String) : DataStatus
}
