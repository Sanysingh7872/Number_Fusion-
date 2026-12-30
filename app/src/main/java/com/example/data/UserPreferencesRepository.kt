package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.engine.BoosterType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "number_fusion_prefs"
)

enum class AnimationIntensity(val displayName: String) {
    HIGH("High"),
    NORMAL("Normal"),
    REDUCED("Reduced")
}

data class UserPrefs(
    val onboardingDone: Boolean = false,
    val selectedThemeId: String = "classic_cream",
    val unlockedThemeIds: Set<String> = setOf("classic_cream", "ocean_blue"),
    val coins: Int = 250,
    val highestUnlockedLevel: Int = 1,
    val bestEndlessScore: Long = 0L,
    val bestZenScore: Long = 0L,
    val bestOverallScore: Long = 0L,
    val totalGamesPlayed: Long = 0L,
    val totalMerges: Long = 0L,
    val highestTileEver: Int = 0,
    val totalPlayTimeSeconds: Long = 0L,
    val dailyChallengesCompleted: Long = 0L,
    val dailyStreak: Int = 0,
    val lastDailyCompletedDate: String = "",
    val lastDailyRewardDate: String = "",
    val dailyRewardDay: Int = 0,
    val undoCount: Int = 5,
    val hammerCount: Int = 3,
    val shuffleCount: Int = 3,
    val freezeCount: Int = 2,
    val doubleScoreCount: Int = 2,
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val animationIntensity: AnimationIntensity = AnimationIntensity.HIGH,
    val lastActiveSlot: String = ""
) {
    fun countFor(type: BoosterType): Int = when (type) {
        BoosterType.UNDO -> undoCount
        BoosterType.HAMMER -> hammerCount
        BoosterType.SHUFFLE -> shuffleCount
        BoosterType.FREEZE -> freezeCount
        BoosterType.DOUBLE_SCORE -> doubleScoreCount
    }
}

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val SELECTED_THEME = stringPreferencesKey("selected_theme")
        val UNLOCKED_THEMES = stringSetPreferencesKey("unlocked_themes")
        val COINS = intPreferencesKey("coins")
        val HIGHEST_UNLOCKED_LEVEL = intPreferencesKey("highest_unlocked_level")
        val BEST_ENDLESS = longPreferencesKey("best_endless")
        val BEST_ZEN = longPreferencesKey("best_zen")
        val BEST_OVERALL = longPreferencesKey("best_overall")
        val TOTAL_GAMES = longPreferencesKey("total_games")
        val TOTAL_MERGES = longPreferencesKey("total_merges")
        val HIGHEST_TILE = intPreferencesKey("highest_tile")
        val TOTAL_PLAY_TIME = longPreferencesKey("total_play_time")
        val DAILY_COMPLETED_COUNT = longPreferencesKey("daily_completed_count")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val LAST_DAILY_COMPLETED = stringPreferencesKey("last_daily_completed")
        val LAST_DAILY_REWARD = stringPreferencesKey("last_daily_reward")
        val DAILY_REWARD_DAY = intPreferencesKey("daily_reward_day")
        val UNDO_COUNT = intPreferencesKey("undo_count")
        val HAMMER_COUNT = intPreferencesKey("hammer_count")
        val SHUFFLE_COUNT = intPreferencesKey("shuffle_count")
        val FREEZE_COUNT = intPreferencesKey("freeze_count")
        val DOUBLE_SCORE_COUNT = intPreferencesKey("double_score_count")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val ANIM_INTENSITY = stringPreferencesKey("anim_intensity")
        val LAST_ACTIVE_SLOT = stringPreferencesKey("last_active_slot")
    }

    val prefsFlow: Flow<UserPrefs> = context.userPrefsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { p ->
            val animRaw = p[Keys.ANIM_INTENSITY] ?: AnimationIntensity.HIGH.name
            val anim = runCatching { AnimationIntensity.valueOf(animRaw) }
                .getOrDefault(AnimationIntensity.HIGH)
            UserPrefs(
                onboardingDone = p[Keys.ONBOARDING_DONE] ?: false,
                selectedThemeId = p[Keys.SELECTED_THEME] ?: "classic_cream",
                unlockedThemeIds = p[Keys.UNLOCKED_THEMES] ?: setOf("classic_cream", "ocean_blue"),
                coins = p[Keys.COINS] ?: 250,
                highestUnlockedLevel = (p[Keys.HIGHEST_UNLOCKED_LEVEL] ?: 1).coerceIn(1, 100),
                bestEndlessScore = p[Keys.BEST_ENDLESS] ?: 0L,
                bestZenScore = p[Keys.BEST_ZEN] ?: 0L,
                bestOverallScore = p[Keys.BEST_OVERALL] ?: 0L,
                totalGamesPlayed = p[Keys.TOTAL_GAMES] ?: 0L,
                totalMerges = p[Keys.TOTAL_MERGES] ?: 0L,
                highestTileEver = p[Keys.HIGHEST_TILE] ?: 0,
                totalPlayTimeSeconds = p[Keys.TOTAL_PLAY_TIME] ?: 0L,
                dailyChallengesCompleted = p[Keys.DAILY_COMPLETED_COUNT] ?: 0L,
                dailyStreak = p[Keys.DAILY_STREAK] ?: 0,
                lastDailyCompletedDate = p[Keys.LAST_DAILY_COMPLETED] ?: "",
                lastDailyRewardDate = p[Keys.LAST_DAILY_REWARD] ?: "",
                dailyRewardDay = p[Keys.DAILY_REWARD_DAY] ?: 0,
                undoCount = p[Keys.UNDO_COUNT] ?: 5,
                hammerCount = p[Keys.HAMMER_COUNT] ?: 3,
                shuffleCount = p[Keys.SHUFFLE_COUNT] ?: 3,
                freezeCount = p[Keys.FREEZE_COUNT] ?: 2,
                doubleScoreCount = p[Keys.DOUBLE_SCORE_COUNT] ?: 2,
                musicEnabled = p[Keys.MUSIC_ENABLED] ?: true,
                sfxEnabled = p[Keys.SFX_ENABLED] ?: true,
                hapticsEnabled = p[Keys.HAPTICS_ENABLED] ?: true,
                animationIntensity = anim,
                lastActiveSlot = p[Keys.LAST_ACTIVE_SLOT] ?: ""
            )
        }

    suspend fun update(block: (UserPrefs) -> UserPrefs) {
        context.userPrefsDataStore.edit { p ->
            val current = UserPrefs(
                onboardingDone = p[Keys.ONBOARDING_DONE] ?: false,
                selectedThemeId = p[Keys.SELECTED_THEME] ?: "classic_cream",
                unlockedThemeIds = p[Keys.UNLOCKED_THEMES] ?: setOf("classic_cream", "ocean_blue"),
                coins = p[Keys.COINS] ?: 250,
                highestUnlockedLevel = (p[Keys.HIGHEST_UNLOCKED_LEVEL] ?: 1).coerceIn(1, 100),
                bestEndlessScore = p[Keys.BEST_ENDLESS] ?: 0L,
                bestZenScore = p[Keys.BEST_ZEN] ?: 0L,
                bestOverallScore = p[Keys.BEST_OVERALL] ?: 0L,
                totalGamesPlayed = p[Keys.TOTAL_GAMES] ?: 0L,
                totalMerges = p[Keys.TOTAL_MERGES] ?: 0L,
                highestTileEver = p[Keys.HIGHEST_TILE] ?: 0,
                totalPlayTimeSeconds = p[Keys.TOTAL_PLAY_TIME] ?: 0L,
                dailyChallengesCompleted = p[Keys.DAILY_COMPLETED_COUNT] ?: 0L,
                dailyStreak = p[Keys.DAILY_STREAK] ?: 0,
                lastDailyCompletedDate = p[Keys.LAST_DAILY_COMPLETED] ?: "",
                lastDailyRewardDate = p[Keys.LAST_DAILY_REWARD] ?: "",
                dailyRewardDay = p[Keys.DAILY_REWARD_DAY] ?: 0,
                undoCount = p[Keys.UNDO_COUNT] ?: 5,
                hammerCount = p[Keys.HAMMER_COUNT] ?: 3,
                shuffleCount = p[Keys.SHUFFLE_COUNT] ?: 3,
                freezeCount = p[Keys.FREEZE_COUNT] ?: 2,
                doubleScoreCount = p[Keys.DOUBLE_SCORE_COUNT] ?: 2,
                musicEnabled = p[Keys.MUSIC_ENABLED] ?: true,
                sfxEnabled = p[Keys.SFX_ENABLED] ?: true,
                hapticsEnabled = p[Keys.HAPTICS_ENABLED] ?: true,
                animationIntensity = runCatching {
                    AnimationIntensity.valueOf(p[Keys.ANIM_INTENSITY] ?: AnimationIntensity.HIGH.name)
                }.getOrDefault(AnimationIntensity.HIGH),
                lastActiveSlot = p[Keys.LAST_ACTIVE_SLOT] ?: ""
            )
            val next = block(current)
            p[Keys.ONBOARDING_DONE] = next.onboardingDone
            p[Keys.SELECTED_THEME] = next.selectedThemeId
            p[Keys.UNLOCKED_THEMES] = next.unlockedThemeIds
            p[Keys.COINS] = next.coins.coerceAtLeast(0)
            p[Keys.HIGHEST_UNLOCKED_LEVEL] = next.highestUnlockedLevel.coerceIn(1, 100)
            p[Keys.BEST_ENDLESS] = next.bestEndlessScore
            p[Keys.BEST_ZEN] = next.bestZenScore
            p[Keys.BEST_OVERALL] = next.bestOverallScore
            p[Keys.TOTAL_GAMES] = next.totalGamesPlayed
            p[Keys.TOTAL_MERGES] = next.totalMerges
            p[Keys.HIGHEST_TILE] = next.highestTileEver
            p[Keys.TOTAL_PLAY_TIME] = next.totalPlayTimeSeconds
            p[Keys.DAILY_COMPLETED_COUNT] = next.dailyChallengesCompleted
            p[Keys.DAILY_STREAK] = next.dailyStreak
            p[Keys.LAST_DAILY_COMPLETED] = next.lastDailyCompletedDate
            p[Keys.LAST_DAILY_REWARD] = next.lastDailyRewardDate
            p[Keys.DAILY_REWARD_DAY] = next.dailyRewardDay
            p[Keys.UNDO_COUNT] = next.undoCount.coerceAtLeast(0)
            p[Keys.HAMMER_COUNT] = next.hammerCount.coerceAtLeast(0)
            p[Keys.SHUFFLE_COUNT] = next.shuffleCount.coerceAtLeast(0)
            p[Keys.FREEZE_COUNT] = next.freezeCount.coerceAtLeast(0)
            p[Keys.DOUBLE_SCORE_COUNT] = next.doubleScoreCount.coerceAtLeast(0)
            p[Keys.MUSIC_ENABLED] = next.musicEnabled
            p[Keys.SFX_ENABLED] = next.sfxEnabled
            p[Keys.HAPTICS_ENABLED] = next.hapticsEnabled
            p[Keys.ANIM_INTENSITY] = next.animationIntensity.name
            p[Keys.LAST_ACTIVE_SLOT] = next.lastActiveSlot
        }
    }

    suspend fun resetProgressKeepSettings() {
        update { cur ->
            UserPrefs(
                onboardingDone = true,
                selectedThemeId = cur.selectedThemeId,
                unlockedThemeIds = setOf("classic_cream", "ocean_blue"),
                musicEnabled = cur.musicEnabled,
                sfxEnabled = cur.sfxEnabled,
                hapticsEnabled = cur.hapticsEnabled,
                animationIntensity = cur.animationIntensity
            )
        }
    }
}
