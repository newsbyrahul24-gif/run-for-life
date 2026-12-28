package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ads.AnchoredAdaptiveBannerAd
import com.example.data.PlayerProfile
import com.example.data.StageProgress
import com.example.data.UiState
import com.example.game.StageDefinitions
import com.example.ui.components.CartoonCard
import com.example.ui.components.CartoonIconButton
import com.example.ui.components.CartoonOutlinedText
import com.example.ui.components.CartoonPalette
import com.example.ui.components.CartoonPill
import com.example.ui.components.CartoonStripedProgressBar
import com.example.ui.components.CartoonWorldBackdrop
import com.example.ui.theme.CartoonBodyFamily
import com.example.ui.theme.CartoonDisplayFamily
import com.example.ui.theme.WorldBiomes

@Composable
fun RecordsScreen(
    profileState: UiState<PlayerProfile?>,
    stagesState: UiState<List<StageProgress>>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val profile = (profileState as? UiState.Success)?.data
    val stages = (stagesState as? UiState.Success)?.data.orEmpty()
    val allStages = remember { StageDefinitions.getAllStages() }
    val progressByStage = remember(stages) { stages.associateBy { it.stageNumber.toInt() } }
    val clearedCount = stages.count { it.completed }
    val highestUnlocked = (profile?.highestUnlockedStage ?: 1L).toInt().coerceIn(1, StageDefinitions.TOTAL_STAGES)
    val completionFraction = clearedCount.toFloat() / StageDefinitions.TOTAL_STAGES.toFloat()
    val completionPct = (completionFraction * 100f).toInt()
    val playerName = profile?.displayName
        ?.takeIf { !it.equals("Shadow Runner", ignoreCase = true) && it.isNotBlank() }
        ?: "PLAYER"

    // -1 = ALL, 0..9 = World 1..10
    var selectedWorldFilter by remember { mutableIntStateOf(-1) }
    val filteredStages = remember(allStages, selectedWorldFilter) {
        if (selectedWorldFilter < 0) {
            allStages
        } else {
            val start = selectedWorldFilter * 10 + 1
            val end = start + 9
            allStages.filter { it.number in start..end }
        }
    }

    val enterAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        enterAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CartoonWorldBackdrop(
            biomeTint = if (selectedWorldFilter >= 0) WorldBiomes.forWorldIndex(selectedWorldFilter).accent else Color.Transparent,
            tintAlpha = if (selectedWorldFilter >= 0) 0.14f else 0f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 920.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .graphicsLayer {
                    val p = enterAnim.value
                    cameraDistance = 14f * density
                    rotationX = (1f - p) * 10f
                    scaleX = 0.94f + 0.06f * p
                    scaleY = 0.94f + 0.06f * p
                    alpha = p.coerceIn(0f, 1f)
                }
        ) {
            // Chunky 3D Cartoon Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CartoonIconButton(
                    onClick = onBack,
                    topColor = CartoonPalette.GreenTop,
                    bottomColor = CartoonPalette.GreenBottom,
                    lipColor = CartoonPalette.GreenLip,
                    modifier = Modifier.testTag("records_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.exit_cd),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    CartoonOutlinedText(
                        text = "RUNNER RECORDS",
                        fontSize = 24.sp,
                        color = CartoonPalette.GoldTop,
                        strokeWidth = 7f
                    )
                    CartoonPill(
                        containerColor = CartoonPalette.Cream,
                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = CartoonPalette.GoldBottom,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "$playerName  •  $completionPct% Complete",
                            fontFamily = CartoonBodyFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = CartoonPalette.TextDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                CartoonStripedProgressBar(
                    progress = completionFraction,
                    modifier = Modifier.width(130.dp),
                    height = 16.dp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3D Glossy Cartoon Stat Tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CartoonStatTile(
                    label = "CLEARED",
                    value = "$clearedCount / ${StageDefinitions.TOTAL_STAGES}",
                    icon = Icons.Filled.EmojiEvents,
                    topColor = CartoonPalette.GoldTop,
                    bottomColor = CartoonPalette.GoldBottom,
                    lipColor = CartoonPalette.GoldLip,
                    modifier = Modifier.weight(1f)
                )
                CartoonStatTile(
                    label = "UNLOCKED",
                    value = "$highestUnlocked / ${StageDefinitions.TOTAL_STAGES}",
                    icon = Icons.AutoMirrored.Filled.DirectionsRun,
                    topColor = CartoonPalette.BlueTop,
                    bottomColor = CartoonPalette.BlueBottom,
                    lipColor = CartoonPalette.BlueLip,
                    modifier = Modifier.weight(1f)
                )
                CartoonStatTile(
                    label = "DEATHS",
                    value = "${profile?.totalDeaths ?: 0}",
                    icon = Icons.Filled.Dangerous,
                    topColor = CartoonPalette.CoralTop,
                    bottomColor = CartoonPalette.CoralBottom,
                    lipColor = CartoonPalette.CoralLip,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Chunky 3D World Filter Pills
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    CartoonFilterChip(
                        label = "ALL 100",
                        selectedColor = CartoonPalette.GoldTop,
                        selectedLip = CartoonPalette.GoldLip,
                        selected = selectedWorldFilter == -1,
                        onClick = { selectedWorldFilter = -1 }
                    )
                }
                items(WorldBiomes.all.size) { wIdx ->
                    val biome = WorldBiomes.forWorldIndex(wIdx)
                    CartoonFilterChip(
                        label = "${biome.badge} • ${biome.startStage}-${biome.endStage}",
                        selectedColor = biome.accent,
                        selectedLip = CartoonPalette.Ink,
                        selected = selectedWorldFilter == wIdx,
                        onClick = { selectedWorldFilter = wIdx }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3D Cream Comic Stage Mastery List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(filteredStages, key = { it.number }) { stageDef ->
                    val biome = WorldBiomes.forStage(stageDef.number)
                    val prog = progressByStage[stageDef.number]
                    val unlocked = stageDef.number <= highestUnlocked
                    val cleared = prog?.completed == true

                    CartoonCard(
                        surfaceColor = when {
                            cleared -> Color(0xFFF0FDF4)
                            unlocked -> CartoonPalette.Cream
                            else -> Color(0xFFE2E8F0)
                        },
                        lipColor = when {
                            cleared -> Color(0xFF86EFAC)
                            unlocked -> CartoonPalette.CreamDeep
                            else -> Color(0xFF94A3B8)
                        },
                        cornerRadius = 15.dp,
                        borderWidth = 2.2.dp,
                        lipHeight = 3.5.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Biome vertical ribbon strip
                            Box(
                                modifier = Modifier
                                    .width(7.dp)
                                    .fillMaxHeight()
                                    .background(if (unlocked) biome.accent else CartoonPalette.SlateTop)
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            // Round glossy stage status emblem
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.verticalGradient(
                                            when {
                                                cleared -> listOf(CartoonPalette.GreenTop, CartoonPalette.GreenBottom)
                                                unlocked -> listOf(CartoonPalette.GoldTop, CartoonPalette.GoldBottom)
                                                else -> listOf(CartoonPalette.SlateTop, CartoonPalette.SlateBottom)
                                            }
                                        )
                                    )
                                    .border(2.dp, CartoonPalette.Ink, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        cleared -> Icons.Filled.Check
                                        unlocked -> Icons.AutoMirrored.Filled.DirectionsRun
                                        else -> Icons.Filled.Lock
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (unlocked) biome.accent else CartoonPalette.SlateTop)
                                            .border(1.4.dp, CartoonPalette.Ink, RoundedCornerShape(50))
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "#${stageDef.number}",
                                            fontFamily = CartoonDisplayFamily,
                                            fontSize = 11.sp,
                                            color = CartoonPalette.Ink
                                        )
                                    }
                                    Text(
                                        text = stageDef.name,
                                        fontFamily = CartoonDisplayFamily,
                                        fontSize = 15.sp,
                                        color = if (unlocked) CartoonPalette.TextDark else CartoonPalette.SlateBottom,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${biome.name}  •  ${stageDef.subtitle}",
                                    fontFamily = CartoonBodyFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = CartoonPalette.TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.padding(end = 14.dp)
                            ) {
                                Text(
                                    text = "${prog?.deaths ?: 0} deaths",
                                    fontFamily = CartoonDisplayFamily,
                                    fontSize = 11.sp,
                                    color = if ((prog?.deaths ?: 0) > 0) CartoonPalette.CoralLip else CartoonPalette.TextMuted
                                )
                                if (cleared && (prog.bestTimeMs > 0L)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Timer,
                                            contentDescription = null,
                                            tint = CartoonPalette.GoldLip,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = String.format("%.2fs", prog.bestTimeMs / 1000f),
                                            fontFamily = CartoonDisplayFamily,
                                            fontSize = 11.sp,
                                            color = CartoonPalette.GoldLip
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AnchoredAdaptiveBannerAd(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun CartoonFilterChip(
    label: String,
    selectedColor: Color,
    selectedLip: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(34.dp)
            .clip(shape)
            .background(CartoonPalette.Ink, shape)
            .padding(2.dp)
            .clip(shape)
            .background(if (selected) selectedLip else CartoonPalette.CreamDeep, shape)
            .padding(bottom = if (selected) 2.5.dp else 1.5.dp)
            .background(if (selected) selectedColor else CartoonPalette.Cream, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = CartoonDisplayFamily,
            fontSize = 11.5.sp,
            color = CartoonPalette.Ink,
            maxLines = 1
        )
    }
}

@Composable
private fun CartoonStatTile(
    label: String,
    value: String,
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    lipColor: Color,
    modifier: Modifier = Modifier
) {
    CartoonCard(
        surfaceColor = CartoonPalette.Cream,
        lipColor = CartoonPalette.CreamDeep,
        cornerRadius = 15.dp,
        borderWidth = 2.4.dp,
        lipHeight = 4.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(CartoonPalette.Ink)
                    .padding(2.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(lipColor)
                    .padding(bottom = 2.5.dp)
                    .background(Brush.verticalGradient(listOf(topColor, bottomColor)), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column {
                Text(
                    text = value,
                    fontFamily = CartoonDisplayFamily,
                    fontSize = 17.sp,
                    color = CartoonPalette.TextDark,
                    maxLines = 1
                )
                Text(
                    text = label,
                    fontFamily = CartoonBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 0.7.sp,
                    color = CartoonPalette.TextMuted,
                    maxLines = 1
                )
            }
        }
    }
}
