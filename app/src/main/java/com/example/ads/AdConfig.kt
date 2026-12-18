package com.example.ads

/**
 * Centralized Google AdMob configuration.
 * Currently configured with Official Google AdMob Test Ad Unit IDs.
 * Replace these values with your production AdMob IDs from the AdMob Console before store release.
 */
object AdConfig {
    const val ADMOB_APP_ID = "ca-app-pub-3940256099942544~3347511713"

    // Rewarded Video placements
    const val REWARDED_REVIVE_AD_UNIT_ID = "ca-app-pub-9868489587964333/1041014573"
    const val REWARDED_DOUBLE_REWARD_AD_UNIT_ID = "ca-app-pub-9868489587964333/1041014573"
    const val REWARDED_SHOP_COINS_AD_UNIT_ID = "ca-app-pub-9868489587964333/1041014573"

    // Interstitial placement (shown occasionally between completed levels)
    const val INTERSTITIAL_LEVEL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

    // Interstitial frequency caps
    const val INTERSTITIAL_MIN_LEVELS_BETWEEN = 3
    const val INTERSTITIAL_COOLDOWN_MS = 90_000L
}
