package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ads.AnchoredAdaptiveBannerAd
import com.example.ads.RewardedAdManager
import com.example.ads.findActivity
import com.example.data.PlayerProfile
import com.example.data.StageProgress
import com.example.data.UiState
import com.example.game.StageDefinitions
import com.example.ui.components.CartoonButton
import com.example.ui.components.CartoonIconButton
import com.example.ui.components.CartoonOutlinedText
import com.example.ui.components.CartoonPalette
import com.example.ui.components.CartoonPill
import com.example.ui.components.CartoonStripedProgressBar
import com.example.ui.components.CartoonWorldBackdrop
import com.example.ui.components.ISLAND_DOOR_ANCHORS
import com.example.ui.components.IslandPalette
import com.example.ui.components.IslandPalettes
import com.example.ui.components.drawArchedDoorway
import com.example.ui.components.drawEdgeFramingClouds
import com.example.ui.components.drawFloatingAdventureIsland
import com.example.ui.components.drawIslandAmbientParticles
import com.example.ui.components.drawTombstoneSkull
import com.example.ui.theme.CartoonBodyFamily
import com.example.ui.theme.CartoonDisplayFamily
import com.example.ui.theme.WorldBiomes
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun WorldMapScreen(
    profileState: UiState<PlayerProfile?>,
    stagesState: UiState<List<StageProgress>>,
    mutationError: String?,
    rewardedAdManager: RewardedAdManager? = null,
    privacyOptionsRequired: Boolean = false,
    onDismissError: () -> Unit,
    onPlayStage: (Int) -> Unit,
    onPlayEndless: () -> Unit = {},
    onUnlockStageViaAd: (Int) -> Unit = {},
    onOpenRecords: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit = {},
    onOpenAdPrivacyOptions: () -> Unit = {},
    onToggleSound: (Boolean) -> Unit,
    onUpdateDisplayName: (String) -> Unit
) {
    val context = LocalContext.current
    val profile = (profileState as? UiState.Success)?.data
    val stages = (stagesState as? UiState.Success)?.data.orEmpty()
    val progressByStage = remember(stages) { stages.associateBy { it.stageNumber.toInt() } }
    val highestUnlocked = (profile?.highestUnlockedStage ?: 1L).toInt().coerceIn(1, StageDefinitions.TOTAL_STAGES)
    val clearedStagesCount = stages.count { it.completed }
    val totalDeaths = maxOf(profile?.totalDeaths ?: 0L, stages.sumOf { it.deaths })
    val soundEnabled = profile?.soundEnabled ?: true
    val playerName = profile?.displayName
        ?.takeIf { !it.equals("Shadow Runner", ignoreCase = true) && it.isNotBlank() }
        ?: "PLAYER"

    var selectedWorld by remember(highestUnlocked) {
        mutableIntStateOf(((highestUnlocked - 1) / 10).coerceIn(0, 9))
    }
    val worldListState = rememberLazyListState(initialFirstVisibleItemIndex = selectedWorld)
    LaunchedEffect(selectedWorld) {
        worldListState.animateScrollToItem(selectedWorld)
    }

    val activeBiome = WorldBiomes.forWorldIndex(selectedWorld)
    val islandPalette = remember(selectedWorld) { IslandPalettes.forWorld(selectedWorld) }
    val worldStartStage = selectedWorld * 10 + 1
    val worldStages = remember(selectedWorld) {
        (worldStartStage until worldStartStage + 10).map { StageDefinitions.getStage(it) }
    }
    val frontierStageDef = remember(highestUnlocked) { StageDefinitions.getStage(highestUnlocked) }

    var showSettings by remember { mutableStateOf(false) }
    var pendingAdUnlockStage by remember { mutableStateOf<Int?>(null) }
    val isAdReady by (rewardedAdManager?.isAdReady?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(false) })

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(mutationError) {
        if (mutationError != null) {
            snackbarHostState.showSnackbar(mutationError)
            onDismissError()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "island_map_anim")
    val bounceVal by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "door_bounce"
    )

    // Continuous smooth clock for 3D levitation, drifting clouds, and ambient particles
    var mapTimeSec by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        val wrapPeriod = (PI * 200.0).toFloat()
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    mapTimeSec = (mapTimeSec + dt) % wrapPeriod
                }
                lastNanos = now
            }
        }
    }

    // 3D perspective flip + bounce spring whenever switching between worlds
    var previousWorld by remember { mutableIntStateOf(selectedWorld) }
    val worldTiltX = remember { Animatable(0f) }
    val worldTiltY = remember { Animatable(0f) }
    val worldScale = remember { Animatable(1f) }
    val doorsReveal = remember { Animatable(1f) }
    LaunchedEffect(selectedWorld) {
        val dir = if (selectedWorld >= previousWorld) 1f else -1f
        previousWorld = selectedWorld
        worldTiltX.snapTo(14f)
        worldTiltY.snapTo(18f * dir)
        worldScale.snapTo(0.88f)
        doorsReveal.snapTo(0f)
        launch {
            worldTiltX.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            worldTiltY.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            worldScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            doorsReveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 560, easing = EaseInOutSine)
            )
        }
    }

    val mainBobPx = sin(mapTimeSec * 1.15f) * 5.5f
    val tombBobPx = sin(mapTimeSec * 1.35f + 1.8f) * 7f
    val portalBobPx = sin(mapTimeSec * 1.25f + 3.4f) * 6.5f

    fun handleStageClick(stageNumber: Int) {
        when {
            stageNumber <= highestUnlocked -> onPlayStage(stageNumber)
            stageNumber == highestUnlocked + 1 && rewardedAdManager != null -> {
                pendingAdUnlockStage = stageNumber
            }
            else -> scope.launch {
                snackbarHostState.showSnackbar(
                    "Clear Level ${stageNumber - 1} to unlock Level $stageNumber!"
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Restore our bright joyful 2D cartoon sky & landscape backdrop!
        CartoonWorldBackdrop(
            biomeTint = activeBiome.accent,
            tintAlpha = if (selectedWorld == 0) 0f else 0.14f
        )

        // Subtle fluffy white cartoon cloud puffs + unique per-world floating sky particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawEdgeFramingClouds(palette = islandPalette, timeSec = mapTimeSec)
            drawIslandAmbientParticles(worldIndex = selectedWorld, timeSec = mapTimeSec)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Minimal Floating Cartoon Top Bar (unobstructed view of the floating island!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Icon crest + compact W1-W10 pill bar
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(islandPalette.ink, RoundedCornerShape(12.dp))
                            .padding(2.dp)
                            .clip(RoundedCornerShape(10.dp))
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

                    LazyRow(
                        state = worldListState,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        contentPadding = PaddingValues(end = 6.dp)
                    ) {
                        items(10) { idx ->
                            val isSelected = idx == selectedWorld
                            val isWorldLocked = idx * 10 + 1 > highestUnlocked
                            val clearedInTab = (idx * 10 + 1..idx * 10 + 10).count { progressByStage[it]?.completed == true }
                            val isWorldComplete = clearedInTab == 10
                            val chipLip = when {
                                isSelected -> CartoonPalette.GoldLip
                                isWorldComplete -> CartoonPalette.GreenLip
                                isWorldLocked -> CartoonPalette.SlateLip
                                else -> CartoonPalette.CreamDeep
                            }
                            val chipFace = when {
                                isSelected -> CartoonPalette.GoldTop
                                isWorldComplete -> CartoonPalette.GreenTop
                                isWorldLocked -> CartoonPalette.SlateBottom
                                else -> CartoonPalette.Cream
                            }
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(CartoonPalette.Ink, RoundedCornerShape(50))
                                    .padding(2.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(chipLip, RoundedCornerShape(50))
                                    .padding(bottom = if (isSelected) 3.dp else 2.dp)
                                    .background(chipFace, RoundedCornerShape(50))
                                    .clickable { selectedWorld = idx }
                                    .padding(horizontal = 10.dp)
                                    .testTag("world_tab_${idx + 1}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    when {
                                        isWorldLocked -> Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = "Locked world",
                                            tint = Color.White,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        isWorldComplete -> Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "World cleared",
                                            tint = CartoonPalette.Ink,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                    Text(
                                        text = "W${idx + 1}",
                                        fontFamily = CartoonDisplayFamily,
                                        fontSize = 12.sp,
                                        color = if (isWorldLocked) Color.White else CartoonPalette.Ink
                                    )
                                    if (!isWorldLocked && !isWorldComplete && clearedInTab > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(CartoonPalette.GreenBottom)
                                                .border(1.dp, CartoonPalette.Ink, CircleShape)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Right: Star pill + Records + Settings + Sound toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CartoonPill(
                        containerColor = CartoonPalette.Cream,
                        borderColor = islandPalette.ink,
                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Cleared stages",
                            tint = CartoonPalette.GoldBottom,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$clearedStagesCount/100",
                            fontFamily = CartoonDisplayFamily,
                            fontSize = 13.sp,
                            color = CartoonPalette.TextDark
                        )
                    }

                    CartoonIconButton(
                        onClick = onOpenRecords,
                        topColor = CartoonPalette.BlueTop,
                        bottomColor = CartoonPalette.BlueBottom,
                        lipColor = CartoonPalette.BlueLip,
                        modifier = Modifier.testTag("records_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = stringResource(R.string.records_label),
                            tint = CartoonPalette.GoldTop,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    CartoonIconButton(
                        onClick = { showSettings = true },
                        topColor = CartoonPalette.PurpleTop,
                        bottomColor = CartoonPalette.PurpleBottom,
                        lipColor = CartoonPalette.PurpleLip,
                        modifier = Modifier.testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.settings_btn),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    CartoonIconButton(
                        onClick = { onToggleSound(soundEnabled) },
                        topColor = if (soundEnabled) CartoonPalette.GreenTop else CartoonPalette.CoralTop,
                        bottomColor = if (soundEnabled) CartoonPalette.GreenBottom else CartoonPalette.CoralBottom,
                        lipColor = if (soundEnabled) CartoonPalette.GreenLip else CartoonPalette.CoralLip,
                        modifier = Modifier.testTag("sound_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) {
                                Icons.AutoMirrored.Filled.VolumeUp
                            } else {
                                Icons.AutoMirrored.Filled.VolumeOff
                            },
                            contentDescription = if (soundEnabled) "Mute sound" else "Enable sound",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // 2. ICONIC 2D CARTOON FLOATING ADVENTURE ISLAND with 3D levitation & swipe-to-switch-world!
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .pointerInput(Unit) {
                        var dragAccum = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { dragAccum = 0f },
                            onHorizontalDrag = { _, dragAmount -> dragAccum += dragAmount },
                            onDragEnd = {
                                if (dragAccum < -90f) {
                                    selectedWorld = (selectedWorld + 1) % 10
                                } else if (dragAccum > 90f) {
                                    selectedWorld = (selectedWorld + 9) % 10
                                }
                            }
                        )
                    }
                    .graphicsLayer {
                        cameraDistance = 14f * density
                        rotationX = worldTiltX.value + sin(mapTimeSec * 0.55f) * 1.3f
                        rotationY = worldTiltY.value + sin(mapTimeSec * 0.42f + 1.1f) * 1.1f
                        scaleX = worldScale.value
                        scaleY = worldScale.value
                    }
            ) {
                val mapW = constraints.maxWidth.toFloat()
                val mapH = constraints.maxHeight.toFloat()

                // Island landmass + winding dirt paths + 3D biome props + two floating side islands
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawFloatingAdventureIsland(
                        palette = islandPalette,
                        highestUnlocked = highestUnlocked,
                        worldStartStage = worldStartStage,
                        timeSec = mapTimeSec,
                        worldIndex = selectedWorld
                    )
                }

                // Wooden framed Signboard with live X/10 progress bar (synced with mainBobPx!)
                val worldClearedCount = worldStages.count { progressByStage[it.number]?.completed == true }
                Box(
                    modifier = Modifier
                        .offset(
                            x = maxWidth * 0.42f - 84.dp,
                            y = maxHeight * 0.11f - 16.dp
                        )
                        .graphicsLayer {
                            translationY = mainBobPx
                            cameraDistance = 12f * density
                            rotationX = sin(mapTimeSec * 1.4f) * 3f
                        }
                        .width(178.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(islandPalette.ink, RoundedCornerShape(12.dp))
                        .padding(2.6.dp)
                        .clip(RoundedCornerShape(9.4.dp))
                        .background(CartoonPalette.CreamDeep, RoundedCornerShape(9.4.dp))
                        .padding(bottom = 3.5.dp)
                        .clip(RoundedCornerShape(9.4.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFFFFDF5), islandPalette.signBg)
                            )
                        )
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = CartoonPalette.GoldBottom,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "${activeBiome.badge} • ${activeBiome.name}",
                                fontFamily = CartoonDisplayFamily,
                                fontSize = 11.sp,
                                letterSpacing = 0.5.sp,
                                color = islandPalette.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            CartoonStripedProgressBar(
                                progress = worldClearedCount / 10f,
                                modifier = Modifier.weight(1f),
                                height = 8.dp,
                                trackColor = Color(0xFFCBD5E1),
                                stripeShift = mapTimeSec * 28f
                            )
                            Text(
                                text = "$worldClearedCount/10",
                                fontFamily = CartoonDisplayFamily,
                                fontSize = 9.sp,
                                color = islandPalette.ink
                            )
                        }
                    }
                }

                // 10 Interactive Arched Cartoon Level Doorways
                worldStages.forEachIndexed { idx, stageDef ->
                    val anchor = ISLAND_DOOR_ANCHORS[idx]
                    val isBoss = stageDef.number % 10 == 0
                    val isUnlocked = stageDef.number <= highestUnlocked
                    val isCleared = progressByStage[stageDef.number]?.completed == true
                    val isFrontier = stageDef.number == highestUnlocked && !isCleared
                    val canUnlockWithAd = stageDef.number == highestUnlocked + 1 && rewardedAdManager != null
                    val doorSizeDp = if (isBoss) 68.dp else 52.dp
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()

                    // Staggered 3D pop-in progress per door (0 -> 1) when switching worlds
                    val doorStart = idx * 0.055f
                    val doorLocal = ((doorsReveal.value - doorStart) / (1f - doorStart * 0.8f)).coerceIn(0f, 1f)
                    val doorPopScale = 0.65f + 0.35f * doorLocal
                    val doorPopRotX = (1f - doorLocal) * 38f

                    Box(
                        modifier = Modifier
                            .offset(
                                x = maxWidth * anchor.x - doorSizeDp / 2,
                                y = maxHeight * anchor.y - doorSizeDp / 2
                            )
                            .size(doorSizeDp)
                            .minimumInteractiveComponentSize()
                            .graphicsLayer {
                                cameraDistance = 12f * density
                                translationY = mainBobPx + (1f - doorLocal) * 14f
                                rotationX = doorPopRotX
                                val baseScale = when {
                                    isPressed -> 0.88f
                                    isFrontier -> 1.04f + bounceVal * 0.05f
                                    else -> 1f
                                }
                                scaleX = baseScale * doorPopScale
                                scaleY = baseScale * doorPopScale
                                alpha = (0.35f + 0.65f * doorLocal).coerceIn(0f, 1f)
                            }
                            .clickable(
                                interactionSource = interactionSource,
                                indication = LocalIndication.current,
                                onClick = { handleStageClick(stageDef.number) }
                            )
                            .testTag("stage_button_${stageDef.number}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArchedDoorway(
                                palette = islandPalette,
                                isBoss = isBoss,
                                isCleared = isCleared,
                                isFrontier = isFrontier,
                                isUnlocked = isUnlocked,
                                canUnlockWithAd = canUnlockWithAd,
                                bounceOffset = if (isFrontier) -bounceVal * 7f else 0f,
                                timeSec = mapTimeSec
                            )
                        }

                        // Small status badge on cleared or ad-unlock doors
                        if (isCleared) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-2).dp, y = 2.dp)
                                    .size(17.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(1.5.dp, islandPalette.ink, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Cleared",
                                    tint = CartoonPalette.GreenLip,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        } else if (canUnlockWithAd) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .clip(RoundedCornerShape(50))
                                    .background(CartoonPalette.GoldTop)
                                    .border(1.2.dp, islandPalette.ink, RoundedCornerShape(50))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "AD",
                                    fontFamily = CartoonDisplayFamily,
                                    fontSize = 8.sp,
                                    color = islandPalette.ink
                                )
                            }
                        }

                        // Compact level number badge nestled cleanly at base of arch
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .offset(y = 5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    when {
                                        isFrontier -> CartoonPalette.GoldTop
                                        isCleared -> CartoonPalette.GreenTop
                                        isBoss -> CartoonPalette.CoralTop
                                        isUnlocked -> CartoonPalette.Cream
                                        else -> islandPalette.doorDark
                                    }
                                )
                                .border(1.4.dp, islandPalette.ink, RoundedCornerShape(50))
                                .padding(horizontal = 5.dp, vertical = 0.5.dp)
                        ) {
                            Text(
                                text = stageDef.number.toString(),
                                fontFamily = CartoonDisplayFamily,
                                fontSize = if (isBoss) 10.sp else 9.sp,
                                color = if (isUnlocked || isCleared || isFrontier) islandPalette.ink else Color.White
                            )
                        }
                    }
                }

                // Top-Right Floating Mini-Island Content: Tombstone Death Counter (synced with tombBobPx!)
                Column(
                    modifier = Modifier
                        .offset(
                            x = maxWidth * 0.86f - 28.dp,
                            y = maxHeight * 0.19f - 30.dp
                        )
                        .graphicsLayer {
                            translationY = tombBobPx
                            rotationZ = sin(mapTimeSec * 1.1f) * 2.5f
                        }
                        .width(56.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Canvas(modifier = Modifier.size(30.dp)) {
                        drawTombstoneSkull()
                    }
                    Text(
                        text = totalDeaths.toString(),
                        fontFamily = CartoonDisplayFamily,
                        fontSize = 14.sp,
                        color = islandPalette.ink,
                        textAlign = TextAlign.Center
                    )
                }

                // Bottom-Left Floating Prev-World Button for quick balanced navigation
                val prevWorldIdx = (selectedWorld + 9) % 10
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 10.dp, bottom = 10.dp)
                        .graphicsLayer {
                            translationY = -portalBobPx * 0.5f
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    CartoonIconButton(
                        onClick = { selectedWorld = prevWorldIdx },
                        topColor = CartoonPalette.SlateTop,
                        bottomColor = CartoonPalette.SlateBottom,
                        lipColor = CartoonPalette.SlateLip,
                        modifier = Modifier.testTag("prev_world_portal")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous World W${prevWorldIdx + 1}",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(islandPalette.ink.copy(alpha = 0.8f))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "W${prevWorldIdx + 1}",
                            fontFamily = CartoonDisplayFamily,
                            fontSize = 8.5.sp,
                            color = Color.White
                        )
                    }
                }

                // Bottom-Right Floating Mini-Island Content: Glowing Blue Next-World Arrow Portal (synced with portalBobPx!)
                val nextWorldIdx = (selectedWorld + 1) % 10
                val portalShape = RoundedCornerShape(14.dp)
                Column(
                    modifier = Modifier
                        .offset(
                            x = maxWidth * 0.86f - 30.dp,
                            y = maxHeight * 0.79f - 26.dp
                        )
                        .graphicsLayer {
                            cameraDistance = 12f * density
                            translationY = portalBobPx
                            val ps = 1f + bounceVal * 0.05f
                            scaleX = ps
                            scaleY = ps
                            rotationY = sin(mapTimeSec * 2.2f) * 8f
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(width = 60.dp, height = 42.dp)
                            .clip(portalShape)
                            .background(islandPalette.ink, portalShape)
                            .padding(2.5.dp)
                            .clip(RoundedCornerShape(11.5.dp))
                            .background(
                                Brush.verticalGradient(listOf(islandPalette.portalTop, islandPalette.portalBottom))
                            )
                            .clickable { selectedWorld = nextWorldIdx }
                            .testTag("next_world_portal"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next World W${nextWorldIdx + 1}",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(islandPalette.ink.copy(alpha = 0.85f))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "W${nextWorldIdx + 1}",
                            fontFamily = CartoonDisplayFamily,
                            fontSize = 8.5.sp,
                            color = CartoonPalette.GoldTop
                        )
                    }
                }
            }

            // 3. Clean Centered PLAY CTA right above the Banner Ad with subtle animated shine
            val sheenX = ((mapTimeSec * 0.55f) % 1.8f) - 0.4f
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(min = 250.dp, max = 430.dp)
                        .fillMaxWidth(0.58f)
                        .graphicsLayer {
                            val s = 1f + bounceVal * 0.02f
                            scaleX = s
                            scaleY = s
                        }
                ) {
                    CartoonButton(
                        onClick = { onPlayStage(highestUnlocked) },
                        topColor = CartoonPalette.GreenTop,
                        bottomColor = CartoonPalette.GreenBottom,
                        lipColor = CartoonPalette.GreenLip,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("play_main_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        CartoonOutlinedText(
                            text = "PLAY • LVL $highestUnlocked",
                            fontSize = 17.5.sp,
                            strokeWidth = 5.5f,
                            letterSpacing = 0.8.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.Black.copy(alpha = 0.24f))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = frontierStageDef.name,
                                fontFamily = CartoonBodyFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    // Subtle diagonal glossy sheen sweeping across the PLAY button
                    Canvas(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        val sx = size.width * sheenX
                        val band = size.width * 0.14f
                        val slant = size.height * 0.45f
                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(sx, 0f)
                            lineTo(sx + band, 0f)
                            lineTo(sx + band - slant, size.height)
                            lineTo(sx - slant, size.height)
                            close()
                        }
                        drawPath(path, Color.White.copy(alpha = 0.22f))
                    }
                }
            }

            // 4. Non-overlapping Responsive Adaptive Banner Ad
            AnchoredAdaptiveBannerAd(
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (showSettings) {
            CartoonSettingsModal(
                currentName = playerName,
                soundEnabled = soundEnabled,
                privacyOptionsRequired = privacyOptionsRequired,
                onToggleSound = { onToggleSound(soundEnabled) },
                onPlayEndless = {
                    showSettings = false
                    onPlayEndless()
                },
                onOpenPrivacyPolicy = {
                    showSettings = false
                    onOpenPrivacyPolicy()
                },
                onOpenAdPrivacyOptions = {
                    showSettings = false
                    onOpenAdPrivacyOptions()
                },
                onSaveAndClose = { updatedName ->
                    onUpdateDisplayName(updatedName)
                    showSettings = false
                }
            )
        }

        val unlockTarget = pendingAdUnlockStage
        if (unlockTarget != null && rewardedAdManager != null) {
            CartoonUnlockStageAdModal(
                stageNumber = unlockTarget,
                isAdReady = isAdReady,
                onWatchAd = {
                    val activity = context.findActivity()
                    if (activity == null) {
                        pendingAdUnlockStage = null
                    } else {
                        rewardedAdManager.showRewardedAd(
                            activity = activity,
                            onRewardEarned = {
                                onUnlockStageViaAd(unlockTarget)
                                pendingAdUnlockStage = null
                            },
                            onNotReady = { msg ->
                                pendingAdUnlockStage = null
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                            onClosedWithoutReward = { msg ->
                                pendingAdUnlockStage = null
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                    }
                },
                onDismiss = { pendingAdUnlockStage = null }
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(bottom = 110.dp)
        )
    }
}

@Composable
private fun CartoonSettingsModal(
    currentName: String,
    soundEnabled: Boolean,
    privacyOptionsRequired: Boolean = false,
    onToggleSound: () -> Unit,
    onPlayEndless: () -> Unit = {},
    onOpenPrivacyPolicy: () -> Unit,
    onOpenAdPrivacyOptions: () -> Unit = {},
    onSaveAndClose: (String) -> Unit
) {
    var draftName by remember(currentName) { mutableStateOf(currentName) }
    val cardShape = RoundedCornerShape(24.dp)
    val innerShape = RoundedCornerShape(21.dp)

    val popAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        popAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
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
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    val p = popAnim.value
                    cameraDistance = 14f * density
                    rotationX = (1f - p) * 20f
                    val s = 0.84f + 0.16f * p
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
                        .background(
                            Brush.horizontalGradient(
                                listOf(CartoonPalette.PurpleTop, CartoonPalette.PurpleBottom)
                            )
                        )
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CartoonOutlinedText(
                        text = stringResource(R.string.settings_title),
                        fontSize = 22.sp,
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
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { if (it.length <= 16) draftName = it },
                        label = {
                            Text(
                                text = stringResource(R.string.runner_name_label),
                                fontFamily = CartoonBodyFamily,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CartoonPalette.TextDark,
                            unfocusedTextColor = CartoonPalette.TextDark,
                            focusedBorderColor = CartoonPalette.BlueBottom,
                            unfocusedBorderColor = CartoonPalette.Ink,
                            focusedLabelColor = CartoonPalette.BlueLip,
                            unfocusedLabelColor = CartoonPalette.TextMuted,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .border(2.dp, CartoonPalette.Ink, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.sound_effects_label),
                            fontFamily = CartoonDisplayFamily,
                            fontSize = 15.sp,
                            color = CartoonPalette.TextDark
                        )
                        Switch(
                            checked = soundEnabled,
                            onCheckedChange = { onToggleSound() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = CartoonPalette.GreenBottom,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = CartoonPalette.SlateBottom
                            )
                        )
                    }

                    CartoonButton(
                        onClick = onPlayEndless,
                        topColor = CartoonPalette.GoldTop,
                        bottomColor = CartoonPalette.GoldBottom,
                        lipColor = CartoonPalette.GoldLip,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("endless_run_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AllInclusive,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        CartoonOutlinedText(
                            text = "ENDLESS RUN • EXTRA LIFE",
                            fontSize = 14.sp,
                            strokeWidth = 4.5f
                        )
                    }

                    CartoonButton(
                        onClick = onOpenPrivacyPolicy,
                        topColor = CartoonPalette.BlueTop,
                        bottomColor = CartoonPalette.BlueBottom,
                        lipColor = CartoonPalette.BlueLip,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("privacy_policy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PrivacyTip,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        CartoonOutlinedText(
                            text = stringResource(R.string.privacy_policy_btn),
                            fontSize = 14.sp,
                            strokeWidth = 4.5f
                        )
                    }

                    if (privacyOptionsRequired) {
                        CartoonButton(
                            onClick = onOpenAdPrivacyOptions,
                            topColor = CartoonPalette.PurpleTop,
                            bottomColor = CartoonPalette.PurpleBottom,
                            lipColor = CartoonPalette.PurpleLip,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("ad_privacy_choices_button")
                        ) {
                            CartoonOutlinedText(
                                text = "AD PRIVACY CHOICES",
                                fontSize = 13.5.sp,
                                strokeWidth = 4.5f
                            )
                        }
                    }

                    CartoonButton(
                        onClick = { onSaveAndClose(draftName) },
                        topColor = CartoonPalette.GreenTop,
                        bottomColor = CartoonPalette.GreenBottom,
                        lipColor = CartoonPalette.GreenLip,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("settings_save_button")
                    ) {
                        CartoonOutlinedText(
                            text = stringResource(R.string.save_close_btn),
                            fontSize = 16.sp,
                            strokeWidth = 5f
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartoonUnlockStageAdModal(
    stageNumber: Int,
    isAdReady: Boolean,
    onWatchAd: () -> Unit,
    onDismiss: () -> Unit
) {
    val stageDef = remember(stageNumber) { StageDefinitions.getStage(stageNumber) }
    val cardShape = RoundedCornerShape(24.dp)
    val innerShape = RoundedCornerShape(21.dp)

    val popAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        popAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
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
                    rotationX = (1f - p) * 20f
                    val s = 0.84f + 0.16f * p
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
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(CartoonPalette.GoldTop, CartoonPalette.GoldBottom)
                            )
                        )
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CartoonOutlinedText(
                        text = "UNLOCK LEVEL $stageNumber",
                        fontSize = 21.sp,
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
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${stageDef.name} — Watch a short optional video ad to unlock right now!",
                        fontFamily = CartoonBodyFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = CartoonPalette.TextDark,
                        textAlign = TextAlign.Center
                    )

                    CartoonButton(
                        onClick = onWatchAd,
                        topColor = CartoonPalette.GreenTop,
                        bottomColor = CartoonPalette.GreenBottom,
                        lipColor = CartoonPalette.GreenLip,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("unlock_stage_ad_button")
                    ) {
                        CartoonOutlinedText(
                            text = if (isAdReady) "WATCH AD • UNLOCK NOW" else "LOADING AD • TRY AGAIN",
                            fontSize = 14.5.sp,
                            strokeWidth = 4.5f
                        )
                    }

                    CartoonButton(
                        onClick = onDismiss,
                        topColor = CartoonPalette.SlateTop,
                        bottomColor = CartoonPalette.SlateBottom,
                        lipColor = CartoonPalette.SlateLip,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("unlock_stage_cancel_button")
                    ) {
                        CartoonOutlinedText(
                            text = "CANCEL",
                            fontSize = 15.sp,
                            strokeWidth = 4.5f
                        )
                    }
                }
            }
        }
    }
}
