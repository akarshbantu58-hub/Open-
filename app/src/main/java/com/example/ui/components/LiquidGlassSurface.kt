package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    tint: Color = Color.White,
    glassOpacity: Float = 0.16f,
    borderAlpha: Float = 0.45f,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            tint.copy(alpha = (glassOpacity + 0.10f).coerceAtMost(0.45f)),
            Color(0xFF0F172A).copy(alpha = (glassOpacity + 0.20f).coerceAtMost(0.65f)),
            tint.copy(alpha = (glassOpacity * 0.65f).coerceAtLeast(0.06f))
        )
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = borderAlpha),
            tint.copy(alpha = borderAlpha * 0.45f),
            Color.White.copy(alpha = borderAlpha * 0.20f),
            Color.White.copy(alpha = borderAlpha * 0.55f)
        ),
        start = Offset(0f, 0f),
        end = Offset(600f, 600f)
    )

    val interactionSource = remember { MutableInteractionSource() }
    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = Color.White.copy(alpha = 0.35f)),
            onClick = onClick
        )
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .clip(shape)
            .then(clickModifier),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderBrush),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .background(bgBrush)
                .drawWithContent {
                    drawContent()
                    // Subtle top-edge specular liquid sheen
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.18f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.35f
                        ),
                        cornerRadius = CornerRadius(48f, 48f)
                    )
                }
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun LiquidGlassPill(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 999.dp,
    tint: Color = Color.White,
    glassOpacity: Float = 0.18f,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    LiquidGlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        tint = tint,
        glassOpacity = glassOpacity,
        borderAlpha = 0.55f,
        contentPadding = contentPadding,
        onClick = onClick,
        content = content
    )
}
