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
 * Tracks cleared stages and signals a rewarded ad break after every [intervalLevels] cleared stages.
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
    private var initialized = false
    private val pacer = RewardedAdPacer(RewardedAdPacer.LEVELS_PER_AD)

    private val _isAdReady = MutableStateFlow(false)
    val isAdReady: StateFlow<Boolean> = _isAdReady.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun initializeAndPreload() {
        if (!initialized) {
            initialized = true
            AdMobSdkState.ensureInitialized(appContext) {
                loadAd()
            }
        } else if (AdMobSdkState.isInitialized.value && rewardedAd == null && !_isLoading.value) {
            loadAd()
        }
    }

    fun loadAd() {
        if (rewardedAd != null || _isLoading.value) return
        _isLoading.value = true
        try {
            val request = AdRequest.Builder().build()
            RewardedAd.load(
                appContext,
                REWARDED_AD_UNIT_ID,
                request,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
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

    fun recordStageCleared() {
        pacer.recordStageCleared()
        if (rewardedAd == null && !_isLoading.value) {
            loadAd()
        }
    }

    fun isBetweenLevelsAdDue(): Boolean = pacer.isAdDue()

    fun consumeBetweenLevelsAdDue() {
        pacer.consumeAdDue()
    }

    fun showBetweenLevelsRewardedAd(
        activity: Activity,
        onContinue: (earnedReward: Boolean) -> Unit
    ) {
        pacer.consumeAdDue()
        val ad = rewardedAd
        if (ad == null) {
            loadAd()
            onContinue(false)
            return
        }

        rewardedAd = null
        _isAdReady.value = false
        var rewardEarned = false
        var continued = false

        fun finishOnce() {
            if (!continued) {
                continued = true
                onContinue(rewardEarned)
            }
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                loadAd()
                finishOnce()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(TAG, "Between-level RewardedAd failed to show: ${adError.message}")
                loadAd()
                finishOnce()
            }
        }

        try {
            ad.show(activity) {
                rewardEarned = true
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Between-level RewardedAd show error: ${e.message}")
            loadAd()
            finishOnce()
        }
    }

    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onNotReady: (String) -> Unit
    ) {
        val ad = rewardedAd
        if (ad == null) {
            loadAd()
            onNotReady("Loading rewarded ad, please try again in a moment!")
            return
        }

        rewardedAd = null
        _isAdReady.value = false

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                loadAd()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(TAG, "RewardedAd failed to show: ${adError.message}")
                loadAd()
            }
        }

        ad.show(activity) {
            onRewardEarned()
        }
    }

    companion object {
        const val REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
        private const val TAG = "RewardedAdManager"
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
