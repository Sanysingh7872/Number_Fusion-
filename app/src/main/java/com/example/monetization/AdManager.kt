package com.example.monetization

/**
 * Clean monetization boundary separating ad logic from gameplay.
 *
 * Development build uses [UnconfiguredAdManager] so the game never shows fake ads
 * or pretends an advertisement was watched. To integrate Google AdMob in Stage 7:
 * 1. Add com.google.android.gms:play-services-ads dependency.
 * 2. Supply official test/production Ad Unit IDs via build config / Secrets.
 * 3. Integrate UMP consent flow prior to initializing MobileAds.
 * 4. Implement [AdManager] with RewardedAd & InterstitialAd loaders.
 */
object AdConfig {
    const val INTERSTITIAL_MIN_LEVEL_COMPLETIONS = 4
    // Official Google AdMob test ID placeholders (unused until AdMob SDK is added in Stage 7)
    const val TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    const val TEST_INTERSTITIAL_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val TEST_REWARDED_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
}

enum class RewardPlacement {
    REVIVE,
    BONUS_BOOSTER,
    DOUBLE_LEVEL_REWARD
}

sealed class AdResult {
    data object RewardEarned : AdResult()
    data object Dismissed : AdResult()
    data class Unavailable(val reason: String) : AdResult()
}

interface AdManager {
    val isSdkIntegrated: Boolean
    fun isRewardedReady(placement: RewardPlacement): Boolean
    fun showRewarded(placement: RewardPlacement, onResult: (AdResult) -> Unit)
    fun maybeShowInterstitialAfterLevel(completedCountSinceLastAd: Int, onDone: () -> Unit)
}

class UnconfiguredAdManager : AdManager {
    override val isSdkIntegrated: Boolean = false

    override fun isRewardedReady(placement: RewardPlacement): Boolean = false

    override fun showRewarded(placement: RewardPlacement, onResult: (AdResult) -> Unit) {
        onResult(
            AdResult.Unavailable(
                "Rewarded ads are not configured in this offline build. Earn coins by playing levels and Daily Challenges!"
            )
        )
    }

    override fun maybeShowInterstitialAfterLevel(completedCountSinceLastAd: Int, onDone: () -> Unit) {
        onDone()
    }
}
