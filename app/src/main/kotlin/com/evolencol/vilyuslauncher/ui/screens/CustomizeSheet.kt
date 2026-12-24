package com.evolencol.vilyuslauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evolencol.vilyuslauncher.R
import com.evolencol.vilyuslauncher.data.IconStyle
import com.evolencol.vilyuslauncher.data.LauncherSettings
import com.evolencol.vilyuslauncher.ui.theme.IosColors
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import com.evolencol.vilyuslauncher.ui.theme.liquidGlass

@Composable
fun CustomizeSheet(
    settings: LauncherSettings,
    onUpdateSettings: (LauncherSettings) -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                .liquidGlass(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp), elevated = true, alphaMultiplier = 1.15f)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Grabber & Title
            Box(modifier = Modifier.align(Alignment.CenterHorizontally).width(38.dp).height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.45f)))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.customize), fontFamily = SfProDisplay, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SizeChip(stringResource(R.string.icon_size_small), !settings.largeIconsNoLabels) {
                        onUpdateSettings(settings.copy(largeIconsNoLabels = false))
                    }
                    SizeChip(stringResource(R.string.icon_size_large), settings.largeIconsNoLabels) {
                        onUpdateSettings(settings.copy(largeIconsNoLabels = true))
                    }
                }
            }

            // Icon Style Selector (iOS 27: Default / Dark / Clear / Tinted)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StyleOptionTile(stringResource(R.string.icon_style_default), Icons.Rounded.LightMode, settings.iconStyle == IconStyle.DEFAULT, Modifier.weight(1f)) {
                    onUpdateSettings(settings.copy(iconStyle = IconStyle.DEFAULT))
                }
                StyleOptionTile(stringResource(R.string.icon_style_dark), Icons.Rounded.DarkMode, settings.iconStyle == IconStyle.DARK, Modifier.weight(1f)) {
                    onUpdateSettings(settings.copy(iconStyle = IconStyle.DARK))
                }
                StyleOptionTile(stringResource(R.string.icon_style_clear), Icons.Rounded.AutoAwesome, settings.iconStyle == IconStyle.CLEAR, Modifier.weight(1f)) {
                    onUpdateSettings(settings.copy(iconStyle = IconStyle.CLEAR))
                }
                StyleOptionTile(stringResource(R.string.icon_style_tinted), Icons.Rounded.Palette, settings.iconStyle == IconStyle.TINTED, Modifier.weight(1f)) {
                    onUpdateSettings(settings.copy(iconStyle = IconStyle.TINTED))
                }
            }

            // iOS 27 Liquid Glass Slider (Ultraclear <-> Fully Tinted)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.ultraclear), fontFamily = SfProDisplay, fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.72f))
                    Text(stringResource(R.string.liquid_glass), fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = Color.White)
                    Text(stringResource(R.string.tinted), fontFamily = SfProDisplay, fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.72f))
                }
                Slider(
                    value = settings.liquidGlassLevel,
                    onValueChange = { onUpdateSettings(settings.copy(liquidGlassLevel = it)) },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = IosColors.Blue,
                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                    )
                )
            }

            // Tinted Hue & Intensity sliders
            if (settings.iconStyle == IconStyle.TINTED) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(stringResource(R.string.tint_color), fontFamily = SfProDisplay, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)
                                )
                            )
                    )
                    Slider(
                        value = settings.tintHue / 360f,
                        onValueChange = { onUpdateSettings(settings.copy(tintHue = it * 360f)) },
                        colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color.Transparent, inactiveTrackColor = Color.Transparent)
                    )
                }
            }

            // Wallpaper selector
            Text(stringResource(R.string.wallpaper), fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.White.copy(alpha = 0.82f))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WallpaperChip("Live", settings.wallpaperIndex == 0, listOf(Color(0xFF2C3E50), Color(0xFF4CA1AF))) {
                    onUpdateSettings(settings.copy(wallpaperIndex = 0))
                }
                WallpaperChip("Aurora", settings.wallpaperIndex == 1, listOf(Color(0xFF0D2E6B), Color(0xFF6CD4FF))) {
                    onUpdateSettings(settings.copy(wallpaperIndex = 1))
                }
                WallpaperChip("Prism", settings.wallpaperIndex == 2, listOf(Color(0xFF471C8A), Color(0xFF5CE1E6))) {
                    onUpdateSettings(settings.copy(wallpaperIndex = 2))
                }
                WallpaperChip("Amber", settings.wallpaperIndex == 3, listOf(Color(0xFF6F1F18), Color(0xFFFFC15E))) {
                    onUpdateSettings(settings.copy(wallpaperIndex = 3))
                }
                WallpaperChip("Emerald", settings.wallpaperIndex == 4, listOf(Color(0xFF0A4D3E), Color(0xFF7BE4C8))) {
                    onUpdateSettings(settings.copy(wallpaperIndex = 4))
                }
                WallpaperChip("Pearl", settings.wallpaperIndex == 5, listOf(Color(0xFFDCE8F8), Color(0xFFB6D2F5))) {
                    onUpdateSettings(settings.copy(wallpaperIndex = 5))
                }
                WallpaperChip("Titanium", settings.wallpaperIndex == 6, listOf(Color(0xFF09090B), Color(0xFF565E70))) {
                    onUpdateSettings(settings.copy(wallpaperIndex = 6))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onPickCustomWallpaper)) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.5.dp, if (settings.wallpaperIndex == -1) IosColors.Blue else Color.White.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                    ) {
                        Icon(Icons.Rounded.Image, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text("Photo", fontFamily = SfProDisplay, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                }
            }
        }
    }
}

@Composable
private fun SizeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) Color.White else Color.White.copy(alpha = 0.14f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            label,
            fontFamily = SfProDisplay,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = if (selected) Color.Black else Color.White
        )
    }
}

@Composable
private fun StyleOptionTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.08f))
            .border(1.5.dp, if (selected) Color.White else Color.Transparent, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, fontFamily = SfProDisplay, fontWeight = FontWeight.Medium, fontSize = 11.5.sp, color = Color.White)
    }
}

@Composable
private fun WallpaperChip(label: String, selected: Boolean, colors: List<Color>, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(colors))
                .border(2.dp, if (selected) Color.White else Color.Transparent, RoundedCornerShape(14.dp))
        )
        Text(label, fontFamily = SfProDisplay, fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
    }
}
