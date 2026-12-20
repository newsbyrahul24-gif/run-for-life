package com.example.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Retained utility pacer for unit-test compatibility. Between-level automatic ads are now
 * handled by [InterstitialAdManager] so rewarded ads remain strictly opt-in.
 */
class RewardedAdPacer(val intervalLevels: Int = LEVELS_PER_AD) {
    var clearedSinceLastAd: Int = 0
        private set

    fun recordStageCleared() {
        clearedSinceLastAd++
    }

    fun isAdDue(): Boolean = clearedSinceLastAd >= intervalLevels

    fun consumeAdDue() {
        clearedSinceLastAd = 0
    }

    companion object {
        const val LEVELS_PER_AD = 2
    }
}

class RewardedAdManager(context: Context) {

    private val appContext = context.applicationContext
    private var rewardedAd: RewardedAd? = null
    private var isShowing = false
    private var released = false

    private val _isAdReady = MutableStateFlow(false)
    val isAdReady: StateFlow<Boolean> = _isAdReady.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun initializeAndPreload() {
        released = false
        AdMobSdkState.ensureInitialized(appContext) {
            if (!released) {
                loadAd()
            }
        }
    }

    fun loadAd() {
        if (released || !AdMobSdkState.isInitialized.value) return
        if (rewardedAd != null || _isLoading.value || isShowing) return

        _isLoading.value = true
        try {
            val request = AdRequest.Builder().build()
            RewardedAd.load(
                appContext,
                REWARDED_AD_UNIT_ID,
                request,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        if (released) {
                            ad.fullScreenContentCallback = null
                            _isLoading.value = false
                            _isAdReady.value = false
                            return
                        }
                        rewardedAd = ad
                        _isLoading.value = false
                        _isAdReady.value = true
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.d(TAG, "RewardedAd failed to load: ${error.message}")
                        rewardedAd = null
                        _isLoading.value = false
                        _isAdReady.value = false
                    }
                }
            )
        } catch (e: Throwable) {
            Log.w(TAG, "RewardedAd.load error: ${e.message}")
            _isLoading.value = false
            _isAdReady.value = false
        }
    }

    /**
     * Shows an opt-in rewarded ad and invokes [onRewardEarned] **only once** after the
     * Google Mobile Ads SDK confirms the user earned the reward. Skipping or failing the ad
     * never triggers [onRewardEarned].
     */
    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onNotReady: (String) -> Unit,
        onClosedWithoutReward: (String) -> Unit = {}
    ) {
        if (released || isShowing) return
        if (activity.isFinishing || activity.isDestroyed) {
            onNotReady("Unable to open ad right now.")
            return
        }

        val ad = rewardedAd
        if (ad == null) {
            loadAd()
            onNotReady("Loading rewarded ad, please try again in a moment!")
            return
        }

        rewardedAd = null
        _isAdReady.value = false
        isShowing = true

        var rewardConfirmed = false
        var rewardGranted = false

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                isShowing = true
            }

            override fun onAdDismissedFullScreenContent() {
                isShowing = false
                ad.fullScreenContentCallback = null
                if (!released) loadAd()
                if (!rewardConfirmed) {
                    onClosedWithoutReward("Ad closed before finishing — no reward granted.")
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(TAG, "RewardedAd failed to show: ${adError.message}")
                isShowing = false
                ad.fullScreenContentCallback = null
                if (!released) loadAd()
                if (!rewardConfirmed) {
                    onClosedWithoutReward("Unable to show ad right now. Please try again.")
                }
            }
        }

        try {
            ad.show(activity) {
                rewardConfirmed = true
                if (!rewardGranted) {
                    rewardGranted = true
                    onRewardEarned()
                }
            }
        } catch (e: Throwable) {
            Log.w(TAG, "RewardedAd.show error: ${e.message}")
            isShowing = false
            ad.fullScreenContentCallback = null
            if (!released) loadAd()
            if (!rewardConfirmed) {
                onClosedWithoutReward("Unable to show ad right now. Please try again.")
            }
        }
    }

    fun release() {
        released = true
        rewardedAd?.fullScreenContentCallback = null
        rewardedAd = null
        isShowing = false
        _isLoading.value = false
        _isAdReady.value = false
    }

    companion object {
        val REWARDED_AD_UNIT_ID: String = AdMobConfig.REWARDED_AD_UNIT_ID
        private const val TAG = "RewardedAdManager"
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
