package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ads.InterstitialAdManager
import com.example.ads.RewardedAdManager
import com.example.ads.findActivity
import com.example.audio.RetroSoundEngine
import com.example.game.GameEngine
import com.example.game.GameHudSnapshot
import com.example.game.GameInputState
import com.example.game.GameMode
import com.example.game.StageDefinitions
import com.example.ui.components.CartoonButton
import com.example.ui.components.CartoonIconButton
import com.example.ui.components.CartoonOutlinedText
import com.example.ui.components.CartoonPalette
import com.example.ui.components.CartoonPill
import com.example.ui.components.CartoonStripedProgressBar
import com.example.ui.components.drawCartoonClouds
import com.example.ui.components.drawCartoonCrusher
import com.example.ui.components.drawCartoonExitDoor
import com.example.ui.components.drawCartoonForegroundHills
import com.example.ui.components.drawCartoonHero
import com.example.ui.components.drawCartoonMountains
import com.example.ui.components.drawCartoonOrb
import com.example.ui.components.drawCartoonPlatform
import com.example.ui.components.drawCartoonSaw
import com.example.ui.components.drawCartoonSkyCelestial
import com.example.ui.components.drawCartoonSpikes
import com.example.ui.components.drawGameplayAmbientParticles
import com.example.ui.theme.CartoonBodyFamily
import com.example.ui.theme.CartoonDisplayFamily
import com.example.ui.theme.WorldBiomes
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GamePlayScreen(
    mode: GameMode,
    initialStageNumber: Int,
    bestEndlessScore: Long,
    soundEngine: RetroSoundEngine,
    rewardedAdManager: RewardedAdManager? = null,
    interstitialAdManager: InterstitialAdManager? = null,
    onEndlessRunFinished: (score: Int, distanceMeters: Int, trapsCleared: Int, durationSec: Int, cause: String) -> Unit,
    onStageOutcome: (stageNumber: Int, cleared: Boolean, timeMs: Long) -> Unit,
    onExitToMap: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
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

    // Trigger tactile haptics on jump launch, trap damage/death, and stage clear
    var prevDeaths by remember { mutableStateOf(0) }
    var prevHearts by remember { mutableStateOf(hud.hearts) }
    LaunchedEffect(hud.isStageCleared) {
        if (hud.isStageCleared) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    LaunchedEffect(hud.isDead, hud.deathsThisSession, hud.hearts) {
        val tookDamage = hud.isDead || hud.deathsThisSession > prevDeaths || hud.hearts < prevHearts
        prevDeaths = hud.deathsThisSession
        prevHearts = hud.hearts
        if (tookDamage) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    LaunchedEffect(jumpPressed) {
        if (jumpPressed && engine.onGround && !engine.isPaused && !engine.isDead) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    LaunchedEffect(engine) {
        engine.setCallbacks(
            onEndlessGameOver = onEndlessRunFinished,
            onStageOutcome = { stageNumber, cleared, timeMs ->
                onStageOutcome(stageNumber, cleared, timeMs)
                if (cleared) {
                    interstitialAdManager?.recordLevelCompleted()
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

    val biome = remember(hud.stageNumber, mode) {
        if (mode == GameMode.STAGE) WorldBiomes.forStage(hud.stageNumber) else WorldBiomes.forWorldIndex(0)
    }

    // 3D perspective entrance pop/tilt whenever starting a new stage or mode
    val stageEnterTiltX = remember { Animatable(0f) }
    val stageEnterScale = remember { Animatable(1f) }
    val bannerFlipX = remember { Animatable(0f) }
    LaunchedEffect(mode, hud.stageNumber) {
        stageEnterTiltX.snapTo(8f)
        stageEnterScale.snapTo(0.95f)
        bannerFlipX.snapTo(38f)
        launch {
            stageEnterTiltX.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            stageEnterScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            bannerFlipX.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(biome.skyTop)
    ) {
        // Full-screen Vibrant 2D/3D Cartoon Gameplay Canvas
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    cameraDistance = 16f * density
                    rotationX = stageEnterTiltX.value
                    scaleX = stageEnterScale.value
                    scaleY = stageEnterScale.value
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val tick = frameTick
                if (tick < 0L) return@Canvas
                val timeSec = (tick / 1_000_000_000.0).toFloat()

                // Biome-aware cartoon sky gradient
                drawRect(
                    brush = Brush.verticalGradient(colors = listOf(biome.skyTop, biome.skyBottom)),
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

                // 1. Cartoon Sun (day worlds) or Twinkling Stars + Moon (dusk/hardcore worlds)
                drawCartoonSkyCelestial(
                    biome = biome,
                    timeSec = timeSec,
                    screenWidth = size.width,
                    screenHeight = size.height,
                    scale = scale
                )

                // 2. Soft rounded parallax cartoon mountains
                drawCartoonMountains(
                    cameraX = engine.cameraX,
                    scale = scale,
                    screenWidth = size.width,
                    screenHeight = size.height,
                    color = biome.mountainFar.copy(alpha = 0.56f),
                    highlightColor = biome.cloudColor,
                    speed = 0.10f,
                    peakH = 150f
                )

                // 3. Puffy comic cartoon clouds
                drawCartoonClouds(
                    cameraX = engine.cameraX,
                    scale = scale,
                    screenWidth = size.width,
                    screenHeight = size.height,
                    cloudColor = biome.cloudColor,
                    shadeColor = biome.cloudShade
                )

                // 3.5 Unique per-world animated sky particles (snow, embers, sparks, fireflies, etc.)
                drawGameplayAmbientParticles(
                    worldIndex = biome.worldIndex,
                    timeSec = timeSec,
                    screenWidth = size.width,
                    screenHeight = size.height,
                    scale = scale
                )

                val shakeX = if (engine.screenShake > 0f) (Random.nextFloat() - 0.5f) * engine.screenShake else 0f
                val shakeY = if (engine.screenShake > 0f) (Random.nextFloat() - 0.5f) * engine.screenShake else 0f

                // World layer
                drawContext.canvas.save()
                drawContext.canvas.translate(
                    dx = (-engine.cameraX + shakeX) * scale,
                    dy = (verticalCenterOffset + shakeY) * scale
                )

                // 4. Chunky comic-outlined cartoon platforms
                for (plat in engine.platforms) {
                    if (plat.x + plat.width < engine.cameraX - 40f || plat.x > engine.cameraX + worldVisW + 40f) {
                        continue
                    }
                    drawCartoonPlatform(
                        platX = plat.x * scale,
                        platY = plat.y * scale,
                        platW = plat.width * scale,
                        platH = plat.height * scale,
                        scale = scale,
                        kind = plat.kind,
                        triggered = plat.triggered,
                        seed = plat.id,
                        biome = biome
                    )
                }

                // 5. Magical Glowing Cartoon Exit Door
                engine.exitDoor?.let { door ->
                    drawCartoonExitDoor(
                        dx = door.currentX * scale,
                        dy = door.y * scale,
                        dw = door.width * scale,
                        dh = door.height * scale,
                        scale = scale,
                        isBossStage = hud.stageNumber > 0 && hud.stageNumber % 10 == 0,
                        timeSec = timeSec
                    )
                }

                // 6. Plump spinning 3D golden star orbs (Endless mode)
                for (orb in engine.orbs) {
                    if (orb.collected) continue
                    val bobY = sin(orb.bobPhase) * 4f
                    drawCartoonOrb(
                        cx = orb.x * scale,
                        cy = (orb.y + bobY) * scale,
                        r = 9.5f * scale,
                        scale = scale,
                        spinPhase = orb.bobPhase * 1.8f
                    )
                }

                // 7. Gleaming cartoon triangular spikes
                for (spike in engine.spikes) {
                    drawCartoonSpikes(
                        x = spike.x,
                        baseY = spike.baseY,
                        width = spike.width,
                        activeHeight = spike.activeHeight,
                        direction = spike.direction,
                        scale = scale
                    )
                }

                // 8. Angry cartoon Thwomp crushers
                for (crusher in engine.crushers) {
                    drawCartoonCrusher(
                        cx = crusher.x * scale,
                        cy = crusher.y * scale,
                        cw = crusher.width * scale,
                        ch = crusher.height * scale,
                        triggered = crusher.triggered,
                        scale = scale
                    )
                }

                // 9. Spinning 10-tooth metallic cartoon buzzsaws
                for (saw in engine.saws) {
                    drawCartoonSaw(
                        cx = saw.currentX * scale,
                        cy = saw.centerY * scale,
                        r = saw.radius * scale,
                        rotationDeg = saw.rotationDeg,
                        scale = scale
                    )
                }

                // 10. Expressive 3D volumetric cartoon hero + dynamic height-scaled floor contact shadow
                if (!engine.isDead) {
                    val heroCenterX = engine.playerX + GameEngine.PLAYER_WIDTH * 0.5f
                    val heroBottomY = engine.playerY + GameEngine.PLAYER_HEIGHT
                    var nearestGroundY = Float.MAX_VALUE
                    for (plat in engine.platforms) {
                        if (heroCenterX in plat.x..(plat.x + plat.width) && plat.y >= heroBottomY - 6f) {
                            if (plat.y < nearestGroundY) nearestGroundY = plat.y
                        }
                    }
                    if (nearestGroundY < Float.MAX_VALUE) {
                        val airDist = (nearestGroundY - heroBottomY).coerceAtLeast(0f)
                        if (airDist < 190f) {
                            val sFactor = (1f - airDist / 190f).coerceIn(0.24f, 1f)
                            val shadowW = GameEngine.PLAYER_WIDTH * 1.12f * sFactor * scale
                            val shadowH = 8.5f * sFactor * scale
                            drawOval(
                                color = Color(0xFF0F172A).copy(alpha = 0.34f * sFactor),
                                topLeft = Offset(heroCenterX * scale - shadowW * 0.5f, nearestGroundY * scale - shadowH * 0.48f),
                                size = Size(shadowW, shadowH)
                            )
                        }
                    }

                    val blinkHidden = engine.invulnerableTimer > 0f && ((engine.invulnerableTimer * 18f).toInt() % 2 == 0)
                    val heroAlpha = if (blinkHidden) 0.35f else 1f
                    drawCartoonHero(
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
                        alpha = heroAlpha,
                        timeSec = timeSec,
                        hasShield = hud.hearts >= 2
                    )
                }

                // 11. Soft rounded cartoon dust & burst particles
                for (p in engine.particles) {
                    val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
                    drawCircle(
                        color = Color(p.colorHex).copy(alpha = alpha),
                        radius = (p.size * 0.62f * scale).coerceAtLeast(1.5f),
                        center = Offset(p.x * scale, p.y * scale)
                    )
                }

                drawContext.canvas.restore()

                // 12. Foreground rolling cartoon hills with flowers/accents
                drawCartoonForegroundHills(
                    cameraX = engine.cameraX,
                    scale = scale,
                    screenWidth = size.width,
                    screenHeight = size.height,
                    backColor = biome.mountainNear.copy(alpha = 0.88f),
                    frontColor = biome.topEdge.copy(alpha = 0.78f),
                    accentColor = biome.accent
                )
            }
        }

        // Top 2D Cartoon HUD
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Top-left chunky glossy icon buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CartoonIconButton(
                    onClick = {
                        engine.isPaused = !engine.isPaused
                        hud = engine.snapshot()
                    },
                    topColor = CartoonPalette.GoldTop,
                    bottomColor = CartoonPalette.GoldBottom,
                    lipColor = CartoonPalette.GoldLip,
                    modifier = Modifier.testTag("pause_button")
                ) {
                    Icon(
                        imageVector = if (hud.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = stringResource(R.string.pause_cd),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                CartoonIconButton(
                    onClick = {
                        if (mode == GameMode.ENDLESS) engine.startEndless(false) else engine.startStage(hud.stageNumber, false)
                        hud = engine.snapshot()
                    },
                    topColor = CartoonPalette.BlueTop,
                    bottomColor = CartoonPalette.BlueBottom,
                    lipColor = CartoonPalette.BlueLip,
                    modifier = Modifier.testTag("restart_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.restart_cd),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                CartoonIconButton(
                    onClick = onExitToMap,
                    topColor = CartoonPalette.CoralTop,
                    bottomColor = CartoonPalette.CoralBottom,
                    lipColor = CartoonPalette.CoralLip,
                    modifier = Modifier.testTag("exit_map_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = stringResource(R.string.exit_cd),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Top-center warm cream comic stage banner + candy progress bar
            val doorX = engine.exitDoor?.currentX ?: 1f
            val stageProgress = if (mode == GameMode.STAGE && doorX > 80f) {
                (engine.playerX / doorX).coerceIn(0f, 1f)
            } else {
                0f
            }
            val bannerShape = RoundedCornerShape(16.dp)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .graphicsLayer {
                            cameraDistance = 12f * density
                            rotationX = bannerFlipX.value
                        }
                        .clip(bannerShape)
                        .background(CartoonPalette.Ink, bannerShape)
                        .padding(2.5.dp)
                        .clip(RoundedCornerShape(13.5.dp))
                        .background(CartoonPalette.CreamDeep, RoundedCornerShape(13.5.dp))
                        .padding(bottom = 2.5.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(CartoonPalette.Cream)
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                ) {
                    if (mode == GameMode.STAGE) {
                        val stageName = remember(hud.stageNumber) { StageDefinitions.getStage(hud.stageNumber).name }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CartoonPill(
                                containerColor = biome.accent,
                                contentPadding = PaddingValues(horizontal = 7.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "LVL ${hud.stageNumber}",
                                    fontFamily = CartoonDisplayFamily,
                                    fontSize = 11.sp,
                                    color = CartoonPalette.Ink
                                )
                            }
                            Text(
                                text = stageName,
                                fontFamily = CartoonDisplayFamily,
                                fontSize = 13.sp,
                                color = CartoonPalette.TextDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        // Animated candy-striped comic progress bar with live runner marker
                        CartoonStripedProgressBar(
                            progress = stageProgress,
                            modifier = Modifier.width(204.dp),
                            height = 12.dp,
                            trackColor = Color(0xFFCBD5E1),
                            stripeShift = ((frameTick / 1_000_000_000.0) * 38.0).toFloat(),
                            showRunnerDot = true
                        )
                    } else {
                        Text(
                            text = "ENDLESS • ${hud.distanceMeters}m",
                            fontFamily = CartoonDisplayFamily,
                            fontSize = 15.sp,
                            color = CartoonPalette.TextDark
                        )
                    }
                }

                if (mode == GameMode.ENDLESS) {
                    CartoonPill(
                        containerColor = CartoonPalette.Cream,
                        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = CartoonPalette.GoldBottom,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "SCORE ${hud.score} • BEST ${maxOf(bestEndlessScore, hud.score.toLong())}",
                            fontFamily = CartoonDisplayFamily,
                            fontSize = 12.sp,
                            color = CartoonPalette.TextDark
                        )
                    }
                }
            }

            // Top-right chunky cartoon Heart Pill with subtle living pulse
            val hasShield = hud.hearts >= 2
            val pulseWave = sin(((frameTick / 1_000_000_000.0) * if (hasShield) 4.2 else 3.0).toFloat())
            val heartScale = 1f + pulseWave * (if (hasShield) 0.045f else 0.025f)
            CartoonPill(
                containerColor = if (hasShield) CartoonPalette.GoldTop else CartoonPalette.Cream,
                borderColor = CartoonPalette.Ink,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = heartScale
                        scaleY = heartScale
                    }
                    .testTag("hearts_badge")
            ) {
                CartoonHeartIcon(modifier = Modifier.size(22.dp))
                CartoonOutlinedText(
                    text = "x${hud.hearts}",
                    fontSize = 17.sp,
                    color = if (hasShield) Color.White else CartoonPalette.CoralBottom,
                    strokeWidth = 4.5f
                )
            }
        }

        // Bottom Chunky 2D Cartoon Tactile Controls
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
                CartoonDirectionalControl(
                    pointingLeft = true,
                    pressed = leftPressed,
                    contentDesc = stringResource(R.string.move_left_cd),
                    tag = "control_left",
                    onPressedChange = { leftPressed = it }
                )
                CartoonDirectionalControl(
                    pointingLeft = false,
                    pressed = rightPressed,
                    contentDesc = stringResource(R.string.move_right_cd),
                    tag = "control_right",
                    onPressedChange = { rightPressed = it }
                )
            }

            CartoonJumpControl(
                pressed = jumpPressed,
                contentDesc = stringResource(R.string.jump_cd),
                tag = "control_jump",
                onPressedChange = { jumpPressed = it }
            )
        }

        // Pause Overlay
        if (hud.isPaused) {
            CartoonGameModal(
                title = stringResource(R.string.paused_title),
                ribbonTop = CartoonPalette.GoldTop,
                ribbonBottom = CartoonPalette.GoldBottom
            ) {
                Text(
                    text = if (mode == GameMode.ENDLESS) "ENDLESS RUN • ${hud.distanceMeters}m" else "LVL ${hud.stageNumber} • ${hud.stageName}",
                    fontFamily = CartoonDisplayFamily,
                    fontSize = 15.sp,
                    color = CartoonPalette.TextDark,
                    textAlign = TextAlign.Center
                )
                if (adFeedbackMsg != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = adFeedbackMsg.orEmpty(),
                        fontFamily = CartoonBodyFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = CartoonPalette.CoralLip,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                CartoonButton(
                    onClick = {
                        adFeedbackMsg = null
                        engine.isPaused = false
                        hud = engine.snapshot()
                    },
                    topColor = CartoonPalette.GreenTop,
                    bottomColor = CartoonPalette.GreenBottom,
                    lipColor = CartoonPalette.GreenLip,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("resume_button")
                ) {
                    CartoonOutlinedText(stringResource(R.string.resume_btn), fontSize = 16.sp, strokeWidth = 5f)
                }
                if (rewardedAdManager != null && hud.hearts < 2) {
                    Spacer(modifier = Modifier.height(10.dp))
                    CartoonButton(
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
                                    onNotReady = { msg -> adFeedbackMsg = msg },
                                    onClosedWithoutReward = { msg -> adFeedbackMsg = msg }
                                )
                            }
                        },
                        topColor = CartoonPalette.GoldTop,
                        bottomColor = CartoonPalette.GoldBottom,
                        lipColor = CartoonPalette.GoldLip,
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("watch_ad_shield_button")
                    ) {
                        CartoonOutlinedText(
                            text = if (isAdReady) "WATCH AD • +1 EXTRA LIFE" else "LOADING AD • +1 LIFE",
                            fontSize = 14.sp,
                            strokeWidth = 4.5f
                        )
                    }
                } else if (hud.hearts >= 2) {
                    Spacer(modifier = Modifier.height(8.dp))
                    CartoonPill(containerColor = CartoonPalette.GoldTop) {
                        Text(
                            text = "EXTRA LIFE ACTIVE (x2)",
                            fontFamily = CartoonDisplayFamily,
                            fontSize = 12.sp,
                            color = CartoonPalette.Ink
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                CartoonButton(
                    onClick = {
                        adFeedbackMsg = null
                        onExitToMap()
                    },
                    topColor = CartoonPalette.BlueTop,
                    bottomColor = CartoonPalette.BlueBottom,
                    lipColor = CartoonPalette.BlueLip,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    CartoonOutlinedText(stringResource(R.string.world_map_btn), fontSize = 15.sp, strokeWidth = 4.5f)
                }
            }
        }

        // Stage Cleared Overlay
        if (hud.isStageCleared) {
            var launchingTransitionAd by remember(hud.stageNumber, hud.isStageCleared) {
                mutableStateOf(false)
            }

            fun navigateAfterStageClear(advanceToNext: Boolean) {
                val nextStageNum = hud.stageNumber + 1
                if (advanceToNext) {
                    engine.startStage(nextStageNum, resetSessionDeaths = true)
                    hud = engine.snapshot()
                } else {
                    onExitToMap()
                }
            }

            fun proceedAfterStageClear(advanceToNext: Boolean) {
                if (launchingTransitionAd) return
                val activity = context.findActivity()
                if (activity != null && interstitialAdManager != null) {
                    launchingTransitionAd = true
                    interstitialAdManager.showIfEligible(activity) {
                        launchingTransitionAd = false
                        navigateAfterStageClear(advanceToNext)
                    }
                } else {
                    navigateAfterStageClear(advanceToNext)
                }
            }

            CartoonGameModal(
                title = stringResource(R.string.stage_clear_title),
                ribbonTop = CartoonPalette.GreenTop,
                ribbonBottom = CartoonPalette.GreenBottom
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { starIdx ->
                        val starPop = remember(hud.stageNumber, hud.isStageCleared) { Animatable(0f) }
                        LaunchedEffect(hud.stageNumber, hud.isStageCleared) {
                            starPop.snapTo(0f)
                            delay(100L + starIdx * 110L)
                            starPop.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = CartoonPalette.GoldBottom,
                            modifier = Modifier
                                .size(32.dp)
                                .graphicsLayer {
                                    val p = starPop.value
                                    cameraDistance = 12f * density
                                    rotationY = (1f - p) * 180f
                                    scaleX = 0.25f + 0.75f * p
                                    scaleY = 0.25f + 0.75f * p
                                }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${hud.stageName}\nCleared in ${String.format("%.2fs", hud.elapsedMs / 1000f)} • ${hud.deathsThisSession} deaths",
                    fontFamily = CartoonBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = CartoonPalette.TextDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                if (hud.stageNumber < StageDefinitions.TOTAL_STAGES) {
                    CartoonButton(
                        onClick = { proceedAfterStageClear(advanceToNext = true) },
                        topColor = CartoonPalette.GreenTop,
                        bottomColor = CartoonPalette.GreenBottom,
                        lipColor = CartoonPalette.GreenLip,
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("next_stage_button")
                    ) {
                        CartoonOutlinedText(stringResource(R.string.next_stage_btn), fontSize = 17.sp, strokeWidth = 5f)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
                CartoonButton(
                    onClick = { proceedAfterStageClear(advanceToNext = false) },
                    topColor = CartoonPalette.BlueTop,
                    bottomColor = CartoonPalette.BlueBottom,
                    lipColor = CartoonPalette.BlueLip,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    CartoonOutlinedText(stringResource(R.string.world_map_btn), fontSize = 15.sp, strokeWidth = 4.5f)
                }
            }
        }

        // Endless Mode Game Over Overlay
        if (mode == GameMode.ENDLESS && hud.isDead) {
            val isNewBest = hud.score.toLong() > bestEndlessScore && hud.score > 0
            CartoonGameModal(
                title = stringResource(R.string.game_over_title),
                ribbonTop = CartoonPalette.CoralTop,
                ribbonBottom = CartoonPalette.CoralBottom
            ) {
                if (isNewBest) {
                    CartoonPill(containerColor = CartoonPalette.GoldTop) {
                        Text(
                            text = stringResource(R.string.new_best_badge),
                            fontFamily = CartoonDisplayFamily,
                            fontSize = 13.sp,
                            color = CartoonPalette.Ink
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Text(
                    text = "Stopped by ${hud.causeOfDeath}",
                    fontFamily = CartoonBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = CartoonPalette.CoralLip
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "SCORE ${hud.score} • ${hud.distanceMeters}m • ${hud.trapsCleared} TRAPS",
                    fontFamily = CartoonDisplayFamily,
                    fontSize = 13.sp,
                    color = CartoonPalette.TextDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                if (adFeedbackMsg != null) {
                    Text(
                        text = adFeedbackMsg.orEmpty(),
                        fontFamily = CartoonBodyFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = CartoonPalette.CoralLip,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                if (rewardedAdManager != null) {
                    CartoonButton(
                        onClick = {
                            val activity = context.findActivity()
                            if (activity == null) {
                                adFeedbackMsg = "Unable to open ad from this context."
                            } else {
                                rewardedAdManager.showRewardedAd(
                                    activity = activity,
                                    onRewardEarned = {
                                        adFeedbackMsg = null
                                        engine.reviveEndlessWithExtraLife()
                                        hud = engine.snapshot()
                                    },
                                    onNotReady = { msg -> adFeedbackMsg = msg },
                                    onClosedWithoutReward = { msg -> adFeedbackMsg = msg }
                                )
                            }
                        },
                        topColor = CartoonPalette.GoldTop,
                        bottomColor = CartoonPalette.GoldBottom,
                        lipColor = CartoonPalette.GoldLip,
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("endless_revive_ad_button")
                    ) {
                        CartoonOutlinedText(
                            text = if (isAdReady) "WATCH AD • REVIVE (+2 LIVES)" else "LOADING AD • REVIVE",
                            fontSize = 13.5.sp,
                            strokeWidth = 4.5f
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
                CartoonButton(
                    onClick = {
                        engine.startEndless(resetSessionDeaths = false)
                        hud = engine.snapshot()
                    },
                    topColor = CartoonPalette.GreenTop,
                    bottomColor = CartoonPalette.GreenBottom,
                    lipColor = CartoonPalette.GreenLip,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("retry_endless_button")
                ) {
                    CartoonOutlinedText(stringResource(R.string.retry_btn), fontSize = 16.sp, strokeWidth = 5f)
                }
                Spacer(modifier = Modifier.height(10.dp))
                CartoonButton(
                    onClick = onExitToMap,
                    topColor = CartoonPalette.BlueTop,
                    bottomColor = CartoonPalette.BlueBottom,
                    lipColor = CartoonPalette.BlueLip,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    CartoonOutlinedText(stringResource(R.string.world_map_btn), fontSize = 15.sp, strokeWidth = 4.5f)
                }
            }
        }
    }
}

@Composable
private fun CartoonHeartIcon(modifier: Modifier = Modifier) {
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
        drawPath(path, Color(0xFFFF4D4D))
        drawPath(path, CartoonPalette.Ink, style = Stroke(width = 3.2f, join = StrokeJoin.Round))
        drawCircle(Color.White.copy(alpha = 0.82f), radius = w * 0.09f, center = Offset(w * 0.30f, h * 0.32f))
    }
}

@Composable
private fun CartoonDirectionalControl(
    pointingLeft: Boolean,
    pressed: Boolean,
    contentDesc: String,
    tag: String,
    onPressedChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .size(width = 88.dp, height = 62.dp)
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
            val cr = CornerRadius(18.dp.toPx(), 18.dp.toPx())
            val lip = if (pressed) 1.5.dp.toPx() else 5.dp.toPx()
            val topCol = if (pressed) CartoonPalette.GoldTop else CartoonPalette.BlueTop.copy(alpha = 0.88f)
            val botCol = if (pressed) CartoonPalette.GoldBottom else CartoonPalette.BlueBottom.copy(alpha = 0.88f)
            val lipCol = if (pressed) CartoonPalette.GoldLip else CartoonPalette.BlueLip

            // Comic outer border + 3D bottom lip
            drawRoundRect(CartoonPalette.Ink, Offset.Zero, Size(w, h), cr)
            val innerPad = 3.dp.toPx()
            val innerCr = CornerRadius(15.dp.toPx(), 15.dp.toPx())
            drawRoundRect(lipCol, Offset(innerPad, innerPad), Size(w - innerPad * 2f, h - innerPad * 2f), innerCr)
            drawRoundRect(
                Brush.verticalGradient(listOf(topCol, botCol)),
                Offset(innerPad, innerPad),
                Size(w - innerPad * 2f, h - innerPad * 2f - lip),
                innerCr
            )
            // Glossy top reflection
            drawRoundRect(
                Color.White.copy(alpha = 0.34f),
                Offset(innerPad + 6.dp.toPx(), innerPad + 3.dp.toPx()),
                Size(w - innerPad * 2f - 12.dp.toPx(), 12.dp.toPx()),
                CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )

            val cx = w / 2f
            val cy = (h - lip) / 2f
            val shaftH = 5.dp.toPx()
            val arrowPath = Path().apply {
                if (pointingLeft) {
                    moveTo(cx - 15.dp.toPx(), cy)
                    lineTo(cx - 1.dp.toPx(), cy - 12.dp.toPx())
                    lineTo(cx - 1.dp.toPx(), cy - shaftH)
                    lineTo(cx + 14.dp.toPx(), cy - shaftH)
                    lineTo(cx + 14.dp.toPx(), cy + shaftH)
                    lineTo(cx - 1.dp.toPx(), cy + shaftH)
                    lineTo(cx - 1.dp.toPx(), cy + 12.dp.toPx())
                } else {
                    moveTo(cx + 15.dp.toPx(), cy)
                    lineTo(cx + 1.dp.toPx(), cy - 12.dp.toPx())
                    lineTo(cx + 1.dp.toPx(), cy - shaftH)
                    lineTo(cx - 14.dp.toPx(), cy - shaftH)
                    lineTo(cx - 14.dp.toPx(), cy + shaftH)
                    lineTo(cx + 1.dp.toPx(), cy + shaftH)
                    lineTo(cx + 1.dp.toPx(), cy + 12.dp.toPx())
                }
                close()
            }
            drawPath(arrowPath, Color.White)
            drawPath(arrowPath, CartoonPalette.Ink, style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round))
        }
    }
}

@Composable
private fun CartoonJumpControl(
    pressed: Boolean,
    contentDesc: String,
    tag: String,
    onPressedChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .size(width = 96.dp, height = 68.dp)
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
            val cr = CornerRadius(20.dp.toPx(), 20.dp.toPx())
            val lip = if (pressed) 1.5.dp.toPx() else 5.5.dp.toPx()
            val topCol = if (pressed) CartoonPalette.GoldTop else CartoonPalette.GreenTop.copy(alpha = 0.92f)
            val botCol = if (pressed) CartoonPalette.GoldBottom else CartoonPalette.GreenBottom.copy(alpha = 0.92f)
            val lipCol = if (pressed) CartoonPalette.GoldLip else CartoonPalette.GreenLip

            drawRoundRect(CartoonPalette.Ink, Offset.Zero, Size(w, h), cr)
            val innerPad = 3.dp.toPx()
            val innerCr = CornerRadius(17.dp.toPx(), 17.dp.toPx())
            drawRoundRect(lipCol, Offset(innerPad, innerPad), Size(w - innerPad * 2f, h - innerPad * 2f), innerCr)
            drawRoundRect(
                Brush.verticalGradient(listOf(topCol, botCol)),
                Offset(innerPad, innerPad),
                Size(w - innerPad * 2f, h - innerPad * 2f - lip),
                innerCr
            )
            drawRoundRect(
                Color.White.copy(alpha = 0.36f),
                Offset(innerPad + 6.dp.toPx(), innerPad + 3.dp.toPx()),
                Size(w - innerPad * 2f - 12.dp.toPx(), 13.dp.toPx()),
                CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )

            val cx = w / 2f
            val cy = (h - lip) / 2f
            val tri = Path().apply {
                moveTo(cx, cy - 13.dp.toPx())
                lineTo(cx + 15.dp.toPx(), cy + 10.dp.toPx())
                lineTo(cx - 15.dp.toPx(), cy + 10.dp.toPx())
                close()
            }
            drawPath(tri, Color.White)
            drawPath(
                tri,
                CartoonPalette.Ink,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
private fun CartoonGameModal(
    title: String,
    ribbonTop: Color,
    ribbonBottom: Color,
    content: @Composable () -> Unit
) {
    val cardShape = RoundedCornerShape(24.dp)
    val innerShape = RoundedCornerShape(21.dp)

    val popAnim = remember { Animatable(0f) }
    LaunchedEffect(title) {
        popAnim.snapTo(0f)
        popAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A).copy(alpha = 0.65f * popAnim.value.coerceIn(0f, 1f))),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .padding(16.dp)
                .widthIn(max = 390.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    val p = popAnim.value
                    cameraDistance = 14f * density
                    rotationX = (1f - p) * 22f
                    val s = 0.82f + 0.18f * p
                    scaleX = s
                    scaleY = s
                    alpha = p.coerceIn(0f, 1f)
                }
                .clip(cardShape)
                .background(CartoonPalette.Ink, cardShape)
                .padding(3.5.dp)
                .clip(innerShape)
                .background(CartoonPalette.CreamDeep, innerShape)
                .padding(bottom = 5.dp)
                .clip(innerShape)
                .background(CartoonPalette.Cream)
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(ribbonTop, ribbonBottom)))
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CartoonOutlinedText(
                        text = title,
                        fontSize = 24.sp,
                        color = Color.White,
                        strokeWidth = 6f
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(CartoonPalette.Ink)
                )
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    content()
                }
            }
        }
    }
}
