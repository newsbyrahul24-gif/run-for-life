package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.CartoonDisplayFamily

// Signature 2D cartoon palette (Brawl Stars / Rayman inspired)
object CartoonPalette {
    val Ink = Color(0xFF1B2432)
    val Cream = Color(0xFFFFF9E8)
    val CreamWarm = Color(0xFFFFF1C7)
    val CreamDeep = Color(0xFFE9D296)
    val SkyTint = Color(0xFFE0F7FF)

    val GoldTop = Color(0xFFFFDF4D)
    val GoldBottom = Color(0xFFFF9F1C)
    val GoldLip = Color(0xFFC86D00)

    val GreenTop = Color(0xFF5EE870)
    val GreenBottom = Color(0xFF22C55E)
    val GreenLip = Color(0xFF15803D)

    val BlueTop = Color(0xFF5CD6FF)
    val BlueBottom = Color(0xFF0EA5E9)
    val BlueLip = Color(0xFF0369A1)

    val CoralTop = Color(0xFFFF8585)
    val CoralBottom = Color(0xFFEF4444)
    val CoralLip = Color(0xFFB91C1C)

    val PurpleTop = Color(0xFFC4B5FD)
    val PurpleBottom = Color(0xFF8B5CF6)
    val PurpleLip = Color(0xFF5B21B6)

    val SlateTop = Color(0xFF94A3B8)
    val SlateBottom = Color(0xFF64748B)
    val SlateLip = Color(0xFF334155)

    val TextDark = Color(0xFF1E293B)
    val TextMuted = Color(0xFF64748B)
}

/**
 * Full-bleed vibrant 2D cartoon sunny world landscape backdrop.
 */
@Composable
fun CartoonWorldBackdrop(
    biomeTint: Color = Color.Transparent,
    tintAlpha: Float = 0.08f
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_cartoon_world_sky_1798430721945)
    } else {
        null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = R.drawable.img_cartoon_world_sky_1798430721945,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (biomeTint != Color.Transparent && tintAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                biomeTint.copy(alpha = tintAlpha * 0.8f),
                                biomeTint.copy(alpha = tintAlpha * 0.35f),
                                biomeTint.copy(alpha = tintAlpha * 0.9f)
                            )
                        )
                    )
            )
        }
        // Subtle bright top highlight for header contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0C4A6E).copy(alpha = 0.22f),
                            Color.Transparent,
                            Color(0xFF14532D).copy(alpha = 0.28f)
                        )
                    )
                )
        )
    }
}

/**
 * Authentic comic/cartoon text with a thick rounded dark stroke outline.
 */
@Composable
fun CartoonOutlinedText(
    text: String,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    outlineColor: Color = CartoonPalette.Ink,
    strokeWidth: Float = 7f,
    fontFamily: FontFamily = CartoonDisplayFamily,
    letterSpacing: TextUnit = 0.8.sp,
    maxLines: Int = 1,
    textAlign: TextAlign = TextAlign.Center
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Drop shadow layer
        Text(
            text = text,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            letterSpacing = letterSpacing,
            color = outlineColor.copy(alpha = 0.55f),
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign,
            style = TextStyle(
                drawStyle = Stroke(width = strokeWidth + 1f, join = StrokeJoin.Round)
            ),
            modifier = Modifier.graphicsLayer { translationY = 3.5f }
        )
        // Thick ink stroke outline
        Text(
            text = text,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            letterSpacing = letterSpacing,
            color = outlineColor,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign,
            style = TextStyle(
                drawStyle = Stroke(width = strokeWidth, join = StrokeJoin.Round)
            )
        )
        // Bright foreground fill
        Text(
            text = text,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            letterSpacing = letterSpacing,
            color = color,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign
        )
    }
}

/**
 * Chunky glossy 2D cartoon button with comic outline, bottom 3D extrusion lip,
 * top specular shine, and spring squish on press.
 */
@Composable
fun CartoonButton(
    onClick: () -> Unit,
    topColor: Color,
    bottomColor: Color,
    lipColor: Color,
    modifier: Modifier = Modifier,
    contentColor: Color = Color.White,
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 2.5.dp,
    lipHeight: Dp = 5.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(stiffness = 750f, dampingRatio = 0.55f),
        label = "cartoon_btn_scale"
    )
    val shape = RoundedCornerShape(cornerRadius)
    val innerShape = RoundedCornerShape((cornerRadius - borderWidth).coerceAtLeast(6.dp))
    val activeLip = if (isPressed) 1.5.dp else lipHeight

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(CartoonPalette.Ink, shape)
            .padding(borderWidth)
            .clip(innerShape)
            .background(lipColor, innerShape)
            .padding(bottom = activeLip)
            .background(
                Brush.verticalGradient(listOf(topColor, bottomColor)),
                innerShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
    ) {
        // Glossy cartoon top highlight band
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.42f)
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.30f))
                .align(Alignment.TopCenter)
        )
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(contentPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

/**
 * Chunky 48.dp rounded-square 2D cartoon icon button.
 */
@Composable
fun CartoonIconButton(
    onClick: () -> Unit,
    topColor: Color,
    bottomColor: Color,
    lipColor: Color,
    modifier: Modifier = Modifier,
    contentColor: Color = Color.White,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(stiffness = 750f, dampingRatio = 0.55f),
        label = "cartoon_icon_scale"
    )
    val shape = RoundedCornerShape(14.dp)
    val innerShape = RoundedCornerShape(11.dp)

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = Color.Transparent,
        modifier = modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CartoonPalette.Ink, shape)
                .padding(2.5.dp)
                .clip(innerShape)
                .background(lipColor, innerShape)
                .padding(bottom = if (isPressed) 1.5.dp else 4.dp)
                .background(
                    Brush.verticalGradient(listOf(topColor, bottomColor)),
                    innerShape
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.34f))
                    .align(Alignment.TopCenter)
            )
            Box(
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                CompositionLocalProvider(LocalContentColor provides contentColor) {
                    content()
                }
            }
        }
    }
}

/**
 * Glossy pill badge with thick comic outline for HUD counters and tags.
 */
@Composable
fun CartoonPill(
    modifier: Modifier = Modifier,
    containerColor: Color = CartoonPalette.Cream,
    borderColor: Color = CartoonPalette.Ink,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .clip(shape)
            .background(containerColor, shape)
            .border(BorderStroke(2.2.dp, borderColor), shape)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        content = content
    )
}

/**
 * Chunky 3D comic card with thick ink border, bottom extruded lip, and warm cream face.
 */
@Composable
fun CartoonCard(
    modifier: Modifier = Modifier,
    surfaceColor: Color = CartoonPalette.Cream,
    lipColor: Color = CartoonPalette.CreamDeep,
    borderColor: Color = CartoonPalette.Ink,
    cornerRadius: Dp = 18.dp,
    borderWidth: Dp = 2.6.dp,
    lipHeight: Dp = 4.dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val innerShape = RoundedCornerShape((cornerRadius - borderWidth).coerceAtLeast(6.dp))
    Box(
        modifier = modifier
            .clip(shape)
            .background(borderColor, shape)
            .padding(borderWidth)
            .clip(innerShape)
            .background(lipColor, innerShape)
            .padding(bottom = lipHeight)
            .clip(innerShape)
            .background(surfaceColor, innerShape)
    ) {
        content()
    }
}

/**
 * Slowly rotating radial comic sunburst rays for hero moments (Splash, Victory).
 */
@Composable
fun CartoonSunburst(
    modifier: Modifier = Modifier,
    rayColor: Color = Color.White.copy(alpha = 0.16f),
    rayCount: Int = 14,
    rotationDeg: Float = 0f
) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.48f
        val radius = maxOf(size.width, size.height) * 0.85f
        val step = 360f / rayCount
        for (i in 0 until rayCount) {
            val startDeg = rotationDeg + i * step
            val sweepDeg = step * 0.44f
            drawArc(
                color = rayColor,
                startAngle = startDeg,
                sweepAngle = sweepDeg,
                useCenter = true,
                topLeft = Offset(cx - radius, cy - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f)
            )
        }
    }
}

/**
 * Chunky candy-striped comic progress bar with animated glossy highlight.
 */
@Composable
fun CartoonStripedProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    startColor: Color = CartoonPalette.GreenBottom,
    midColor: Color = CartoonPalette.GreenTop,
    endColor: Color = CartoonPalette.GoldTop,
    trackColor: Color = Color(0xFF1E293B),
    height: Dp = 14.dp,
    stripeShift: Float = 0f,
    showRunnerDot: Boolean = false
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(CartoonPalette.Ink)
            .padding(2.dp)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
    ) {
        if (clamped > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(clamped.coerceAtLeast(0.06f))
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(startColor, midColor, endColor)))
            ) {
                // Animated diagonal candy stripes
                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                    val stripeW = size.height * 0.9f
                    val gap = stripeW * 1.45f
                    val offset = (stripeShift % gap)
                    var x = -size.height + offset
                    while (x < size.width + size.height) {
                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(x, size.height)
                            lineTo(x + stripeW * 0.65f, 0f)
                            lineTo(x + stripeW * 1.15f, 0f)
                            lineTo(x + stripeW * 0.5f, size.height)
                            close()
                        }
                        drawPath(path, Color.White.copy(alpha = 0.24f))
                        x += gap
                    }
                }
                // Top specular gloss strip
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.36f)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.38f))
                        .align(Alignment.TopCenter)
                )
            }
        }
        if (showRunnerDot) {
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val pad = size.height * 0.45f
                val dotX = pad + (size.width - pad * 2f) * clamped
                val dotY = size.height * 0.5f
                drawCircle(CartoonPalette.Ink, radius = size.height * 0.46f, center = Offset(dotX, dotY))
                drawCircle(Color.White, radius = size.height * 0.30f, center = Offset(dotX, dotY))
                drawCircle(CartoonPalette.GoldBottom, radius = size.height * 0.16f, center = Offset(dotX, dotY))
            }
        }
    }
}

