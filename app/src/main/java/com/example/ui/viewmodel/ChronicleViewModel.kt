package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserPrefs
import com.example.data.repository.HistoryRepository
import com.example.domain.DataStatus
import com.example.domain.HistoryCategory
import com.example.domain.HistorySurprise
import com.example.domain.MonthDay
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class ChronicleViewModel(
    private val repository: HistoryRepository,
) : ViewModel() {

    val todayDate: MonthDay = currentMonthDay()
    val todayFormattedHeader: String = formatWeekdayDate(todayDate)
    val todayShortDate: String = formatMonthDay(todayDate)

    private val _todayStatus = MutableStateFlow<DataStatus>(DataStatus.Loading)
    val todayStatus: StateFlow<DataStatus> = _todayStatus.asStateFlow()

    private val _todayCategoryFilter = MutableStateFlow<HistoryCategory?>(null)
    val todayCategoryFilter: StateFlow<HistoryCategory?> = _todayCategoryFilter.asStateFlow()

    private val _activeFeaturedId = MutableStateFlow<String?>(null)
    private val _revealedOverride = MutableStateFlow(false)

    private val _exploreDate = MutableStateFlow(todayDate)
    val exploreDate: StateFlow<MonthDay> = _exploreDate.asStateFlow()

    private val _exploreStatus = MutableStateFlow<DataStatus>(DataStatus.Loading)
    val exploreStatus: StateFlow<DataStatus> = _exploreStatus.asStateFlow()

    private val _exploreCategoryFilter = MutableStateFlow<HistoryCategory?>(null)
    val exploreCategoryFilter: StateFlow<HistoryCategory?> = _exploreCategoryFilter.asStateFlow()

    private val _exploreQuery = MutableStateFlow("")
    val exploreQuery: StateFlow<String> = _exploreQuery.asStateFlow()

    private val _savedQuery = MutableStateFlow("")
    val savedQuery: StateFlow<String> = _savedQuery.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val prefs: StateFlow<UserPrefs> = repository.prefsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserPrefs(),
    )

    val unlockedCount: StateFlow<Int> = repository.unlockedCountFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0,
    )

    val bookmarkedCount: StateFlow<Int> = repository.bookmarkedCountFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0,
    )

    val todayAllSurprises: StateFlow<List<HistorySurprise>> =
        repository.observeSurprisesForDate(todayDate).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val todayFilteredSurprises: StateFlow<List<HistorySurprise>> =
        combine(todayAllSurprises, _todayCategoryFilter, _activeFeaturedId) { list, category, activeId ->
            val featuredId = activeId ?: pickDefaultFeatured(list)?.id
            list
                .filter { it.id != featuredId }
                .filter { category == null || it.category == category }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val featuredSurprise: StateFlow<HistorySurprise?> =
        combine(todayAllSurprises, prefs, _activeFeaturedId) { list, userPrefs, activeId ->
            if (list.isEmpty()) return@combine null
            val todayIso = UserPreferencesRepository.todayIsoDate()
            val candidateId = activeId
                ?: if (userPrefs.lastFeaturedIsoDate == todayIso) userPrefs.lastFeaturedSurpriseId else null
            list.firstOrNull { it.id == candidateId } ?: pickDefaultFeatured(list)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null,
        )

    val isTodayRevealed: StateFlow<Boolean> =
        combine(prefs, _revealedOverride) { userPrefs, override ->
            override || userPrefs.lastRevealIsoDate == UserPreferencesRepository.todayIsoDate()
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false,
        )

    private val exploreAllForDate: StateFlow<List<HistorySurprise>> =
        _exploreDate
            .flatMapLatest { date -> repository.observeSurprisesForDate(date) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList(),
            )

    val exploreFilteredSurprises: StateFlow<List<HistorySurprise>> =
        combine(exploreAllForDate, _exploreCategoryFilter, _exploreQuery) { list, category, query ->
            val cleanQuery = query.trim().lowercase(Locale.getDefault())
            list.filter { item ->
                val matchesCategory = category == null || item.category == category
                val matchesQuery = cleanQuery.isEmpty() ||
                    item.headline.lowercase(Locale.getDefault()).contains(cleanQuery) ||
                    item.summary.lowercase(Locale.getDefault()).contains(cleanQuery) ||
                    item.yearLabel.lowercase(Locale.getDefault()).contains(cleanQuery)
                matchesCategory && matchesQuery
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val allBookmarked: StateFlow<List<HistorySurprise>> =
        repository.observeBookmarked().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val filteredBookmarked: StateFlow<List<HistorySurprise>> =
        combine(allBookmarked, _savedQuery) { list, query ->
            val cleanQuery = query.trim().lowercase(Locale.getDefault())
            if (cleanQuery.isEmpty()) {
                list
            } else {
                list.filter { item ->
                    item.headline.lowercase(Locale.getDefault()).contains(cleanQuery) ||
                        item.summary.lowercase(Locale.getDefault()).contains(cleanQuery) ||
                        item.yearLabel.lowercase(Locale.getDefault()).contains(cleanQuery)
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    init {
        viewModelScope.launch {
            repository.ensureSeededForDate(todayDate)
            refreshToday(forceRefresh = false)
        }
        viewModelScope.launch {
            _exploreDate.collect { date ->
                syncExploreDate(date, forceRefresh = false)
            }
        }
    }

    fun refreshToday(forceRefresh: Boolean = true) {
        viewModelScope.launch {
            _todayStatus.value = DataStatus.Loading
            val status = repository.syncDateFromWikimedia(todayDate, forceRefresh = forceRefresh)
            _todayStatus.value = status
            if (forceRefresh && status is DataStatus.Live) {
                _snackbarMessage.value = "Updated from Wikimedia archive"
            }
        }
    }

    fun breakTodaySeal() {
        val target = featuredSurprise.value ?: return
        _activeFeaturedId.value = target.id
        _revealedOverride.value = true
        viewModelScope.launch {
            repository.revealDailySurprise(target.id)
        }
    }

    fun drawAnotherSurprise() {
        val list = todayAllSurprises.value
        if (list.size <= 1) return
        val currentId = featuredSurprise.value?.id

        val richPool = list.filter { it.id != currentId && it.summary.length > 70 }
        val pool = if (richPool.isNotEmpty()) richPool else list.filter { it.id != currentId }
        val next = pool[Random.nextInt(pool.size)]

        _activeFeaturedId.value = next.id
        _revealedOverride.value = true
        viewModelScope.launch {
            repository.revealDailySurprise(next.id)
        }
    }

    fun selectTodayCategory(category: HistoryCategory?) {
        _todayCategoryFilter.value = category
    }

    fun selectExploreDate(date: MonthDay) {
        _exploreDate.value = date
    }

    fun shiftExploreDate(deltaDays: Int) {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, 2024) // leap year so Feb 29 is always browsable
        cal.set(Calendar.MONTH, _exploreDate.value.month - 1)
        cal.set(Calendar.DAY_OF_MONTH, _exploreDate.value.day)
        cal.add(Calendar.DAY_OF_YEAR, deltaDays)
        _exploreDate.value = MonthDay(
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun refreshExploreDate() {
        viewModelScope.launch {
            syncExploreDate(_exploreDate.value, forceRefresh = true)
        }
    }

    private suspend fun syncExploreDate(date: MonthDay, forceRefresh: Boolean) {
        _exploreStatus.value = DataStatus.Loading
        _exploreStatus.value = repository.syncDateFromWikimedia(date, forceRefresh = forceRefresh)
    }

    fun selectExploreCategory(category: HistoryCategory?) {
        _exploreCategoryFilter.value = category
    }

    fun updateExploreQuery(query: String) {
        _exploreQuery.value = query
    }

    fun updateSavedQuery(query: String) {
        _savedQuery.value = query
    }

    fun toggleBookmark(surprise: HistorySurprise) {
        viewModelScope.launch {
            val willSave = !surprise.isBookmarked
            repository.toggleBookmark(surprise)
            _snackbarMessage.value = if (willSave) "Saved to Personal Archive" else "Removed from archive"
        }
    }

    fun markDetailViewed(surpriseId: String) {
        viewModelScope.launch {
            repository.markViewed(surpriseId)
        }
    }

    fun observeSurpriseById(id: String): Flow<HistorySurprise?> = repository.observeById(id)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun clearBrowseCache() {
        viewModelScope.launch {
            repository.clearBrowseCache(todayDate)
            _snackbarMessage.value = "Browsing cache cleared"
        }
    }

    fun consumeMessage() {
        _snackbarMessage.value = null
    }

    private fun pickDefaultFeatured(list: List<HistorySurprise>): HistorySurprise? {
        return list.firstOrNull { it.isFeaturedForDay && !it.imageUrl.isNullOrBlank() }
            ?: list.firstOrNull { it.isFeaturedForDay }
            ?: list.firstOrNull { it.category == HistoryCategory.SELECTED && !it.imageUrl.isNullOrBlank() }
            ?: list.firstOrNull()
    }

    companion object {
        fun currentMonthDay(): MonthDay {
            val cal = Calendar.getInstance()
            return MonthDay(
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH),
            )
        }

        fun formatMonthDay(monthDay: MonthDay): String {
            val cal = Calendar.getInstance()
            cal.set(Calendar.YEAR, 2024)
            cal.set(Calendar.MONTH, monthDay.month - 1)
            cal.set(Calendar.DAY_OF_MONTH, monthDay.day)
            val sdf = SimpleDateFormat("MMMM d", Locale.getDefault())
            return sdf.format(cal.time)
        }

        fun formatWeekdayDate(monthDay: MonthDay): String {
            val cal = Calendar.getInstance()
            cal.set(Calendar.MONTH, monthDay.month - 1)
            cal.set(Calendar.DAY_OF_MONTH, monthDay.day)
            val sdf = SimpleDateFormat("EEEE • MMMM d", Locale.getDefault())
            return sdf.format(cal.time).uppercase(Locale.getDefault())
        }

        fun provideFactory(repository: HistoryRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ChronicleViewModel(repository) as T
                }
            }
    }
}
