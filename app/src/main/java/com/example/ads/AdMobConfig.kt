package com.example.ads

import com.example.BuildConfig

/**
 * Centralized Google AdMob configuration resolved per Gradle build type:
 * - `debug` builds use Google official test ad IDs.
 * - `release` builds use the production AdMob IDs configured in `app/build.gradle.kts`.
 */
object AdMobConfig {
    val BANNER_AD_UNIT_ID: String = BuildConfig.ADMOB_BANNER_AD_UNIT_ID
    val INTERSTITIAL_AD_UNIT_ID: String = BuildConfig.ADMOB_INTERSTITIAL_AD_UNIT_ID
    val REWARDED_AD_UNIT_ID: String = BuildConfig.ADMOB_REWARDED_AD_UNIT_ID
    val isUsingTestIds: Boolean = BuildConfig.DEBUG

    // Google official test IDs kept as reference constants for unit tests and diagnostics.
    const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"
    const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val TEST_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
}
