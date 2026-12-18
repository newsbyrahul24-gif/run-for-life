package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ads.AnchoredAdaptiveBannerAd
import com.example.data.PlayerProfile
import com.example.data.StageProgress
import com.example.data.UiState
import com.example.game.StageDefinitions
import com.example.ui.components.PressGreenIconButton
import com.example.ui.theme.AmberOchreDeep
import com.example.ui.theme.CoralTitle
import com.example.ui.theme.CreamText
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonSky
import com.example.ui.theme.DoorActiveYellow
import com.example.ui.theme.PauseBoxBg
import com.example.ui.theme.SandyPlatform
import com.example.ui.theme.SpikeDangerRed

@Composable
fun RecordsScreen(
    profileState: UiState<PlayerProfile?>,
    stagesState: UiState<List<StageProgress>>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val profile = (profileState as? UiState.Success)?.data
    val stages = (stagesState as? UiState.Success)?.data.orEmpty()
    val allStages = StageDefinitions.getAllStages()
    val clearedCount = stages.count { it.completed }
    val highestUnlocked = (profile?.highestUnlockedStage ?: 1L).toInt().coerceIn(1, StageDefinitions.TOTAL_STAGES)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CrimsonSky)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PressGreenIconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("records_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.exit_cd)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "RUNNER RECORDS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CoralTitle
                    )
                    Text(
                        text = profile?.displayName
                            ?.takeIf { !it.equals("Shadow Runner", ignoreCase = true) && it.isNotBlank() }
                            ?: "PLAYER",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SandyPlatform,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatTile(
                            label = "CLEARED",
                            value = "$clearedCount / ${StageDefinitions.TOTAL_STAGES}",
                            icon = Icons.Filled.EmojiEvents,
                            accent = DoorActiveYellow,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            label = "UNLOCKED",
                            value = "$highestUnlocked / ${StageDefinitions.TOTAL_STAGES}",
                            icon = Icons.Filled.DirectionsRun,
                            accent = SandyPlatform,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            label = "DEATHS",
                            value = "${profile?.totalDeaths ?: 0}",
                            icon = Icons.Filled.Dangerous,
                            accent = SpikeDangerRed,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Text(
                        text = "STAGE GAUNTLET MASTERY",
                        style = MaterialTheme.typography.titleLarge,
                        color = SandyPlatform,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(allStages, key = { it.number }) { stageDef ->
                    val prog = stages.firstOrNull { it.stageNumber.toInt() == stageDef.number }
                    val unlocked = stageDef.number <= highestUnlocked
                    val cleared = prog?.completed == true

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (cleared) AmberOchreDeep.copy(alpha = 0.7f) else CrimsonDeep
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (cleared) DoorActiveYellow.copy(alpha = 0.6f) else SandyPlatform.copy(alpha = 0.25f)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = when {
                                    cleared -> Icons.Filled.CheckCircle
                                    unlocked -> Icons.Filled.DirectionsRun
                                    else -> Icons.Filled.Lock
                                },
                                contentDescription = null,
                                tint = when {
                                    cleared -> DoorActiveYellow
                                    unlocked -> SandyPlatform
                                    else -> CreamText.copy(alpha = 0.4f)
                                },
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "STAGE ${stageDef.number}: ${stageDef.name}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (unlocked) CreamText else CreamText.copy(alpha = 0.5f)
                                )
                                Text(
                                    text = stageDef.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SandyPlatform.copy(alpha = 0.8f)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${prog?.deaths ?: 0} deaths",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SpikeDangerRed
                                )
                                if (cleared && (prog?.bestTimeMs ?: 0L) > 0L) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Timer,
                                            contentDescription = null,
                                            tint = DoorActiveYellow,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = String.format("%.2fs", (prog?.bestTimeMs ?: 0L) / 1000f),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = DoorActiveYellow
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
                    .padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CrimsonDeep),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = CreamText,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = SandyPlatform,
                maxLines = 1
            )
        }
    }
}
