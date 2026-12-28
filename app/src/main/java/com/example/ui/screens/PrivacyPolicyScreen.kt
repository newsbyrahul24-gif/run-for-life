package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdsClick
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CartoonCard
import com.example.ui.components.CartoonIconButton
import com.example.ui.components.CartoonOutlinedText
import com.example.ui.components.CartoonPalette
import com.example.ui.components.CartoonPill
import com.example.ui.components.CartoonWorldBackdrop
import com.example.ui.theme.CartoonBodyFamily
import com.example.ui.theme.CartoonDisplayFamily

private data class PolicySection(
    val title: String,
    val body: String,
    val icon: ImageVector,
    val topColor: Color,
    val bottomColor: Color,
    val lipColor: Color
)

private val PolicySections = listOf(
    PolicySection(
        title = "1. OVERVIEW",
        body = "Last Run For Life is an offline-capable 2D platformer game. We respect your privacy and do not require account registration, sign-in, or personal profile submission to play.",
        icon = Icons.Filled.PrivacyTip,
        topColor = CartoonPalette.GoldTop,
        bottomColor = CartoonPalette.GoldBottom,
        lipColor = CartoonPalette.GoldLip
    ),
    PolicySection(
        title = "2. DATA STORED ON YOUR DEVICE",
        body = "Your level progress (Levels 1–100), clear times, death counts, sound effects toggle, and chosen display nickname are stored strictly locally on your device using Android Room database storage. None of this gameplay data is uploaded to any external game server.",
        icon = Icons.Filled.Storage,
        topColor = CartoonPalette.BlueTop,
        bottomColor = CartoonPalette.BlueBottom,
        lipColor = CartoonPalette.BlueLip
    ),
    PolicySection(
        title = "3. ADVERTISING (GOOGLE ADMOB)",
        body = "This app integrates the Google Mobile Ads SDK (AdMob) to display Anchored Adaptive Banner ads, capped Interstitial ads between completed levels, and optional opt-in Rewarded Video ads. Google AdMob may automatically collect device advertising identifiers (such as the Android Advertising ID), IP-derived approximate region, and ad performance diagnostics to serve and measure ads. You can reset or opt out of personalized ads anytime in your Android device settings under Settings > Google > Ads.",
        icon = Icons.Filled.AdsClick,
        topColor = CartoonPalette.GoldTop,
        bottomColor = CartoonPalette.GoldBottom,
        lipColor = CartoonPalette.GoldLip
    ),
    PolicySection(
        title = "4. PERMISSIONS USED",
        body = "Last Run For Life requests only standard network permissions (INTERNET and ACCESS_NETWORK_STATE) and the Advertising ID permission required by Google Mobile Ads. The app does not access your camera, microphone, contacts, photos, files, or precise GPS location.",
        icon = Icons.Filled.Security,
        topColor = CartoonPalette.GreenTop,
        bottomColor = CartoonPalette.GreenBottom,
        lipColor = CartoonPalette.GreenLip
    ),
    PolicySection(
        title = "5. CHILDREN'S PRIVACY",
        body = "We do not knowingly collect personally identifiable information from children under 13 (or the minimum age required in your region). If you believe personal data was inadvertently shared through third-party ad services, please contact the developer via the Google Play Store listing.",
        icon = Icons.Filled.ChildCare,
        topColor = CartoonPalette.PurpleTop,
        bottomColor = CartoonPalette.PurpleBottom,
        lipColor = CartoonPalette.PurpleLip
    ),
    PolicySection(
        title = "6. DATA RETENTION & DELETION",
        body = "Because all gameplay progress is stored locally on your device, you can permanently delete all saved game data at any time by clearing the app's storage in Android Settings or uninstalling the application.",
        icon = Icons.Filled.DeleteForever,
        topColor = CartoonPalette.CoralTop,
        bottomColor = CartoonPalette.CoralBottom,
        lipColor = CartoonPalette.CoralLip
    ),
    PolicySection(
        title = "7. UPDATES & CONTACT",
        body = "We may update this Privacy Policy from time to time to reflect app improvements or legal requirements. Any updates will appear directly on this screen. For privacy questions, reach out via the developer contact email provided on the app's store page.",
        icon = Icons.Filled.Update,
        topColor = CartoonPalette.GreenTop,
        bottomColor = CartoonPalette.GreenBottom,
        lipColor = CartoonPalette.GreenLip
    )
)

@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val enterAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        enterAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CartoonWorldBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 880.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .graphicsLayer {
                    val p = enterAnim.value
                    cameraDistance = 14f * density
                    rotationX = (1f - p) * 10f
                    scaleX = 0.94f + 0.06f * p
                    scaleY = 0.94f + 0.06f * p
                    alpha = p.coerceIn(0f, 1f)
                }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CartoonIconButton(
                    onClick = onBack,
                    topColor = CartoonPalette.GreenTop,
                    bottomColor = CartoonPalette.GreenBottom,
                    lipColor = CartoonPalette.GreenLip,
                    modifier = Modifier.testTag("privacy_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.exit_cd),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    CartoonOutlinedText(
                        text = stringResource(R.string.privacy_policy_title),
                        fontSize = 24.sp,
                        color = CartoonPalette.GoldTop,
                        strokeWidth = 7f
                    )
                    CartoonPill(
                        containerColor = CartoonPalette.Cream,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "LAST RUN FOR LIFE  •  EFFECTIVE DEC 2026",
                            fontFamily = CartoonBodyFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = CartoonPalette.TextDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("privacy_policy_list"),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(PolicySections, key = { it.title }) { section ->
                    CartoonCard(
                        surfaceColor = CartoonPalette.Cream,
                        lipColor = CartoonPalette.CreamDeep,
                        cornerRadius = 16.dp,
                        borderWidth = 2.4.dp,
                        lipHeight = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CartoonPalette.Ink)
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(section.lipColor)
                                        .padding(bottom = 2.5.dp)
                                        .background(
                                            Brush.verticalGradient(listOf(section.topColor, section.bottomColor)),
                                            RoundedCornerShape(8.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = section.icon,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = section.title,
                                    fontFamily = CartoonDisplayFamily,
                                    fontSize = 15.sp,
                                    color = CartoonPalette.TextDark
                                )
                            }
                            Text(
                                text = section.body,
                                fontFamily = CartoonBodyFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = CartoonPalette.TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
