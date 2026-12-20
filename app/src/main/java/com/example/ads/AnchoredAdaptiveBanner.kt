package com.example.ads

import android.util.Log
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.HudNavyBg
import com.example.ui.theme.HudNavyBorder
import com.example.ui.theme.SandyPlatform
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

val ANCHORED_ADAPTIVE_BANNER_AD_UNIT_ID: String = AdMobConfig.BANNER_AD_UNIT_ID
private const val BANNER_TAG = "AnchoredAdaptiveBanner"

@Composable
fun AnchoredAdaptiveBannerAd(
    modifier: Modifier = Modifier,
    adUnitId: String = ANCHORED_ADAPTIVE_BANNER_AD_UNIT_ID
) {
    val isInspection = LocalInspectionMode.current
    if (isInspection) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(HudNavyBg.copy(alpha = 0.7f))
                .border(1.dp, HudNavyBorder, RoundedCornerShape(6.dp))
                .testTag("anchored_adaptive_banner"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "ANCHORED ADAPTIVE BANNER",
                style = MaterialTheme.typography.labelSmall,
                color = SandyPlatform
            )
        }
        return
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isSdkInitialized by AdMobSdkState.isInitialized.collectAsStateWithLifecycle()

    LaunchedEffect(context) {
        AdMobSdkState.ensureInitialized(context)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .testTag("anchored_adaptive_banner"),
        contentAlignment = Alignment.Center
    ) {
        val adWidthDp = maxWidth.value.toInt().coerceIn(320, 640)
        val adView = remember(context, adUnitId, adWidthDp, isSdkInitialized) {
            if (!isSdkInitialized) return@remember null
            try {
                val adSize = AdSize.getLargeAnchoredAdaptiveBannerAdSize(context, adWidthDp)
                AdView(context).apply {
                    this.adUnitId = adUnitId
                    setAdSize(adSize)
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    adListener = object : AdListener() {
                        override fun onAdFailedToLoad(error: LoadAdError) {
                            Log.d(BANNER_TAG, "Banner failed to load: ${error.message}")
                        }
                    }
                    loadAd(AdRequest.Builder().build())
                }
            } catch (e: Throwable) {
                Log.w(BANNER_TAG, "Unable to create AdView: ${e.message}")
                null
            }
        }

        if (adView != null) {
            DisposableEffect(lifecycleOwner, adView) {
                var destroyed = false
                fun safeDestroy() {
                    if (!destroyed) {
                        destroyed = true
                        try {
                            adView.destroy()
                        } catch (e: Throwable) {
                            Log.w(BANNER_TAG, "AdView destroy error: ${e.message}")
                        }
                    }
                }

                val observer = LifecycleEventObserver { _, event ->
                    if (destroyed) return@LifecycleEventObserver
                    try {
                        when (event) {
                            Lifecycle.Event.ON_RESUME -> adView.resume()
                            Lifecycle.Event.ON_PAUSE -> adView.pause()
                            Lifecycle.Event.ON_DESTROY -> safeDestroy()
                            else -> Unit
                        }
                    } catch (e: Throwable) {
                        Log.w(BANNER_TAG, "AdView lifecycle error: ${e.message}")
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    safeDestroy()
                }
            }

            AndroidView(
                factory = { adView },
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .wrapContentSize()
            )
        }
    }
}
