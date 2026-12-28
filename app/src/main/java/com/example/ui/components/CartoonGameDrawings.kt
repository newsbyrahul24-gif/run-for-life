package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import com.example.game.PlatformKind
import com.example.game.SpikeDirection
import com.example.ui.theme.WorldBiome
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

private val Ink = Color(0xFF1B2432)

fun DrawScope.drawCartoonSkyCelestial(
    biome: WorldBiome,
    timeSec: Float,
    screenWidth: Float,
    screenHeight: Float,
    scale: Float
) {
    if (!biome.isHardcore && biome.worldIndex <= 3) {
        // Joyful sunny cartoon Sun with gentle rotating rays
        val sunX = screenWidth * 0.82f
        val sunY = screenHeight * 0.22f
        val coreR = 34f * scale

        // Outer soft halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF59D).copy(alpha = 0.55f), Color.Transparent),
                center = Offset(sunX, sunY),
                radius = coreR * 3.2f
            ),
            radius = coreR * 3.2f,
            center = Offset(sunX, sunY)
        )
        // Rotating cartoon sunbeams
        rotate(degrees = (timeSec * 12f) % 360f, pivot = Offset(sunX, sunY)) {
            val rayCount = 10
            for (i in 0 until rayCount) {
                val angle = Math.toRadians((i * (360.0 / rayCount)))
                val r1 = coreR * 1.24f
                val r2 = coreR * (if (i % 2 == 0) 1.72f else 1.52f)
                drawLine(
                    color = Color(0xFFFFEA61).copy(alpha = 0.72f),
                    start = Offset(sunX + (cos(angle) * r1).toFloat(), sunY + (sin(angle) * r1).toFloat()),
                    end = Offset(sunX + (cos(angle) * r2).toFloat(), sunY + (sin(angle) * r2).toFloat()),
                    strokeWidth = 6f * scale,
                    cap = StrokeCap.Round
                )
            }
        }
        // Main sun body + soft comic rim
        drawCircle(Color(0xFFFFD43B), radius = coreR, center = Offset(sunX, sunY))
        drawCircle(Color(0xFFFFF9DB), radius = coreR * 0.65f, center = Offset(sunX - coreR * 0.16f, sunY - coreR * 0.16f))
        drawCircle(Color(0xFFF59F00).copy(alpha = 0.45f), radius = coreR, center = Offset(sunX, sunY), style = Stroke(width = 2.5f * scale))
    } else {
        // Dramatic twinkling cartoon stars + glowing Moon / Eclipse ring
        for (i in 0 until 26) {
            val sx = ((i * 197 + 43) % 1000) / 1000f * screenWidth
            val sy = ((i * 89 + 29) % 480) / 1000f * screenHeight
            val twinkle = 0.45f + 0.55f * abs(sin(timeSec * 2.1f + i * 1.3f))
            val sr = ((i % 3) + 1.5f) * 1.4f * scale
            drawCircle(Color.White.copy(alpha = twinkle), radius = sr, center = Offset(sx, sy))
        }
        val mx = screenWidth * 0.80f
        val my = screenHeight * 0.22f
        val mr = 30f * scale
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(biome.accent.copy(alpha = 0.45f), Color.Transparent),
                center = Offset(mx, my),
                radius = mr * 3.0f
            ),
            radius = mr * 3.0f,
            center = Offset(mx, my)
        )
        drawCircle(biome.cloudColor, radius = mr, center = Offset(mx, my))
        drawCircle(biome.skyTop.copy(alpha = 0.88f), radius = mr * 0.80f, center = Offset(mx + mr * 0.34f, my - mr * 0.14f))
    }
}

fun DrawScope.drawCartoonClouds(
    cameraX: Float,
    scale: Float,
    screenWidth: Float,
    screenHeight: Float,
    cloudColor: Color,
    shadeColor: Color
) {
    val span = 560f * scale
    val parallaxOffset = (cameraX * 0.18f * scale) % span
    val startTile = -1
    val endTile = ((screenWidth + span) / span).toInt() + 1

    for (tile in startTile..endTile) {
        val baseX = tile * span - parallaxOffset
        drawSingleCartoonCloud(baseX + 55f * scale, screenHeight * 0.18f, 10.5f * scale, cloudColor, shadeColor)
        drawSingleCartoonCloud(baseX + 305f * scale, screenHeight * 0.30f, 7.8f * scale, cloudColor, shadeColor)
    }
}

private fun DrawScope.drawSingleCartoonCloud(
    x: Float,
    y: Float,
    u: Float,
    cloudColor: Color,
    shadeColor: Color
) {
    val inkAlpha = Ink.copy(alpha = 0.24f)
    // Back shadow puffs
    drawCircle(shadeColor.copy(alpha = 0.88f), radius = u * 2.1f, center = Offset(x + u * 2.2f, y + u * 2.2f))
    drawCircle(shadeColor.copy(alpha = 0.88f), radius = u * 2.6f, center = Offset(x + u * 5.0f, y + u * 1.5f))
    drawCircle(shadeColor.copy(alpha = 0.88f), radius = u * 2.0f, center = Offset(x + u * 7.8f, y + u * 2.3f))
    // Crisp white main puffs
    drawCircle(cloudColor, radius = u * 1.95f, center = Offset(x + u * 2.2f, y + u * 1.95f))
    drawCircle(cloudColor, radius = u * 2.55f, center = Offset(x + u * 5.0f, y + u * 1.25f))
    drawCircle(cloudColor, radius = u * 1.85f, center = Offset(x + u * 7.8f, y + u * 2.05f))
    drawRoundRect(
        color = cloudColor,
        topLeft = Offset(x + u * 1.4f, y + u * 1.5f),
        size = Size(u * 7.2f, u * 2.25f),
        cornerRadius = CornerRadius(u * 1.1f, u * 1.1f)
    )
    // Subtle bottom shadow strip
    drawRoundRect(
        color = shadeColor.copy(alpha = 0.55f),
        topLeft = Offset(x + u * 1.2f, y + u * 3.1f),
        size = Size(u * 7.6f, u * 0.65f),
        cornerRadius = CornerRadius(u * 0.35f, u * 0.35f)
    )
    // Subtle comic outline arcs
    drawCircle(inkAlpha, radius = u * 2.55f, center = Offset(x + u * 5.0f, y + u * 1.25f), style = Stroke(width = 1.6f))
}

fun DrawScope.drawCartoonMountains(
    cameraX: Float,
    scale: Float,
    screenWidth: Float,
    screenHeight: Float,
    color: Color,
    highlightColor: Color,
    speed: Float,
    peakH: Float
) {
    val span = 290f * scale
    val parallax = cameraX * speed * scale
    val firstIdx = floor((parallax - span) / span).toInt()
    val count = (screenWidth / span).toInt() + 4
    val baseY = screenHeight * 0.92f

    val path = Path()
    path.moveTo(0f, screenHeight)
    for (i in 0 until count) {
        val idx = firstIdx + i
        val xLeft = idx * span - parallax
        val hMod = (0.72f + (abs(idx * 29) % 4) * 0.16f) * peakH * scale
        val cx = xLeft + span * 0.5f
        val peakY = baseY - hMod
        if (i == 0) path.lineTo(xLeft, baseY)
        path.quadraticTo(xLeft + span * 0.25f, peakY, cx, peakY)
        path.quadraticTo(xLeft + span * 0.75f, peakY, xLeft + span, baseY)
    }
    path.lineTo(screenWidth, screenHeight)
    path.close()
    drawPath(path, color)
    drawPath(path, highlightColor.copy(alpha = 0.26f), style = Stroke(width = 3f * scale))
}

fun DrawScope.drawCartoonForegroundHills(
    cameraX: Float,
    scale: Float,
    screenWidth: Float,
    screenHeight: Float,
    backColor: Color,
    frontColor: Color,
    accentColor: Color
) {
    val step = 64f * scale
    val parallax = cameraX * 0.36f * scale
    val firstIdx = floor((parallax - step * 2f) / step).toInt()
    val count = (screenWidth / step).toInt() + 5

    // Back rounded hills + stylized cartoon trees
    for (i in 0 until count) {
        val idx = firstIdx + i
        val cx = idx * step - parallax
        val h = (66f + ((abs(idx * 37) % 4) * 12f)) * scale
        val r = (44f + ((abs(idx * 19) % 3) * 9f)) * scale
        drawCircle(backColor, radius = r, center = Offset(cx, screenHeight - h + r * 0.45f))
        drawCircle(Ink.copy(alpha = 0.18f), radius = r, center = Offset(cx, screenHeight - h + r * 0.45f), style = Stroke(width = 2f * scale))
    }
    drawRect(backColor, topLeft = Offset(0f, screenHeight - 36f * scale), size = Size(screenWidth, 36f * scale))

    // Front bright rounded bushes with tiny flower/accent dots
    for (i in 0 until count) {
        val idx = firstIdx + i
        val cx = idx * step + step * 0.45f - parallax
        val h = (42f + ((abs(idx * 53) % 3) * 10f)) * scale
        val r = (34f + ((abs(idx * 23) % 3) * 7f)) * scale
        drawCircle(frontColor, radius = r, center = Offset(cx, screenHeight - h + r * 0.50f))
        if (abs(idx) % 2 == 0) {
            drawCircle(accentColor.copy(alpha = 0.85f), radius = 3.2f * scale, center = Offset(cx - r * 0.25f, screenHeight - h + r * 0.05f))
            drawCircle(Color.White.copy(alpha = 0.8f), radius = 2.6f * scale, center = Offset(cx + r * 0.22f, screenHeight - h + r * 0.18f))
        }
    }
    drawRect(frontColor, topLeft = Offset(0f, screenHeight - 22f * scale), size = Size(screenWidth, 22f * scale))
}

fun DrawScope.drawCartoonPlatform(
    platX: Float,
    platY: Float,
    platW: Float,
    platH: Float,
    scale: Float,
    kind: PlatformKind,
    triggered: Boolean,
    seed: Int,
    biome: WorldBiome
) {
    val cr = CornerRadius(10f * scale, 10f * scale)
    val isCrumble = kind == PlatformKind.COLLAPSING
    val isSlide = kind == PlatformKind.SLIDING

    val bodyColor = when {
        isCrumble -> Color(0xFFB45309)
        isSlide -> Color(0xFF475569)
        else -> biome.bodyColor
    }
    val capColor = when {
        isCrumble -> Color(0xFFFBBF24)
        isSlide -> Color(0xFF38BDF8)
        else -> biome.topCap
    }
    val capEdgeColor = when {
        isCrumble -> Color(0xFFD97706)
        isSlide -> Color(0xFF0284C7)
        else -> biome.topEdge
    }

    // Soft drop shadow offset
    drawRoundRect(
        color = Ink.copy(alpha = 0.26f),
        topLeft = Offset(platX + 2f * scale, platY + 5f * scale),
        size = Size(platW, platH),
        cornerRadius = cr
    )

    // Main chunky rounded body
    drawRoundRect(
        color = bodyColor,
        topLeft = Offset(platX, platY),
        size = Size(platW, platH),
        cornerRadius = cr
    )

    // Inner cartoon brick/pebble shading
    val speckStep = 36f * scale
    val capH = 14f * scale
    val brickW = 18f * scale
    val brickH = 10f * scale
    if (platH > capH + brickH + 8f * scale) {
        val cols = (platW / speckStep).toInt()
        val rows = ((platH - capH) / (26f * scale)).toInt().coerceAtLeast(1)
        for (r in 0 until rows) {
            for (c in 0..cols) {
                val hash = abs((c * 73856093) xor (r * 19349663) xor (seed * 83492791))
                val sx = platX + c * speckStep + (hash % 14) * scale
                val sy = platY + capH + 8f * scale + r * 24f * scale + ((hash / 19) % 8) * scale
                if (sx + brickW <= platX + platW - 4f * scale && sy + brickH <= platY + platH - 6f * scale) {
                    drawRoundRect(
                        color = if (isCrumble) Color(0xFF92400E) else if (isSlide) Color(0xFF334155) else biome.bodySpeck,
                        topLeft = Offset(sx, sy),
                        size = Size(brickW, brickH),
                        cornerRadius = CornerRadius(4f * scale, 4f * scale)
                    )
                }
            }
        }
    }

    // Vibrant biome top cap
    drawRoundRect(
        color = capColor,
        topLeft = Offset(platX, platY),
        size = Size(platW, capH + 2f * scale),
        cornerRadius = cr
    )
    // Glossy cartoon top sheen highlight strip
    drawRoundRect(
        color = Color.White.copy(alpha = 0.36f),
        topLeft = Offset(platX + 6f * scale, platY + 2.5f * scale),
        size = Size((platW - 12f * scale).coerceAtLeast(0f), 4.5f * scale),
        cornerRadius = CornerRadius(3f * scale, 3f * scale)
    )

    // Scalloped cartoon turf/icing drips along the bottom of the top cap
    val dripW = 18f * scale
    var dx = platX + 2f * scale
    var idx = 0
    while (dx < platX + platW - 6f * scale) {
        val w = minOf(dripW, platX + platW - dx - 2f * scale)
        val r = (if (idx % 2 == 0) 6.5f else 4.5f) * scale
        drawCircle(color = capEdgeColor, radius = r, center = Offset(dx + w * 0.5f, platY + capH + 1f * scale))
        dx += dripW
        idx++
    }

    // Special visual affordances for trap platforms
    if (isCrumble) {
        // Bold diagonal hazard warning stripes
        val stripeStep = 22f * scale
        var sx = platX + 6f * scale
        while (sx < platX + platW - 10f * scale) {
            drawLine(
                color = Ink.copy(alpha = 0.32f),
                start = Offset(sx, platY + 3f * scale),
                end = Offset(sx + 8f * scale, platY + capH),
                strokeWidth = 3f * scale,
                cap = StrokeCap.Round
            )
            sx += stripeStep
        }
        if (triggered) {
            // Comic crack lightning bolt
            val crack = Path().apply {
                moveTo(platX + platW * 0.30f, platY + 2f * scale)
                lineTo(platX + platW * 0.42f, platY + 14f * scale)
                lineTo(platX + platW * 0.36f, platY + 24f * scale)
                lineTo(platX + platW * 0.52f, platY + (platH - 4f * scale).coerceAtMost(38f * scale))
            }
            drawPath(crack, Ink, style = Stroke(width = 3f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    } else if (isSlide) {
        // Glowing golden rail bolts + directional arrow hints
        drawCircle(Color(0xFFFFD43B), radius = 3.5f * scale, center = Offset(platX + 10f * scale, platY + capH + 8f * scale))
        drawCircle(Color(0xFFFFD43B), radius = 3.5f * scale, center = Offset(platX + platW - 10f * scale, platY + capH + 8f * scale))
        drawCircle(Ink, radius = 3.5f * scale, center = Offset(platX + 10f * scale, platY + capH + 8f * scale), style = Stroke(width = 1.4f * scale))
        drawCircle(Ink, radius = 3.5f * scale, center = Offset(platX + platW - 10f * scale, platY + capH + 8f * scale), style = Stroke(width = 1.4f * scale))
    }

    // Signature thick comic ink outline around entire platform
    drawRoundRect(
        color = Ink,
        topLeft = Offset(platX, platY),
        size = Size(platW, platH),
        cornerRadius = cr,
        style = Stroke(width = 2.8f * scale)
    )
}

fun DrawScope.drawCartoonSpikes(
    x: Float,
    baseY: Float,
    width: Float,
    activeHeight: Float,
    direction: SpikeDirection,
    scale: Float
) {
    if (activeHeight <= 1f) return
    val teeth = maxOf(2, (width / 26f).toInt())
    val toothW = width / teeth
    for (t in 0 until teeth) {
        val sx = (x + t * toothW) * scale
        val sw = toothW * scale
        val sh = activeHeight * scale
        val by = baseY * scale
        val tipY = if (direction == SpikeDirection.UP) by - sh else by + sh
        val midX = sx + sw / 2f

        val fullTri = Path().apply {
            moveTo(sx + 1f * scale, by)
            lineTo(midX, tipY)
            lineTo(sx + sw - 1f * scale, by)
            close()
        }
        val leftFace = Path().apply {
            moveTo(sx + 1f * scale, by)
            lineTo(midX, tipY)
            lineTo(midX, by)
            close()
        }
        val rightFace = Path().apply {
            moveTo(midX, by)
            lineTo(midX, tipY)
            lineTo(sx + sw - 1f * scale, by)
            close()
        }
        drawPath(leftFace, Color(0xFFFF6B6B))
        drawPath(rightFace, Color(0xFFC92A2A))
        // Crisp metallic glint highlight
        drawLine(
            color = Color.White.copy(alpha = 0.72f),
            start = Offset(sx + sw * 0.28f, by - (if (direction == SpikeDirection.UP) sh * 0.28f else -sh * 0.28f)),
            end = Offset(midX - sw * 0.08f, tipY + (if (direction == SpikeDirection.UP) sh * 0.22f else -sh * 0.22f)),
            strokeWidth = 2f * scale,
            cap = StrokeCap.Round
        )
        drawPath(fullTri, Ink, style = Stroke(width = 2.4f * scale, join = StrokeJoin.Round))
    }
}

fun DrawScope.drawCartoonCrusher(
    cx: Float,
    cy: Float,
    cw: Float,
    ch: Float,
    triggered: Boolean,
    scale: Float
) {
    val cr = CornerRadius(10f * scale, 10f * scale)
    val depthX = 6f * scale
    // Heavy 3D drop shadow
    drawRoundRect(Ink.copy(alpha = 0.28f), Offset(cx + depthX + 2f * scale, cy + 7f * scale), Size(cw, ch), cr)
    // 3D Extruded right side stone bevel
    drawRoundRect(Color(0xFF334155), Offset(cx + depthX, cy + 2f * scale), Size(cw, ch), cr)
    drawRoundRect(Ink, Offset(cx + depthX, cy + 2f * scale), Size(cw, ch), cr, style = Stroke(width = 2.4f * scale))
    // Main front stone body
    drawRoundRect(Color(0xFF475569), Offset(cx, cy), Size(cw, ch), cr)
    // Inner lighter bevel face
    drawRoundRect(
        color = Color(0xFF64748B),
        topLeft = Offset(cx + 5f * scale, cy + 5f * scale),
        size = Size((cw - 10f * scale).coerceAtLeast(0f), (ch - 20f * scale).coerceAtLeast(0f)),
        cornerRadius = CornerRadius(6f * scale, 6f * scale)
    )
    // Bottom hazard slam teeth strip
    drawRoundRect(
        color = Color(0xFFFFC82C),
        topLeft = Offset(cx + 2f * scale, cy + ch - 13f * scale),
        size = Size((cw - 4f * scale).coerceAtLeast(0f), 11f * scale),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )
    var sx = cx + 8f * scale
    while (sx < cx + cw - 10f * scale) {
        drawLine(
            color = Ink,
            start = Offset(sx, cy + ch - 12f * scale),
            end = Offset(sx + 6f * scale, cy + ch - 2f * scale),
            strokeWidth = 3f * scale
        )
        sx += 13f * scale
    }
    // Angry cartoon Thwomp face!
    val eyeY = cy + ch * 0.42f
    val eyeR = (cw * 0.12f).coerceAtLeast(4f * scale)
    val leftEyeX = cx + cw * 0.32f
    val rightEyeX = cx + cw * 0.68f
    val irisColor = if (triggered) Color(0xFFFF4D4D) else Color(0xFF1B2432)

    drawCircle(Color.White, radius = eyeR, center = Offset(leftEyeX, eyeY))
    drawCircle(Color.White, radius = eyeR, center = Offset(rightEyeX, eyeY))
    drawCircle(irisColor, radius = eyeR * 0.55f, center = Offset(leftEyeX, eyeY + eyeR * 0.1f))
    drawCircle(irisColor, radius = eyeR * 0.55f, center = Offset(rightEyeX, eyeY + eyeR * 0.1f))
    drawCircle(Ink, radius = eyeR, center = Offset(leftEyeX, eyeY), style = Stroke(width = 2f * scale))
    drawCircle(Ink, radius = eyeR, center = Offset(rightEyeX, eyeY), style = Stroke(width = 2f * scale))
    // Angry furrowed eyebrows
    drawLine(Ink, Offset(leftEyeX - eyeR, eyeY - eyeR * 0.95f), Offset(leftEyeX + eyeR * 0.85f, eyeY - eyeR * 0.35f), strokeWidth = 3.2f * scale, cap = StrokeCap.Round)
    drawLine(Ink, Offset(rightEyeX + eyeR, eyeY - eyeR * 0.95f), Offset(rightEyeX - eyeR * 0.85f, eyeY - eyeR * 0.35f), strokeWidth = 3.2f * scale, cap = StrokeCap.Round)
    // Comic outer outline
    drawRoundRect(Ink, Offset(cx, cy), Size(cw, ch), cr, style = Stroke(width = 3f * scale))
}

fun DrawScope.drawCartoonSaw(
    cx: Float,
    cy: Float,
    r: Float,
    rotationDeg: Float,
    scale: Float
) {
    // Soft 3D cast shadow offset behind spinning blade
    drawCircle(Ink.copy(alpha = 0.28f), radius = r * 0.96f, center = Offset(cx + 3.5f * scale, cy + 4.5f * scale))
    // Spinning motion-blur danger ring
    drawCircle(Color(0xFFFF4D4D).copy(alpha = 0.18f), radius = r * 1.24f, center = Offset(cx, cy))
    rotate(degrees = rotationDeg, pivot = Offset(cx, cy)) {
        val teeth = 10
        val bladePath = Path()
        for (i in 0 until teeth * 2) {
            val rad = if (i % 2 == 0) r * 1.08f else r * 0.72f
            val angle = Math.toRadians(i * (180.0 / teeth))
            val px = cx + (cos(angle) * rad).toFloat()
            val py = cy + (sin(angle) * rad).toFloat()
            if (i == 0) bladePath.moveTo(px, py) else bladePath.lineTo(px, py)
        }
        bladePath.close()

        // Metallic blade fill + glossy specular crescent
        drawPath(bladePath, Brush.radialGradient(listOf(Color(0xFFF8FAFC), Color(0xFF94A3B8)), center = Offset(cx - r * 0.2f, cy - r * 0.2f), radius = r * 1.2f))
        drawPath(bladePath, Ink, style = Stroke(width = 2.6f * scale, join = StrokeJoin.Round))
        // Red spinning warning ring
        drawCircle(Color(0xFFFF4D4D), radius = r * 0.56f, center = Offset(cx, cy))
        drawCircle(Ink, radius = r * 0.56f, center = Offset(cx, cy), style = Stroke(width = 2f * scale))
        // Golden 3D center hub bolt
        drawCircle(Color(0xFFFFD43B), radius = r * 0.28f, center = Offset(cx, cy))
        drawCircle(Color.White, radius = r * 0.11f, center = Offset(cx - r * 0.08f, cy - r * 0.08f))
        drawCircle(Ink, radius = r * 0.28f, center = Offset(cx, cy), style = Stroke(width = 2f * scale))
    }
}

fun DrawScope.drawCartoonExitDoor(
    dx: Float,
    dy: Float,
    dw: Float,
    dh: Float,
    scale: Float,
    isBossStage: Boolean,
    timeSec: Float
) {
    val pulse = 0.85f + 0.15f * sin(timeSec * 4.5f)
    val frameThick = 6.5f * scale

    // Radiant golden cartoon portal halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFE066).copy(alpha = 0.55f * pulse), Color.Transparent),
            center = Offset(dx + dw * 0.5f, dy + dh * 0.5f),
            radius = dw * 1.65f * pulse
        ),
        radius = dw * 1.65f * pulse,
        center = Offset(dx + dw * 0.5f, dy + dh * 0.5f)
    )

    val outerCr = CornerRadius(dw * 0.45f, dw * 0.45f)
    val depthX = 5f * scale
    // 3D Extruded shadow & side wall behind portal arch
    drawRoundRect(Ink.copy(alpha = 0.28f), Offset(dx + depthX + 2f * scale, dy + 5f * scale), Size(dw, dh), outerCr)
    drawRoundRect(Color(0xFFB45309), Offset(dx + depthX, dy + 2f * scale), Size(dw, dh), outerCr)
    drawRoundRect(Ink, Offset(dx + depthX, dy + 2f * scale), Size(dw, dh), outerCr, style = Stroke(width = 2.4f * scale))

    // Chunky golden portal frame
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFDF4D), Color(0xFFFF9F1C))),
        topLeft = Offset(dx, dy),
        size = Size(dw, dh),
        cornerRadius = outerCr
    )
    // Glowing inner portal swirl
    val innerX = dx + frameThick
    val innerY = dy + frameThick
    val innerW = (dw - frameThick * 2f).coerceAtLeast(4f)
    val innerH = (dh - frameThick).coerceAtLeast(4f)
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFFFF0), Color(0xFFFFF3BF), Color(0xFFFFD43B))),
        topLeft = Offset(innerX, innerY),
        size = Size(innerW, innerH),
        cornerRadius = CornerRadius(dw * 0.32f, dw * 0.32f)
    )
    // Rotating 3D inner vortex ring
    val pCx = innerX + innerW * 0.5f
    val pCy = innerY + innerH * 0.46f
    rotate(degrees = (timeSec * 90f) % 360f, pivot = Offset(pCx, pCy)) {
        drawOval(
            color = Color(0xFFFF9F1C).copy(alpha = 0.45f),
            topLeft = Offset(pCx - innerW * 0.36f, pCy - innerW * 0.20f),
            size = Size(innerW * 0.72f, innerW * 0.40f),
            style = Stroke(width = 2.5f * scale)
        )
    }
    // Orbiting 3D sparkle dots around the portal!
    val orbitAng = timeSec * 2.8f
    drawCircle(
        Color.White,
        radius = 3.6f * scale * pulse,
        center = Offset(pCx + cos(orbitAng) * dw * 0.68f, pCy + sin(orbitAng) * dw * 0.42f)
    )
    drawCircle(
        Color(0xFFFFEE58),
        radius = 2.8f * scale,
        center = Offset(pCx + cos(orbitAng + 3.14f) * dw * 0.64f, pCy + sin(orbitAng + 3.14f) * dw * 0.40f)
    )

    // Comic ink border
    drawRoundRect(Ink, Offset(dx, dy), Size(dw, dh), outerCr, style = Stroke(width = 3f * scale))

    if (isBossStage) {
        val crown = Path().apply {
            moveTo(dx + dw * 0.14f, dy + 2f * scale)
            lineTo(dx + dw * 0.18f, dy - 14f * scale)
            lineTo(dx + dw * 0.38f, dy - 5f * scale)
            lineTo(dx + dw * 0.50f, dy - 18f * scale)
            lineTo(dx + dw * 0.62f, dy - 5f * scale)
            lineTo(dx + dw * 0.82f, dy - 14f * scale)
            lineTo(dx + dw * 0.86f, dy + 2f * scale)
            close()
        }
        drawPath(crown, Color(0xFFFFC82C))
        drawPath(crown, Ink, style = Stroke(width = 2.4f * scale, join = StrokeJoin.Round))
        drawCircle(Color(0xFFFF4D4D), radius = 3.2f * scale * pulse, center = Offset(dx + dw * 0.50f, dy - 5f * scale))
    }
}

fun DrawScope.drawCartoonOrb(
    cx: Float,
    cy: Float,
    r: Float,
    scale: Float,
    spinPhase: Float = 0f
) {
    // 3D horizontal coin flip scale effect!
    val flipX = (0.32f + 0.68f * abs(cos(spinPhase))).coerceIn(0.32f, 1f)
    scale(scaleX = flipX, scaleY = 1f, pivot = Offset(cx, cy)) {
        val path = Path()
        for (i in 0 until 10) {
            val rad = if (i % 2 == 0) r * 1.15f else r * 0.52f
            val angle = Math.toRadians((i * 36.0) - 90.0)
            val x = cx + (cos(angle) * rad).toFloat()
            val y = cy + (sin(angle) * rad).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, Color(0xFFFFD43B))
        drawPath(path, Ink, style = Stroke(width = 2.4f * scale, join = StrokeJoin.Round))
        drawCircle(Color.White.copy(alpha = 0.88f), radius = r * 0.22f, center = Offset(cx - r * 0.18f, cy - r * 0.18f))
    }
}

fun DrawScope.drawGameplayAmbientParticles(
    worldIndex: Int,
    timeSec: Float,
    screenWidth: Float,
    screenHeight: Float,
    scale: Float
) {
    val color = when (worldIndex % 10) {
        0 -> Color(0xFFFFF59D)
        1 -> Color(0xFFFDE68A)
        2 -> Color.White
        3 -> Color(0xFF99F6E4)
        4 -> Color(0xFFDDD6FE)
        5 -> Color(0xFFFB923C)
        6 -> Color(0xFF7DD3FC)
        7 -> Color(0xFFBEF264)
        8 -> Color(0xFFFDA4AF)
        else -> Color(0xFFFDE047)
    }
    val rises = worldIndex in listOf(3, 5, 7, 9)
    for (i in 0 until 20) {
        val x = ((i * 193 + worldIndex * 53) % 1000) / 1000f * screenWidth + sin(timeSec * 1.6f + i) * 14f * scale
        val speed = 0.06f + (i % 4) * 0.02f
        val p = (i * 0.17f + timeSec * speed) % 1f
        val y = if (rises) screenHeight * (1f - p) else screenHeight * p
        val r = (2f + (i % 3) * 1.2f) * scale
        val alpha = (0.30f + 0.45f * sin(p * Math.PI.toFloat())).coerceIn(0f, 0.78f)
        drawCircle(color.copy(alpha = alpha), radius = r, center = Offset(x, y))
    }
}

fun DrawScope.drawCartoonHero(
    px: Float,
    py: Float,
    pw: Float,
    ph: Float,
    facingRight: Boolean,
    onGround: Boolean,
    playerVx: Float,
    playerVy: Float,
    runAnimPhase: Float,
    squashX: Float,
    squashY: Float,
    alpha: Float,
    timeSec: Float = 0f,
    hasShield: Boolean = false
) {
    val dir = if (facingRight) 1f else -1f
    val pivot = Offset(px + pw / 2f, py + ph)
    val ink = Ink.copy(alpha = alpha)
    val outlineW = (pw * 0.068f).coerceAtLeast(1.8f)

    // Dynamic 3D forward sprint lean & airborne pitch
    val isMoving = abs(playerVx) > 12f
    val speedFrac = (abs(playerVx) / 260f).coerceIn(0f, 1f)
    val leanDeg = when {
        !onGround -> (playerVy / 520f).coerceIn(-0.9f, 0.9f) * -9f + speedFrac * 6f
        isMoving -> speedFrac * 10.5f
        else -> 0f
    }

    scale(scaleX = dir * squashX, scaleY = squashY, pivot = pivot) {
        // Optional subtle 3D speed-lines trailing behind hero when sprinting or leaping
        if (speedFrac > 0.45f || !onGround) {
            val streakAlpha = ((if (!onGround) 0.38f else speedFrac * 0.42f) * alpha).coerceIn(0f, 0.45f)
            val wobble = sin(timeSec * 16f) * (ph * 0.03f)
            drawLine(
                color = Color(0xFF7DD3FC).copy(alpha = streakAlpha),
                start = Offset(px - pw * 0.14f, py + ph * 0.24f + wobble),
                end = Offset(px - pw * 0.68f - speedFrac * pw * 0.22f, py + ph * 0.24f + wobble),
                strokeWidth = (pw * 0.09f).coerceAtLeast(2f),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFFFF59D).copy(alpha = streakAlpha * 0.85f),
                start = Offset(px - pw * 0.06f, py + ph * 0.56f - wobble),
                end = Offset(px - pw * 0.54f - speedFrac * pw * 0.18f, py + ph * 0.56f - wobble),
                strokeWidth = (pw * 0.07f).coerceAtLeast(1.6f),
                cap = StrokeCap.Round
            )
        }

        rotate(degrees = leanDeg, pivot = Offset(px + pw * 0.5f, py + ph * 0.72f)) {
            val legSwing = when {
                !onGround -> if (playerVy < 0f) pw * 0.26f else -pw * 0.18f
                isMoving -> sin(runAnimPhase) * (pw * 0.28f)
                else -> 0f
            }
            val armSwing = when {
                !onGround -> -pw * 0.26f
                isMoving -> -sin(runAnimPhase) * (pw * 0.24f)
                else -> sin(timeSec * 3f) * (pw * 0.035f)
            }
            val bobY = when {
                onGround && isMoving -> abs(sin(runAnimPhase * 2f)) * (-ph * 0.055f)
                onGround -> sin(timeSec * 3.6f) * (ph * 0.02f)
                else -> 0f
            }
            val scarfWaveA = if (isMoving) sin(runAnimPhase * 2.1f) * (ph * 0.08f) else sin(timeSec * 4.2f) * (ph * 0.045f)
            val scarfWaveB = if (isMoving) cos(runAnimPhase * 1.9f) * (ph * 0.06f) else sin(timeSec * 4.2f + 1.1f) * (ph * 0.035f)

            val legTopY = py + ph * 0.63f + bobY

            // 1. Flowing 3D Dual-Ribbon Hero Scarf (back fold + bright foreground ribbon + golden trim)
            val backScarf = Path().apply {
                moveTo(px + pw * 0.28f, py + ph * 0.36f + bobY)
                cubicTo(
                    px - pw * 0.08f, py + ph * 0.30f + scarfWaveB + bobY,
                    px - pw * 0.34f, py + ph * 0.44f - scarfWaveA * 0.5f + bobY,
                    px - pw * 0.52f, py + ph * 0.36f + scarfWaveB + bobY
                )
                lineTo(px - pw * 0.40f, py + ph * 0.48f + scarfWaveB + bobY)
                cubicTo(
                    px - pw * 0.20f, py + ph * 0.52f + bobY,
                    px + pw * 0.04f, py + ph * 0.45f + bobY,
                    px + pw * 0.28f, py + ph * 0.44f + bobY
                )
                close()
            }
            drawPath(
                backScarf,
                Brush.linearGradient(
                    listOf(Color(0xFFB91C1C).copy(alpha = alpha), Color(0xFF7F1D1D).copy(alpha = alpha)),
                    start = Offset(px, py + ph * 0.30f),
                    end = Offset(px - pw * 0.5f, py + ph * 0.50f)
                )
            )
            drawPath(backScarf, ink, style = Stroke(width = outlineW * 0.78f, join = StrokeJoin.Round))

            val mainScarf = Path().apply {
                moveTo(px + pw * 0.30f, py + ph * 0.33f + bobY)
                cubicTo(
                    px - pw * 0.06f, py + ph * 0.22f + scarfWaveA + bobY,
                    px - pw * 0.42f, py + ph * 0.18f + scarfWaveA * 1.1f + bobY,
                    px - pw * 0.66f, py + ph * 0.28f + scarfWaveA + bobY
                )
                lineTo(px - pw * 0.52f, py + ph * 0.36f + scarfWaveA + bobY)
                lineTo(px - pw * 0.59f, py + ph * 0.43f + scarfWaveA + bobY)
                cubicTo(
                    px - pw * 0.30f, py + ph * 0.40f + scarfWaveA * 0.5f + bobY,
                    px + pw * 0.04f, py + ph * 0.42f + bobY,
                    px + pw * 0.30f, py + ph * 0.41f + bobY
                )
                close()
            }
            drawPath(
                mainScarf,
                Brush.linearGradient(
                    listOf(Color(0xFFFF6B6B).copy(alpha = alpha), Color(0xFFEF4444).copy(alpha = alpha), Color(0xFFFFD43B).copy(alpha = alpha)),
                    start = Offset(px + pw * 0.25f, py + ph * 0.26f),
                    end = Offset(px - pw * 0.64f, py + ph * 0.36f)
                )
            )
            drawPath(mainScarf, ink, style = Stroke(width = outlineW * 0.85f, join = StrokeJoin.Round))

            // 2. Back 3D Arm (darker ambient occlusion behind torso)
            val backArmX = px + pw * 0.54f - armSwing * 0.9f
            drawRoundRect(
                Brush.verticalGradient(listOf(Color(0xFF1D4ED8).copy(alpha = alpha), Color(0xFF1E3A8A).copy(alpha = alpha))),
                Offset(backArmX, py + ph * 0.39f + bobY),
                Size(pw * 0.23f, ph * 0.20f),
                CornerRadius(pw * 0.11f, pw * 0.11f)
            )
            drawCircle(
                Color(0xFFF3BA92).copy(alpha = alpha),
                radius = pw * 0.09f,
                center = Offset(backArmX + pw * 0.12f, py + ph * 0.59f + bobY)
            )
            drawCircle(ink, radius = pw * 0.09f, center = Offset(backArmX + pw * 0.12f, py + ph * 0.59f + bobY), style = Stroke(outlineW * 0.72f))

            // 3. Back 3D Leg & Chunky Sneaker (depth-shaded)
            val backLegX = px + pw * 0.20f - legSwing
            drawRoundRect(
                Brush.horizontalGradient(
                    listOf(Color(0xFF172554).copy(alpha = alpha), Color(0xFF1E3A8A).copy(alpha = alpha)),
                    startX = backLegX,
                    endX = backLegX + pw * 0.28f
                ),
                Offset(backLegX, legTopY),
                Size(pw * 0.27f, ph * 0.25f),
                CornerRadius(pw * 0.12f, pw * 0.12f)
            )
            drawRoundRect(
                Brush.verticalGradient(listOf(Color(0xFF475569).copy(alpha = alpha), Color(0xFF1E293B).copy(alpha = alpha))),
                Offset(backLegX - pw * 0.04f, py + ph * 0.84f + bobY * 0.3f),
                Size(pw * 0.39f, ph * 0.16f),
                CornerRadius(pw * 0.10f, pw * 0.10f)
            )
            drawRoundRect(
                Color(0xFFCBD5E1).copy(alpha = alpha),
                Offset(backLegX - pw * 0.04f, py + ph * 0.94f + bobY * 0.3f),
                Size(pw * 0.39f, ph * 0.06f),
                CornerRadius(pw * 0.05f, pw * 0.05f)
            )
            drawRoundRect(
                ink,
                Offset(backLegX - pw * 0.04f, py + ph * 0.84f + bobY * 0.3f),
                Size(pw * 0.39f, ph * 0.16f),
                CornerRadius(pw * 0.10f, pw * 0.10f),
                style = Stroke(outlineW * 0.78f)
            )

            // 4. Sleek 3D Jet/Supply Backpack Pod on Hero's back
            val packCr = CornerRadius(pw * 0.12f, pw * 0.12f)
            drawRoundRect(
                Brush.verticalGradient(listOf(Color(0xFF94A3B8).copy(alpha = alpha), Color(0xFF334155).copy(alpha = alpha))),
                Offset(px + pw * 0.01f, py + ph * 0.36f + bobY),
                Size(pw * 0.24f, ph * 0.26f),
                packCr
            )
            drawCircle(Color(0xFF38BDF8).copy(alpha = alpha), radius = pw * 0.05f, center = Offset(px + pw * 0.11f, py + ph * 0.48f + bobY))
            drawCircle(Color.White.copy(alpha = alpha * 0.8f), radius = pw * 0.02f, center = Offset(px + pw * 0.10f, py + ph * 0.47f + bobY))
            drawRoundRect(ink, Offset(px + pw * 0.01f, py + ph * 0.36f + bobY), Size(pw * 0.24f, ph * 0.26f), packCr, style = Stroke(outlineW * 0.82f))

            // 5. Sculpted 3D Volumetric Torso Hoodie with radial highlight & golden belt
            val torsoX = px + pw * 0.15f
            val torsoY = py + ph * 0.33f + bobY
            val torsoW = pw * 0.70f
            val torsoH = ph * 0.37f
            val torsoCr = CornerRadius(pw * 0.24f, pw * 0.24f)
            drawRoundRect(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF60A5FA).copy(alpha = alpha),
                        Color(0xFF2563EB).copy(alpha = alpha),
                        Color(0xFF1E3A8A).copy(alpha = alpha)
                    ),
                    center = Offset(torsoX + torsoW * 0.62f, torsoY + torsoH * 0.28f),
                    radius = torsoW * 0.85f
                ),
                Offset(torsoX, torsoY),
                Size(torsoW, torsoH),
                torsoCr
            )
            // Sporty white V-stripe chest accent
            drawRoundRect(
                Color.White.copy(alpha = 0.28f * alpha),
                Offset(torsoX + torsoW * 0.56f, torsoY + torsoH * 0.10f),
                Size(torsoW * 0.26f, torsoH * 0.48f),
                CornerRadius(pw * 0.12f, pw * 0.12f)
            )
            // 3D Belt & Gleaming Gold Buckle
            drawRoundRect(
                Color(0xFF0F172A).copy(alpha = alpha),
                Offset(torsoX, py + ph * 0.59f + bobY),
                Size(torsoW, ph * 0.08f),
                CornerRadius(pw * 0.04f, pw * 0.04f)
            )
            drawRoundRect(
                Brush.verticalGradient(listOf(Color(0xFFFFF59D).copy(alpha = alpha), Color(0xFFF59E0B).copy(alpha = alpha))),
                Offset(torsoX + torsoW * 0.56f, py + ph * 0.585f + bobY),
                Size(torsoW * 0.26f, ph * 0.09f),
                CornerRadius(pw * 0.04f, pw * 0.04f)
            )
            drawRoundRect(ink, Offset(torsoX, torsoY), Size(torsoW, torsoH), torsoCr, style = Stroke(outlineW))

            // 6. Plush 3D Torus Scarf Collar wrapping the neck
            val collarCr = CornerRadius(pw * 0.16f, pw * 0.16f)
            drawRoundRect(
                Brush.verticalGradient(
                    listOf(Color(0xFFFF8585).copy(alpha = alpha), Color(0xFFEF4444).copy(alpha = alpha), Color(0xFFB91C1C).copy(alpha = alpha)),
                    startY = py + ph * 0.27f + bobY,
                    endY = py + ph * 0.40f + bobY
                ),
                Offset(px + pw * 0.14f, py + ph * 0.28f + bobY),
                Size(pw * 0.74f, ph * 0.12f),
                collarCr
            )
            drawRoundRect(
                Color.White.copy(alpha = 0.35f * alpha),
                Offset(px + pw * 0.26f, py + ph * 0.295f + bobY),
                Size(pw * 0.44f, ph * 0.032f),
                CornerRadius(pw * 0.04f, pw * 0.04f)
            )
            drawRoundRect(ink, Offset(px + pw * 0.14f, py + ph * 0.28f + bobY), Size(pw * 0.74f, ph * 0.12f), collarCr, style = Stroke(outlineW * 0.85f))

            // 7. Front 3D Leg & Glossy Hero Sneaker
            val frontLegX = px + pw * 0.42f + legSwing
            drawRoundRect(
                Brush.radialGradient(
                    listOf(Color(0xFF60A5FA).copy(alpha = alpha), Color(0xFF1D4ED8).copy(alpha = alpha)),
                    center = Offset(frontLegX + pw * 0.18f, legTopY + ph * 0.08f),
                    radius = pw * 0.28f
                ),
                Offset(frontLegX, legTopY),
                Size(pw * 0.28f, ph * 0.25f),
                CornerRadius(pw * 0.13f, pw * 0.13f)
            )
            val shoeY = py + ph * 0.83f + bobY * 0.3f
            val shoeW = pw * 0.43f
            val shoeH = ph * 0.17f
            val shoeCr = CornerRadius(pw * 0.12f, pw * 0.12f)
            drawRoundRect(
                Brush.verticalGradient(listOf(Color(0xFFFF6B6B).copy(alpha = alpha), Color(0xFFDC2626).copy(alpha = alpha))),
                Offset(frontLegX - pw * 0.02f, shoeY),
                Size(shoeW, shoeH),
                shoeCr
            )
            // Chunky glossy white sole
            drawRoundRect(
                Color.White.copy(alpha = alpha),
                Offset(frontLegX - pw * 0.02f, py + ph * 0.935f + bobY * 0.3f),
                Size(shoeW, ph * 0.065f),
                CornerRadius(pw * 0.05f, pw * 0.05f)
            )
            // Golden racing stripe + specular toe dot
            drawRoundRect(
                Color(0xFFFFD43B).copy(alpha = alpha),
                Offset(frontLegX + pw * 0.06f, shoeY + shoeH * 0.30f),
                Size(pw * 0.17f, shoeH * 0.24f),
                CornerRadius(pw * 0.04f, pw * 0.04f)
            )
            drawCircle(
                Color.White.copy(alpha = 0.65f * alpha),
                radius = pw * 0.045f,
                center = Offset(frontLegX + shoeW * 0.72f, shoeY + shoeH * 0.30f)
            )
            drawRoundRect(ink, Offset(frontLegX - pw * 0.02f, shoeY), Size(shoeW, shoeH), shoeCr, style = Stroke(outlineW * 0.84f))

            // 8. Sculpted 3D Head with spherical skin shading, rosy cheek, glossy eyes & swept hair!
            val headX = px + pw * 0.13f
            val headY = py + ph * 0.02f + bobY
            val headW = pw * 0.76f
            val headH = ph * 0.30f
            val headCr = CornerRadius(pw * 0.26f, pw * 0.26f)

            // Cute 3D ear nub on left side
            drawCircle(
                Color(0xFFF5B78E).copy(alpha = alpha),
                radius = pw * 0.09f,
                center = Offset(headX + pw * 0.06f, headY + headH * 0.60f)
            )
            drawCircle(ink, radius = pw * 0.09f, center = Offset(headX + pw * 0.06f, headY + headH * 0.60f), style = Stroke(outlineW * 0.7f))

            // Spherical shaded face
            drawRoundRect(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFEBCD).copy(alpha = alpha),
                        Color(0xFFFFCFA3).copy(alpha = alpha),
                        Color(0xFFD98A5F).copy(alpha = alpha)
                    ),
                    center = Offset(headX + headW * 0.64f, headY + headH * 0.36f),
                    radius = headW * 0.85f
                ),
                Offset(headX, headY),
                Size(headW, headH),
                headCr
            )

            // Warm rosy cartoon cheek
            drawOval(
                Color(0xFFFF7B7B).copy(alpha = 0.45f * alpha),
                topLeft = Offset(headX + headW * 0.48f, headY + headH * 0.66f),
                size = Size(pw * 0.16f, ph * 0.045f)
            )

            // Playful smile / excited open grin when jumping
            if (!onGround && playerVy < -40f) {
                drawOval(
                    Color(0xFF7F1D1D).copy(alpha = alpha),
                    topLeft = Offset(headX + headW * 0.72f, headY + headH * 0.76f),
                    size = Size(pw * 0.11f, ph * 0.048f)
                )
            } else {
                drawArc(
                    color = ink,
                    startAngle = 15f,
                    sweepAngle = 125f,
                    useCenter = false,
                    topLeft = Offset(headX + headW * 0.64f, headY + headH * 0.66f),
                    size = Size(pw * 0.18f, ph * 0.06f),
                    style = Stroke(width = outlineW * 0.62f, cap = StrokeCap.Round)
                )
            }

            // Large 3D glossy cartoon eye (sclera + layered cyan-navy iris + double catchlight!)
            val eyeCx = headX + headW * 0.72f
            val eyeCy = headY + headH * 0.56f
            val eyeRx = pw * 0.135f
            val eyeRy = if (!onGround) pw * 0.145f else pw * 0.125f
            drawOval(Color.White.copy(alpha = alpha), Offset(eyeCx - eyeRx, eyeCy - eyeRy), Size(eyeRx * 2f, eyeRy * 2f))
            drawOval(Color(0xFF0F172A).copy(alpha = alpha), Offset(eyeCx - eyeRx * 0.35f, eyeCy - eyeRy * 0.70f), Size(eyeRx * 1.15f, eyeRy * 1.40f))
            drawCircle(Color(0xFF38BDF8).copy(alpha = alpha), radius = eyeRx * 0.38f, center = Offset(eyeCx + eyeRx * 0.25f, eyeCy + eyeRy * 0.26f))
            drawCircle(Color.White.copy(alpha = alpha), radius = eyeRx * 0.30f, center = Offset(eyeCx + eyeRx * 0.36f, eyeCy - eyeRy * 0.34f))
            drawCircle(Color.White.copy(alpha = alpha * 0.85f), radius = eyeRx * 0.14f, center = Offset(eyeCx + eyeRx * 0.06f, eyeCy + eyeRy * 0.38f))
            drawOval(ink, Offset(eyeCx - eyeRx, eyeCy - eyeRy), Size(eyeRx * 2f, eyeRy * 2f), style = Stroke(outlineW * 0.68f))

            // Determined angled eyebrow
            drawLine(
                color = ink,
                start = Offset(eyeCx - eyeRx * 0.9f, eyeCy - eyeRy * 1.18f),
                end = Offset(eyeCx + eyeRx * 0.85f, eyeCy - eyeRy * 0.92f),
                strokeWidth = outlineW * 0.92f,
                cap = StrokeCap.Round
            )

            // Face crisp comic outline
            drawRoundRect(ink, Offset(headX, headY), Size(headW, headH), headCr, style = Stroke(outlineW))

            // Crimson-gold hero headband wrapping forehead
            drawRoundRect(
                Brush.horizontalGradient(listOf(Color(0xFFDC2626).copy(alpha = alpha), Color(0xFFFF6B6B).copy(alpha = alpha))),
                Offset(headX - pw * 0.01f, headY + headH * 0.20f),
                Size(headW + pw * 0.02f, headH * 0.18f),
                CornerRadius(pw * 0.08f, pw * 0.08f)
            )
            // Tiny golden emblem on headband front
            drawCircle(Color(0xFFFFD43B).copy(alpha = alpha), radius = pw * 0.05f, center = Offset(headX + headW * 0.78f, headY + headH * 0.29f))
            drawRoundRect(ink, Offset(headX - pw * 0.01f, headY + headH * 0.20f), Size(headW + pw * 0.02f, headH * 0.18f), CornerRadius(pw * 0.08f, pw * 0.08f), style = Stroke(outlineW * 0.62f))

            // Dynamic 3D Sculpted Spiky Hair (icon-inspired swept crest!)
            val hairPath = Path().apply {
                moveTo(headX - pw * 0.06f, headY + headH * 0.26f)
                lineTo(headX - pw * 0.18f, headY + headH * 0.06f) // rear lower spike
                lineTo(headX + pw * 0.02f, headY + headH * 0.04f)
                lineTo(headX - pw * 0.05f, headY - ph * 0.065f) // big swept crest spike
                lineTo(headX + pw * 0.26f, headY - ph * 0.02f)
                lineTo(headX + pw * 0.36f, headY - ph * 0.08f) // tall top hero spike
                lineTo(headX + pw * 0.56f, headY - ph * 0.015f)
                lineTo(headX + headW * 0.96f, headY - ph * 0.01f) // sporty front bang
                lineTo(headX + headW * 0.94f, headY + headH * 0.24f)
                lineTo(headX - pw * 0.02f, headY + headH * 0.26f)
                close()
            }
            drawPath(
                hairPath,
                Brush.verticalGradient(
                    listOf(Color(0xFF334155).copy(alpha = alpha), Color(0xFF0F172A).copy(alpha = alpha)),
                    startY = headY - ph * 0.08f,
                    endY = headY + headH * 0.28f
                )
            )
            // Glossy cyan-slate specular highlight along upper hair crest
            drawLine(
                color = Color(0xFF93C5FD).copy(alpha = 0.52f * alpha),
                start = Offset(headX + pw * 0.14f, headY - ph * 0.01f),
                end = Offset(headX + headW * 0.72f, headY + headH * 0.05f),
                strokeWidth = (pw * 0.07f).coerceAtLeast(1.6f),
                cap = StrokeCap.Round
            )
            drawPath(hairPath, ink, style = Stroke(width = outlineW * 0.85f, join = StrokeJoin.Round))

            // 9. Front 3D Arm & Glossy White-Cuff Glove
            val frontArmX = px + pw * 0.24f + armSwing
            val frontArmY = py + ph * 0.38f + bobY
            drawRoundRect(
                Brush.radialGradient(
                    listOf(Color(0xFF93C5FD).copy(alpha = alpha), Color(0xFF2563EB).copy(alpha = alpha)),
                    center = Offset(frontArmX + pw * 0.14f, frontArmY + ph * 0.04f),
                    radius = pw * 0.26f
                ),
                Offset(frontArmX, frontArmY),
                Size(pw * 0.25f, ph * 0.19f),
                CornerRadius(pw * 0.12f, pw * 0.12f)
            )
            drawRoundRect(ink, Offset(frontArmX, frontArmY), Size(pw * 0.25f, ph * 0.19f), CornerRadius(pw * 0.12f, pw * 0.12f), style = Stroke(outlineW * 0.76f))
            // Sporty glove + cuff
            drawRoundRect(Color.White.copy(alpha = alpha), Offset(frontArmX + pw * 0.02f, frontArmY + ph * 0.14f), Size(pw * 0.21f, ph * 0.05f), CornerRadius(pw * 0.04f, pw * 0.04f))
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xFFFFEBCD).copy(alpha = alpha), Color(0xFFF5B78E).copy(alpha = alpha)),
                    center = Offset(frontArmX + pw * 0.16f, frontArmY + ph * 0.20f),
                    radius = pw * 0.14f
                ),
                radius = pw * 0.105f,
                center = Offset(frontArmX + pw * 0.125f, frontArmY + ph * 0.215f)
            )
            drawCircle(ink, radius = pw * 0.105f, center = Offset(frontArmX + pw * 0.125f, frontArmY + ph * 0.215f), style = Stroke(outlineW * 0.74f))

            // 10. Optional 3D Orbiting Golden Shield Bubble (Extra Life Active!)
            if (hasShield) {
                val shieldCx = px + pw * 0.50f
                val shieldCy = py + ph * 0.50f + bobY * 0.5f
                val shieldR = maxOf(pw, ph) * 0.68f
                val pulse = 0.94f + 0.06f * sin(timeSec * 5f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.Transparent, Color(0xFFFFDF4D).copy(alpha = 0.18f * alpha), Color(0xFFFFEE58).copy(alpha = 0.52f * alpha)),
                        center = Offset(shieldCx, shieldCy),
                        radius = shieldR * pulse
                    ),
                    radius = shieldR * pulse,
                    center = Offset(shieldCx, shieldCy)
                )
                drawCircle(
                    color = Color(0xFFFFF59D).copy(alpha = 0.85f * alpha),
                    radius = shieldR * pulse,
                    center = Offset(shieldCx, shieldCy),
                    style = Stroke(width = (pw * 0.065f).coerceAtLeast(1.8f))
                )
                // Glossy top-left glass bubble arc
                drawArc(
                    color = Color.White.copy(alpha = 0.72f * alpha),
                    startAngle = 205f,
                    sweepAngle = 55f,
                    useCenter = false,
                    topLeft = Offset(shieldCx - shieldR * 0.78f, shieldCy - shieldR * 0.78f),
                    size = Size(shieldR * 1.56f, shieldR * 1.56f),
                    style = Stroke(width = (pw * 0.06f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                )
            }
        }
    }
}

