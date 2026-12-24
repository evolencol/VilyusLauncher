package com.evolencol.vilyuslauncher.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Authentic iOS 27 Liquid Glass surface modifier.
 * Respects the user's Liquid Glass slider (0f = ultraclear specular refraction, 1f = fully tinted frosted glass).
 * Note: For real backdrop blur on whole overlays/dialogs we combine this with Window blur-behind
 * (`WindowManager.LayoutParams.blurBehindRadius`) and Compose `Modifier.blur()` on underlying layers.
 */
@Composable
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(28.dp),
    config: LiquidGlassConfig = LocalLiquidGlass.current,
    elevated: Boolean = false,
    accentTint: Color? = null,
    borderWidth: Dp = 1.dp,
    alphaMultiplier: Float = 1f
): Modifier {
    val t = config.clarityToTint.coerceIn(0f, 1f)
    val baseFill = if (config.isDark) {
        val alpha = (0.14f + t * 0.56f) * alphaMultiplier
        Color(0xFF141418).copy(alpha = alpha.coerceIn(0.06f, 0.88f))
    } else {
        val alpha = (0.20f + t * 0.58f) * alphaMultiplier
        Color(0xFFFFFFFF).copy(alpha = alpha.coerceIn(0.10f, 0.90f))
    }

    val tintOverlay = when {
        accentTint != null -> accentTint.copy(alpha = (0.18f + t * 0.22f) * alphaMultiplier)
        config.tintEnabled -> config.tintColor.copy(alpha = (0.10f + t * 0.18f) * alphaMultiplier)
        else -> Color.Transparent
    }

    val topHighlightAlpha = if (config.isDark) 0.42f - t * 0.10f else 0.78f - t * 0.12f
    val bottomRimAlpha = if (config.isDark) 0.14f else 0.28f

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = topHighlightAlpha.coerceIn(0.12f, 0.85f)),
            Color.White.copy(alpha = 0.08f),
            Color.White.copy(alpha = bottomRimAlpha)
        ),
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )

    val sheenBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = (if (config.isDark) 0.13f else 0.34f) * (1f - t * 0.45f)),
            Color.Transparent,
            Color.White.copy(alpha = if (config.isDark) 0.04f else 0.08f)
        )
    )

    return this
        .then(
            if (elevated) {
                Modifier.shadow(
                    elevation = 16.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.35f),
                    spotColor = Color.Black.copy(alpha = 0.35f)
                )
            } else Modifier
        )
        .clip(shape)
        .background(baseFill, shape)
        .background(tintOverlay, shape)
        .background(sheenBrush, shape)
        .border(borderWidth, borderBrush, shape)
}

/**
 * Draws a subtle specular inner refraction sheen along the top edge of glass cards & pills.
 */
fun Modifier.glassSpecularEdge(
    cornerRadius: Dp = 28.dp,
    alpha: Float = 0.22f
): Modifier = drawBehind {
    val r = cornerRadius.toPx()
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = alpha),
                Color.Transparent
            ),
            startY = 0f,
            endY = size.height * 0.45f
        ),
        cornerRadius = CornerRadius(r, r)
    )
}

/**
 * Continuous rounded squircle curve inspired by iOS app icons (approx 22.37% corner radius).
 */
fun squircleShape(fraction: Int = 23): Shape = RoundedCornerShape(percent = fraction)
