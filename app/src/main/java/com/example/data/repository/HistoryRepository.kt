package com.example.data.repository

import com.example.data.local.CuratedArchiveSeed
import com.example.data.local.HistorySurpriseDao
import com.example.data.local.HistorySurpriseEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserPrefs
import com.example.data.remote.OnThisDayItemDto
import com.example.data.remote.OnThisDayResponse
import com.example.data.remote.WikimediaApiService
import com.example.domain.DataStatus
import com.example.domain.HistorySurprise
import com.example.domain.MonthDay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.security.MessageDigest

class HistoryRepository(
    private val apiService: WikimediaApiService,
    private val dao: HistorySurpriseDao,
    private val prefsRepository: UserPreferencesRepository,
) {
    val prefsFlow: Flow<UserPrefs> = prefsRepository.prefsFlow
    val unlockedCountFlow: Flow<Int> = dao.observeUnlockedCount()
    val bookmarkedCountFlow: Flow<Int> = dao.observeBookmarkedCount()

    fun observeSurprisesForDate(monthDay: MonthDay): Flow<List<HistorySurprise>> =
        dao.observeByDate(monthDay.dateKey).map { list -> list.map { it.toDomain() } }

    fun observeBookmarked(): Flow<List<HistorySurprise>> =
        dao.observeBookmarked().map { list -> list.map { it.toDomain() } }

    fun observeById(id: String): Flow<HistorySurprise?> =
        dao.observeById(id).map { it?.toDomain() }

    suspend fun ensureSeededForDate(monthDay: MonthDay) = withContext(Dispatchers.IO) {
        val existing = dao.getByDate(monthDay.dateKey)
        if (existing.isEmpty()) {
            dao.insertAll(CuratedArchiveSeed.forDate(monthDay))
        }
    }

    suspend fun syncDateFromWikimedia(
        monthDay: MonthDay,
        forceRefresh: Boolean = false,
    ): DataStatus = withContext(Dispatchers.IO) {
        ensureSeededForDate(monthDay)

        val liveCount = dao.countLiveForDate(monthDay.dateKey)
        if (!forceRefresh && liveCount >= 12) {
            return@withContext DataStatus.Live(System.currentTimeMillis())
        }

        return@withContext try {
            val response = apiService.getOnThisDay(monthDay.monthParam, monthDay.dayParam)
            val bookmarkedIds = dao.getBookmarkedIds().toSet()
            val revealedIds = dao.getRevealedIds().toSet()

            val mapped = mapResponseToEntities(
                response = response,
                monthDay = monthDay,
                bookmarkedIds = bookmarkedIds,
                revealedIds = revealedIds,
            )

            if (mapped.isNotEmpty()) {
                if (forceRefresh) {
                    dao.deleteRefreshableForDate(monthDay.dateKey)
                }
                val curated = CuratedArchiveSeed.forDate(monthDay).map { seed ->
                    seed.copy(
                        isBookmarked = bookmarkedIds.contains(seed.id),
                        isRevealed = revealedIds.contains(seed.id),
                        isFeaturedForDay = false,
                    )
                }
                dao.insertAll(mapped + curated)
                DataStatus.Live(System.currentTimeMillis())
            } else {
                DataStatus.OfflineFallback("No live Wikimedia entries returned for this date.")
            }
        } catch (e: Exception) {
            val fallbackCount = dao.getByDate(monthDay.dateKey).size
            if (fallbackCount > 0) {
                DataStatus.OfflineFallback("Showing saved archive — connect for live Wikimedia updates.")
            } else {
                DataStatus.Error("Unable to load history for this date. Please retry.")
            }
        }
    }

    suspend fun toggleBookmark(surprise: HistorySurprise) = withContext(Dispatchers.IO) {
        val nextBookmarked = !surprise.isBookmarked
        dao.updateBookmark(
            id = surprise.id,
            bookmarked = nextBookmarked,
            timestamp = if (nextBookmarked) System.currentTimeMillis() else null,
        )
    }

    suspend fun revealDailySurprise(surpriseId: String) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        dao.markRevealed(surpriseId, now)
        prefsRepository.recordDailyReveal(
            todayIsoDate = UserPreferencesRepository.todayIsoDate(),
            surpriseId = surpriseId,
        )
    }

    suspend fun markViewed(surpriseId: String) = withContext(Dispatchers.IO) {
        val existing = dao.getById(surpriseId) ?: return@withContext
        if (!existing.isRevealed) {
            dao.markRevealed(surpriseId, System.currentTimeMillis())
        }
    }

    suspend fun setThemeMode(mode: com.example.ui.theme.ThemeMode) {
        prefsRepository.setThemeMode(mode)
    }

    suspend fun clearBrowseCache(today: MonthDay) = withContext(Dispatchers.IO) {
        dao.clearCachedExcept(today.dateKey)
    }

    private fun mapResponseToEntities(
        response: OnThisDayResponse,
        monthDay: MonthDay,
        bookmarkedIds: Set<String>,
        revealedIds: Set<String>,
    ): List<HistorySurpriseEntity> {
        val result = ArrayList<HistorySurpriseEntity>()
        val seenIds = HashSet<String>()
        var order = 0

        fun addCategory(items: List<OnThisDayItemDto>, categoryKey: String, limit: Int) {
            items.take(limit).forEach { dto ->
                val text = dto.text.trim()
                if (text.isEmpty()) return@forEach

                val primaryPage = dto.pages.firstOrNull { !it.extract.isNullOrBlank() }
                    ?: dto.pages.firstOrNull()
                val imagePage = dto.pages.firstOrNull {
                    !it.originalimage?.source.isNullOrBlank() || !it.thumbnail?.source.isNullOrBlank()
                }
                val imageUrl = imagePage?.originalimage?.source
                    ?: imagePage?.thumbnail?.source
                val articleUrl = primaryPage?.contentUrls?.mobile?.page
                    ?: primaryPage?.contentUrls?.desktop?.page
                val summary = primaryPage?.extract?.trim()
                    ?.takeIf { it.isNotBlank() }
                    ?: text

                val related = dto.pages
                    .mapNotNull { it.normalizedtitle ?: it.title }
                    .distinct()
                    .take(5)

                val hash = stableHash("${monthDay.dateKey}|$categoryKey|${dto.year}|$text")
                val id = "wiki_${monthDay.dateKey}_${categoryKey}_$hash"
                if (!seenIds.add(id)) return@forEach

                result.add(
                    HistorySurpriseEntity(
                        id = id,
                        month = monthDay.month,
                        day = monthDay.day,
                        dateKey = monthDay.dateKey,
                        year = dto.year,
                        category = categoryKey,
                        headline = text,
                        summary = summary,
                        imageUrl = imageUrl,
                        articleUrl = articleUrl,
                        relatedTitlesEncoded = related.joinToString("||"),
                        isCurated = false,
                        isBookmarked = bookmarkedIds.contains(id),
                        isRevealed = revealedIds.contains(id),
                        isFeaturedForDay = false,
                        sortOrder = order++,
                    ),
                )
            }
        }

        addCategory(response.selected, "selected", 14)
        addCategory(response.events, "events", 24)
        addCategory(response.holidays, "holidays", 8)
        addCategory(response.births, "births", 12)
        addCategory(response.deaths, "deaths", 8)

        // Promote a compelling visual featured surprise deterministically for the day
        val featuredIndex = result.indexOfFirst {
            it.category == "selected" && !it.imageUrl.isNullOrBlank() && it.summary.length > 90
        }.takeIf { it >= 0 }
            ?: result.indexOfFirst { !it.imageUrl.isNullOrBlank() && it.summary.length > 80 }
                .takeIf { it >= 0 }
            ?: result.indexOfFirst { it.category == "selected" }
                .takeIf { it >= 0 }
            ?: if (result.isNotEmpty()) 0 else -1

        if (featuredIndex >= 0) {
            result[featuredIndex] = result[featuredIndex].copy(isFeaturedForDay = true)
        }

        return result
    }

    private fun stableHash(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.take(6).joinToString("") { "%02x".format(it) }
    }
}
