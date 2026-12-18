package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeGreenBright
import com.example.ui.theme.ArcadeGreenDark
import com.example.ui.theme.ArcadeGreenDeep
import com.example.ui.theme.SilhouetteBlack

@Composable
fun PressGreenButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkVariant: Boolean = false,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val faceTop = when {
        isPressed -> SilhouetteBlack
        darkVariant -> ArcadeGreenDark
        else -> Color(0xFF28D166)
    }
    val faceBottom = when {
        isPressed -> SilhouetteBlack
        darkVariant -> ArcadeGreenDeep
        else -> ArcadeGreen
    }
    val borderColor = if (isPressed) ArcadeGreenBright else ArcadeGreenBright.copy(alpha = 0.85f)
    val lipColor = if (isPressed) ArcadeGreenDeep else ArcadeGreenDeep
    val contentColor = if (isPressed) ArcadeGreenBright else Color.White

    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(lipColor, shape)
            .padding(bottom = if (isPressed) 0.dp else 4.dp)
            .padding(top = if (isPressed) 3.dp else 0.dp)
            .background(
                brush = Brush.verticalGradient(listOf(faceTop, faceBottom)),
                shape = shape
            )
            .border(BorderStroke(2.dp, borderColor), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

@Composable
fun PressGreenIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkVariant: Boolean = false,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val faceTop = when {
        isPressed -> SilhouetteBlack
        darkVariant -> ArcadeGreenDark
        else -> Color(0xFF28D166)
    }
    val faceBottom = when {
        isPressed -> SilhouetteBlack
        darkVariant -> ArcadeGreenDeep
        else -> ArcadeGreen
    }
    val borderColor = if (isPressed) ArcadeGreenBright else ArcadeGreenBright.copy(alpha = 0.85f)
    val contentColor = if (isPressed) ArcadeGreenBright else Color.White

    val shape = RoundedCornerShape(10.dp)
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = Color.Transparent,
        modifier = modifier.size(48.dp)
    ) {
        Box(
            modifier = Modifier
                .background(ArcadeGreenDeep, shape)
                .padding(bottom = if (isPressed) 0.dp else 4.dp)
                .padding(top = if (isPressed) 3.dp else 0.dp)
                .background(
                    brush = Brush.verticalGradient(listOf(faceTop, faceBottom)),
                    shape = shape
                )
                .border(BorderStroke(2.dp, borderColor), shape),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }
}
