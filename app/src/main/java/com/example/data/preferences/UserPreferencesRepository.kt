package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "chronicle_prefs")

data class UserPrefs(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val currentStreak: Int = 0,
    val lastRevealIsoDate: String? = null,
    val lastFeaturedSurpriseId: String? = null,
    val lastFeaturedIsoDate: String? = null,
    val totalDaysUnlocked: Int = 0,
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val LAST_REVEAL_DATE = stringPreferencesKey("last_reveal_date")
        val LAST_FEATURED_ID = stringPreferencesKey("last_featured_id")
        val LAST_FEATURED_DATE = stringPreferencesKey("last_featured_date")
        val TOTAL_DAYS_UNLOCKED = intPreferencesKey("total_days_unlocked")
    }

    val prefsFlow: Flow<UserPrefs> = context.dataStore.data.map { prefs ->
        val modeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = ThemeMode.entries.firstOrNull { it.name == modeName } ?: ThemeMode.SYSTEM
        UserPrefs(
            themeMode = themeMode,
            currentStreak = prefs[Keys.CURRENT_STREAK] ?: 0,
            lastRevealIsoDate = prefs[Keys.LAST_REVEAL_DATE],
            lastFeaturedSurpriseId = prefs[Keys.LAST_FEATURED_ID],
            lastFeaturedIsoDate = prefs[Keys.LAST_FEATURED_DATE],
            totalDaysUnlocked = prefs[Keys.TOTAL_DAYS_UNLOCKED] ?: 0,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun recordDailyReveal(todayIsoDate: String, surpriseId: String) {
        context.dataStore.edit { prefs ->
            val previousDate = prefs[Keys.LAST_REVEAL_DATE]
            if (previousDate != todayIsoDate) {
                val yesterdayIso = previousDayIso(todayIsoDate)
                val currentStreak = prefs[Keys.CURRENT_STREAK] ?: 0
                val nextStreak = if (previousDate == yesterdayIso) currentStreak + 1 else 1
                prefs[Keys.CURRENT_STREAK] = nextStreak
                prefs[Keys.LAST_REVEAL_DATE] = todayIsoDate
                prefs[Keys.TOTAL_DAYS_UNLOCKED] = (prefs[Keys.TOTAL_DAYS_UNLOCKED] ?: 0) + 1
            }
            prefs[Keys.LAST_FEATURED_ID] = surpriseId
            prefs[Keys.LAST_FEATURED_DATE] = todayIsoDate
        }
    }

    suspend fun saveTodayFeaturedId(todayIsoDate: String, surpriseId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_FEATURED_ID] = surpriseId
            prefs[Keys.LAST_FEATURED_DATE] = todayIsoDate
        }
    }

    suspend fun current(): UserPrefs = prefsFlow.first()

    companion object {
        fun todayIsoDate(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return sdf.format(Calendar.getInstance().time)
        }

        private fun previousDayIso(isoDate: String): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsed = runCatching { sdf.parse(isoDate) }.getOrNull() ?: return ""
            val cal = Calendar.getInstance()
            cal.time = parsed
            cal.add(Calendar.DAY_OF_YEAR, -1)
            return sdf.format(cal.time)
        }
    }
}
