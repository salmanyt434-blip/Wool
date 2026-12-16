package com.example.monetization

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.R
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

data class AdMobStatus(
    val isInitialized: Boolean = false,
    val isInterstitialReady: Boolean = false,
    val isRewardedReady: Boolean = false,
    val lastAdStatusMessage: String = "Initializing AdMob SDK…",
)

class AdMobManager(context: Context) {
    private val appContext = context.applicationContext
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var lastInterstitialShownMs: Long = 0L

    private val _status = MutableStateFlow(AdMobStatus())
    val status: StateFlow<AdMobStatus> = _status.asStateFlow()

    fun initialize() {
        MobileAds.initialize(appContext) {
            _status.value = _status.value.copy(
                isInitialized = true,
                lastAdStatusMessage = "AdMob SDK Ready (Interstitial & Rewarded)",
            )
            loadInterstitial()
            loadRewarded()
        }
    }

    fun loadInterstitial() {
        val unitId = appContext.getString(R.string.admob_interstitial_unit_id)
        InterstitialAd.load(
            appContext,
            unitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    _status.value = _status.value.copy(isInterstitialReady = true)
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(TAG, "Interstitial failed to load: ${error.message}")
                    interstitialAd = null
                    _status.value = _status.value.copy(isInterstitialReady = false)
                }
            },
        )
    }

    fun loadRewarded() {
        val unitId = appContext.getString(R.string.admob_rewarded_unit_id)
        RewardedAd.load(
            appContext,
            unitId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    _status.value = _status.value.copy(
                        isRewardedReady = true,
                        lastAdStatusMessage = "Rewarded Video Ready",
                    )
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(TAG, "Rewarded ad failed to load: ${error.message}")
                    rewardedAd = null
                    _status.value = _status.value.copy(
                        isRewardedReady = false,
                        lastAdStatusMessage = "Ad load offline/pending (${error.code})",
                    )
                }
            },
        )
    }

    fun showInterstitialIfReady(
        activity: Activity?,
        adFreeUnlocked: Boolean,
        onComplete: () -> Unit,
    ) {
        if (adFreeUnlocked || activity == null) {
            onComplete()
            return
        }
        val now = System.currentTimeMillis()
        val ad = interstitialAd
        if (ad == null || now - lastInterstitialShownMs < INTERSTITIAL_COOLDOWN_MS) {
            if (ad == null) loadInterstitial()
            onComplete()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                _status.value = _status.value.copy(isInterstitialReady = false)
                loadInterstitial()
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                _status.value = _status.value.copy(isInterstitialReady = false)
                loadInterstitial()
                onComplete()
            }
        }
        lastInterstitialShownMs = now
        ad.show(activity)
    }

    fun showRewardedAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onUnavailable: (String) -> Unit,
    ) {
        if (activity == null) {
            onUnavailable("Activity unavailable for ad display.")
            return
        }
        val ad = rewardedAd
        if (ad == null) {
            loadRewarded()
            onUnavailable("Rewarded ad is loading. Check internet connection and try again.")
            return
        }
        var rewardGranted = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _status.value = _status.value.copy(isRewardedReady = false)
                loadRewarded()
                if (!rewardGranted) {
                    onUnavailable("Watch the full video to claim your reward.")
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                rewardedAd = null
                _status.value = _status.value.copy(isRewardedReady = false)
                loadRewarded()
                onUnavailable("Unable to display ad: ${adError.message}")
            }
        }
        ad.show(activity) {
            rewardGranted = true
            onRewardEarned()
        }
    }

    companion object {
        private const val TAG = "AdMobManager"
        private const val INTERSTITIAL_COOLDOWN_MS = 45_000L
    }
}
