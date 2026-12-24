package com.evolencol.vilyuslauncher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evolencol.vilyuslauncher.data.MediaPlaybackState
import com.evolencol.vilyuslauncher.data.NotificationPreview
import com.evolencol.vilyuslauncher.ui.theme.IosColors
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Authentic iOS 27 Top Status Bar + Interactive Dynamic Island calibrated around
 * Motorola Edge 60 Fusion's centered front punch-hole camera.
 */
@Composable
fun IosTopBarWithDynamicIsland(
    showStatusBar: Boolean,
    showDynamicIsland: Boolean,
    batteryLevel: Int,
    isCharging: Boolean,
    wifiEnabled: Boolean,
    mediaState: MediaPlaybackState,
    latestBanner: NotificationPreview?,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onBannerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var currentTime by remember { mutableStateOf(formatClock()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = formatClock()
            delay(15_000)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Left: iOS Clock
            if (showStatusBar) {
                Text(
                    text = currentTime,
                    fontFamily = SfProDisplay,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = Color.White,
                    modifier = Modifier.width(64.dp)
                )
            } else {
                Spacer(Modifier.width(64.dp))
            }

            // Center: Dynamic Island Pill
            if (showDynamicIsland) {
                val hasActive = latestBanner != null || mediaState.isPlaying || isCharging
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = 0.72f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                        .clip(RoundedCornerShape(if (expanded) 30.dp else 22.dp))
                        .background(Color.Black)
                        .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(if (expanded) 30.dp else 22.dp))
                        .clickable {
                            if (latestBanner != null) {
                                onBannerClick()
                            } else {
                                expanded = !expanded
                            }
                        }
                        .padding(
                            horizontal = if (expanded) 16.dp else if (hasActive) 12.dp else 10.dp,
                            vertical = if (expanded) 12.dp else 6.dp
                        )
                ) {
                    AnimatedContent(targetState = Triple(expanded, latestBanner, mediaState.isPlaying), label = "island") { (isExp, banner, playing) ->
                        when {
                            isExp -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(236.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Icon(
                                                imageVector = if (playing) Icons.Rounded.GraphicEq else Icons.Rounded.BatteryChargingFull,
                                                contentDescription = null,
                                                tint = if (playing) IosColors.Pink else IosColors.Green,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = if (mediaState.title.isNotEmpty()) mediaState.title else "Vilyus Island",
                                                    fontFamily = SfProDisplay,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 13.sp,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = if (mediaState.artist.isNotEmpty()) mediaState.artist
                                                    else "$batteryLevel% • ${if (isCharging) "Charging" else "Moto Edge 60 Fusion"}",
                                                    fontFamily = SfProDisplay,
                                                    fontSize = 11.sp,
                                                    color = Color.White.copy(alpha = 0.65f),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        IconButton(onClick = onPrev, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(20.dp))
                                        }
                                        IconButton(onClick = onPlayPause, modifier = Modifier.size(32.dp)) {
                                            Icon(
                                                if (mediaState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                null,
                                                tint = Color.White,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        IconButton(onClick = onNext, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            }
                            banner != null -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.NotificationsActive,
                                        null,
                                        tint = IosColors.Orange,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = banner.title.ifEmpty { banner.appName },
                                        fontFamily = SfProDisplay,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.5.sp,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.width(120.dp)
                                    )
                                }
                            }
                            playing -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(IosColors.Pink)
                                    )
                                    Spacer(Modifier.width(44.dp))
                                    Icon(
                                        Icons.Rounded.GraphicEq,
                                        null,
                                        tint = IosColors.Pink,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                            isCharging -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.BatteryChargingFull,
                                        null,
                                        tint = IosColors.Green,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(34.dp))
                                    Text(
                                        text = "$batteryLevel%",
                                        fontFamily = SfProDisplay,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        color = IosColors.Green
                                    )
                                }
                            }
                            else -> {
                                Box(modifier = Modifier.size(width = 76.dp, height = 16.dp))
                            }
                        }
                    }
                }
            } else {
                Spacer(Modifier.width(76.dp))
            }

            // Right: Signal, Wi-Fi, Battery — tap opens Control Center
            if (showStatusBar) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenControlCenter() }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Icon(
                        Icons.Rounded.SignalCellularAlt,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    if (wifiEnabled) {
                        Icon(
                            Icons.Rounded.Wifi,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                            null,
                            tint = if (isCharging) IosColors.Green else if (batteryLevel <= 20) IosColors.Red else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "$batteryLevel",
                            fontFamily = SfProDisplay,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = Color.White
                        )
                    }
                }
            } else {
                Spacer(Modifier.width(64.dp))
            }
        }
    }
}

private fun formatClock(): String {
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}
