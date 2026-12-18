package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "BikeRaceAdManager"

class AdManager(private val appContext: Context) {

    private var rewardedAd: RewardedAd? = null
    private var interstitialAd: InterstitialAd? = null
    private var isLoadingRewarded = false
    private var isLoadingInterstitial = false

    private var completedLevelsSinceInterstitial = 0
    private var lastInterstitialShownAtMs = 0L

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    fun initialize() {
        try {
            MobileAds.initialize(appContext) {
                preloadRewarded(AdConfig.REWARDED_REVIVE_AD_UNIT_ID)
                preloadInterstitial()
            }
        } catch (e: Exception) {
            Log.w(TAG, "AdMob init skipped or failed (offline mode continues): ${e.message}")
        }
    }

    fun preloadRewarded(adUnitId: String = AdConfig.REWARDED_REVIVE_AD_UNIT_ID) {
        if (rewardedAd != null || isLoadingRewarded) return
        isLoadingRewarded = true
        try {
            val request = AdRequest.Builder().build()
            RewardedAd.load(
                appContext,
                adUnitId,
                request,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        isLoadingRewarded = false
                        rewardedAd = ad
                        _isRewardedReady.value = true
                        Log.d(TAG, "Rewarded ad loaded.")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingRewarded = false
                        rewardedAd = null
                        _isRewardedReady.value = false
                        Log.w(TAG, "Rewarded ad unavailable: ${error.message}")
                    }
                }
            )
        } catch (e: Exception) {
            isLoadingRewarded = false
            _isRewardedReady.value = false
        }
    }

    fun preloadInterstitial() {
        if (interstitialAd != null || isLoadingInterstitial) return
        isLoadingInterstitial = true
        try {
            val request = AdRequest.Builder().build()
            InterstitialAd.load(
                appContext,
                AdConfig.INTERSTITIAL_LEVEL_AD_UNIT_ID,
                request,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        isLoadingInterstitial = false
                        interstitialAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingInterstitial = false
                        interstitialAd = null
                        Log.w(TAG, "Interstitial ad unavailable: ${error.message}")
                    }
                }
            )
        } catch (e: Exception) {
            isLoadingInterstitial = false
        }
    }

    /**
     * Shows a real Google AdMob Rewarded Video.
     * ONLY invokes [onRewardEarned] inside AdMob's OnUserEarnedRewardListener callback.
     */
    fun showRewardedAd(
        activity: Activity?,
        adUnitId: String = AdConfig.REWARDED_REVIVE_AD_UNIT_ID,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit,
        onDismissedWithoutReward: () -> Unit = {}
    ) {
        val currentAd = rewardedAd
        if (activity == null || currentAd == null) {
            preloadRewarded(adUnitId)
            onUnavailable()
            return
        }

        var earned = false
        rewardedAd = null
        _isRewardedReady.value = false

        currentAd.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                preloadRewarded(adUnitId)
                if (earned) {
                    onRewardEarned()
                } else {
                    onDismissedWithoutReward()
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(TAG, "Rewarded ad failed to show: ${adError.message}")
                preloadRewarded(adUnitId)
                onUnavailable()
            }
        }

        currentAd.show(activity) { _ ->
            earned = true
        }
    }

    /**
     * Shows an occasional Interstitial Ad between completed levels, subject to level count
     * and cooldown caps. Never interrupts active racing.
     */
    fun maybeShowInterstitialAfterLevel(activity: Activity?, onDone: () -> Unit) {
        completedLevelsSinceInterstitial++
        val now = System.currentTimeMillis()
        val elapsedSinceLast = now - lastInterstitialShownAtMs
        val readyByCap = completedLevelsSinceInterstitial >= AdConfig.INTERSTITIAL_MIN_LEVELS_BETWEEN &&
            elapsedSinceLast >= AdConfig.INTERSTITIAL_COOLDOWN_MS

        val ad = interstitialAd
        if (!readyByCap || activity == null || ad == null) {
            if (ad == null) preloadInterstitial()
            onDone()
            return
        }

        interstitialAd = null
        completedLevelsSinceInterstitial = 0
        lastInterstitialShownAtMs = now

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                preloadInterstitial()
                onDone()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                preloadInterstitial()
                onDone()
            }
        }
        ad.show(activity)
    }
}
