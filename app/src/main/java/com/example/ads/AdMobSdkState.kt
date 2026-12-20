package com.example.ads

import android.content.Context
import android.util.Log
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AdMobSdkState {
    private const val TAG = "AdMobSdkState"
    private val lock = Any()
    private val pendingCallbacks = mutableListOf<() -> Unit>()

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private var initStarted = false

    fun ensureInitialized(context: Context, onReady: () -> Unit = {}) {
        val shouldStart = synchronized(lock) {
            if (_isInitialized.value) {
                false
            } else {
                pendingCallbacks.add(onReady)
                if (initStarted) {
                    false
                } else {
                    initStarted = true
                    true
                }
            }
        }

        if (_isInitialized.value) {
            onReady()
            return
        }
        if (!shouldStart) return

        try {
            MobileAds.initialize(context.applicationContext) {
                val callbacksToRun = synchronized(lock) {
                    _isInitialized.value = true
                    val copy = pendingCallbacks.toList()
                    pendingCallbacks.clear()
                    copy
                }
                callbacksToRun.forEach { it() }
            }
        } catch (e: Throwable) {
            Log.w(TAG, "MobileAds initialize failed: ${e.message}")
            synchronized(lock) {
                initStarted = false
                pendingCallbacks.clear()
            }
        }
    }
}
