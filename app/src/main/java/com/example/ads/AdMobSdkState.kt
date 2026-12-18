package com.example.ads

import android.content.Context
import android.util.Log
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AdMobSdkState {
    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    @Volatile
    private var initStarted = false

    fun ensureInitialized(context: Context, onReady: () -> Unit = {}) {
        if (_isInitialized.value) {
            onReady()
            return
        }
        if (initStarted) return
        initStarted = true
        try {
            MobileAds.initialize(context.applicationContext) {
                _isInitialized.value = true
                onReady()
            }
        } catch (e: Throwable) {
            Log.w("AdMobSdkState", "MobileAds initialize failed: ${e.message}")
            initStarted = false
        }
    }
}
