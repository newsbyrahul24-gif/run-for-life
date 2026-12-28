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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CartoonOutlinedText
import com.example.ui.components.CartoonPalette
import com.example.ui.components.CartoonPill
import com.example.ui.components.CartoonStripedProgressBar
import com.example.ui.components.CartoonSunburst
import com.example.ui.components.CartoonWorldBackdrop
import com.example.ui.theme.CartoonBodyFamily
import com.example.ui.theme.CartoonDisplayFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    var navigated by remember { mutableStateOf(false) }
    val popScale = remember { Animatable(0.72f) }
    val tiltX = remember { Animatable(24f) }
    val alphaAnim = remember { Animatable(0f) }
    val progressAnim = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_anim")
    val sunburstDeg by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sunburst_spin"
    )
    val floatPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "float_phase"
    )
    val stripeShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 120f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "stripe_shift"
    )

    fun finishOnce() {
        if (!navigated) {
            navigated = true
            onFinished()
        }
    }

    LaunchedEffect(Unit) {
        launch {
            alphaAnim.animateTo(1f, animationSpec = tween(380, easing = FastOutSlowInEasing))
        }
        launch {
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            tiltX.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        progressAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1900, easing = FastOutSlowInEasing)
        )
        delay(160L)
        finishOnce()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { finishOnce() }
            )
            .testTag("splash_screen")
    ) {
        CartoonWorldBackdrop()

        // Rotating cartoon sunburst rays behind hero lockup
        CartoonSunburst(
            modifier = Modifier.fillMaxSize(),
            rayColor = Color.White.copy(alpha = 0.14f),
            rayCount = 16,
            rotationDeg = sunburstDeg
        )

        // Rising ambient golden sparkles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (i in 0 until 18) {
                val baseX = ((i * 191 + 43) % 1000) / 1000f * w
                val p = ((i * 0.13f + floatPhase / (PI.toFloat() * 2f)) % 1f)
                val sway = sin(floatPhase + i * 1.4f) * 16f
                val y = h * (1f - p)
                val r = (3f + (i % 3) * 1.8f)
                val a = (0.35f + 0.5f * sin(p * PI.toFloat())).coerceIn(0f, 0.85f)
                drawCircle(
                    color = (if (i % 2 == 0) Color(0xFFFFF59D) else Color.White).copy(alpha = a),
                    radius = r,
                    center = Offset(baseX + sway, y)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 18.dp)
                .graphicsLayer {
                    alpha = alphaAnim.value
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top playful badge
            CartoonPill(
                containerColor = CartoonPalette.Cream,
                borderColor = CartoonPalette.Ink
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = CartoonPalette.GoldBottom,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "10 WORLDS  •  100 UNIQUE LEVELS",
                    fontFamily = CartoonDisplayFamily,
                    fontSize = 12.sp,
                    letterSpacing = 0.8.sp,
                    color = CartoonPalette.TextDark
                )
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = CartoonPalette.GoldBottom,
                    modifier = Modifier.size(16.dp)
                )
            }

            // 3D Floating Cartoon Logo Lockup
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .graphicsLayer {
                        cameraDistance = 14f * density
                        scaleX = popScale.value
                        scaleY = popScale.value
                        rotationX = tiltX.value + sin(floatPhase) * 2.5f
                        rotationY = sin(floatPhase * 0.5f + 1.2f) * 3.5f
                        translationY = sin(floatPhase) * 6f
                    }
                    .testTag("splash_title")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // 3D Extruded App Crest with glowing halo
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(106.dp)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            CartoonPalette.GoldTop.copy(alpha = 0.55f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .graphicsLayer {
                                    rotationZ = sin(floatPhase) * -3f
                                }
                                .clip(RoundedCornerShape(24.dp))
                                .background(CartoonPalette.Ink, RoundedCornerShape(24.dp))
                                .padding(3.5.dp)
                                .clip(RoundedCornerShape(20.5.dp))
                                .background(CartoonPalette.GoldLip, RoundedCornerShape(20.5.dp))
                                .padding(bottom = 5.dp)
                                .clip(RoundedCornerShape(19.dp))
                                .border(2.5.dp, CartoonPalette.GoldTop, RoundedCornerShape(19.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_last_run_icon_1798430592114),
                                contentDescription = stringResource(R.string.game_title),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer(scaleX = 1.18f, scaleY = 1.18f)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.Start) {
                        CartoonOutlinedText(
                            text = "LAST RUN",
                            fontSize = 48.sp,
                            color = CartoonPalette.GoldTop,
                            outlineColor = CartoonPalette.Ink,
                            strokeWidth = 11f,
                            letterSpacing = 1.5.sp
                        )
                        CartoonOutlinedText(
                            text = "FOR LIFE",
                            fontSize = 36.sp,
                            color = Color.White,
                            outlineColor = CartoonPalette.Ink,
                            strokeWidth = 9.5f,
                            letterSpacing = 2.2.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                CartoonPill(
                    containerColor = Color(0xFF0EA5E9).copy(alpha = 0.94f),
                    borderColor = CartoonPalette.Ink
                ) {
                    Text(
                        text = stringResource(R.string.tagline),
                        fontFamily = CartoonBodyFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }
            }

            // Bottom chunky animated candy-striped loading bar
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
            ) {
                CartoonStripedProgressBar(
                    progress = progressAnim.value,
                    modifier = Modifier.fillMaxWidth(),
                    height = 22.dp,
                    stripeShift = stripeShift
                )
                CartoonOutlinedText(
                    text = "LOADING...  TAP TO START!",
                    fontSize = 14.sp,
                    color = Color.White,
                    strokeWidth = 5.5f,
                    letterSpacing = 1.2.sp
                )
            }
        }
    }
}
