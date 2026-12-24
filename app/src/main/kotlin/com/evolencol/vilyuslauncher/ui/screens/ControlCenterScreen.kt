package com.evolencol.vilyuslauncher.ui.screens

import android.content.Intent
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evolencol.vilyuslauncher.R
import com.evolencol.vilyuslauncher.data.MediaPlaybackState
import com.evolencol.vilyuslauncher.services.VilyusAccessibilityService
import com.evolencol.vilyuslauncher.ui.theme.IosColors
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import com.evolencol.vilyuslauncher.ui.theme.liquidGlass

@Composable
fun ControlCenterScreen(
    wifiEnabled: Boolean,
    bluetoothEnabled: Boolean,
    airplaneMode: Boolean,
    rotationLocked: Boolean,
    dndEnabled: Boolean,
    torchOn: Boolean,
    isDark: Boolean,
    batteryLevel: Int,
    brightness: Float,
    volume: Float,
    mediaState: MediaPlaybackState,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleTorch: () -> Unit,
    onToggleRotation: () -> Unit,
    onToggleDnd: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onOpenSystemPanel: (String) -> Unit,
    onPlayPause: () -> Unit,
    onPrevTrack: () -> Unit,
    onNextTrack: () -> Unit,
    onOpenLockScreenPreview: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {}),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar: Power & Dismiss hint
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.control_center),
                    fontFamily = SfProDisplay,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "$batteryLevel%",
                        fontFamily = SfProDisplay,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .liquidGlass(CircleShape)
                            .clickable {
                                if (!VilyusAccessibilityService.showPowerDialog()) {
                                    onOpenSystemPanel(Settings.ACTION_SETTINGS)
                                }
                            }
                    ) {
                        Icon(Icons.Rounded.PowerSettingsNew, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Row 1: Connectivity 2x2 capsule + Media Player capsule
            Row(
                modifier = Modifier.fillMaxWidth().height(166.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Connectivity Quad
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .liquidGlass(RoundedCornerShape(30.dp), elevated = true)
                        .padding(14.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            RoundToggle(Icons.Rounded.AirplanemodeActive, airplaneMode, IosColors.Orange) {
                                onOpenSystemPanel(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
                            }
                            RoundToggle(Icons.Rounded.SignalCellularAlt, !airplaneMode, IosColors.Green) {
                                onOpenSystemPanel(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            RoundToggle(Icons.Rounded.Wifi, wifiEnabled, IosColors.Blue) {
                                onOpenSystemPanel(Settings.Panel.ACTION_WIFI)
                            }
                            RoundToggle(Icons.Rounded.Bluetooth, bluetoothEnabled, IosColors.Blue) {
                                onOpenSystemPanel(Settings.ACTION_BLUETOOTH_SETTINGS)
                            }
                        }
                    }
                }

                // Media Capsule
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .liquidGlass(RoundedCornerShape(30.dp), elevated = true)
                        .padding(14.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = mediaState.title.ifEmpty { stringResource(R.string.not_playing) },
                            fontFamily = SfProDisplay,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = mediaState.artist.ifEmpty { "Music" },
                            fontFamily = SfProDisplay,
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.65f),
                            maxLines = 1
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onPrevTrack, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        IconButton(onClick = onPlayPause, modifier = Modifier.size(38.dp)) {
                            Icon(if (mediaState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        IconButton(onClick = onNextTrack, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }

            // Row 2: Toggles left + Brightness/Volume vertical glass sliders right
            Row(
                modifier = Modifier.fillMaxWidth().height(166.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        LargeRoundControl(
                            icon = Icons.Rounded.ScreenLockRotation,
                            active = rotationLocked,
                            activeColor = IosColors.Red,
                            onClick = onToggleRotation,
                            modifier = Modifier.weight(1f).height(76.dp)
                        )
                        LargeRoundControl(
                            icon = Icons.Rounded.DarkMode,
                            active = isDark,
                            activeColor = IosColors.Indigo,
                            onClick = onToggleDarkMode,
                            modifier = Modifier.weight(1f).height(76.dp)
                        )
                    }
                    // Focus / DND wide pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(76.dp)
                            .liquidGlass(
                                CircleShape,
                                accentTint = if (dndEnabled) IosColors.Indigo else null,
                                alphaMultiplier = if (dndEnabled) 1.15f else 0.95f
                            )
                            .clickable(onClick = onToggleDnd)
                            .padding(horizontal = 14.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Bedtime,
                            null,
                            tint = if (dndEnabled) IosColors.Indigo else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.cc_focus),
                            fontFamily = SfProDisplay,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }

                // Vertical Brightness & Volume Glass Sliders
                Row(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    VerticalGlassSlider(
                        value = brightness,
                        icon = Icons.Rounded.BrightnessHigh,
                        onValueChange = onBrightnessChange,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    VerticalGlassSlider(
                        value = volume,
                        icon = Icons.Rounded.VolumeUp,
                        onValueChange = onVolumeChange,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }

            // Row 3: Quick action circular glass tiles (Flashlight, Timer, Calc, Camera)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                QuickCircleTile(
                    icon = Icons.Rounded.FlashlightOn,
                    label = stringResource(R.string.cc_flashlight),
                    active = torchOn,
                    activeBg = Color.White,
                    activeIcon = IosColors.Blue,
                    onClick = onToggleTorch,
                    modifier = Modifier.weight(1f)
                )
                QuickCircleTile(
                    icon = Icons.Rounded.Timer,
                    label = stringResource(R.string.cc_timer),
                    onClick = {
                        try { context.startActivity(Intent(AlarmClock.ACTION_SHOW_TIMERS).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }) } catch (_: Exception) {}
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickCircleTile(
                    icon = Icons.Rounded.Calculate,
                    label = stringResource(R.string.cc_calculator),
                    onClick = {
                        try {
                            val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALCULATOR).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
                            context.startActivity(i)
                        } catch (_: Exception) {}
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickCircleTile(
                    icon = Icons.Rounded.CameraAlt,
                    label = stringResource(R.string.cc_camera),
                    onClick = {
                        try { context.startActivity(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }) } catch (_: Exception) {}
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 4: System utilities (Screenshot, Lock, Notifications, Lock View)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                QuickCircleTile(
                    icon = Icons.Rounded.Screenshot,
                    label = stringResource(R.string.cc_screenshot),
                    onClick = {
                        onDismiss()
                        VilyusAccessibilityService.takeScreenshot()
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickCircleTile(
                    icon = Icons.Rounded.Lock,
                    label = stringResource(R.string.cc_lock),
                    onClick = {
                        if (!VilyusAccessibilityService.lockScreen()) onOpenLockScreenPreview()
                        else onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickCircleTile(
                    icon = Icons.Rounded.Notifications,
                    label = stringResource(R.string.cc_notifications),
                    onClick = {
                        onDismiss()
                        VilyusAccessibilityService.openNotifications()
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickCircleTile(
                    icon = Icons.Rounded.WifiTethering,
                    label = stringResource(R.string.cc_hotspot),
                    onClick = { onOpenSystemPanel(Settings.ACTION_WIRELESS_SETTINGS) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                QuickCircleTile(
                    icon = Icons.Rounded.Nfc,
                    label = stringResource(R.string.cc_nfc),
                    onClick = { onOpenSystemPanel(Settings.ACTION_NFC_SETTINGS) },
                    modifier = Modifier.weight(1f)
                )
                QuickCircleTile(
                    icon = Icons.Rounded.DarkMode,
                    label = stringResource(R.string.cc_lock_screen),
                    onClick = {
                        onDismiss()
                        onOpenLockScreenPreview()
                    },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.weight(2f))
            }

            Spacer(Modifier.weight(1f))
            // Bottom grab handle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(42.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.45f))
                    .clickable(onClick = onDismiss)
            )
        }
    }
}

@Composable
private fun RoundToggle(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(58.dp)
            .clip(CircleShape)
            .background(if (active) activeColor else Color.White.copy(alpha = 0.16f))
            .clickable(onClick = onClick)
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(26.dp))
    }
}

@Composable
private fun LargeRoundControl(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .liquidGlass(CircleShape, accentTint = if (active) Color.White.copy(alpha = 0.7f) else null)
            .background(if (active) Color.White else Color.Transparent, CircleShape)
            .clickable(onClick = onClick)
    ) {
        Icon(icon, null, tint = if (active) activeColor else Color.White, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun QuickCircleTile(
    icon: ImageVector,
    label: String,
    active: Boolean = false,
    activeBg: Color = Color.White,
    activeIcon: Color = IosColors.Blue,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(66.dp)
                .liquidGlass(CircleShape)
                .background(if (active) activeBg else Color.Transparent, CircleShape)
                .clickable(onClick = onClick)
        ) {
            Icon(icon, contentDescription = label, tint = if (active) activeIcon else Color.White, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, fontFamily = SfProDisplay, fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f), maxLines = 1)
    }
}

@Composable
private fun VerticalGlassSlider(
    value: Float,
    icon: ImageVector,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(30.dp))
            .liquidGlass(RoundedCornerShape(30.dp), elevated = true)
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    val delta = -dragAmount / size.height.toFloat()
                    onValueChange((value + delta).coerceIn(0.02f, 1f))
                }
            }
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(value.coerceIn(0.04f, 1f))
                .background(Color.White.copy(alpha = 0.90f))
        )
        Icon(
            icon,
            null,
            tint = if (value > 0.25f) Color(0xFF1C1C1E) else Color.White,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp)
                .size(24.dp)
        )
    }
}
