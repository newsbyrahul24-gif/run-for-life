package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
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
import com.example.ui.components.PressGreenButton
import com.example.ui.components.PressGreenIconButton
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeGreenBright
import com.example.ui.theme.ArcadeGreenDark
import com.example.ui.theme.ArcadeGreenDeep
import com.example.ui.theme.BodySansFamily
import com.example.ui.theme.CoralTitle
import com.example.ui.theme.CreamText
import com.example.ui.theme.CrimsonAbyss
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonSky
import com.example.ui.theme.CrimsonSkyGlow
import com.example.ui.theme.DirtBodyOrange
import com.example.ui.theme.DirtSpeckDark
import com.example.ui.theme.DoorGoldFrame
import com.example.ui.theme.DoorGoldShadow
import com.example.ui.theme.DoorLockedBrown
import com.example.ui.theme.GrassEdgeGreen
import com.example.ui.theme.GrassTopBright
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
import com.example.ui.theme.IslandCliffDeep
import com.example.ui.theme.IslandCliffMid
import com.example.ui.theme.IslandGold
import com.example.ui.theme.IslandHighlight
import com.example.ui.theme.SandyPlatform
import com.example.ui.theme.SandyPlatformDark
import com.example.ui.theme.SilhouetteBlack
import com.example.ui.theme.SpikeBrightRed
import com.example.ui.theme.TerracottaCloudDark
import com.example.ui.theme.TerracottaCloudLight
import com.example.ui.theme.TombstoneDark
import com.example.ui.theme.TombstoneGrey
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sin

private data class MapNodePosition(
    val stageNumber: Int,
    val xFraction: Float,
    val yFraction: Float
)

private val MapNodes = listOf(
    MapNodePosition(1, 0.14f, 0.50f),
    MapNodePosition(2, 0.215f, 0.30f),
    MapNodePosition(3, 0.29f, 0.65f),
    MapNodePosition(4, 0.365f, 0.31f),
    MapNodePosition(5, 0.445f, 0.67f),
    MapNodePosition(6, 0.525f, 0.31f),
    MapNodePosition(7, 0.60f, 0.66f),
    MapNodePosition(8, 0.675f, 0.32f),
    MapNodePosition(9, 0.74f, 0.65f),
    MapNodePosition(10, 0.80f, 0.54f)
)

@Composable
fun WorldMapScreen(
    profileState: UiState<PlayerProfile?>,
    stagesState: UiState<List<StageProgress>>,
    mutationError: String?,
    rewardedAdManager: RewardedAdManager? = null,
    onDismissError: () -> Unit,
    onPlayStage: (Int) -> Unit,
    onUnlockStageViaAd: (Int) -> Unit = {},
    onOpenRecords: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit = {},
    onToggleSound: (Boolean) -> Unit,
    onUpdateDisplayName: (String) -> Unit
) {
    val context = LocalContext.current
    val profile = (profileState as? UiState.Success)?.data
    val stages = (stagesState as? UiState.Success)?.data.orEmpty()
    val highestUnlocked = (profile?.highestUnlockedStage ?: 1L).toInt().coerceIn(1, StageDefinitions.TOTAL_STAGES)
    val clearedStagesCount = stages.count { it.completed }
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
    val worldStartStage = selectedWorld * 10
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

    val infiniteTransition = rememberInfiniteTransition(label = "menu_anim")
    val arrowBounce by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrow_bounce"
    )
    val skyAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sky_anim"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "frontier_glow"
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
    ) {
        // Atmospheric Sunset Radial Glow + Sculpted Pixel Clouds + Ember Sparks
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFE85A2A).copy(alpha = 0.34f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.50f, size.height * 0.54f),
                    radius = size.maxDimension * 0.52f
                ),
                size = size
            )
            drawMenuAtmosphere(
                width = size.width,
                height = size.height,
                anim = skyAnim
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            // Top Header: Royal Navy Player/Star badges (Left), Game Logo Crest (Center), Sound (Right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Top-left Star Score Badge in Royal Navy & Gold
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(listOf(HudNavyBg, HudNavyBorder)),
                            RoundedCornerShape(9.dp)
                        )
                        .border(2.dp, DoorGoldFrame, RoundedCornerShape(9.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = HudGoldStar,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "$clearedStagesCount / ${StageDefinitions.TOTAL_STAGES}",
                        fontFamily = BodySansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White,
                        maxLines = 1
                    )
                }

                // Top-right 3D Green-to-Black Audio Button
                PressGreenIconButton(
                    onClick = { onToggleSound(soundEnabled) },
                    modifier = Modifier.testTag("sound_toggle_button")
                ) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                        contentDescription = stringResource(
                            if (soundEnabled) R.string.sound_on_cd else R.string.sound_off_cd
                        )
                    )
                }
            }

            // Scrollable World Switcher Strip for Levels 1–100 (Green default -> Black pressed)
            LazyRow(
                state = worldListState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(10) { wIdx ->
                    val startLvl = wIdx * 10 + 1
                    val endLvl = startLvl + 9
                    val isSelected = selectedWorld == wIdx
                    val isWorldUnlocked = highestUnlocked >= startLvl
                    WorldRangeTabPill(
                        label = "$startLvl–$endLvl",
                        isSelected = isSelected,
                        isLocked = !isWorldUnlocked,
                        isHardcore = wIdx >= 5,
                        tag = "world_tab_${wIdx + 1}",
                        onClick = { selectedWorld = wIdx }
                    )
                }
            }

            // Centerpiece Lush Floating Island Stage Map
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val mapWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
                val mapHeightPx = with(LocalDensity.current) { maxHeight.toPx() }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Soft floating island drop shadow
                    drawOval(
                        color = CrimsonAbyss.copy(alpha = 0.55f),
                        topLeft = Offset(w * 0.09f, h * 0.78f),
                        size = Size(w * 0.82f, h * 0.16f)
                    )

                    // Rounded-stepped 3D Island Silhouette
                    val topPts = listOf(
                        Offset(w * 0.05f, h * 0.48f),
                        Offset(w * 0.09f, h * 0.25f),
                        Offset(w * 0.22f, h * 0.14f),
                        Offset(w * 0.42f, h * 0.09f),
                        Offset(w * 0.65f, h * 0.12f),
                        Offset(w * 0.85f, h * 0.20f),
                        Offset(w * 0.94f, h * 0.46f),
                        Offset(w * 0.90f, h * 0.71f),
                        Offset(w * 0.74f, h * 0.81f),
                        Offset(w * 0.48f, h * 0.84f),
                        Offset(w * 0.21f, h * 0.80f),
                        Offset(w * 0.08f, h * 0.68f)
                    )

                    val cliffDepth = h * 0.12f
                    val deepLip = h * 0.045f

                    val deepShadowPath = Path().apply {
                        moveTo(topPts[0].x, topPts[0].y)
                        for (i in listOf(11, 10, 9, 8, 7, 6)) lineTo(topPts[i].x, topPts[i].y)
                        for (i in listOf(6, 7, 8, 9, 10, 11, 0)) lineTo(topPts[i].x, topPts[i].y + cliffDepth + deepLip)
                        close()
                    }
                    val cliffMidPath = Path().apply {
                        moveTo(topPts[0].x, topPts[0].y)
                        for (i in listOf(11, 10, 9, 8, 7, 6)) lineTo(topPts[i].x, topPts[i].y)
                        for (i in listOf(6, 7, 8, 9, 10, 11, 0)) lineTo(topPts[i].x, topPts[i].y + cliffDepth)
                        close()
                    }
                    val islandTopPath = Path().apply {
                        topPts.forEachIndexed { idx, pt ->
                            if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                        }
                        close()
                    }

                    drawPath(deepShadowPath, IslandCliffDeep)
                    drawPath(cliffMidPath, IslandCliffMid)
                    drawPath(
                        islandTopPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(IslandHighlight, IslandGold)
                        )
                    )
                    drawPath(islandTopPath, DoorGoldShadow, style = Stroke(width = 3.5f))

                    // Cliff rock cracks & highlights
                    for (i in 0..9) {
                        val sx = w * (0.12f + i * 0.082f)
                        val sy = h * (0.78f + (i % 2) * 0.03f)
                        drawRoundRect(
                            color = IslandCliffDeep.copy(alpha = 0.65f),
                            topLeft = Offset(sx, sy),
                            size = Size(10f, 8f),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                    }

                    // Lush green grass tufts along upper island ridges
                    drawGrassTuft(w * 0.14f, h * 0.22f)
                    drawGrassTuft(w * 0.36f, h * 0.12f)
                    drawGrassTuft(w * 0.59f, h * 0.14f)
                    drawGrassTuft(w * 0.78f, h * 0.20f)

                    // Rich layered pixel trees & rocks
                    val treeScale = (h / 210f).coerceIn(0.85f, 1.45f)
                    drawLushPixelTree(w * 0.10f, h * 0.62f, treeScale)
                    drawLushPixelTree(w * 0.29f, h * 0.19f, treeScale * 0.92f)
                    drawLushPixelTree(w * 0.44f, h * 0.44f, treeScale * 0.88f)
                    drawLushPixelTree(w * 0.66f, h * 0.79f, treeScale * 0.95f)
                    drawLushPixelTree(w * 0.75f, h * 0.22f, treeScale)

                    drawPixelRock(w * 0.23f, h * 0.74f)
                    drawPixelRock(w * 0.54f, h * 0.50f)
                    drawPixelRock(w * 0.79f, h * 0.75f)

                    // Winding Dashed Trail connecting 1 -> 2 -> ... -> 10
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f)
                    for (i in 0 until MapNodes.lastIndex) {
                        val a = MapNodes[i]
                        val b = MapNodes[i + 1]
                        val p1 = Offset(w * a.xFraction, h * a.yFraction)
                        val p2 = Offset(w * b.xFraction, h * b.yFraction)
                        val targetStageNum = worldStartStage + b.stageNumber
                        val unlockedTrail = targetStageNum <= highestUnlocked
                        val path = Path().apply {
                            moveTo(p1.x, p1.y)
                            val midX = (p1.x + p2.x) / 2f
                            val ctrlY = if (i % 2 == 0) minOf(p1.y, p2.y) - 12f else maxOf(p1.y, p2.y) + 12f
                            quadraticTo(midX, ctrlY, p2.x, p2.y)
                        }
                        if (unlockedTrail) {
                            drawPath(
                                path = path,
                                color = HudGoldStar.copy(alpha = 0.5f),
                                style = Stroke(width = 8f, pathEffect = dashEffect)
                            )
                        }
                        drawPath(
                            path = path,
                            color = if (unlockedTrail) IslandCliffDeep else DoorLockedBrown.copy(alpha = 0.55f),
                            style = Stroke(width = 4.5f, pathEffect = dashEffect)
                        )
                    }

                    // Detailed Stone Pixel Castle Fortress at the end of each World
                    drawDetailedPixelCastle(
                        cx = w * 0.885f,
                        bottomY = h * 0.54f,
                        scale = (h / 195f).coerceIn(0.85f, 1.5f),
                        flagWave = sin(skyAnim * Math.PI.toFloat() * 14f)
                    )
                }

                // 3D Beveled Stage Medallions for current World (1..50)
                val nodePxSize = with(LocalDensity.current) { 52.dp.toPx() }
                MapNodes.forEach { node ->
                    val actualStageNumber = worldStartStage + node.stageNumber
                    val stageProg = stages.firstOrNull { it.stageNumber.toInt() == actualStageNumber }
                    val isUnlocked = actualStageNumber <= highestUnlocked
                    val isCleared = stageProg?.completed == true
                    val isCurrentFrontier = actualStageNumber == highestUnlocked && !isCleared

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (mapWidthPx * node.xFraction - nodePxSize / 2f).roundToInt(),
                                    y = (mapHeightPx * node.yFraction - nodePxSize / 2f).roundToInt()
                                )
                            }
                            .size(52.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("stage_button_$actualStageNumber")
                            .clickable {
                                if (isUnlocked) {
                                    onPlayStage(actualStageNumber)
                                } else if (actualStageNumber == highestUnlocked + 1 && rewardedAdManager != null) {
                                    pendingAdUnlockStage = actualStageNumber
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "Clear Level ${actualStageNumber - 1} to unlock Level $actualStageNumber!"
                                        )
                                    }
                                }
                            }
                    ) {
                        // Pulsing golden halo on frontier level
                        if (isCurrentFrontier) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = HudGoldStar.copy(alpha = glowPulse * 0.6f),
                                    radius = size.minDimension * 0.55f
                                )
                            }
                        }

                        // Bouncing red pointer arrow above active stage
                        if (isCurrentFrontier) {
                            Canvas(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .offset(y = (-11 + arrowBounce).dp)
                                    .size(width = 18.dp, height = 14.dp)
                            ) {
                                val pw = size.width
                                val ph = size.height
                                val arrow = Path().apply {
                                    moveTo(pw * 0.34f, 0f)
                                    lineTo(pw * 0.66f, 0f)
                                    lineTo(pw * 0.66f, ph * 0.50f)
                                    lineTo(pw, ph * 0.50f)
                                    lineTo(pw * 0.50f, ph)
                                    lineTo(0f, ph * 0.50f)
                                    lineTo(pw * 0.34f, ph * 0.50f)
                                    close()
                                }
                                drawPath(arrow, SpikeBrightRed)
                                drawPath(arrow, Color.White, style = Stroke(width = 1.8f))
                            }
                        }

                        val tileTop = when {
                            isCurrentFrontier -> HudGoldStar
                            isCleared -> Color(0xFF28D166)
                            isUnlocked -> DoorGoldFrame
                            else -> TombstoneGrey
                        }
                        val tileBottom = when {
                            isCurrentFrontier -> DoorGoldFrame
                            isCleared -> ArcadeGreen
                            isUnlocked -> DirtBodyOrange
                            else -> Color(0xFF5D6369)
                        }
                        val tileLip = when {
                            isCurrentFrontier -> IslandCliffDeep
                            isCleared -> ArcadeGreenDeep
                            isUnlocked -> IslandCliffDeep
                            else -> TombstoneDark
                        }
                        val tileBorder = when {
                            isCurrentFrontier -> Color.White
                            isCleared -> ArcadeGreenBright
                            isUnlocked -> IslandHighlight
                            else -> Color(0xFF9CA3AF)
                        }

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(tileLip, RoundedCornerShape(10.dp))
                                .padding(bottom = 4.dp)
                                .background(
                                    brush = Brush.verticalGradient(listOf(tileTop, tileBottom)),
                                    shape = RoundedCornerShape(9.dp)
                                )
                                .border(2.dp, tileBorder, RoundedCornerShape(9.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!isUnlocked) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "$actualStageNumber",
                                        fontFamily = BodySansFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = if (actualStageNumber >= 100) 10.sp else 12.sp,
                                        lineHeight = 13.sp,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            } else {
                                Text(
                                    text = "$actualStageNumber",
                                    fontFamily = BodySansFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = if (actualStageNumber >= 100) 13.sp else 15.sp,
                                    color = if (isCurrentFrontier) SilhouetteBlack else Color.White,
                                    maxLines = 1
                                )
                            }
                        }

                        // Tiny gold star corner badge on cleared stages
                        if (isCleared) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = HudGoldStar,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-2).dp, y = 2.dp)
                                    .size(13.dp)
                            )
                        }
                    }
                }
            }

            // Bottom 3D Arcade Action Bar: LEADERBOARD | PLAY | SETTINGS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PressGreenButton(
                    onClick = onOpenRecords,
                    darkVariant = true,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("records_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = HudGoldStar,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.leaderboard_btn),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                PressGreenButton(
                    onClick = { onPlayStage(highestUnlocked) },
                    contentPadding = PaddingValues(horizontal = 36.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("play_active_stage_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.play_btn),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }

                PressGreenButton(
                    onClick = { showSettings = true },
                    darkVariant = true,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.settings_btn),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            AnchoredAdaptiveBannerAd(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            )
        }

        if (showSettings) {
            SettingsModal(
                currentName = playerName,
                soundEnabled = soundEnabled,
                onToggleSound = { onToggleSound(soundEnabled) },
                onOpenPrivacyPolicy = {
                    showSettings = false
                    onOpenPrivacyPolicy()
                },
                onSaveAndClose = { updatedName ->
                    onUpdateDisplayName(updatedName)
                    showSettings = false
                }
            )
        }

        val unlockTarget = pendingAdUnlockStage
        if (unlockTarget != null && rewardedAdManager != null) {
            UnlockStageAdModal(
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
                                scope.launch {
                                    snackbarHostState.showSnackbar(msg)
                                }
                            },
                            onClosedWithoutReward = { msg ->
                                pendingAdUnlockStage = null
                                scope.launch {
                                    snackbarHostState.showSnackbar(msg)
                                }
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
                .padding(bottom = 120.dp)
        )
    }
}

@Composable
private fun WorldRangeTabPill(
    label: String,
    isSelected: Boolean,
    isLocked: Boolean,
    isHardcore: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val faceTop = when {
        isPressed -> SilhouetteBlack
        isSelected -> Color(0xFF28D166)
        else -> ArcadeGreenDark
    }
    val faceBottom = when {
        isPressed -> SilhouetteBlack
        isSelected -> ArcadeGreen
        else -> ArcadeGreenDeep
    }
    val borderColor = when {
        isPressed -> ArcadeGreenBright
        isSelected -> HudGoldStar
        isHardcore -> SpikeBrightRed.copy(alpha = 0.8f)
        else -> ArcadeGreenBright.copy(alpha = 0.55f)
    }
    val textColor = when {
        isPressed -> ArcadeGreenBright
        isSelected -> Color.White
        else -> CreamText.copy(alpha = 0.9f)
    }

    // 48.dp touch target wrapping a sleek 33.dp pill so the island gets maximum space
    Box(
        modifier = Modifier
            .height(44.dp)
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        val shape = RoundedCornerShape(8.dp)
        Box(
            modifier = Modifier
                .height(33.dp)
                .clip(shape)
                .background(ArcadeGreenDeep, shape)
                .padding(bottom = if (isPressed) 0.dp else 3.dp)
                .padding(top = if (isPressed) 2.dp else 0.dp)
                .background(
                    brush = Brush.verticalGradient(listOf(faceTop, faceBottom)),
                    shape = shape
                )
                .border(BorderStroke(1.8.dp, borderColor), shape)
                .padding(horizontal = 11.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isLocked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = if (isHardcore && !isPressed) CoralTitle else textColor,
                        modifier = Modifier.size(11.dp)
                    )
                } else if (isHardcore) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = HudGoldStar,
                        modifier = Modifier.size(13.dp)
                    )
                } else if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = HudGoldStar,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Text(
                    text = label,
                    fontFamily = BodySansFamily,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                    fontSize = 12.sp,
                    color = textColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun HeroLogoEmblemCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Bold tapered golden speed streaks behind hero
        val streak1 = Path().apply {
            moveTo(0f, h * 0.24f)
            lineTo(w * 0.38f, h * 0.20f)
            lineTo(w * 0.34f, h * 0.28f)
            close()
        }
        val streak2 = Path().apply {
            moveTo(w * 0.06f, h * 0.45f)
            lineTo(w * 0.36f, h * 0.42f)
            lineTo(w * 0.32f, h * 0.50f)
            close()
        }
        val streak3 = Path().apply {
            moveTo(0f, h * 0.66f)
            lineTo(w * 0.35f, h * 0.63f)
            lineTo(w * 0.30f, h * 0.71f)
            close()
        }
        drawPath(streak1, HudGoldStar)
        drawPath(streak2, CoralTitle)
        drawPath(streak3, HudGoldStar)

        // Chunky 2D Scarf Hero mid-sprint
        val hx = w * 0.44f
        val hw = w * 0.46f
        val hh = h * 0.92f
        val hy = h * 0.04f

        // Billowing red scarf tail
        val scarf = Path().apply {
            moveTo(hx + hw * 0.30f, hy + hh * 0.34f)
            lineTo(hx - hw * 0.28f, hy + hh * 0.22f)
            lineTo(hx - hw * 0.16f, hy + hh * 0.42f)
            lineTo(hx + hw * 0.28f, hy + hh * 0.42f)
            close()
        }
        drawPath(scarf, HeroScarfRed)

        // Back leg & boot
        drawRoundRect(
            color = HeroBeltNavy,
            topLeft = Offset(hx + hw * 0.14f, hy + hh * 0.64f),
            size = Size(hw * 0.24f, hh * 0.22f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = HeroBootDark,
            topLeft = Offset(hx + hw * 0.08f, hy + hh * 0.82f),
            size = Size(hw * 0.30f, hh * 0.14f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Cobalt blue tunic + light chest trim
        drawRoundRect(
            color = HeroSuitBlue,
            topLeft = Offset(hx + hw * 0.22f, hy + hh * 0.32f),
            size = Size(hw * 0.56f, hh * 0.36f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = HeroSuitLight,
            topLeft = Offset(hx + hw * 0.44f, hy + hh * 0.36f),
            size = Size(hw * 0.28f, hh * 0.18f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Belt & gold buckle
        drawRect(HeroBeltNavy, Offset(hx + hw * 0.22f, hy + hh * 0.59f), Size(hw * 0.56f, hh * 0.08f))
        drawRect(HudGoldStar, Offset(hx + hw * 0.54f, hy + hh * 0.59f), Size(hw * 0.14f, hh * 0.08f))

        // Red scarf collar
        drawRoundRect(
            color = HeroScarfRed,
            topLeft = Offset(hx + hw * 0.22f, hy + hh * 0.29f),
            size = Size(hw * 0.58f, hh * 0.10f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Head + dark swept hair + red headband + bright eye
        drawRoundRect(
            color = HeroSkinTone,
            topLeft = Offset(hx + hw * 0.24f, hy + hh * 0.07f),
            size = Size(hw * 0.58f, hh * 0.25f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = HeroHairDark,
            topLeft = Offset(hx + hw * 0.18f, hy),
            size = Size(hw * 0.64f, hh * 0.12f),
            cornerRadius = CornerRadius(5f, 5f)
        )
        drawRect(HeroHairDark, Offset(hx + hw * 0.18f, hy + hh * 0.09f), Size(hw * 0.18f, hh * 0.16f))
        drawRect(HeroScarfRed, Offset(hx + hw * 0.20f, hy + hh * 0.10f), Size(hw * 0.60f, hh * 0.05f))
        drawRect(Color.White, Offset(hx + hw * 0.58f, hy + hh * 0.16f), Size(hw * 0.16f, hh * 0.09f))
        drawRect(SilhouetteBlack, Offset(hx + hw * 0.66f, hy + hh * 0.17f), Size(hw * 0.09f, hh * 0.07f))

        // Front leg & boot
        drawRoundRect(
            color = HeroSuitBlue,
            topLeft = Offset(hx + hw * 0.48f, hy + hh * 0.64f),
            size = Size(hw * 0.26f, hh * 0.22f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = HeroBootDark,
            topLeft = Offset(hx + hw * 0.48f, hy + hh * 0.82f),
            size = Size(hw * 0.34f, hh * 0.14f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}

private fun DrawScope.drawMenuAtmosphere(
    width: Float,
    height: Float,
    anim: Float
) {
    // Rich large multi-tiered pixel clouds framing the crimson sky
    val cloudDefs = listOf(
        Triple(0.02f, 0.18f, 13f),
        Triple(0.18f, 0.28f, 9f),
        Triple(0.84f, 0.20f, 12f),
        Triple(0.70f, 0.12f, 9f),
        Triple(0.03f, 0.72f, 11f),
        Triple(0.86f, 0.73f, 12f)
    )
    val driftPx = sin(anim * Math.PI.toFloat() * 2f) * 18f
    for ((idx, def) in cloudDefs.withIndex()) {
        val (fx, fy, unit) = def
        val x = fx * width + (if (idx % 2 == 0) driftPx else -driftPx)
        val y = fy * height
        drawRect(TerracottaCloudDark.copy(alpha = 0.8f), Offset(x + unit * 2.5f, y), Size(unit * 5.5f, unit * 1.5f))
        drawRect(TerracottaCloudLight.copy(alpha = 0.85f), Offset(x + unit * 1.0f, y + unit * 1.3f), Size(unit * 8.5f, unit * 1.7f))
        drawRect(TerracottaCloudDark.copy(alpha = 0.8f), Offset(x, y + unit * 2.8f), Size(unit * 11f, unit * 1.7f))
    }

    // Floating warm golden embers rising gently across the sky
    for (i in 0 until 14) {
        val seedX = ((i * 73 + 19) % 100) / 100f
        val speed = 0.6f + (i % 4) * 0.25f
        val yProgress = (anim * speed + i * 0.17f) % 1f
        val ex = seedX * width + sin(yProgress * Math.PI.toFloat() * 4f + i) * 12f
        val ey = height * (1f - yProgress)
        val alpha = sin(yProgress * Math.PI.toFloat()).coerceIn(0f, 1f) * 0.55f
        val sz = (4f + (i % 3) * 2f)
        drawRect(
            color = if (i % 2 == 0) HudGoldStar.copy(alpha = alpha) else CoralTitle.copy(alpha = alpha),
            topLeft = Offset(ex, ey),
            size = Size(sz, sz)
        )
    }
}

private fun DrawScope.drawGrassTuft(cx: Float, y: Float) {
    drawRect(GrassEdgeGreen, Offset(cx - 10f, y), Size(20f, 5f))
    drawRect(GrassTopBright, Offset(cx - 7f, y - 4f), Size(6f, 5f))
    drawRect(GrassTopBright, Offset(cx + 2f, y - 5f), Size(6f, 6f))
}

private fun DrawScope.drawLushPixelTree(cx: Float, baseY: Float, scale: Float) {
    // Soft oval ground shadow
    drawOval(
        color = DoorGoldShadow.copy(alpha = 0.45f),
        topLeft = Offset(cx - 14f * scale, baseY - 3f * scale),
        size = Size(28f * scale, 7f * scale)
    )
    // Trunk
    val trunkW = 8f * scale
    val trunkH = 14f * scale
    drawRect(
        color = DoorLockedBrown,
        topLeft = Offset(cx - trunkW / 2f, baseY - trunkH),
        size = Size(trunkW, trunkH)
    )
    // 3-tier lush rounded canopy
    drawRoundRect(
        color = GrassEdgeGreen,
        topLeft = Offset(cx - 17f * scale, baseY - trunkH - 13f * scale),
        size = Size(34f * scale, 15f * scale),
        cornerRadius = CornerRadius(6f * scale, 6f * scale)
    )
    drawRoundRect(
        color = GrassTopBright,
        topLeft = Offset(cx - 13f * scale, baseY - trunkH - 22f * scale),
        size = Size(26f * scale, 13f * scale),
        cornerRadius = CornerRadius(6f * scale, 6f * scale)
    )
    drawRoundRect(
        color = Color(0xFF9AF75B),
        topLeft = Offset(cx - 7f * scale, baseY - trunkH - 26f * scale),
        size = Size(14f * scale, 7f * scale),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )
}

private fun DrawScope.drawPixelRock(cx: Float, baseY: Float) {
    drawOval(
        color = DoorGoldShadow.copy(alpha = 0.4f),
        topLeft = Offset(cx - 13f, baseY - 3f),
        size = Size(26f, 6f)
    )
    drawRoundRect(TombstoneDark, Offset(cx - 12f, baseY - 11f), Size(24f, 11f), CornerRadius(4f, 4f))
    drawRoundRect(TombstoneGrey, Offset(cx - 9f, baseY - 15f), Size(16f, 9f), CornerRadius(4f, 4f))
}

private fun DrawScope.drawDetailedPixelCastle(
    cx: Float,
    bottomY: Float,
    scale: Float,
    flagWave: Float
) {
    // Ground shadow
    drawOval(
        color = DoorGoldShadow.copy(alpha = 0.5f),
        topLeft = Offset(cx - 38f * scale, bottomY - 4f * scale),
        size = Size(76f * scale, 10f * scale)
    )

    val cw = 68f * scale
    val ch = 46f * scale
    val left = cx - cw / 2f
    val top = bottomY - ch

    // Side turrets
    val turretW = 16f * scale
    val turretH = ch + 8f * scale
    drawRect(TombstoneGrey, Offset(left - 4f * scale, bottomY - turretH), Size(turretW, turretH))
    drawRect(TombstoneDark, Offset(left + cw - turretW + 4f * scale, bottomY - turretH), Size(turretW, turretH))

    // Main stone keep
    drawRect(TombstoneGrey, Offset(left, top), Size(cw, ch))
    drawRect(TombstoneDark, Offset(left + cw * 0.72f, top), Size(cw * 0.28f, ch))

    // Stone brick accents
    drawRect(TombstoneDark.copy(alpha = 0.45f), Offset(left + 8f * scale, top + 14f * scale), Size(10f * scale, 5f * scale))
    drawRect(TombstoneDark.copy(alpha = 0.45f), Offset(left + cw - 20f * scale, top + 24f * scale), Size(10f * scale, 5f * scale))

    // Battlements
    val toothW = cw / 5f
    for (i in 0..4 step 2) {
        drawRect(TombstoneGrey, Offset(left + i * toothW, top - 8f * scale), Size(toothW, 8f * scale))
    }

    // Center tall watchtower + flagpole + waving red pennant
    val towerW = 24f * scale
    val towerX = cx - towerW / 2f
    val towerTop = top - 18f * scale
    drawRect(TombstoneGrey, Offset(towerX, towerTop), Size(towerW, 18f * scale))
    drawRect(HudGoldStar, Offset(towerX, towerTop), Size(towerW, 4f * scale))
    drawRect(SilhouetteBlack, Offset(cx - 1.5f * scale, towerTop - 22f * scale), Size(3f * scale, 22f * scale))

    val flag = Path().apply {
        moveTo(cx + 1.5f * scale, towerTop - 21f * scale)
        lineTo(cx + 24f * scale, towerTop - 16f * scale + flagWave * 2.5f)
        lineTo(cx + 1.5f * scale, towerTop - 9f * scale)
        close()
    }
    drawPath(flag, SpikeBrightRed)

    // Arched wooden castle gate & window slits
    val doorW = 19f * scale
    val doorH = 22f * scale
    drawRoundRect(
        color = DoorLockedBrown,
        topLeft = Offset(cx - doorW / 2f, bottomY - doorH),
        size = Size(doorW, doorH),
        cornerRadius = CornerRadius(doorW / 2f, doorW / 2f)
    )
    drawRect(SilhouetteBlack, Offset(left + 10f * scale, top + 9f * scale), Size(7f * scale, 9f * scale))
    drawRect(SilhouetteBlack, Offset(left + cw - 17f * scale, top + 9f * scale), Size(7f * scale, 9f * scale))
}

@Composable
private fun SettingsModal(
    currentName: String,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onSaveAndClose: (String) -> Unit
) {
    var draftName by remember(currentName) { mutableStateOf(currentName) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SilhouetteBlack.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CrimsonDeep),
            border = BorderStroke(2.5.dp, SandyPlatform),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .padding(16.dp)
                .widthIn(max = 400.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = CoralTitle
                )

                OutlinedTextField(
                    value = draftName,
                    onValueChange = { if (it.length <= 16) draftName = it },
                    label = { Text(stringResource(R.string.runner_name_label)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CreamText,
                        unfocusedTextColor = CreamText,
                        focusedBorderColor = ArcadeGreen,
                        unfocusedBorderColor = SandyPlatformDark,
                        focusedLabelColor = ArcadeGreenBright,
                        unfocusedLabelColor = SandyPlatform
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CrimsonSky, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.sound_effects_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = CreamText
                    )
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = { onToggleSound() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CreamText,
                            checkedTrackColor = ArcadeGreen,
                            uncheckedThumbColor = CreamText,
                            uncheckedTrackColor = TombstoneDark
                        )
                    )
                }

                Text(
                    text = "CONTROLS: ⬅ ➡ Move   •   ▲ Jump   •   1 Heart",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SandyPlatform
                )

                PressGreenButton(
                    onClick = onOpenPrivacyPolicy,
                    darkVariant = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("privacy_policy_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PrivacyTip,
                        contentDescription = null,
                        tint = HudGoldStar,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.privacy_policy_btn),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                PressGreenButton(
                    onClick = { onSaveAndClose(draftName) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_save_button")
                ) {
                    Text(
                        text = stringResource(R.string.save_close_btn),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun UnlockStageAdModal(
    stageNumber: Int,
    isAdReady: Boolean,
    onWatchAd: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SilhouetteBlack.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CrimsonDeep),
            border = BorderStroke(2.5.dp, SandyPlatform),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .padding(16.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "UNLOCK LEVEL $stageNumber",
                    style = MaterialTheme.typography.headlineMedium,
                    color = HudGoldStar,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Watch a short rewarded video ad to unlock Level $stageNumber immediately!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CreamText,
                    textAlign = TextAlign.Center
                )
                PressGreenButton(
                    onClick = onWatchAd,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("unlock_stage_ad_button")
                ) {
                    Text(
                        text = if (isAdReady) "WATCH AD • UNLOCK" else "LOAD AD • UNLOCK",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                PressGreenButton(
                    onClick = onDismiss,
                    darkVariant = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("unlock_stage_cancel_button")
                ) {
                    Text(
                        text = "CANCEL",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
