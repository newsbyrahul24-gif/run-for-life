package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.PressGreenIconButton
import com.example.ui.theme.BodySansFamily
import com.example.ui.theme.CoralTitle
import com.example.ui.theme.CreamText
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonSky
import com.example.ui.theme.HudGoldStar
import com.example.ui.theme.HudNavyBg
import com.example.ui.theme.SandyPlatform

private data class PolicySection(
    val title: String,
    val body: String,
    val icon: ImageVector,
    val accent: Color
)

private val PolicySections = listOf(
    PolicySection(
        title = "1. OVERVIEW",
        body = "Last Run For Life is an offline-capable 2D platformer game. We respect your privacy and do not require account registration, sign-in, or personal profile submission to play.",
        icon = Icons.Filled.PrivacyTip,
        accent = HudGoldStar
    ),
    PolicySection(
        title = "2. DATA STORED ON YOUR DEVICE",
        body = "Your level progress (Levels 1–100), clear times, death counts, sound effects toggle, and chosen display nickname are stored strictly locally on your device using Android Room database storage. None of this gameplay data is uploaded to any external game server.",
        icon = Icons.Filled.Storage,
        accent = SandyPlatform
    ),
    PolicySection(
        title = "3. ADVERTISING (GOOGLE ADMOB)",
        body = "This app integrates the Google Mobile Ads SDK (AdMob) to display Anchored Adaptive Banner ads and optional/periodic Rewarded Video ads. Google AdMob may automatically collect device advertising identifiers (such as the Android Advertising ID), IP-derived approximate region, and ad performance diagnostics to serve and measure ads. You can reset or opt out of personalized ads anytime in your Android device settings under Settings > Google > Ads.",
        icon = Icons.Filled.AdsClick,
        accent = HudGoldStar
    ),
    PolicySection(
        title = "4. PERMISSIONS USED",
        body = "Last Run For Life requests only standard network permissions (INTERNET and ACCESS_NETWORK_STATE) and the Advertising ID permission required by Google Mobile Ads. The app does not access your camera, microphone, contacts, photos, files, or precise GPS location.",
        icon = Icons.Filled.Security,
        accent = SandyPlatform
    ),
    PolicySection(
        title = "5. CHILDREN'S PRIVACY",
        body = "We do not knowingly collect personally identifiable information from children under 13 (or the minimum age required in your region). If you believe personal data was inadvertently shared through third-party ad services, please contact the developer via the Google Play Store listing.",
        icon = Icons.Filled.ChildCare,
        accent = HudGoldStar
    ),
    PolicySection(
        title = "6. DATA RETENTION & DELETION",
        body = "Because all gameplay progress is stored locally on your device, you can permanently delete all saved game data at any time by clearing the app's storage in Android Settings or uninstalling the application.",
        icon = Icons.Filled.DeleteForever,
        accent = SandyPlatform
    ),
    PolicySection(
        title = "7. UPDATES & CONTACT",
        body = "We may update this Privacy Policy from time to time to reflect app improvements or legal requirements. Any updates will appear directly on this screen. For privacy questions, reach out via the developer contact email provided on the app's store page.",
        icon = Icons.Filled.Update,
        accent = HudGoldStar
    )
)

@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CrimsonSky)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PressGreenIconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("privacy_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.exit_cd)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.privacy_policy_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = CoralTitle
                    )
                    Text(
                        text = "LAST RUN FOR LIFE • EFFECTIVE DEC 2026",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SandyPlatform
                    )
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
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CrimsonDeep),
                        border = BorderStroke(1.5.dp, section.accent.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(HudNavyBg, RoundedCornerShape(6.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = section.icon,
                                        contentDescription = null,
                                        tint = section.accent,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Text(
                                    text = section.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = section.accent
                                )
                            }
                            Text(
                                text = section.body,
                                fontFamily = BodySansFamily,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = CreamText
                            )
                        }
                    }
                }
            }
        }
    }
}
