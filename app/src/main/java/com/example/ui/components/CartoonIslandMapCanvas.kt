package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.cos
import kotlin.math.sin

data class IslandPalette(
    val skyTop: Color,
    val skyBottom: Color,
    val cloudBack: Color,
    val cloudFront: Color,
    val islandTop: Color,
    val islandHighlight: Color,
    val islandCliff: Color,
    val islandCliffShade: Color,
    val ink: Color,
    val trailColor: Color,
    val trailShade: Color,
    val doorDark: Color,
    val doorDarkRim: Color,
    val portalTop: Color,
    val portalBottom: Color,
    val portalGlow: Color,
    val signBg: Color,
    val signBorder: Color
)

object IslandPalettes {
    private val CartoonInk = Color(0xFF1B2432)

    fun forWorld(worldIndex: Int): IslandPalette = when (worldIndex.coerceIn(0, 9)) {
        // W1: Signature Sunny Meadow — lush green cartoon grass + warm golden cliff rim
        0 -> IslandPalette(
            skyTop = Color.Transparent,
            skyBottom = Color.Transparent,
            cloudBack = Color.White.copy(alpha = 0.28f),
            cloudFront = Color.White.copy(alpha = 0.42f),
            islandTop = Color(0xFF4ADE80),
            islandHighlight = Color(0xFF86EFAC),
            islandCliff = Color(0xFFD97724),
            islandCliffShade = Color(0xFF9A4D12),
            ink = CartoonInk,
            trailColor = Color(0xFFFCD34D),
            trailShade = Color(0xFFB45309),
            doorDark = Color(0xFF475569),
            doorDarkRim = Color(0xFF94A3B8),
            portalTop = Color(0xFF5CD6FF),
            portalBottom = Color(0xFF0EA5E9),
            portalGlow = Color(0xFFBAE6FD),
            signBg = Color(0xFFFFF9E8),
            signBorder = CartoonInk
        )
        // W2: Golden Canyon — warm sunny sandstone island
        1 -> IslandPalette(
            skyTop = Color.Transparent,
            skyBottom = Color.Transparent,
            cloudBack = Color(0xFFFFFBEB).copy(alpha = 0.28f),
            cloudFront = Color.White.copy(alpha = 0.40f),
            islandTop = Color(0xFFFBBF24),
            islandHighlight = Color(0xFFFEF08A),
            islandCliff = Color(0xFFC26A22),
            islandCliffShade = Color(0xFF8C4312),
            ink = CartoonInk,
            trailColor = Color(0xFFFFFBEB),
            trailShade = Color(0xFFB45309),
            doorDark = Color(0xFF6E3B10),
            doorDarkRim = Color(0xFFD97706),
            portalTop = Color(0xFF5CD6FF),
            portalBottom = Color(0xFF0284C7),
            portalGlow = Color(0xFF7DD3FC),
            signBg = Color(0xFFFFF9E8),
            signBorder = CartoonInk
        )
        // W3: Frost Peak — crisp snowy sky-ice island
        2 -> IslandPalette(
            skyTop = Color.Transparent,
            skyBottom = Color.Transparent,
            cloudBack = Color(0xFFE0F2FE).copy(alpha = 0.30f),
            cloudFront = Color.White.copy(alpha = 0.44f),
            islandTop = Color(0xFFBAE6FD),
            islandHighlight = Color(0xFFF0F9FF),
            islandCliff = Color(0xFF38BDF8),
            islandCliffShade = Color(0xFF0369A1),
            ink = CartoonInk,
            trailColor = Color.White,
            trailShade = Color(0xFF0284C7),
            doorDark = Color(0xFF334155),
            doorDarkRim = Color(0xFF60A5FA),
            portalTop = Color(0xFFC4B5FD),
            portalBottom = Color(0xFF8B5CF6),
            portalGlow = Color(0xFFEDE9FE),
            signBg = Color(0xFFFFF9E8),
            signBorder = CartoonInk
        )
        // W4: Jade Jungle — vibrant teal-mint temple island
        3 -> IslandPalette(
            skyTop = Color.Transparent,
            skyBottom = Color.Transparent,
            cloudBack = Color(0xFFCCFBF1).copy(alpha = 0.28f),
            cloudFront = Color.White.copy(alpha = 0.40f),
            islandTop = Color(0xFF2DD4BF),
            islandHighlight = Color(0xFF99F6E4),
            islandCliff = Color(0xFF0F766E),
            islandCliffShade = Color(0xFF115E59),
            ink = CartoonInk,
            trailColor = Color(0xFFFDE68A),
            trailShade = Color(0xFF0F766E),
            doorDark = Color(0xFF1E3A34),
            doorDarkRim = Color(0xFF14B8A6),
            portalTop = Color(0xFFFFDF4D),
            portalBottom = Color(0xFFFF9F1C),
            portalGlow = Color(0xFFFEF08A),
            signBg = Color(0xFFFFF9E8),
            signBorder = CartoonInk
        )
        // W5: Dusk Citadel — playful lilac-violet sky island
        4 -> IslandPalette(
            skyTop = Color.Transparent,
            skyBottom = Color.Transparent,
            cloudBack = Color(0xFFEDE9FE).copy(alpha = 0.28f),
            cloudFront = Color.White.copy(alpha = 0.40f),
            islandTop = Color(0xFFC4B5FD),
            islandHighlight = Color(0xFFEDE9FE),
            islandCliff = Color(0xFF7C3AED),
            islandCliffShade = Color(0xFF5B21B6),
            ink = CartoonInk,
            trailColor = Color(0xFFFDE68A),
            trailShade = Color(0xFF5B21B6),
            doorDark = Color(0xFF3B2F63),
            doorDarkRim = Color(0xFFA78BFA),
            portalTop = Color(0xFFFF8585),
            portalBottom = Color(0xFFEF4444),
            portalGlow = Color(0xFFFECACA),
            signBg = Color(0xFFFFF9E8),
            signBorder = CartoonInk
        )
        // W6: Ember Forge — bright cartoon magma-orange island
        5 -> IslandPalette(
            skyTop = Color.Transparent,
            skyBottom = Color.Transparent,
            cloudBack = Color(0xFFFFEDD5).copy(alpha = 0.26f),
            cloudFront = Color(0xFFFED7AA).copy(alpha = 0.36f),
            islandTop = Color(0xFFFB923C),
            islandHighlight = Color(0xFFFED7AA),
            islandCliff = Color(0xFFC2410C),
            islandCliffShade = Color(0xFF7C2D12),
            ink = CartoonInk,
            trailColor = Color(0xFFFEF08A),
            trailShade = Color(0xFF9A3412),
            doorDark = Color(0xFF572B1C),
            doorDarkRim = Color(0xFFF97316),
            portalTop = Color(0xFF5CD6FF),
            portalBottom = Color(0xFF0EA5E9),
            portalGlow = Color(0xFFBAE6FD),
            signBg = Color(0xFFFFF9E8),
            signBorder = CartoonInk
        )
        // W7: Storm Spire — bright electric blue cloud-stone island
        6 -> IslandPalette(
            skyTop = Color.Transparent,
            skyBottom = Color.Transparent,
            cloudBack = Color(0xFFDBEAFE).copy(alpha = 0.30f),
            cloudFront = Color.White.copy(alpha = 0.42f),
            islandTop = Color(0xFF60A5FA),
            islandHighlight = Color(0xFFBFDBFE),
            islandCliff = Color(0xFF2563EB),
            islandCliffShade = Color(0xFF1E3A8A),
            ink = CartoonInk,
            trailColor = Color(0xFFFFF9E8),
            trailShade = Color(0xFF1D4ED8),
            doorDark = Color(0xFF334155),
            doorDarkRim = Color(0xFF93C5FD),
            portalTop = Color(0xFFFFDF4D),
            portalBottom = Color(0xFFFF9F1C),
            portalGlow = Color(0xFFFEF08A),
            signBg = Color(0xFFFFF9E8),
            signBorder = CartoonInk
        )
        // W8: Toxic Hollow — bright cartoon lime-berry island
        7 -> IslandPalette(
            skyTop = Color.Transparent,
            skyBottom = Color.Transparent,
            cloudBack = Color(0xFFECFCCB).copy(alpha = 0.28f),
            cloudFront = Color.White.copy(alpha = 0.40f),
            islandTop = Color(0xFFA3E635),
            islandHighlight = Color(0xFFD9F99D),
            islandCliff = Color(0xFF4D7C0F),
            islandCliffShade = Color(0xFF365314),
            ink = CartoonInk,
            trailColor = Color(0xFFFFF9E8),
            trailShade = Color(0xFF3F6212),
            doorDark = Color(0xFF365314),
            doorDarkRim = Color(0xFF84CC16),
            portalTop = Color(0xFFC4B5FD),
            portalBottom = Color(0xFF8B5CF6),
            portalGlow = Color(0xFFEDE9FE),
            signBg = Color(0xFFFFF9E8),
            signBorder = CartoonInk
        )
        // W9: Crimson Abyss — lively coral-rose cartoon island
        8 -> IslandPalette(
            skyTop = Color.Transparent,
            skyBottom = Color.Transparent,
            cloudBack = Color(0xFFFFE4E6).copy(alpha = 0.28f),
            cloudFront = Color.White.copy(alpha = 0.40f),
            islandTop = Color(0xFFFB7185),
            islandHighlight = Color(0xFFFECDD3),
            islandCliff = Color(0xFFBE123C),
            islandCliffShade = Color(0xFF881337),
            ink = CartoonInk,
            trailColor = Color(0xFFFEF08A),
            trailShade = Color(0xFF9F1239),
            doorDark = Color(0xFF5C1D2E),
            doorDarkRim = Color(0xFFF43F5E),
            portalTop = Color(0xFFFFDF4D),
            portalBottom = Color(0xFFFF9F1C),
            portalGlow = Color(0xFFFEF08A),
            signBg = Color(0xFFFFF9E8),
            signBorder = CartoonInk
        )
        // W10: Mythic Void — radiant golden star-crown cartoon island
        else -> IslandPalette(
            skyTop = Color.Transparent,
            skyBottom = Color.Transparent,
            cloudBack = Color(0xFFFEF9C3).copy(alpha = 0.30f),
            cloudFront = Color.White.copy(alpha = 0.44f),
            islandTop = Color(0xFFFDE047),
            islandHighlight = Color(0xFFFEF9C3),
            islandCliff = Color(0xFFD97706),
            islandCliffShade = Color(0xFF92400E),
            ink = CartoonInk,
            trailColor = Color.White,
            trailShade = Color(0xFFB45309),
            doorDark = Color(0xFF4C1D95),
            doorDarkRim = Color(0xFFA78BFA),
            portalTop = Color(0xFF5EE870),
            portalBottom = Color(0xFF22C55E),
            portalGlow = Color(0xFFBBF7D0),
            signBg = Color(0xFFFFF9E8),
            signBorder = CartoonInk
        )
    }
}

/**
 * Normalized anchor positions (0..1) for the 10 winding arched doors on the floating island.
 */
val ISLAND_DOOR_ANCHORS: List<Offset> = listOf(
    Offset(0.16f, 0.36f), // 1
    Offset(0.25f, 0.21f), // 2
    Offset(0.20f, 0.59f), // 3
    Offset(0.29f, 0.78f), // 4
    Offset(0.38f, 0.42f), // 5
    Offset(0.45f, 0.68f), // 6
    Offset(0.55f, 0.49f), // 7
    Offset(0.62f, 0.28f), // 8
    Offset(0.67f, 0.64f), // 9
    Offset(0.77f, 0.43f)  // 10 (LARGE HORNED BOSS GATE)
)

/**
 * Draws the layered stylized cartoon framing clouds clinging to the left & right edges,
 * matching the iconic Devil-style adventure map frame.
 */
fun DrawScope.drawEdgeFramingClouds(
    palette: IslandPalette,
    timeSec: Float
) {
    val w = size.width
    val h = size.height
    val drift = sin(timeSec * 0.9f) * 6f

    // Back cloud shelves (left & right)
    val leftBack = Path().apply {
        moveTo(0f, 0f)
        lineTo(w * 0.085f, 0f)
        cubicTo(w * 0.13f, h * 0.12f, w * 0.06f, h * 0.22f, w * 0.105f, h * 0.36f)
        cubicTo(w * 0.14f, h * 0.48f, w * 0.05f, h * 0.60f, w * 0.11f, h * 0.76f)
        cubicTo(w * 0.15f, h * 0.88f, w * 0.08f, h * 0.96f, w * 0.13f, h)
        lineTo(0f, h)
        close()
    }
    val rightBack = Path().apply {
        moveTo(w, 0f)
        lineTo(w * 0.915f, 0f)
        cubicTo(w * 0.87f, h * 0.14f, w * 0.94f, h * 0.26f, w * 0.895f, h * 0.40f)
        cubicTo(w * 0.86f, h * 0.54f, w * 0.95f, h * 0.66f, w * 0.89f, h * 0.80f)
        cubicTo(w * 0.85f, h * 0.90f, w * 0.92f, h * 0.97f, w * 0.87f, h)
        lineTo(w, h)
        close()
    }
    drawPath(leftBack, palette.cloudBack)
    drawPath(rightBack, palette.cloudBack)

    // Front brighter scalloped cloud puffs hugging sides
    drawCloudPuff(Offset(-w * 0.01f, h * 0.14f + drift), w * 0.075f, h * 0.11f, palette.cloudFront)
    drawCloudPuff(Offset(0f, h * 0.46f - drift * 0.7f), w * 0.085f, h * 0.13f, palette.cloudFront)
    drawCloudPuff(Offset(0f, h * 0.86f + drift * 0.5f), w * 0.105f, h * 0.14f, palette.cloudFront)

    drawCloudPuff(Offset(w * 1.01f, h * 0.18f - drift), w * 0.08f, h * 0.12f, palette.cloudFront)
    drawCloudPuff(Offset(w, h * 0.56f + drift * 0.7f), w * 0.09f, h * 0.13f, palette.cloudFront)
    drawCloudPuff(Offset(w, h * 0.88f - drift * 0.5f), w * 0.10f, h * 0.14f, palette.cloudFront)
}

private fun DrawScope.drawCloudPuff(center: Offset, rx: Float, ry: Float, color: Color) {
    // Soft underside shadow oval for 3D puffiness
    drawOval(
        color.copy(alpha = (color.alpha * 0.65f).coerceAtMost(1f)),
        topLeft = Offset(center.x - rx * 0.98f, center.y - ry * 0.48f),
        size = Size(rx * 1.96f, ry * 1.04f)
    )
    drawOval(color, topLeft = Offset(center.x - rx, center.y - ry * 0.65f), size = Size(rx * 2f, ry * 1.1f))
    drawCircle(color, radius = ry * 0.48f, center = Offset(center.x - rx * 0.35f, center.y - ry * 0.32f))
    drawCircle(color, radius = ry * 0.40f, center = Offset(center.x + rx * 0.32f, center.y - ry * 0.28f))
    // Sunlit white rim highlight
    drawCircle(
        Color.White.copy(alpha = (color.alpha * 0.7f).coerceAtMost(0.65f)),
        radius = ry * 0.28f,
        center = Offset(center.x - rx * 0.42f, center.y - ry * 0.42f)
    )
    drawCircle(
        Color.White.copy(alpha = (color.alpha * 0.55f).coerceAtMost(0.55f)),
        radius = ry * 0.22f,
        center = Offset(center.x + rx * 0.28f, center.y - ry * 0.38f)
    )
}

/**
 * Draws the main floating organic 2D cartoon island with thick 3D cliff underside,
 * decorative crater pit, and winding dirt trail linking all 10 arched doors.
 */
fun DrawScope.drawFloatingAdventureIsland(
    palette: IslandPalette,
    highestUnlocked: Int,
    worldStartStage: Int,
    timeSec: Float = 0f,
    worldIndex: Int = ((worldStartStage - 1) / 10).coerceIn(0, 9)
) {
    val w = size.width
    val h = size.height
    val cliffDepth = (h * 0.085f).coerceIn(14f, 32f)
    val mainBob = sin(timeSec * 1.15f) * 5.5f
    val tombBob = sin(timeSec * 1.35f + 1.8f) * 7f
    val portalBob = sin(timeSec * 1.25f + 3.4f) * 6.5f

    fun buildMainIslandPath(offsetY: Float): Path = Path().apply {
        moveTo(w * 0.09f, h * 0.34f + offsetY)
        cubicTo(w * 0.10f, h * 0.14f + offsetY, w * 0.22f, h * 0.07f + offsetY, w * 0.34f, h * 0.13f + offsetY)
        cubicTo(w * 0.42f, h * 0.09f + offsetY, w * 0.49f, h * 0.18f + offsetY, w * 0.54f, h * 0.25f + offsetY)
        cubicTo(w * 0.58f, h * 0.13f + offsetY, w * 0.68f, h * 0.09f + offsetY, w * 0.76f, h * 0.22f + offsetY)
        cubicTo(w * 0.85f, h * 0.26f + offsetY, w * 0.90f, h * 0.40f + offsetY, w * 0.88f, h * 0.55f + offsetY)
        cubicTo(w * 0.85f, h * 0.72f + offsetY, w * 0.74f, h * 0.78f + offsetY, w * 0.62f, h * 0.76f + offsetY)
        cubicTo(w * 0.55f, h * 0.91f + offsetY, w * 0.42f, h * 0.94f + offsetY, w * 0.30f, h * 0.89f + offsetY)
        cubicTo(w * 0.18f, h * 0.92f + offsetY, w * 0.09f, h * 0.78f + offsetY, w * 0.11f, h * 0.60f + offsetY)
        cubicTo(w * 0.06f, h * 0.51f + offsetY, w * 0.06f, h * 0.41f + offsetY, w * 0.09f, h * 0.34f + offsetY)
        close()
    }

    // 1. Soft dark drop aura beneath the floating island (stays anchored slightly lower for 3D height cue)
    val shadowPath = buildMainIslandPath(cliffDepth + 18f - mainBob * 0.3f)
    drawPath(shadowPath, Color.Black.copy(alpha = 0.24f))

    // 1.5 Levitating rock chunks beneath the main island for true sky-island depth!
    val rockSpecs = listOf(
        Triple(0.18f, 0.94f, 1.0f),
        Triple(0.36f, 0.97f, 0.72f),
        Triple(0.58f, 0.92f, 0.88f),
        Triple(0.76f, 0.82f, 0.68f)
    )
    rockSpecs.forEachIndexed { idx, (rxNorm, ryNorm, scale) ->
        val rBob = sin(timeSec * (1.5f + idx * 0.25f) + idx * 1.4f) * (5f + idx)
        val cx = w * rxNorm
        val cy = h * ryNorm + cliffDepth * 0.65f + rBob
        val rw = 16f * scale * (w / 720f).coerceIn(0.8f, 1.4f)
        val rh = 11f * scale * (h / 300f).coerceIn(0.75f, 1.3f)
        drawOval(Color.Black.copy(alpha = 0.18f), Offset(cx - rw * 0.9f, cy + rh * 0.85f), Size(rw * 1.8f, rh * 0.6f))
        val rockPath = Path().apply {
            moveTo(cx - rw, cy - rh * 0.2f)
            lineTo(cx - rw * 0.4f, cy - rh * 0.7f)
            lineTo(cx + rw * 0.7f, cy - rh * 0.5f)
            lineTo(cx + rw, cy + rh * 0.1f)
            lineTo(cx + rw * 0.2f, cy + rh)
            lineTo(cx - rw * 0.6f, cy + rh * 0.6f)
            close()
        }
        drawPath(rockPath, Brush.verticalGradient(listOf(palette.islandCliff, palette.islandCliffShade), cy - rh, cy + rh))
        drawPath(rockPath, palette.ink, style = Stroke(width = 2.6f, join = StrokeJoin.Round))
    }

    // 2. Thick 3D cliff underside wall
    val cliffPath = buildMainIslandPath(cliffDepth + mainBob)
    drawPath(cliffPath, palette.islandCliffShade)
    drawPath(cliffPath, palette.ink, style = Stroke(width = 4.5f, join = StrokeJoin.Round))

    // 2.5 Stylized vertical cliff strata cracks & hanging biome vines/icicles
    val crackXs = listOf(0.16f, 0.27f, 0.39f, 0.51f, 0.67f, 0.78f)
    crackXs.forEachIndexed { idx, xn ->
        val cx = w * xn
        val cyTop = h * (if (xn < 0.2f || xn > 0.74f) 0.74f else 0.83f) + mainBob
        val len = cliffDepth * (0.58f + (idx % 2) * 0.22f)
        drawLine(
            color = palette.ink.copy(alpha = 0.38f),
            start = Offset(cx, cyTop),
            end = Offset(cx + if (idx % 2 == 0) 3f else -3f, cyTop + len),
            strokeWidth = 2.6f,
            cap = StrokeCap.Round
        )
        // Hanging biome accent (vines for lush worlds, icicles for frost, glowing drips for forge/toxic)
        if (idx % 2 == 0) {
            val hangColor = when (worldIndex % 10) {
                0, 3 -> Color(0xFF16A34A)
                2 -> Color(0xFFE0F2FE)
                5 -> Color(0xFFF97316)
                7 -> Color(0xFFBEF264)
                9 -> Color(0xFFFDE047)
                else -> palette.islandHighlight.copy(alpha = 0.85f)
            }
            val swayHang = sin(timeSec * 2.3f + idx) * 2.5f
            val hangPath = Path().apply {
                moveTo(cx - 4f, cyTop + 2f)
                quadraticTo(cx + swayHang, cyTop + len * 0.9f, cx + 2f + swayHang, cyTop + len * 1.15f)
                quadraticTo(cx + 4f, cyTop + len * 0.55f, cx + 4f, cyTop + 2f)
                close()
            }
            drawPath(hangPath, hangColor)
            drawPath(hangPath, palette.ink.copy(alpha = 0.65f), style = Stroke(1.6f, join = StrokeJoin.Round))
        }
    }

    // 2.8 Animated biome cascade (waterfall / lavafall / starlight stream) pouring from bottom-left ledge
    val cascadeX = w * 0.25f
    val cascadeTopY = h * 0.87f + mainBob
    val cascadeLen = (h * 0.16f).coerceIn(28f, 58f)
    val cascadeWidth = (w * 0.026f).coerceIn(14f, 24f)
    val streamColors = when (worldIndex % 10) {
        1 -> listOf(Color(0xFFFEF08A), Color(0xFFF59E0B))
        5 -> listOf(Color(0xFFFDE047), Color(0xFFEA580C))
        7 -> listOf(Color(0xFFD9F99D), Color(0xFF65A30D))
        8 -> listOf(Color(0xFFFECDD3), Color(0xFFE11D48))
        9 -> listOf(Color(0xFFFFFFFF), Color(0xFFFACC15))
        4 -> listOf(Color(0xFFEDE9FE), Color(0xFF7C3AED))
        else -> listOf(Color(0xFFE0F2FE), Color(0xFF0EA5E9))
    }
    drawRoundRect(
        brush = Brush.verticalGradient(streamColors, startY = cascadeTopY, endY = cascadeTopY + cascadeLen),
        topLeft = Offset(cascadeX - cascadeWidth * 0.5f, cascadeTopY),
        size = Size(cascadeWidth, cascadeLen),
        cornerRadius = CornerRadius(cascadeWidth * 0.4f, cascadeWidth * 0.4f)
    )
    val flowPhase = (timeSec * 36f) % 16f
    for (k in 0..2) {
        val ly = cascadeTopY + 6f + ((k * 16f + flowPhase) % (cascadeLen - 12f))
        drawLine(
            color = Color.White.copy(alpha = 0.72f),
            start = Offset(cascadeX - cascadeWidth * 0.18f + (k % 2) * 5f, ly),
            end = Offset(cascadeX - cascadeWidth * 0.18f + (k % 2) * 5f, ly + 8f),
            strokeWidth = 2.6f,
            cap = StrokeCap.Round
        )
    }
    // Splash foam puff at lip
    val foamPulse = 1f + sin(timeSec * 5f) * 0.12f
    drawOval(
        Color.White.copy(alpha = 0.85f),
        Offset(cascadeX - cascadeWidth * 0.7f * foamPulse, cascadeTopY - 4f),
        Size(cascadeWidth * 1.4f * foamPulse, 9f)
    )

    // 3. Mid cliff ledge rim for layered 2.5D/3D bevel
    val midCliff = buildMainIslandPath(cliffDepth * 0.48f + mainBob)
    drawPath(midCliff, palette.islandCliff)

    // 4. Main sunlit island surface
    val topPath = buildMainIslandPath(mainBob)
    drawPath(
        topPath,
        Brush.verticalGradient(
            listOf(palette.islandHighlight, palette.islandTop),
            startY = h * 0.08f + mainBob,
            endY = h * 0.90f + mainBob
        )
    )
    // Inner grassy/terrain contour rim for crisp 3D plateau feel
    drawPath(
        topPath,
        palette.islandHighlight.copy(alpha = 0.55f),
        style = Stroke(width = 10f, join = StrokeJoin.Round)
    )
    // Glossy sunlit top-left bevel sheen for stronger 3D volume
    drawArc(
        color = Color.White.copy(alpha = 0.34f),
        startAngle = 195f,
        sweepAngle = 72f,
        useCenter = false,
        topLeft = Offset(w * 0.10f, h * 0.11f + mainBob),
        size = Size(w * 0.30f, h * 0.28f),
        style = Stroke(width = 7f, cap = StrokeCap.Round)
    )
    drawPath(topPath, palette.ink, style = Stroke(width = 4.2f, join = StrokeJoin.Round))

    // Soft wooden signpost legs under the signboard (synced with mainBob)
    val signCenterX = w * 0.42f
    val signBottomY = h * 0.11f + 22f + mainBob
    for (dx in listOf(-46f, 46f)) {
        drawRoundRect(
            color = Color(0xFF8C4A1C),
            topLeft = Offset(signCenterX + dx - 4f, signBottomY - 6f),
            size = Size(8f, 22f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = palette.ink,
            topLeft = Offset(signCenterX + dx - 4f, signBottomY - 6f),
            size = Size(8f, 22f),
            cornerRadius = CornerRadius(3f, 3f),
            style = Stroke(2.2f)
        )
    }

    // 5. Winding carved dirt paths connecting doors 1 -> 2 -> ... -> 10 with stepping stones & glowing dashes
    for (i in 0 until ISLAND_DOOR_ANCHORS.lastIndex) {
        val a = Offset(ISLAND_DOOR_ANCHORS[i].x * w, ISLAND_DOOR_ANCHORS[i].y * h + 12f + mainBob)
        val b = Offset(ISLAND_DOOR_ANCHORS[i + 1].x * w, ISLAND_DOOR_ANCHORS[i + 1].y * h + 12f + mainBob)
        val mid = Offset((a.x + b.x) * 0.5f, (a.y + b.y) * 0.5f + if (i % 2 == 0) -14f else 14f)
        val stageAfter = worldStartStage + i + 1
        val isPathUnlocked = stageAfter <= highestUnlocked
        val isLeadingToFrontier = stageAfter == highestUnlocked

        val trailPath = Path().apply {
            moveTo(a.x, a.y)
            quadraticTo(mid.x, mid.y, b.x, b.y)
        }
        // Subtle ink border around path
        drawPath(
            trailPath,
            color = palette.ink.copy(alpha = if (isPathUnlocked) 0.42f else 0.22f),
            style = Stroke(width = 20f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            trailPath,
            color = palette.trailShade.copy(alpha = if (isPathUnlocked) 0.72f else 0.36f),
            style = Stroke(width = 15.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            trailPath,
            color = if (isPathUnlocked) Color(0xFFFFE08A).copy(alpha = 0.92f) else palette.trailColor.copy(alpha = 0.58f),
            style = Stroke(width = 9.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Animated marching golden energy dashes leading toward active Frontier!
        if (isPathUnlocked) {
            drawPath(
                trailPath,
                color = if (isLeadingToFrontier) Color.White else Color(0xFFFFF9C4).copy(alpha = 0.8f),
                style = Stroke(
                    width = if (isLeadingToFrontier) 3.8f else 2.6f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(
                        intervals = floatArrayOf(8f, 12f),
                        phase = -timeSec * (if (isLeadingToFrontier) 38f else 18f)
                    )
                )
            )
        } else {
            // Cobblestone dots on locked trail
            for (s in listOf(0.26f, 0.50f, 0.74f)) {
                val inv = 1f - s
                val px = inv * inv * a.x + 2f * inv * s * mid.x + s * s * b.x
                val py = inv * inv * a.y + 2f * inv * s * mid.y + s * s * b.y
                drawCircle(
                    color = palette.trailShade.copy(alpha = 0.38f),
                    radius = 2.8f,
                    center = Offset(px, py)
                )
            }
        }
    }

    // 6. Decorative recessed pit crater near bottom center (nod to reference!)
    val craterCenter = Offset(w * 0.46f, h * 0.82f + mainBob)
    drawOval(palette.trailShade, topLeft = Offset(craterCenter.x - 24f, craterCenter.y - 10f), size = Size(48f, 20f))
    drawOval(palette.islandCliffShade.copy(alpha = 0.85f), topLeft = Offset(craterCenter.x - 16f, craterCenter.y - 6f), size = Size(32f, 13f))
    drawOval(palette.ink.copy(alpha = 0.55f), topLeft = Offset(craterCenter.x - 24f, craterCenter.y - 10f), size = Size(48f, 20f), style = Stroke(width = 2.2f))

    // 6.5 Unique per-world 3D landmark props decorating open spaces around the island!
    drawBiomeIslandProps(worldIndex = worldIndex, w = w, h = h, mainBob = mainBob, timeSec = timeSec, palette = palette)

    // 7. Side floating mini-island #1 (Top-Right Tombstone Death Counter)
    drawMiniIsland(Offset(w * 0.86f, h * 0.19f + tombBob), w * 0.088f, h * 0.082f, cliffDepth * 0.65f, palette)

    // 8. Side floating mini-island #2 (Bottom-Right Next World Portal) with pulsing energy ring & orbiting halo
    val pCenter = Offset(w * 0.86f, h * 0.79f + portalBob)
    val ringPulse = 0.88f + 0.12f * sin(timeSec * 3.5f)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(palette.portalGlow.copy(alpha = 0.64f * ringPulse), Color.Transparent),
            center = pCenter,
            radius = w * 0.135f * ringPulse
        ),
        radius = w * 0.135f * ringPulse,
        center = pCenter
    )
    drawMiniIsland(pCenter, w * 0.095f, h * 0.09f, cliffDepth * 0.68f, palette)
    // Rotating dashed portal ring + orbiting spark gem around mini-island
    rotate(degrees = timeSec * 28f, pivot = pCenter) {
        drawOval(
            color = palette.portalGlow.copy(alpha = 0.75f),
            topLeft = Offset(pCenter.x - w * 0.105f, pCenter.y - h * 0.115f),
            size = Size(w * 0.21f, h * 0.23f),
            style = Stroke(
                width = 3f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
            )
        )
    }
    val orbitAngle = timeSec * 2.4f
    val orbPos = Offset(
        pCenter.x + cos(orbitAngle) * w * 0.105f,
        pCenter.y + sin(orbitAngle) * h * 0.115f
    )
    drawCircle(palette.portalGlow, radius = 6.5f, center = orbPos)
    drawCircle(Color.White, radius = 3.2f, center = orbPos)
}

/**
 * Draws cute stylized 3D cartoon props unique to each of the 10 Worlds so every island feels alive.
 */
private fun DrawScope.drawBiomeIslandProps(
    worldIndex: Int,
    w: Float,
    h: Float,
    mainBob: Float,
    timeSec: Float,
    palette: IslandPalette
) {
    // Open scenic spots that never overlap any of the 10 doors or signboard
    val spots = listOf(
        Offset(w * 0.13f, h * 0.70f + mainBob),
        Offset(w * 0.36f, h * 0.76f + mainBob),
        Offset(w * 0.56f, h * 0.70f + mainBob),
        Offset(w * 0.73f, h * 0.25f + mainBob),
        Offset(w * 0.81f, h * 0.58f + mainBob),
        Offset(w * 0.50f, h * 0.30f + mainBob)
    )
    val sway = sin(timeSec * 2.1f) * 1.8f

    spots.forEachIndexed { i, pos ->
        val s = (if (i % 2 == 0) 1f else 0.82f) * (h / 260f).coerceIn(0.68f, 1.25f)
        // Ground contact shadow
        drawOval(
            color = palette.ink.copy(alpha = 0.22f),
            topLeft = Offset(pos.x - 10f * s, pos.y - 2f * s),
            size = Size(20f * s, 8f * s)
        )
        when (worldIndex % 10) {
            // W1 Meadow: puffy 3D cartoon trees & white daisies
            0 -> {
                if (i % 2 == 0) {
                    drawRect(Color(0xFF8C4A1C), Offset(pos.x - 3f * s, pos.y - 10f * s), Size(6f * s, 11f * s))
                    drawCircle(Color(0xFF16A34A), 10f * s, Offset(pos.x + sway * 0.5f, pos.y - 14f * s))
                    drawCircle(Color(0xFF4ADE80), 7f * s, Offset(pos.x - 2f * s + sway * 0.5f, pos.y - 17f * s))
                    drawCircle(palette.ink, 10f * s, Offset(pos.x + sway * 0.5f, pos.y - 14f * s), style = Stroke(2.2f))
                } else {
                    drawCircle(Color.White, 4.5f * s, Offset(pos.x - 4f * s, pos.y - 3f * s))
                    drawCircle(Color(0xFFFFD43B), 2.2f * s, Offset(pos.x - 4f * s, pos.y - 3f * s))
                    drawCircle(Color.White, 3.8f * s, Offset(pos.x + 5f * s, pos.y - 1f * s))
                    drawCircle(Color(0xFFFF6B6B), 1.8f * s, Offset(pos.x + 5f * s, pos.y - 1f * s))
                }
            }
            // W2 Canyon: cute cacti & sandstone rocks
            1 -> {
                if (i % 2 == 0) {
                    drawRoundRect(Color(0xFF16A34A), Offset(pos.x - 4f * s, pos.y - 18f * s), Size(8f * s, 20f * s), CornerRadius(4f * s, 4f * s))
                    drawRoundRect(Color(0xFF22C55E), Offset(pos.x - 10f * s, pos.y - 12f * s), Size(7f * s, 4f * s), CornerRadius(2f * s, 2f * s))
                    drawRoundRect(Color(0xFF16A34A), Offset(pos.x - 4f * s, pos.y - 18f * s), Size(8f * s, 20f * s), CornerRadius(4f * s, 4f * s), style = Stroke(2f))
                } else {
                    drawOval(Color(0xFFB45309), Offset(pos.x - 9f * s, pos.y - 8f * s), Size(18f * s, 10f * s))
                    drawOval(Color(0xFFF59E0B), Offset(pos.x - 7f * s, pos.y - 9f * s), Size(11f * s, 6f * s))
                }
            }
            // W3 Frost: snowy pine trees & sparkling ice crystals
            2 -> {
                val tri = Path().apply {
                    moveTo(pos.x + sway * 0.4f, pos.y - 22f * s)
                    lineTo(pos.x + 9f * s, pos.y - 2f * s)
                    lineTo(pos.x - 9f * s, pos.y - 2f * s)
                    close()
                }
                drawPath(tri, if (i % 2 == 0) Color(0xFF0284C7) else Color(0xFFE0F2FE))
                drawPath(tri, palette.ink, style = Stroke(2f, join = StrokeJoin.Round))
                if (i % 2 == 0) {
                    drawCircle(Color.White, 3.2f * s, Offset(pos.x + sway * 0.4f, pos.y - 19f * s))
                }
            }
            // W4 Jungle / W8 Toxic: glowing mushrooms & crystal sprouts
            3, 7 -> {
                val capCol = if (worldIndex == 3) Color(0xFFFDE047) else Color(0xFFA855F7)
                drawRoundRect(Color(0xFFFFF9E8), Offset(pos.x - 3f * s, pos.y - 10f * s), Size(6f * s, 11f * s), CornerRadius(2f, 2f))
                drawArc(capCol, 180f, 180f, true, Offset(pos.x - 9f * s, pos.y - 17f * s), Size(18f * s, 15f * s))
                drawArc(palette.ink, 180f, 180f, true, Offset(pos.x - 9f * s, pos.y - 17f * s), Size(18f * s, 15f * s), style = Stroke(2f))
            }
            // W5 Dusk / W9 Crimson / W10 Mythic: glowing crystal spires & star gems
            4, 8, 9 -> {
                val gemCol = when (worldIndex % 10) {
                    4 -> Color(0xFFA78BFA)
                    8 -> Color(0xFFF43F5E)
                    else -> Color(0xFFFACC15)
                }
                val pulse = 0.85f + 0.15f * sin(timeSec * 3.2f + i)
                val shard = Path().apply {
                    moveTo(pos.x, pos.y - 20f * s * pulse)
                    lineTo(pos.x + 7f * s, pos.y - 6f * s)
                    lineTo(pos.x, pos.y + 1f * s)
                    lineTo(pos.x - 7f * s, pos.y - 6f * s)
                    close()
                }
                drawPath(shard, gemCol)
                drawPath(shard, palette.ink, style = Stroke(2f, join = StrokeJoin.Round))
                drawCircle(Color.White.copy(alpha = 0.78f), 2f * s, Offset(pos.x - 2f * s, pos.y - 12f * s))
            }
            // W6 Forge / W7 Storm: mini glowing vents or spark pylons
            else -> {
                val glowCol = if (worldIndex == 5) Color(0xFFF97316) else Color(0xFF38BDF8)
                drawRoundRect(Color(0xFF334155), Offset(pos.x - 5f * s, pos.y - 13f * s), Size(10f * s, 14f * s), CornerRadius(3f, 3f))
                drawRoundRect(palette.ink, Offset(pos.x - 5f * s, pos.y - 13f * s), Size(10f * s, 14f * s), CornerRadius(3f, 3f), style = Stroke(2f))
                val r = (4f + sin(timeSec * 4.5f + i) * 1.4f) * s
                drawCircle(glowCol, r, Offset(pos.x, pos.y - 14f * s))
                drawCircle(Color.White, r * 0.45f, Offset(pos.x, pos.y - 14f * s))
            }
        }
    }
}

/**
 * Unique animated ambient particles floating across each World's sky diorama.
 */
fun DrawScope.drawIslandAmbientParticles(
    worldIndex: Int,
    timeSec: Float
) {
    val w = size.width
    val h = size.height
    val color = when (worldIndex % 10) {
        0 -> Color(0xFFFFF59D) // Sunlit pollen
        1 -> Color(0xFFFDE68A) // Canyon sparkles
        2 -> Color(0xFFFFFFFF) // Snowflakes
        3 -> Color(0xFF99F6E4) // Jungle fireflies
        4 -> Color(0xFFDDD6FE) // Dusk motes
        5 -> Color(0xFFFB923C) // Forge embers
        6 -> Color(0xFF7DD3FC) // Storm sparks
        7 -> Color(0xFFBEF264) // Toxic bubbles
        8 -> Color(0xFFFDA4AF) // Crimson petals
        else -> Color(0xFFFDE047) // Mythic starlight
    }
    val rises = worldIndex in listOf(3, 5, 7, 9)
    val count = 18
    for (i in 0 until count) {
        val baseX = ((i * 173 + worldIndex * 37) % 1000) / 1000f * w
        val sway = sin(timeSec * (1.2f + (i % 3) * 0.4f) + i * 1.1f) * 14f
        val speed = 0.08f + (i % 4) * 0.025f
        val progress = ((i * 0.13f + timeSec * speed) % 1f)
        val y = if (rises) h * (1f - progress) else h * progress
        val r = (2.2f + (i % 3) * 1.3f)
        val alpha = (0.35f + 0.45f * sin(progress * Math.PI.toFloat())).coerceIn(0f, 0.85f)
        drawCircle(color.copy(alpha = alpha), radius = r, center = Offset(baseX + sway, y))
    }
}

private fun DrawScope.drawMiniIsland(
    center: Offset,
    rx: Float,
    ry: Float,
    cliffH: Float,
    palette: IslandPalette
) {
    // Shadow
    drawOval(
        Color.Black.copy(alpha = 0.25f),
        topLeft = Offset(center.x - rx, center.y - ry + cliffH + 8f),
        size = Size(rx * 2f, ry * 2f)
    )
    // 3D Cliff bottom
    drawOval(
        palette.islandCliff,
        topLeft = Offset(center.x - rx, center.y - ry + cliffH),
        size = Size(rx * 2f, ry * 2f)
    )
    drawOval(
        palette.ink,
        topLeft = Offset(center.x - rx, center.y - ry + cliffH),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 3.5f)
    )
    // Sunlit top
    drawOval(
        Brush.verticalGradient(listOf(palette.islandHighlight, palette.islandTop), startY = center.y - ry, endY = center.y + ry),
        topLeft = Offset(center.x - rx, center.y - ry),
        size = Size(rx * 2f, ry * 2f)
    )
    drawOval(
        palette.ink,
        topLeft = Offset(center.x - rx, center.y - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 3.5f)
    )
}

/**
 * Draws an arched cartoon level doorway matching the iconic Devil-style map nodes.
 */
fun DrawScope.drawArchedDoorway(
    palette: IslandPalette,
    isBoss: Boolean,
    isCleared: Boolean,
    isFrontier: Boolean,
    isUnlocked: Boolean,
    canUnlockWithAd: Boolean,
    bounceOffset: Float,
    timeSec: Float = 0f
) {
    val w = size.width
    val h = size.height
    val doorW = if (isBoss) w * 0.78f else w * 0.64f
    val doorH = if (isBoss) h * 0.74f else h * 0.66f
    val dx = (w - doorW) * 0.5f
    val dy = (h - doorH) * 0.62f + bounceOffset

    val archPath = Path().apply {
        moveTo(dx, dy + doorH)
        lineTo(dx, dy + doorW * 0.5f)
        cubicTo(dx, dy, dx + doorW, dy, dx + doorW, dy + doorW * 0.5f)
        lineTo(dx + doorW, dy + doorH)
        close()
    }

    val center = Offset(w * 0.5f, dy + doorH * 0.52f)

    // Hero rotating sunburst halo + pulsing ground ring behind active frontier door!
    if (isFrontier) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFF59D).copy(alpha = 0.88f), Color(0xFFFACC15).copy(alpha = 0.25f), Color.Transparent),
                center = center,
                radius = doorW * 1.35f
            ),
            radius = doorW * 1.35f,
            center = center
        )
        rotate(degrees = timeSec * 45f, pivot = center) {
            for (r in 0 until 8) {
                drawArc(
                    color = Color(0xFFFFFDE7).copy(alpha = 0.45f),
                    startAngle = r * 45f,
                    sweepAngle = 18f,
                    useCenter = true,
                    topLeft = Offset(center.x - doorW * 1.05f, center.y - doorW * 1.05f),
                    size = Size(doorW * 2.1f, doorW * 2.1f)
                )
            }
        }
        val ringR = doorW * (0.68f + 0.14f * sin(timeSec * 5f))
        drawOval(
            color = Color(0xFFFFF59D).copy(alpha = 0.88f),
            topLeft = Offset(w * 0.5f - ringR, dy + doorH - 8f),
            size = Size(ringR * 2f, 16f),
            style = Stroke(width = 3f)
        )
    } else if (canUnlockWithAd) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF38BDF8).copy(alpha = 0.68f), Color.Transparent),
                center = center,
                radius = doorW * 1.08f
            ),
            radius = doorW * 1.08f,
            center = center
        )
    } else if (isCleared) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF4ADE80).copy(alpha = 0.42f), Color.Transparent),
                center = center,
                radius = doorW * 0.92f
            ),
            radius = doorW * 0.92f,
            center = center
        )
    }

    // Ground contact shadow ellipse
    drawOval(
        color = palette.ink.copy(alpha = 0.28f),
        topLeft = Offset(dx - 6f, dy + doorH - 6f),
        size = Size(doorW + 12f, 12f)
    )

    // Boss devil horns & twin flickering mini torches around Door 10!
    if (isBoss) {
        val leftHorn = Path().apply {
            moveTo(dx + doorW * 0.16f, dy + doorW * 0.18f)
            quadraticTo(dx - doorW * 0.12f, dy - doorH * 0.20f, dx + doorW * 0.12f, dy - doorH * 0.32f)
            quadraticTo(dx + doorW * 0.22f, dy - doorH * 0.06f, dx + doorW * 0.34f, dy + doorW * 0.04f)
            close()
        }
        val rightHorn = Path().apply {
            moveTo(dx + doorW * 0.84f, dy + doorW * 0.18f)
            quadraticTo(dx + doorW * 1.12f, dy - doorH * 0.20f, dx + doorW * 0.88f, dy - doorH * 0.32f)
            quadraticTo(dx + doorW * 0.78f, dy - doorH * 0.06f, dx + doorW * 0.66f, dy + doorW * 0.04f)
            close()
        }
        val hornBrush = if (isUnlocked) {
            Brush.verticalGradient(listOf(Color(0xFFFFA5A5), Color(0xFFEF4444)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFF94A3B8), palette.doorDark))
        }
        drawPath(leftHorn, hornBrush)
        drawPath(rightHorn, hornBrush)
        drawPath(leftHorn, palette.ink, style = Stroke(width = 3f, join = StrokeJoin.Round))
        drawPath(rightHorn, palette.ink, style = Stroke(width = 3f, join = StrokeJoin.Round))

        // Twin mini flickering torches flanking the Boss Gate
        val flameFlicker = sin(timeSec * 12f) * 2.2f
        for (tx in listOf(dx - 5f, dx + doorW + 5f)) {
            val ty = dy + doorH * 0.56f
            drawRect(Color(0xFF78350F), Offset(tx - 2.5f, ty), Size(5f, 12f))
            drawRect(palette.ink, Offset(tx - 2.5f, ty), Size(5f, 12f), style = Stroke(1.6f))
            if (isUnlocked) {
                drawCircle(Color(0xFFF97316), 5.5f + flameFlicker * 0.25f, Offset(tx, ty - 2f))
                drawCircle(Color(0xFFFDE047), 3.2f, Offset(tx, ty - 2.5f))
            } else {
                drawCircle(Color(0xFF64748B), 3.5f, Offset(tx, ty - 1f))
            }
        }
    }

    // 3D Extruded Bevel Side Wall behind the doorway
    val extrudePath = Path().apply {
        moveTo(dx + 4.5f, dy + doorH - 1f)
        lineTo(dx + 4.5f, dy + doorW * 0.5f - 2f)
        cubicTo(dx + 4.5f, dy - 3f, dx + doorW + 4.5f, dy - 3f, dx + doorW + 4.5f, dy + doorW * 0.5f - 2f)
        lineTo(dx + doorW + 4.5f, dy + doorH - 1f)
        close()
    }
    drawPath(extrudePath, palette.ink.copy(alpha = 0.68f))

    // Outer door rim
    val rimBrush = when {
        isFrontier -> Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFF59E0B)))
        isCleared -> Brush.verticalGradient(listOf(Color(0xFF86EFAC), Color(0xFF16A34A)))
        isUnlocked -> Brush.verticalGradient(listOf(Color(0xFFFDE68A), palette.doorDarkRim))
        canUnlockWithAd -> Brush.verticalGradient(listOf(Color(0xFF7DD3FC), Color(0xFF0284C7)))
        else -> Brush.verticalGradient(listOf(palette.doorDarkRim, palette.doorDark))
    }
    drawPath(archPath, rimBrush)

    // Small keystone jewel at top of arch
    if (isBoss || isFrontier || isCleared) {
        val gemColor = when {
            isFrontier -> Color(0xFFFFEE58)
            isCleared -> Color(0xFF4ADE80)
            else -> Color(0xFFFF6B6B)
        }
        drawCircle(palette.ink, 5.2f, Offset(w * 0.5f, dy + 2.5f))
        drawCircle(gemColor, 3.2f, Offset(w * 0.5f, dy + 2.5f))
        drawCircle(Color.White.copy(alpha = 0.85f), 1.3f, Offset(w * 0.5f - 1f, dy + 1.5f))
    }

    // Inner recessed doorway opening
    val inset = if (isBoss) 7.5f else 5.2f
    val innerArch = Path().apply {
        moveTo(dx + inset, dy + doorH - 2f)
        lineTo(dx + inset, dy + doorW * 0.5f)
        cubicTo(dx + inset, dy + inset, dx + doorW - inset, dy + inset, dx + doorW - inset, dy + doorW * 0.5f)
        lineTo(dx + doorW - inset, dy + doorH - 2f)
        close()
    }
    val innerFill = when {
        isFrontier -> Brush.verticalGradient(listOf(Color(0xFFFFFFF0), Color(0xFFFFEE58), Color(0xFFF59E0B)))
        isCleared -> Brush.verticalGradient(listOf(Color(0xFFDCFCE7), Color(0xFF4ADE80), Color(0xFF16A34A)))
        isUnlocked -> Brush.verticalGradient(listOf(Color(0xFF92400E), Color(0xFF78350F), palette.doorDark))
        canUnlockWithAd -> Brush.verticalGradient(listOf(Color(0xFFE0F2FE), Color(0xFF38BDF8), Color(0xFF0284C7)))
        else -> Brush.verticalGradient(listOf(palette.doorDark, palette.ink.copy(alpha = 0.88f)))
    }
    drawPath(innerArch, innerFill)

    // Subtle interior texture / lock motif so every state reads instantly
    when {
        isFrontier || isCleared || canUnlockWithAd -> {
            // 3D glossy highlight strip inside open glowing portal arches
            drawLine(
                color = Color.White.copy(alpha = 0.72f),
                start = Offset(dx + inset + 4.5f, dy + doorW * 0.44f),
                end = Offset(dx + inset + 4.5f, dy + doorH - 10f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
            // Twinkling sparkle dot inside portal
            val sp = (sin(timeSec * 6f) * 0.5f + 0.5f)
            drawCircle(
                Color.White.copy(alpha = 0.4f + 0.55f * sp),
                radius = 2f + 1.8f * sp,
                center = Offset(dx + doorW - inset - 8f, dy + doorH * 0.42f)
            )
        }
        isUnlocked -> {
            // Warm wooden plank line + tiny gold doorknob
            drawLine(
                color = palette.ink.copy(alpha = 0.4f),
                start = Offset(w * 0.5f, dy + inset + 3f),
                end = Offset(w * 0.5f, dy + doorH - 4f),
                strokeWidth = 1.6f
            )
            drawCircle(Color(0xFFFDE047), 2.8f, Offset(dx + doorW - inset - 6f, dy + doorH * 0.62f))
        }
        else -> {
            // Minimal iron keyhole / lock silhouette on locked doors
            val lx = w * 0.5f
            val ly = dy + doorH * 0.48f
            drawCircle(Color.White.copy(alpha = 0.35f), 4.2f, Offset(lx, ly - 3f), style = Stroke(2f))
            drawRoundRect(
                Color.White.copy(alpha = 0.38f),
                topLeft = Offset(lx - 5.5f, ly - 1.5f),
                size = Size(11f, 9f),
                cornerRadius = CornerRadius(2.5f, 2.5f)
            )
        }
    }

    // Crisp comic ink outline
    drawPath(archPath, palette.ink, style = Stroke(width = if (isBoss) 3.8f else 3f, join = StrokeJoin.Round))

    // Bouncing downward golden crown/pointer hovering above active frontier door!
    if (isFrontier) {
        val py = dy - 16f + bounceOffset * 1.4f
        val tri = Path().apply {
            moveTo(w * 0.5f - 11f, py - 10f)
            lineTo(w * 0.5f + 11f, py - 10f)
            lineTo(w * 0.5f, py + 4f)
            close()
        }
        drawPath(tri, Brush.verticalGradient(listOf(Color(0xFFFFFDE7), Color(0xFFFFC107))))
        drawPath(tri, palette.ink, style = Stroke(width = 2.6f, join = StrokeJoin.Round))
        drawLine(
            color = Color.White.copy(alpha = 0.85f),
            start = Offset(w * 0.5f - 5f, py - 7f),
            end = Offset(w * 0.5f + 3f, py - 7f),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Draws the cute gray comic tombstone skull icon on the floating deaths island.
 */
fun DrawScope.drawTombstoneSkull() {
    val w = size.width
    val h = size.height
    val tw = w * 0.62f
    val th = h * 0.78f
    val tx = (w - tw) * 0.5f
    val ty = (h - th) * 0.6f

    val stone = Path().apply {
        moveTo(tx, ty + th)
        lineTo(tx, ty + tw * 0.42f)
        cubicTo(tx, ty, tx + tw, ty, tx + tw, ty + tw * 0.42f)
        lineTo(tx + tw, ty + th)
        close()
    }
    drawPath(stone, Brush.verticalGradient(listOf(Color(0xFFCBD5E1), Color(0xFF64748B))))
    drawPath(stone, Color(0xFF1E293B), style = Stroke(width = 2.8f, join = StrokeJoin.Round))

    // Little cartoon skull carved in center
    val cx = w * 0.5f
    val cy = ty + th * 0.46f
    val r = tw * 0.28f
    drawCircle(Color(0xFF334155), radius = r, center = Offset(cx, cy))
    drawCircle(Color(0xFFE2E8F0), radius = r * 0.26f, center = Offset(cx - r * 0.36f, cy - r * 0.08f))
    drawCircle(Color(0xFFE2E8F0), radius = r * 0.26f, center = Offset(cx + r * 0.36f, cy - r * 0.08f))
    drawRoundRect(
        Color(0xFF334155),
        topLeft = Offset(cx - r * 0.52f, cy + r * 0.55f),
        size = Size(r * 1.04f, r * 0.42f),
        cornerRadius = CornerRadius(3f, 3f)
    )
}
