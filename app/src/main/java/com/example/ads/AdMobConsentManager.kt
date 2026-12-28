package com.example.ads

import android.app.Activity
import android.util.Log
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Wraps Google's User Messaging Platform (UMP) SDK to gather EEA/UK/privacy consent
 * before initializing and loading AdMob ads. Gracefully falls back when offline or
 * in environments where the consent form is not required.
 */
object AdMobConsentManager {
    private const val TAG = "AdMobConsentManager"
    private val consentFinishedOnce = AtomicBoolean(false)

    private val _privacyOptionsRequired = MutableStateFlow(false)
    val privacyOptionsRequired: StateFlow<Boolean> = _privacyOptionsRequired.asStateFlow()

    fun gatherConsent(
        activity: Activity,
        onComplete: (canRequestAds: Boolean) -> Unit
    ) {
        try {
            val consentInfo = UserMessagingPlatform.getConsentInformation(activity)
            val params = ConsentRequestParameters.Builder()
                .setTagForUnderAgeOfConsent(false)
                .build()

            consentInfo.requestConsentInfoUpdate(
                activity,
                params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { loadAndShowError ->
                        if (loadAndShowError != null) {
                            Log.w(TAG, "UMP form error: ${loadAndShowError.message}")
                        }
                        updatePrivacyOptionsFlag(consentInfo)
                        if (consentFinishedOnce.compareAndSet(false, true)) {
                            onComplete(consentInfo.canRequestAds())
                        }
                    }
                },
                { requestConsentError ->
                    Log.w(TAG, "UMP request failed: ${requestConsentError.message}")
                    updatePrivacyOptionsFlag(consentInfo)
                    if (consentFinishedOnce.compareAndSet(false, true)) {
                        onComplete(true)
                    }
                }
            )

            // If consent was already obtained in a previous session, allow ads immediately.
            if (consentInfo.canRequestAds() && consentFinishedOnce.compareAndSet(false, true)) {
                updatePrivacyOptionsFlag(consentInfo)
                onComplete(true)
            }
        } catch (e: Throwable) {
            Log.w(TAG, "UMP unavailable: ${e.message}")
            if (consentFinishedOnce.compareAndSet(false, true)) {
                onComplete(true)
            }
        }
    }

    fun showPrivacyOptionsForm(
        activity: Activity,
        onDismissed: (errorMessage: String?) -> Unit = {}
    ) {
        try {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
                val consentInfo = UserMessagingPlatform.getConsentInformation(activity)
                updatePrivacyOptionsFlag(consentInfo)
                onDismissed(formError?.message)
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Unable to show privacy options form: ${e.message}")
            onDismissed(e.message)
        }
    }

    private fun updatePrivacyOptionsFlag(consentInfo: ConsentInformation) {
        _privacyOptionsRequired.value =
            consentInfo.privacyOptionsRequirementStatus ==
                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
    }
}
