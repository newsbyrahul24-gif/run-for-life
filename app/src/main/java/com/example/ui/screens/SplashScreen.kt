package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeGreenBright
import com.example.ui.theme.BodySansFamily
import com.example.ui.theme.CreamText
import com.example.ui.theme.HudGoldStar
import com.example.ui.theme.HudNavyBg
import com.example.ui.theme.HudNavyBorder
import com.example.ui.theme.SandyPlatform
import com.example.ui.theme.SilhouetteBlack
import com.example.ui.theme.TerracottaCloudDark
import com.example.ui.theme.TerracottaCloudLight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    var navigated by remember { mutableStateOf(false) }
    val scaleAnim = remember { Animatable(0.84f) }
    val alphaAnim = remember { Animatable(0f) }
    val progressAnim = remember { Animatable(0f) }

    fun finishOnce() {
        if (!navigated) {
            navigated = true
            onFinished()
        }
    }

    LaunchedEffect(Unit) {
        launch {
            alphaAnim.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        progressAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1950, easing = FastOutSlowInEasing)
        )
        delay(180L)
        finishOnce()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_bg")
    val skyDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash_sky_drift"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF14275E),
                        Color(0xFF6B1839),
                        Color(0xFFA82722),
                        Color(0xFF3E0715)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { finishOnce() }
            )
            .testTag("splash_screen")
    ) {
        // Atmospheric sunset glow + drifting pixel clouds + ember sparks
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFE85A2A).copy(alpha = 0.40f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.50f, h * 0.48f),
                    radius = size.maxDimension * 0.52f
                ),
                size = size
            )

            val drift = (skyDrift * 70f) % 70f
            val clouds = listOf(
                Triple(w * 0.14f + drift * 0.5f, h * 0.24f, 1.15f),
                Triple(w * 0.84f - drift * 0.6f, h * 0.22f, 1.05f),
                Triple(w * 0.18f - drift * 0.4f, h * 0.78f, 0.95f),
                Triple(w * 0.82f + drift * 0.4f, h * 0.74f, 1.1f)
            )
            clouds.forEach { (cx, cy, sc) ->
                drawRoundRect(
                    color = TerracottaCloudDark.copy(alpha = 0.85f),
                    topLeft = Offset(cx - 56f * sc, cy),
                    size = Size(112f * sc, 20f * sc),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = TerracottaCloudLight.copy(alpha = 0.85f),
                    topLeft = Offset(cx - 38f * sc, cy - 11f * sc),
                    size = Size(76f * sc, 13f * sc),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = SandyPlatform.copy(alpha = 0.35f),
                    topLeft = Offset(cx - 18f * sc, cy - 19f * sc),
                    size = Size(36f * sc, 9f * sc),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }

            for (i in 0..14) {
                val ex = w * ((i * 0.071f + skyDrift * 0.14f) % 1f)
                val ey = h * (0.94f - ((skyDrift + i * 0.17f) % 1f) * 0.75f)
                drawCircle(
                    color = HudGoldStar.copy(alpha = 0.35f),
                    radius = if (i % 2 == 0) 3.5f else 2.2f,
                    center = Offset(ex, ey)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .graphicsLayer(
                    scaleX = scaleAnim.value,
                    scaleY = scaleAnim.value,
                    alpha = alphaAnim.value
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Royal Navy & Gold Hero Emblem Plaque
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF134E9E).copy(alpha = 0.94f),
                                HudNavyBorder.copy(alpha = 0.96f)
                            )
                        ),
                        RoundedCornerShape(20.dp)
                    )
                    .border(3.dp, HudGoldStar, RoundedCornerShape(20.dp))
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .testTag("splash_title")
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(2.5.dp, HudGoldStar, RoundedCornerShape(14.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_run_for_life_logo_1796117862772),
                        contentDescription = stringResource(R.string.game_title),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = 1.62f, scaleY = 1.62f)
                    )
                }

                Column(horizontalAlignment = Alignment.Start) {
                    Box {
                        Text(
                            text = "LAST RUN",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 36.sp,
                                lineHeight = 38.sp,
                                letterSpacing = 3.sp
                            ),
                            maxLines = 1,
                            color = SilhouetteBlack,
                            modifier = Modifier.offset(x = 3.dp, y = 3.dp)
                        )
                        Text(
                            text = "LAST RUN",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 36.sp,
                                lineHeight = 38.sp,
                                letterSpacing = 3.sp
                            ),
                            maxLines = 1,
                            color = Color.White
                        )
                    }
                    Box(modifier = Modifier.offset(y = (-2).dp)) {
                        Text(
                            text = "FOR LIFE",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 34.sp,
                                lineHeight = 36.sp,
                                letterSpacing = 2.8.sp
                            ),
                            maxLines = 1,
                            color = SilhouetteBlack,
                            modifier = Modifier.offset(x = 3.dp, y = 3.dp)
                        )
                        Text(
                            text = "FOR LIFE",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 34.sp,
                                lineHeight = 36.sp,
                                letterSpacing = 2.8.sp
                            ),
                            maxLines = 1,
                            color = HudGoldStar
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp
                ),
                color = CreamText,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 520.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Retro Arcade Loading Progress Bar
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.widthIn(max = 320.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(HudNavyBg)
                        .border(2.dp, HudGoldStar.copy(alpha = 0.9f), RoundedCornerShape(7.dp))
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressAnim.value.coerceIn(0.04f, 1f))
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(ArcadeGreen, ArcadeGreenBright)
                                )
                            )
                    )
                }

                Text(
                    text = stringResource(R.string.splash_loading),
                    fontFamily = BodySansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.2.sp,
                    color = SandyPlatform
                )
            }
        }
    }
}
