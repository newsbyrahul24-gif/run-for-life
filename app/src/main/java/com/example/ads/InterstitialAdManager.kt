package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Enforces interstitial frequency limits using both:
 * 1) Completed level count ([levelsBetweenAds]), and
 * 2) Minimum cooldown elapsed since the previous interstitial ([minCooldownMs]).
 */
class InterstitialAdPacer(
    val levelsBetweenAds: Int = DEFAULT_LEVELS_BETWEEN_ADS,
    val minCooldownMs: Long = DEFAULT_MIN_COOLDOWN_MS,
    private val nowMs: () -> Long = { System.currentTimeMillis() }
) {
    var completedSinceLastAd: Int = 0
        private set

    var lastShownAtMs: Long = 0L
        private set

    fun recordLevelCompleted() {
        completedSinceLastAd++
    }

    fun canShowAd(): Boolean {
        if (completedSinceLastAd < levelsBetweenAds) return false
        if (lastShownAtMs == 0L) return true
        return (nowMs() - lastShownAtMs) >= minCooldownMs
    }

    fun markAdShown() {
        completedSinceLastAd = 0
        lastShownAtMs = nowMs()
    }

    companion object {
        const val DEFAULT_LEVELS_BETWEEN_ADS = 2
        const val DEFAULT_MIN_COOLDOWN_MS = 60_000L
    }
}

class InterstitialAdManager(context: Context) {

    private val appContext = context.applicationContext
    private var interstitialAd: InterstitialAd? = null
    private var isShowing = false
    private var released = false
    private val pacer = InterstitialAdPacer()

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
        if (interstitialAd != null || _isLoading.value || isShowing) return

        _isLoading.value = true
        try {
            val request = AdRequest.Builder().build()
            InterstitialAd.load(
                appContext,
                INTERSTITIAL_AD_UNIT_ID,
                request,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        if (released) {
                            ad.fullScreenContentCallback = null
                            _isLoading.value = false
                            _isAdReady.value = false
                            return
                        }
                        interstitialAd = ad
                        _isLoading.value = false
                        _isAdReady.value = true
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.d(TAG, "InterstitialAd failed to load: ${error.message}")
                        interstitialAd = null
                        _isLoading.value = false
                        _isAdReady.value = false
                    }
                }
            )
        } catch (e: Throwable) {
            Log.w(TAG, "InterstitialAd.load error: ${e.message}")
            _isLoading.value = false
            _isAdReady.value = false
        }
    }

    fun recordLevelCompleted() {
        pacer.recordLevelCompleted()
        if (interstitialAd == null && !_isLoading.value && !isShowing) {
            loadAd()
        }
    }

    fun isEligibleToShow(): Boolean =
        !released && !isShowing && pacer.canShowAd() && interstitialAd != null

    /**
     * Shows an interstitial at a natural transition (after completing a level) only when
     * the frequency limit and cooldown are satisfied. Always invokes [onFinished] exactly once.
     */
    fun showIfEligible(
        activity: Activity,
        onFinished: () -> Unit
    ) {
        var finished = false
        fun finishOnce() {
            if (!finished) {
                finished = true
                onFinished()
            }
        }

        val ad = interstitialAd
        if (released || isShowing || !pacer.canShowAd() || ad == null ||
            activity.isFinishing || activity.isDestroyed
        ) {
            if (ad == null) {
                loadAd()
            }
            finishOnce()
            return
        }

        interstitialAd = null
        _isAdReady.value = false
        isShowing = true
        pacer.markAdShown()

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                isShowing = true
            }

            override fun onAdDismissedFullScreenContent() {
                isShowing = false
                ad.fullScreenContentCallback = null
                if (!released) loadAd()
                finishOnce()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(TAG, "InterstitialAd failed to show: ${adError.message}")
                isShowing = false
                ad.fullScreenContentCallback = null
                if (!released) loadAd()
                finishOnce()
            }
        }

        try {
            ad.show(activity)
        } catch (e: Throwable) {
            Log.w(TAG, "InterstitialAd.show error: ${e.message}")
            isShowing = false
            ad.fullScreenContentCallback = null
            if (!released) loadAd()
            finishOnce()
        }
    }

    fun release() {
        released = true
        interstitialAd?.fullScreenContentCallback = null
        interstitialAd = null
        isShowing = false
        _isLoading.value = false
        _isAdReady.value = false
    }

    companion object {
        val INTERSTITIAL_AD_UNIT_ID: String = AdMobConfig.INTERSTITIAL_AD_UNIT_ID
        private const val TAG = "InterstitialAdManager"
    }
}
