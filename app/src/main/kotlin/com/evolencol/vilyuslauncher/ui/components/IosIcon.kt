package com.evolencol.vilyuslauncher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evolencol.vilyuslauncher.data.BuiltInShortcut
import com.evolencol.vilyuslauncher.data.CustomIconRenderer
import com.evolencol.vilyuslauncher.data.HomeItem
import com.evolencol.vilyuslauncher.data.IconStyle
import com.evolencol.vilyuslauncher.ui.theme.IosColors
import com.evolencol.vilyuslauncher.ui.theme.LocalLiquidGlass
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import com.evolencol.vilyuslauncher.ui.theme.squircleShape

/**
 * Authentic iOS 27 Squircle App Icon supporting:
 * - Default, Dark, Clear (Liquid Glass), and Tinted styles
 * - Large mode without labels
 * - Live notification badge
 * - Jiggle animation + remove button in Edit Mode
 * - Built-in Vilyus shortcuts with crisp iOS 27 gradients
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IosAppIcon(
    packageName: String,
    label: String,
    iconStyle: IconStyle,
    tintColor: Color,
    tintIntensity: Float,
    largeNoLabels: Boolean,
    showLabel: Boolean = true,
    badgeCount: Int = 0,
    isEditMode: Boolean = false,
    iconSize: Dp = if (largeNoLabels) 66.dp else 58.dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRemoveClick: (() -> Unit)? = null,
    jiggleSeed: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val glass = LocalLiquidGlass.current

    val iconBitmap = remember(packageName, label, glass.isDark) {
        CustomIconRenderer.getAppIcon(context, packageName, label)
    }

    val jiggleAngle = if (isEditMode) {
        val transition = rememberInfiniteTransition(label = "jiggle")
        val offset = (jiggleSeed % 5) * 28
        val angle by transition.animateFloat(
            initialValue = -2.2f,
            targetValue = 2.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(145 + offset % 40, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "angle"
        )
        angle
    } else 0f

    val shape = squircleShape(23)

    val colorFilter = remember(iconStyle, tintColor, tintIntensity) {
        when (iconStyle) {
            IconStyle.DEFAULT -> null
            IconStyle.DARK -> ColorFilter.colorMatrix(
                ColorMatrix().apply {
                    setToScale(0.84f, 0.84f, 0.88f, 1f)
                }
            )
            IconStyle.CLEAR -> ColorFilter.colorMatrix(
                ColorMatrix().apply {
                    setToSaturation(0.20f)
                }
            )
            IconStyle.TINTED -> {
                val sat = ColorMatrix().apply { setToSaturation(0f) }
                ColorFilter.colorMatrix(sat)
            }
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .rotate(jiggleAngle)
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                }
            )
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(iconSize)
                    .shadow(
                        elevation = if (iconStyle == IconStyle.CLEAR) 6.dp else 8.dp,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = 0.28f),
                        spotColor = Color.Black.copy(alpha = 0.28f)
                    )
                    .clip(shape)
                    .then(
                        when (iconStyle) {
                            IconStyle.DARK -> Modifier
                                .background(Color(0xFF141418))
                                .border(0.75.dp, Color.White.copy(alpha = 0.16f), shape)
                            IconStyle.CLEAR -> Modifier
                                .background(Color.White.copy(alpha = 0.18f + glass.clarityToTint * 0.2f))
                                .border(1.1.dp, Color.White.copy(alpha = 0.55f), shape)
                            IconStyle.TINTED -> Modifier
                                .background(Color(0xFF0E0E12))
                                .border(0.9.dp, tintColor.copy(alpha = 0.65f), shape)
                            IconStyle.DEFAULT -> Modifier
                                .background(Color.White.copy(alpha = 0.12f))
                        }
                    )
            ) {
                if (packageName.startsWith("vilyus.builtin")) {
                    BuiltInIconGlyph(packageName, iconStyle, tintColor, iconSize)
                } else if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap,
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        colorFilter = colorFilter,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (iconStyle == IconStyle.CLEAR) 0.72f else 1f)
                    )
                    if (iconStyle == IconStyle.TINTED) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(tintColor.copy(alpha = 0.42f + tintIntensity * 0.28f))
                        )
                    } else if (iconStyle == IconStyle.CLEAR) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = 0.28f), Color.Transparent, Color.White.copy(alpha = 0.10f))
                                    )
                                )
                        )
                    }
                } else {
                    Text(
                        text = label.take(2).uppercase(),
                        fontFamily = SfProDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                }
            }

            // Red iOS Notification Badge
            if (badgeCount > 0 && !isEditMode) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(x = 5.dp, y = (-5).dp)
                        .height(21.dp)
                        .widthIn(min = 21.dp)
                        .clip(CircleShape)
                        .background(IosColors.Red)
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        .padding(horizontal = 5.dp)
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                        fontFamily = SfProDisplay,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = Color.White
                    )
                }
            }

            // Edit Mode Remove Pill (−)
            if (isEditMode && onRemoveClick != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                        .combinedClickable(onClick = onRemoveClick)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Remove",
                        tint = Color(0xFF1C1C1E),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (showLabel && !largeNoLabels) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                fontFamily = SfProDisplay,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .widthIn(max = iconSize + 20.dp)
                    .padding(horizontal = 2.dp)
            )
        }
    }
}

@Composable
private fun BuiltInIconGlyph(
    packageName: String,
    iconStyle: IconStyle,
    tintColor: Color,
    iconSize: Dp
) {
    val (bgColors, glyph) = when (packageName) {
        BuiltInShortcut.SETTINGS.packageKey ->
            listOf(Color(0xFF8E8E93), Color(0xFF48484A)) to Icons.Rounded.Settings
        BuiltInShortcut.CONTROL_CENTER.packageKey ->
            listOf(Color(0xFF0A84FF), Color(0xFF5E5CE6)) to Icons.Rounded.Tune
        BuiltInShortcut.LOCK_SCREEN.packageKey ->
            listOf(Color(0xFF1C1C1E), Color(0xFF3A3A3C)) to Icons.Rounded.Lock
        else ->
            listOf(Color(0xFF30D158), Color(0xFF007AFF)) to Icons.Rounded.Apps
    }

    val brush = when (iconStyle) {
        IconStyle.DARK -> Brush.verticalGradient(listOf(Color(0xFF2C2C2E), Color(0xFF141418)))
        IconStyle.CLEAR -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.25f), Color.White.copy(alpha = 0.08f)))
        IconStyle.TINTED -> Brush.verticalGradient(listOf(tintColor.copy(alpha = 0.45f), Color(0xFF0C0C10)))
        IconStyle.DEFAULT -> Brush.linearGradient(bgColors)
    }

    val glyphTint = when (iconStyle) {
        IconStyle.DARK -> bgColors.first()
        IconStyle.TINTED -> tintColor
        else -> Color.White
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(brush)
    ) {
        Icon(
            imageVector = glyph,
            contentDescription = packageName,
            tint = glyphTint,
            modifier = Modifier.size(iconSize * 0.56f)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IosFolderPreviewIcon(
    folder: HomeItem.Folder,
    iconStyle: IconStyle,
    tintColor: Color,
    tintIntensity: Float,
    largeNoLabels: Boolean,
    labelLookup: (String) -> String,
    isEditMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRemoveClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlass.current
    val size = if (largeNoLabels) 66.dp else 58.dp
    val shape = squircleShape(23)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Box {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(shape)
                    .background(Color.White.copy(alpha = 0.16f + glass.clarityToTint * 0.26f))
                    .border(0.9.dp, Color.White.copy(alpha = 0.40f), shape)
                    .padding(6.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (r in 0..2) {
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            for (c in 0..2) {
                                val app = folder.apps.getOrNull(r * 3 + c)
                                if (app != null) {
                                    Box(modifier = Modifier.size((size - 18.dp) / 3)) {
                                        IosAppIcon(
                                            packageName = app.packageName,
                                            label = labelLookup(app.packageName),
                                            iconStyle = iconStyle,
                                            tintColor = tintColor,
                                            tintIntensity = tintIntensity,
                                            largeNoLabels = true,
                                            showLabel = false,
                                            iconSize = (size - 18.dp) / 3,
                                            onClick = onClick,
                                            onLongClick = onLongClick
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.size((size - 18.dp) / 3))
                                }
                            }
                        }
                    }
                }
            }
            if (isEditMode && onRemoveClick != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                        .combinedClickable(onClick = onRemoveClick)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Remove",
                        tint = Color(0xFF1C1C1E),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        if (!largeNoLabels) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = folder.name,
                fontFamily = SfProDisplay,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
