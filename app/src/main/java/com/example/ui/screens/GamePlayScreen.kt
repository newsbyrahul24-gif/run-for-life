package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ads.RewardedAdManager
import com.example.ads.findActivity
import com.example.audio.RetroSoundEngine
import com.example.game.GameEngine
import com.example.game.GameHudSnapshot
import com.example.game.GameInputState
import com.example.game.GameMode
import com.example.game.PlatformKind
import com.example.game.SpikeDirection
import com.example.game.StageDefinitions
import com.example.ui.components.PressGreenButton
import com.example.ui.components.PressGreenIconButton
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeGreenBright
import com.example.ui.theme.ArcadeGreenDark
import com.example.ui.theme.BushGreenBack
import com.example.ui.theme.BushGreenFront
import com.example.ui.theme.CloudShade
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.CoralTitle
import com.example.ui.theme.CreamText
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.DirtBodyOrange
import com.example.ui.theme.DirtSpeckDark
import com.example.ui.theme.DirtTrackTrim
import com.example.ui.theme.DoorActiveYellow
import com.example.ui.theme.DoorGoldFrame
import com.example.ui.theme.DoorGoldShadow
import com.example.ui.theme.DoorInnerLight
import com.example.ui.theme.GrassEdgeGreen
import com.example.ui.theme.GrassTopBright
import com.example.ui.theme.HeartRedBg
import com.example.ui.theme.HeartRedBorder
import com.example.ui.theme.HeroBeltNavy
import com.example.ui.theme.HeroBootDark
import com.example.ui.theme.HeroHairDark
import com.example.ui.theme.HeroScarfRed
import com.example.ui.theme.HeroSkinTone
import com.example.ui.theme.HeroSuitBlue
import com.example.ui.theme.HeroSuitLight
import com.example.ui.theme.HudGoldStar
import com.example.ui.theme.HudNavyBg
import com.example.ui.theme.HudNavyBorder
import com.example.ui.theme.SandyPlatform
import com.example.ui.theme.SandyPlatformDark
import com.example.ui.theme.SilhouetteBlack
import com.example.ui.theme.SkyBlueBottom
import com.example.ui.theme.SkyBlueTop
import com.example.ui.theme.SpikeBrightRed
import com.example.ui.theme.SpikeDangerRed
import com.example.ui.theme.SpikeDarkRed
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GamePlayScreen(
    mode: GameMode,
    initialStageNumber: Int,
    bestEndlessScore: Long,
    soundEngine: RetroSoundEngine,
    rewardedAdManager: RewardedAdManager? = null,
    onEndlessRunFinished: (score: Int, distanceMeters: Int, trapsCleared: Int, durationSec: Int, cause: String) -> Unit,
    onStageOutcome: (stageNumber: Int, cleared: Boolean, timeMs: Long) -> Unit,
    onExitToMap: () -> Unit
) {
    val context = LocalContext.current
    val engine = remember(soundEngine) { GameEngine(soundEngine) }
    var leftPressed by remember { mutableStateOf(false) }
    var rightPressed by remember { mutableStateOf(false) }
    var jumpPressed by remember { mutableStateOf(false) }
    var hud by remember { mutableStateOf(GameHudSnapshot(mode = mode, stageNumber = initialStageNumber)) }
    var frameTick by remember { mutableLongStateOf(0L) }
    var viewportWorldWidth by remember { mutableStateOf(900f) }
    var adFeedbackMsg by remember { mutableStateOf<String?>(null) }
    val isAdReady by (rewardedAdManager?.isAdReady?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(false) })

    LaunchedEffect(engine) {
        engine.setCallbacks(
            onEndlessGameOver = onEndlessRunFinished,
            onStageOutcome = { stageNumber, cleared, timeMs ->
                onStageOutcome(stageNumber, cleared, timeMs)
                if (cleared) {
                    rewardedAdManager?.recordStageCleared()
                }
            }
        )
    }

    LaunchedEffect(mode, initialStageNumber) {
        if (mode == GameMode.ENDLESS) {
            engine.startEndless(resetSessionDeaths = true)
        } else {
            engine.startStage(initialStageNumber, resetSessionDeaths = true)
        }
        hud = engine.snapshot()
    }

    // 60-120fps deterministic frame loop
    LaunchedEffect(engine) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = (now - lastNanos) / 1_000_000_000f
                    engine.update(
                        dtSeconds = dt,
                        input = GameInputState(
                            leftPressed = leftPressed,
                            rightPressed = rightPressed,
                            jumpHeld = jumpPressed
                        ),
                        viewportWorldWidth = viewportWorldWidth
                    )
                    hud = engine.snapshot()
                }
                lastNanos = now
                frameTick = now
            }
        }
    }

    BackHandler {
        if (!hud.isPaused && !hud.isDead && !hud.isStageCleared) {
            engine.isPaused = true
            hud = engine.snapshot()
        } else {
            onExitToMap()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyBlueTop)
    ) {
        // Full-screen Gameplay Canvas
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val tick = frameTick
                if (tick < 0L) return@Canvas

                // Bright sky gradient
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(SkyBlueTop, SkyBlueBottom)
                    ),
                    size = size
                )

                val scale = if (size.width > size.height) {
                    (size.height / 540f).coerceAtLeast(0.5f)
                } else {
                    (size.width / 660f).coerceAtLeast(0.5f)
                }
                val worldVisW = size.width / scale
                viewportWorldWidth = worldVisW
                val verticalCenterOffset = ((size.height / scale) - 520f).coerceAtLeast(0f) * 0.45f

                // Parallax stepped pixel clouds
                drawPixelClouds(
                    cameraX = engine.cameraX,
                    scale = scale,
                    screenWidth = size.width,
                    screenHeight = size.height
                )

                val shakeX = if (engine.screenShake > 0f) (Random.nextFloat() - 0.5f) * engine.screenShake else 0f
                val shakeY = if (engine.screenShake > 0f) (Random.nextFloat() - 0.5f) * engine.screenShake else 0f

                // World layer
                translate(
                    left = (-engine.cameraX + shakeX) * scale,
                    top = (verticalCenterOffset + shakeY) * scale
                ) {
                    // Draw grass-topped speckled terracotta platforms
                    for (plat in engine.platforms) {
                        if (plat.x + plat.width < engine.cameraX - 40f || plat.x > engine.cameraX + worldVisW + 40f) {
                            continue
                        }
                        drawGrassyDirtPlatform(
                            platX = plat.x * scale,
                            platY = plat.y * scale,
                            platW = plat.width * scale,
                            platH = plat.height * scale,
                            scale = scale,
                            kind = plat.kind,
                            triggered = plat.triggered,
                            seed = plat.id
                        )
                    }

                    // Draw Golden Exit Door (Stage mode)
                    engine.exitDoor?.let { door ->
                        drawGoldenExitDoor(
                            dx = door.currentX * scale,
                            dy = door.y * scale,
                            dw = door.width * scale,
                            dh = door.height * scale,
                            scale = scale,
                            isBossStage = hud.stageNumber > 0 && hud.stageNumber % 10 == 0
                        )
                    }

                    // Draw Score Orbs (Endless mode)
                    for (orb in engine.orbs) {
                        if (orb.collected) continue
                        val bobY = sin(orb.bobPhase) * 4f
                        val cx = orb.x * scale
                        val cy = (orb.y + bobY) * scale
                        val r = 9f * scale
                        val diamond = Path().apply {
                            moveTo(cx, cy - r)
                            lineTo(cx + r, cy)
                            lineTo(cx, cy + r)
                            lineTo(cx - r, cy)
                            close()
                        }
                        drawPath(diamond, HudGoldStar)
                        drawPath(diamond, SilhouetteBlack, style = Stroke(width = 1.5f * scale))
                    }

                    // Draw Bright 3D-Shaded Red Triangle Spikes
                    for (spike in engine.spikes) {
                        val h = spike.activeHeight
                        if (h <= 1f) continue
                        val teeth = maxOf(2, (spike.width / 28f).toInt())
                        val toothW = spike.width / teeth
                        for (t in 0 until teeth) {
                            val sx = (spike.x + t * toothW) * scale
                            val sw = toothW * scale
                            val sh = h * scale
                            val baseY = spike.baseY * scale
                            val tipY = if (spike.direction == SpikeDirection.UP) baseY - sh else baseY + sh
                            val midX = sx + sw / 2f

                            val leftHalf = Path().apply {
                                moveTo(sx, baseY)
                                lineTo(midX, tipY)
                                lineTo(midX, baseY)
                                close()
                            }
                            val rightHalf = Path().apply {
                                moveTo(midX, baseY)
                                lineTo(midX, tipY)
                                lineTo(sx + sw, baseY)
                                close()
                            }
                            drawPath(leftHalf, SpikeBrightRed)
                            drawPath(rightHalf, SpikeDarkRed)
                            drawLine(
                                color = SilhouetteBlack.copy(alpha = 0.45f),
                                start = Offset(sx, baseY),
                                end = Offset(sx + sw, baseY),
                                strokeWidth = 1.5f * scale
                            )
                        }
                    }

                    // Draw Crushers
                    for (crusher in engine.crushers) {
                        val cx = crusher.x * scale
                        val cy = crusher.y * scale
                        val cw = crusher.width * scale
                        val ch = crusher.height * scale
                        drawRect(DirtSpeckDark, Offset(cx, cy), Size(cw, ch))
                        drawRect(
                            color = DirtBodyOrange,
                            topLeft = Offset(cx + 4f * scale, cy + 4f * scale),
                            size = Size((cw - 8f * scale).coerceAtLeast(0f), (ch - 14f * scale).coerceAtLeast(0f))
                        )
                        drawRect(SpikeBrightRed, Offset(cx, cy + ch - 9f * scale), Size(cw, 9f * scale))
                        drawRect(
                            color = SilhouetteBlack,
                            topLeft = Offset(cx, cy),
                            size = Size(cw, ch),
                            style = Stroke(width = 1.8f * scale)
                        )
                    }

                    // Draw Spinning Saws
                    for (saw in engine.saws) {
                        val cx = saw.currentX * scale
                        val cy = saw.centerY * scale
                        val r = saw.radius * scale
                        rotate(degrees = saw.rotationDeg, pivot = Offset(cx, cy)) {
                            val teeth = 8
                            for (i in 0 until teeth) {
                                val ang = (i * 45.0) * Math.PI / 180.0
                                val tx = cx + (cos(ang) * r).toFloat()
                                val ty = cy + (sin(ang) * r).toFloat()
                                drawCircle(SpikeBrightRed, radius = r * 0.28f, center = Offset(tx, ty))
                            }
                            drawCircle(SilhouetteBlack, radius = r * 0.78f, center = Offset(cx, cy))
                            drawCircle(CloudWhite, radius = r * 0.28f, center = Offset(cx, cy))
                        }
                    }

                    // Draw Custom 2D Animated Hero Character
                    if (!engine.isDead) {
                        val blinkHidden = engine.invulnerableTimer > 0f && ((engine.invulnerableTimer * 18f).toInt() % 2 == 0)
                        val heroAlpha = if (blinkHidden) 0.35f else 1f
                        drawHeroCharacter(
                            px = engine.playerX * scale,
                            py = engine.playerY * scale,
                            pw = GameEngine.PLAYER_WIDTH * scale,
                            ph = GameEngine.PLAYER_HEIGHT * scale,
                            facingRight = engine.facingRight,
                            onGround = engine.onGround,
                            playerVx = engine.playerVx,
                            playerVy = engine.playerVy,
                            runAnimPhase = engine.runAnimPhase,
                            squashX = engine.squashX,
                            squashY = engine.squashY,
                            alpha = heroAlpha
                        )
                    }

                    // Draw Pixel Particles
                    for (p in engine.particles) {
                        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
                        drawRect(
                            color = Color(p.colorHex).copy(alpha = alpha),
                            topLeft = Offset(p.x * scale, p.y * scale),
                            size = Size(p.size * scale, p.size * scale)
                        )
                    }
                }

                // Foreground horizon rolling green bushes along bottom behind controls
                drawHorizonBushes(
                    cameraX = engine.cameraX,
                    scale = scale,
                    screenWidth = size.width,
                    screenHeight = size.height
                )
            }
        }

        // Top HUD matching reference layout
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Top-left green beveled icon buttons (turn black when pressed)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PressGreenIconButton(
                    onClick = {
                        engine.isPaused = !engine.isPaused
                        hud = engine.snapshot()
                    },
                    modifier = Modifier.testTag("pause_button")
                ) {
                    Icon(
                        imageVector = if (hud.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = stringResource(R.string.pause_cd)
                    )
                }
                PressGreenIconButton(
                    onClick = {
                        if (mode == GameMode.ENDLESS) engine.startEndless(false) else engine.startStage(hud.stageNumber, false)
                        hud = engine.snapshot()
                    },
                    modifier = Modifier.testTag("restart_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.restart_cd)
                    )
                }
                PressGreenIconButton(
                    onClick = onExitToMap,
                    darkVariant = true,
                    modifier = Modifier.testTag("exit_map_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = stringResource(R.string.exit_cd)
                    )
                }
            }

            // Top-center stacked dark navy pills ("Level X / 10" + "★ Reach the Door ★")
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(HudNavyBg, RoundedCornerShape(10.dp))
                        .border(2.dp, HudNavyBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 18.dp, vertical = 4.dp)
                ) {
                    if (mode == GameMode.STAGE) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                                    append("Level ")
                                }
                                withStyle(SpanStyle(color = HudGoldStar, fontWeight = FontWeight.ExtraBold)) {
                                    append("${hud.stageNumber}")
                                }
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                                    append(" / ${StageDefinitions.TOTAL_STAGES}")
                                }
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                                    append("ENDLESS  •  ")
                                }
                                withStyle(SpanStyle(color = HudGoldStar, fontWeight = FontWeight.ExtraBold)) {
                                    append("${hud.distanceMeters}m")
                                }
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (mode == GameMode.ENDLESS) {
                    Box(
                        modifier = Modifier
                            .background(HudNavyBg, RoundedCornerShape(10.dp))
                            .border(2.dp, HudNavyBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 14.dp, vertical = 3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GoldStarBadge(modifier = Modifier.size(14.dp))
                            Text(
                                text = "SCORE ${hud.score}  •  BEST ${maxOf(bestEndlessScore, hud.score.toLong())}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            GoldStarBadge(modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            // Top-right Red Heart Counter Badge ("❤ x 3")
            Box(
                modifier = Modifier
                    .background(HeartRedBg, RoundedCornerShape(10.dp))
                    .border(2.5.dp, HeartRedBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("hearts_badge")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PixelHeartIcon(modifier = Modifier.size(22.dp))
                    Text(
                        text = "x ${hud.hearts}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = Color.White
                    )
                }
            }
        }

        // Bottom Octagonal Arcade Controls (Green default -> Black when pressed)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                RetroDirectionalControl(
                    pointingLeft = true,
                    pressed = leftPressed,
                    contentDesc = stringResource(R.string.move_left_cd),
                    tag = "control_left",
                    onPressedChange = { leftPressed = it }
                )
                RetroDirectionalControl(
                    pointingLeft = false,
                    pressed = rightPressed,
                    contentDesc = stringResource(R.string.move_right_cd),
                    tag = "control_right",
                    onPressedChange = { rightPressed = it }
                )
            }

            RetroJumpControl(
                pressed = jumpPressed,
                contentDesc = stringResource(R.string.jump_cd),
                tag = "control_jump",
                onPressedChange = { jumpPressed = it }
            )
        }

        // Pause Overlay
        if (hud.isPaused) {
            GameModalOverlay(title = stringResource(R.string.paused_title)) {
                Text(
                    text = if (mode == GameMode.ENDLESS) "ENDLESS RUN • ${hud.distanceMeters}m" else hud.stageName,
                    style = MaterialTheme.typography.bodyLarge,
                    color = SandyPlatform
                )
                if (adFeedbackMsg != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = adFeedbackMsg.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = DoorActiveYellow,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                PressGreenButton(
                    onClick = {
                        adFeedbackMsg = null
                        engine.isPaused = false
                        hud = engine.snapshot()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("resume_button")
                ) {
                    Text(stringResource(R.string.resume_btn), style = MaterialTheme.typography.labelLarge)
                }
                if (mode == GameMode.STAGE && rewardedAdManager != null && hud.hearts < 2) {
                    Spacer(modifier = Modifier.height(10.dp))
                    PressGreenButton(
                        onClick = {
                            val activity = context.findActivity()
                            if (activity == null) {
                                adFeedbackMsg = "Unable to open ad from this context."
                            } else {
                                rewardedAdManager.showRewardedAd(
                                    activity = activity,
                                    onRewardEarned = {
                                        adFeedbackMsg = null
                                        engine.grantAdBonusHeart()
                                        hud = engine.snapshot()
                                    },
                                    onNotReady = { msg ->
                                        adFeedbackMsg = msg
                                    }
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("watch_ad_shield_button")
                    ) {
                        Text(
                            text = if (isAdReady) "WATCH AD • +1 SHIELD" else "LOAD AD • +1 SHIELD",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else if (hud.hearts >= 2) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "SHIELD ACTIVE (❤ x 2)",
                        style = MaterialTheme.typography.labelMedium,
                        color = DoorActiveYellow
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                PressGreenButton(
                    onClick = {
                        adFeedbackMsg = null
                        onExitToMap()
                    },
                    darkVariant = true,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(stringResource(R.string.world_map_btn), style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Stage Cleared Overlay
        if (hud.isStageCleared) {
            val adDueAfterClear = rewardedAdManager?.isBetweenLevelsAdDue() == true
            var launchingBetweenLevelAd by remember(hud.stageNumber, hud.isStageCleared) {
                mutableStateOf(false)
            }

            fun proceedAfterStageClear(advanceToNext: Boolean) {
                if (launchingBetweenLevelAd) return
                val nextStageNum = hud.stageNumber + 1
                val activity = context.findActivity()
                if (adDueAfterClear && activity != null && rewardedAdManager != null) {
                    launchingBetweenLevelAd = true
                    rewardedAdManager.showBetweenLevelsRewardedAd(
                        activity = activity,
                        onContinue = { earnedReward ->
                            launchingBetweenLevelAd = false
                            if (advanceToNext) {
                                engine.startStage(nextStageNum, resetSessionDeaths = true)
                                if (earnedReward) {
                                    engine.grantAdBonusHeart()
                                }
                                hud = engine.snapshot()
                            } else {
                                onExitToMap()
                            }
                        }
                    )
                } else {
                    if (adDueAfterClear) {
                        rewardedAdManager?.consumeBetweenLevelsAdDue()
                    }
                    if (advanceToNext) {
                        engine.startStage(nextStageNum, resetSessionDeaths = true)
                        hud = engine.snapshot()
                    } else {
                        onExitToMap()
                    }
                }
            }

            GameModalOverlay(title = stringResource(R.string.stage_clear_title)) {
                Text(
                    text = "${hud.stageName}\nCleared in ${String.format("%.2fs", hud.elapsedMs / 1000f)} (${hud.deathsThisSession} deaths)",
                    style = MaterialTheme.typography.bodyLarge,
                    color = DoorActiveYellow,
                    textAlign = TextAlign.Center
                )
                if (adDueAfterClear && isAdReady) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "REWARD AD NEXT • +1 SHIELD BONUS",
                        style = MaterialTheme.typography.labelMedium,
                        color = ArcadeGreenBright,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                if (hud.stageNumber < StageDefinitions.TOTAL_STAGES) {
                    PressGreenButton(
                        onClick = { proceedAfterStageClear(advanceToNext = true) },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("next_stage_button")
                    ) {
                        Text(stringResource(R.string.next_stage_btn), style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
                PressGreenButton(
                    onClick = { proceedAfterStageClear(advanceToNext = false) },
                    darkVariant = true,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(stringResource(R.string.world_map_btn), style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Endless Mode Game Over Overlay
        if (mode == GameMode.ENDLESS && hud.isDead) {
            val isNewBest = hud.score.toLong() > bestEndlessScore && hud.score > 0
            GameModalOverlay(title = stringResource(R.string.game_over_title)) {
                if (isNewBest) {
                    Text(
                        text = stringResource(R.string.new_best_badge),
                        style = MaterialTheme.typography.titleLarge,
                        color = DoorActiveYellow
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Text(
                    text = "Stopped by ${hud.causeOfDeath}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SpikeDangerRed
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "SCORE ${hud.score}   •   ${hud.distanceMeters}m   •   ${hud.trapsCleared} TRAPS",
                    style = MaterialTheme.typography.labelMedium,
                    color = SandyPlatform,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                PressGreenButton(
                    onClick = {
                        engine.startEndless(resetSessionDeaths = false)
                        hud = engine.snapshot()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("retry_endless_button")
                ) {
                    Text(stringResource(R.string.retry_btn), style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(10.dp))
                PressGreenButton(
                    onClick = onExitToMap,
                    darkVariant = true,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(stringResource(R.string.world_map_btn), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

private fun DrawScope.drawPixelClouds(
    cameraX: Float,
    scale: Float,
    screenWidth: Float,
    screenHeight: Float
) {
    val span = 620f * scale
    val parallaxOffset = (cameraX * 0.22f * scale) % span
    val startTile = -1
    val endTile = ((screenWidth + span) / span).toInt() + 1

    for (tile in startTile..endTile) {
        val baseX = tile * span - parallaxOffset
        // Larger high cloud
        drawSinglePixelCloud(
            x = baseX + 60f * scale,
            y = screenHeight * 0.20f,
            unit = 9f * scale
        )
        // Smaller slightly lower cloud
        drawSinglePixelCloud(
            x = baseX + 275f * scale,
            y = screenHeight * 0.28f,
            unit = 6.5f * scale
        )
    }
}

private fun DrawScope.drawSinglePixelCloud(x: Float, y: Float, unit: Float) {
    // Stepped pixel silhouette with subtle bottom shade
    drawRect(CloudWhite, Offset(x + unit * 3f, y), Size(unit * 4f, unit * 1.4f))
    drawRect(CloudWhite, Offset(x + unit * 1.6f, y + unit * 1.3f), Size(unit * 7.2f, unit * 1.4f))
    drawRect(CloudWhite, Offset(x, y + unit * 2.6f), Size(unit * 10.6f, unit * 1.6f))
    drawRect(CloudShade, Offset(x + unit * 0.8f, y + unit * 4.1f), Size(unit * 9.0f, unit * 0.9f))
}

private fun DrawScope.drawHorizonBushes(
    cameraX: Float,
    scale: Float,
    screenWidth: Float,
    screenHeight: Float
) {
    val step = 52f * scale
    val parallax = (cameraX * 0.42f * scale)
    val firstIdx = floor((parallax - step * 2f) / step).toInt()
    val count = (screenWidth / step).toInt() + 5

    // Back darker green rolling bushes
    for (i in 0 until count) {
        val idx = firstIdx + i
        val cx = idx * step - parallax
        val h = (66f + ((abs(idx * 37) % 5) * 11f)) * scale
        val r = (36f + ((abs(idx * 19) % 3) * 8f)) * scale
        drawCircle(
            color = BushGreenBack,
            radius = r,
            center = Offset(cx, screenHeight - h + r * 0.4f)
        )
    }
    drawRect(
        color = BushGreenBack,
        topLeft = Offset(0f, screenHeight - 36f * scale),
        size = Size(screenWidth, 36f * scale)
    )

    // Front brighter green bushes
    for (i in 0 until count) {
        val idx = firstIdx + i
        val cx = idx * step + step * 0.45f - parallax
        val h = (44f + ((abs(idx * 53) % 4) * 9f)) * scale
        val r = (30f + ((abs(idx * 23) % 3) * 7f)) * scale
        drawCircle(
            color = BushGreenFront,
            radius = r,
            center = Offset(cx, screenHeight - h + r * 0.45f)
        )
    }
    drawRect(
        color = BushGreenFront,
        topLeft = Offset(0f, screenHeight - 24f * scale),
        size = Size(screenWidth, 24f * scale)
    )
}

private fun DrawScope.drawGrassyDirtPlatform(
    platX: Float,
    platY: Float,
    platW: Float,
    platH: Float,
    scale: Float,
    kind: PlatformKind,
    triggered: Boolean,
    seed: Int
) {
    // Terracotta dirt body
    drawRect(
        color = DirtBodyOrange,
        topLeft = Offset(platX, platY),
        size = Size(platW, platH)
    )

    // Deterministic speckled dirt blocks
    val speckStep = 34f * scale
    val grassTotalH = 19f * scale
    val speckSize = 9f * scale
    if (platH > grassTotalH + speckSize) {
        val cols = (platW / speckStep).toInt()
        val rows = ((platH - grassTotalH) / (26f * scale)).toInt().coerceAtLeast(1)
        for (r in 0 until rows) {
            for (c in 0..cols) {
                val hash = abs((c * 73856093) xor (r * 19349663) xor (seed * 83492791))
                val sx = platX + c * speckStep + (hash % 18) * scale
                val sy = platY + grassTotalH + 5f * scale + r * 24f * scale + ((hash / 19) % 10) * scale
                if (sx + speckSize <= platX + platW - 3f * scale && sy + speckSize <= platY + platH - 4f * scale) {
                    drawRect(
                        color = DirtSpeckDark,
                        topLeft = Offset(sx, sy),
                        size = Size(speckSize, speckSize)
                    )
                }
            }
        }
    }

    // Bottom edge trim
    drawRect(
        color = DirtTrackTrim,
        topLeft = Offset(platX, platY + platH - 4f * scale),
        size = Size(platW, 4f * scale)
    )

    // Bright green grass top cap
    val grassH = 11f * scale
    drawRect(
        color = GrassTopBright,
        topLeft = Offset(platX, platY),
        size = Size(platW, grassH)
    )

    // Wavy/pixelated dark green overhang teeth beneath grass cap
    val toothW = 14f * scale
    var tx = platX
    var idx = 0
    while (tx < platX + platW) {
        val w = minOf(toothW, platX + platW - tx)
        val drop = if (idx % 2 == 0) 7f * scale else 4f * scale
        drawRect(
            color = GrassEdgeGreen,
            topLeft = Offset(tx, platY + grassH),
            size = Size(w, drop)
        )
        tx += toothW
        idx++
    }

    // Visual cues for special platform traps
    if (kind == PlatformKind.COLLAPSING) {
        if (triggered) {
            drawLine(
                color = SilhouetteBlack,
                start = Offset(platX + platW * 0.25f, platY + 2f * scale),
                end = Offset(platX + platW * 0.48f, platY + 28f * scale),
                strokeWidth = 2.5f * scale
            )
            drawLine(
                color = SilhouetteBlack,
                start = Offset(platX + platW * 0.68f, platY + 4f * scale),
                end = Offset(platX + platW * 0.54f, platY + 30f * scale),
                strokeWidth = 2.5f * scale
            )
        }
    } else if (kind == PlatformKind.SLIDING) {
        drawRect(
            color = SandyPlatformDark,
            topLeft = Offset(platX + 4f * scale, platY + grassH + 2f * scale),
            size = Size((platW - 8f * scale).coerceAtLeast(0f), 4f * scale)
        )
    }
}

private fun DrawScope.drawGoldenExitDoor(
    dx: Float,
    dy: Float,
    dw: Float,
    dh: Float,
    scale: Float,
    isBossStage: Boolean
) {
    val frameThick = 6f * scale
    // Outer shadow border
    drawRoundRect(
        color = DoorGoldShadow,
        topLeft = Offset(dx - 1.5f * scale, dy - 1.5f * scale),
        size = Size(dw + 3f * scale, dh + 1.5f * scale),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )
    // Golden outer frame
    drawRoundRect(
        color = DoorGoldFrame,
        topLeft = Offset(dx, dy),
        size = Size(dw, dh),
        cornerRadius = CornerRadius(3f * scale, 3f * scale)
    )
    // Pale glowing inner doorway
    drawRect(
        color = DoorInnerLight,
        topLeft = Offset(dx + frameThick, dy + frameThick),
        size = Size((dw - frameThick * 2f).coerceAtLeast(4f), (dh - frameThick).coerceAtLeast(4f))
    )
    // Subtle inner highlight strip
    drawRect(
        color = Color.White.copy(alpha = 0.6f),
        topLeft = Offset(dx + frameThick + 2f * scale, dy + frameThick + 2f * scale),
        size = Size(3f * scale, (dh - frameThick - 6f * scale).coerceAtLeast(2f))
    )

    if (isBossStage) {
        val lh = Path().apply {
            moveTo(dx + 2f * scale, dy + 4f * scale)
            lineTo(dx - 8f * scale, dy - 12f * scale)
            lineTo(dx + 12f * scale, dy + 1f * scale)
            close()
        }
        val rh = Path().apply {
            moveTo(dx + dw - 2f * scale, dy + 4f * scale)
            lineTo(dx + dw + 8f * scale, dy - 12f * scale)
            lineTo(dx + dw - 12f * scale, dy + 1f * scale)
            close()
        }
        drawPath(lh, SpikeBrightRed)
        drawPath(rh, SpikeBrightRed)
    }
}

private fun DrawScope.drawHeroCharacter(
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
    alpha: Float
) {
    val dir = if (facingRight) 1f else -1f
    val pivot = Offset(px + pw / 2f, py + ph)

    scale(scaleX = dir * squashX, scaleY = squashY, pivot = pivot) {
        val isMoving = abs(playerVx) > 12f
        val legSwing = when {
            !onGround -> if (playerVy < 0f) pw * 0.22f else -pw * 0.14f
            isMoving -> sin(runAnimPhase) * (pw * 0.24f)
            else -> 0f
        }
        val armSwing = when {
            !onGround -> -pw * 0.22f
            isMoving -> -sin(runAnimPhase) * (pw * 0.20f)
            else -> 0f
        }
        val bobY = if (onGround && isMoving) abs(sin(runAnimPhase * 2f)) * (-ph * 0.04f) else 0f
        val scarfWave = if (isMoving) sin(runAnimPhase * 2f) * (ph * 0.06f) else sin(runAnimPhase) * (ph * 0.02f)

        // 1. Fluttering crimson scarf tail behind neck
        val scarfTail = Path().apply {
            moveTo(px + pw * 0.24f, py + ph * 0.32f + bobY)
            lineTo(px - pw * 0.34f, py + ph * 0.27f + scarfWave + bobY)
            lineTo(px - pw * 0.26f, py + ph * 0.41f + scarfWave + bobY)
            lineTo(px + pw * 0.24f, py + ph * 0.39f + bobY)
            close()
        }
        drawPath(scarfTail, HeroScarfRed.copy(alpha = alpha))

        // 2. Back leg & boot
        val backLegX = px + pw * 0.24f - legSwing
        val legTopY = py + ph * 0.66f + bobY
        drawRoundRect(
            color = HeroBeltNavy.copy(alpha = alpha),
            topLeft = Offset(backLegX, legTopY),
            size = Size(pw * 0.26f, ph * 0.24f),
            cornerRadius = CornerRadius(pw * 0.08f, pw * 0.08f)
        )
        drawRoundRect(
            color = HeroBootDark.copy(alpha = alpha),
            topLeft = Offset(backLegX - pw * 0.02f, py + ph * 0.86f),
            size = Size(pw * 0.34f, ph * 0.14f),
            cornerRadius = CornerRadius(pw * 0.06f, pw * 0.06f)
        )

        // 3. Back arm
        drawRoundRect(
            color = HeroBeltNavy.copy(alpha = alpha),
            topLeft = Offset(px + pw * 0.66f - armSwing, py + ph * 0.38f + bobY),
            size = Size(pw * 0.22f, ph * 0.20f),
            cornerRadius = CornerRadius(pw * 0.08f, pw * 0.08f)
        )

        // 4. Hero Torso (cobalt blue tunic + highlight + belt)
        drawRoundRect(
            color = HeroSuitBlue.copy(alpha = alpha),
            topLeft = Offset(px + pw * 0.16f, py + ph * 0.32f + bobY),
            size = Size(pw * 0.68f, ph * 0.37f),
            cornerRadius = CornerRadius(pw * 0.12f, pw * 0.12f)
        )
        // Chest armor highlight
        drawRoundRect(
            color = HeroSuitLight.copy(alpha = alpha),
            topLeft = Offset(px + pw * 0.42f, py + ph * 0.36f + bobY),
            size = Size(pw * 0.34f, ph * 0.20f),
            cornerRadius = CornerRadius(pw * 0.06f, pw * 0.06f)
        )
        // Belt + gold buckle
        drawRect(
            color = HeroBeltNavy.copy(alpha = alpha),
            topLeft = Offset(px + pw * 0.16f, py + ph * 0.60f + bobY),
            size = Size(pw * 0.68f, ph * 0.08f)
        )
        drawRect(
            color = HudGoldStar.copy(alpha = alpha),
            topLeft = Offset(px + pw * 0.56f, py + ph * 0.60f + bobY),
            size = Size(pw * 0.16f, ph * 0.08f)
        )

        // 5. Scarf collar
        drawRoundRect(
            color = HeroScarfRed.copy(alpha = alpha),
            topLeft = Offset(px + pw * 0.18f, py + ph * 0.28f + bobY),
            size = Size(pw * 0.66f, ph * 0.10f),
            cornerRadius = CornerRadius(pw * 0.06f, pw * 0.06f)
        )

        // 6. Head (warm skin + styled dark spiky hair + expressive eye)
        drawRoundRect(
            color = HeroSkinTone.copy(alpha = alpha),
            topLeft = Offset(px + pw * 0.18f, py + ph * 0.06f + bobY),
            size = Size(pw * 0.68f, ph * 0.25f),
            cornerRadius = CornerRadius(pw * 0.14f, pw * 0.14f)
        )
        // Dark hair cap & back locks
        drawRoundRect(
            color = HeroHairDark.copy(alpha = alpha),
            topLeft = Offset(px + pw * 0.14f, py + bobY),
            size = Size(pw * 0.72f, ph * 0.12f),
            cornerRadius = CornerRadius(pw * 0.10f, pw * 0.10f)
        )
        drawRect(
            color = HeroHairDark.copy(alpha = alpha),
            topLeft = Offset(px + pw * 0.14f, py + ph * 0.08f + bobY),
            size = Size(pw * 0.22f, ph * 0.18f)
        )
        // Red headband stripe
        drawRect(
            color = HeroScarfRed.copy(alpha = alpha),
            topLeft = Offset(px + pw * 0.16f, py + ph * 0.09f + bobY),
            size = Size(pw * 0.68f, ph * 0.05f)
        )
        // Expressive eye looking forward
        drawRect(
            color = Color.White.copy(alpha = alpha),
            topLeft = Offset(px + pw * 0.60f, py + ph * 0.16f + bobY),
            size = Size(pw * 0.18f, ph * 0.09f)
        )
        drawRect(
            color = SilhouetteBlack.copy(alpha = alpha),
            topLeft = Offset(px + pw * 0.68f, py + ph * 0.17f + bobY),
            size = Size(pw * 0.10f, ph * 0.07f)
        )

        // 7. Front leg & boot
        val frontLegX = px + pw * 0.44f + legSwing
        drawRoundRect(
            color = HeroSuitBlue.copy(alpha = alpha),
            topLeft = Offset(frontLegX, legTopY),
            size = Size(pw * 0.28f, ph * 0.24f),
            cornerRadius = CornerRadius(pw * 0.08f, pw * 0.08f)
        )
        drawRoundRect(
            color = HeroBootDark.copy(alpha = alpha),
            topLeft = Offset(frontLegX - pw * 0.02f, py + ph * 0.86f),
            size = Size(pw * 0.36f, ph * 0.14f),
            cornerRadius = CornerRadius(pw * 0.06f, pw * 0.06f)
        )

        // 8. Front arm & fist
        val frontArmX = px + pw * 0.28f + armSwing
        drawRoundRect(
            color = HeroSuitLight.copy(alpha = alpha),
            topLeft = Offset(frontArmX, py + ph * 0.38f + bobY),
            size = Size(pw * 0.24f, ph * 0.18f),
            cornerRadius = CornerRadius(pw * 0.08f, pw * 0.08f)
        )
        drawRoundRect(
            color = HeroSkinTone.copy(alpha = alpha),
            topLeft = Offset(frontArmX + pw * 0.03f, py + ph * 0.52f + bobY),
            size = Size(pw * 0.20f, ph * 0.08f),
            cornerRadius = CornerRadius(pw * 0.05f, pw * 0.05f)
        )
    }
}

@Composable
private fun GoldStarBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerR = size.minDimension / 2f
        val innerR = outerR * 0.45f
        val path = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = Math.toRadians((i * 36.0) - 90.0)
            val x = cx + (cos(angle) * r).toFloat()
            val y = cy + (sin(angle) * r).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, HudGoldStar)
    }
}

@Composable
private fun PixelHeartIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.50f, h * 0.90f)
            cubicTo(w * 0.12f, h * 0.64f, w * 0.04f, h * 0.36f, w * 0.22f, h * 0.18f)
            cubicTo(w * 0.35f, h * 0.06f, w * 0.50f, h * 0.20f, w * 0.50f, h * 0.30f)
            cubicTo(w * 0.50f, h * 0.20f, w * 0.65f, h * 0.06f, w * 0.78f, h * 0.18f)
            cubicTo(w * 0.96f, h * 0.36f, w * 0.88f, h * 0.64f, w * 0.50f, h * 0.90f)
            close()
        }
        drawPath(path, SpikeBrightRed)
        drawPath(path, SilhouetteBlack, style = Stroke(width = 2.2f, join = StrokeJoin.Round))
        drawCircle(Color.White.copy(alpha = 0.75f), radius = w * 0.08f, center = Offset(w * 0.30f, h * 0.32f))
    }
}

@Composable
private fun RetroDirectionalControl(
    pointingLeft: Boolean,
    pressed: Boolean,
    contentDesc: String,
    tag: String,
    onPressedChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .size(width = 92.dp, height = 56.dp)
            .testTag(tag)
            .semantics { this.contentDescription = contentDesc }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressedChange(true)
                    waitForUpOrCancellation()
                    onPressedChange(false)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val c = 11.dp.toPx()
            val outer = octagonPath(0f, 0f, w, h, c)
            val inset = 4.dp.toPx()
            val inner = octagonPath(inset, inset, w - inset * 2f, h - inset * 2f, (c - 2.dp.toPx()).coerceAtLeast(4f))

            drawPath(outer, color = if (pressed) SilhouetteBlack else ArcadeGreen)
            drawPath(
                outer,
                color = CreamText,
                style = Stroke(width = 2.5.dp.toPx(), join = StrokeJoin.Miter)
            )
            drawPath(
                inner,
                color = if (pressed) ArcadeGreenBright else ArcadeGreenDark,
                style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Miter)
            )

            // Crisp bold directional arrow inside
            val arrowColor = if (pressed) ArcadeGreenBright else Color.White
            val cx = w / 2f
            val cy = h / 2f
            val shaftH = 4.5.dp.toPx()
            val arrowPath = Path().apply {
                if (pointingLeft) {
                    moveTo(cx - 15.dp.toPx(), cy)
                    lineTo(cx - 2.dp.toPx(), cy - 11.dp.toPx())
                    lineTo(cx - 2.dp.toPx(), cy - shaftH)
                    lineTo(cx + 14.dp.toPx(), cy - shaftH)
                    lineTo(cx + 14.dp.toPx(), cy + shaftH)
                    lineTo(cx - 2.dp.toPx(), cy + shaftH)
                    lineTo(cx - 2.dp.toPx(), cy + 11.dp.toPx())
                } else {
                    moveTo(cx + 15.dp.toPx(), cy)
                    lineTo(cx + 2.dp.toPx(), cy - 11.dp.toPx())
                    lineTo(cx + 2.dp.toPx(), cy - shaftH)
                    lineTo(cx - 14.dp.toPx(), cy - shaftH)
                    lineTo(cx - 14.dp.toPx(), cy + shaftH)
                    lineTo(cx + 2.dp.toPx(), cy + shaftH)
                    lineTo(cx + 2.dp.toPx(), cy + 11.dp.toPx())
                }
                close()
            }
            drawPath(arrowPath, color = arrowColor)
        }
    }
}

@Composable
private fun RetroJumpControl(
    pressed: Boolean,
    contentDesc: String,
    tag: String,
    onPressedChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .size(width = 96.dp, height = 58.dp)
            .testTag(tag)
            .semantics { this.contentDescription = contentDesc }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressedChange(true)
                    waitForUpOrCancellation()
                    onPressedChange(false)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val c = 11.dp.toPx()
            val outer = octagonPath(0f, 0f, w, h, c)
            val inset = 4.dp.toPx()
            val inner = octagonPath(inset, inset, w - inset * 2f, h - inset * 2f, (c - 2.dp.toPx()).coerceAtLeast(4f))

            drawPath(outer, color = if (pressed) SilhouetteBlack else ArcadeGreen)
            drawPath(
                outer,
                color = CreamText,
                style = Stroke(width = 2.5.dp.toPx(), join = StrokeJoin.Miter)
            )
            drawPath(
                inner,
                color = if (pressed) ArcadeGreenBright else ArcadeGreenDark,
                style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Miter)
            )

            // Crisp upward jump triangle inside
            val iconColor = if (pressed) ArcadeGreenBright else Color.White
            val cx = w / 2f
            val cy = h / 2f
            val tri = Path().apply {
                moveTo(cx, cy - 11.dp.toPx())
                lineTo(cx + 14.dp.toPx(), cy + 10.dp.toPx())
                lineTo(cx - 14.dp.toPx(), cy + 10.dp.toPx())
                close()
            }
            drawPath(tri, color = iconColor)
            drawPath(
                tri,
                color = iconColor,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

private fun octagonPath(x: Float, y: Float, w: Float, h: Float, c: Float): Path {
    return Path().apply {
        moveTo(x + c, y)
        lineTo(x + w - c, y)
        lineTo(x + w, y + c)
        lineTo(x + w, y + h - c)
        lineTo(x + w - c, y + h)
        lineTo(x + c, y + h)
        lineTo(x, y + h - c)
        lineTo(x, y + c)
        close()
    }
}

@Composable
private fun GameModalOverlay(
    title: String,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SilhouetteBlack.copy(alpha = 0.68f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CrimsonDeep),
            border = BorderStroke(2.5.dp, SandyPlatform),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .padding(16.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = CoralTitle,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                content()
            }
        }
    }
}
