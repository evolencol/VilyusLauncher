package com.evolencol.vilyuslauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evolencol.vilyuslauncher.R
import com.evolencol.vilyuslauncher.data.WidgetSize
import com.evolencol.vilyuslauncher.data.WidgetType
import com.evolencol.vilyuslauncher.ui.theme.IosColors
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import com.evolencol.vilyuslauncher.ui.theme.liquidGlass

@Composable
fun WidgetGallerySheet(
    onAddWidget: (WidgetType, WidgetSize) -> Unit,
    onPickAndroidWidget: () -> Unit,
    onDismiss: () -> Unit
) {
    val entries = listOf(
        Triple(WidgetType.WEATHER, R.string.widget_weather, Icons.Rounded.Cloud to IosColors.Blue),
        Triple(WidgetType.CLOCK, R.string.widget_clock, Icons.Rounded.Schedule to Color.White),
        Triple(WidgetType.BATTERY, R.string.widget_battery, Icons.Rounded.BatteryChargingFull to IosColors.Green),
        Triple(WidgetType.CALENDAR, R.string.widget_calendar, Icons.Rounded.CalendarMonth to IosColors.Red),
        Triple(WidgetType.MUSIC, R.string.widget_music, Icons.Rounded.MusicNote to IosColors.Pink),
        Triple(WidgetType.PHOTOS, R.string.widget_photos, Icons.Rounded.PhotoLibrary to IosColors.Purple),
        Triple(WidgetType.NOTES, R.string.widget_notes, Icons.Rounded.EditNote to IosColors.Yellow),
        Triple(WidgetType.SMART_STACK, R.string.widget_smart_stack, Icons.Rounded.Layers to IosColors.Cyan)
    )

    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.76f)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                .liquidGlass(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp), elevated = true, alphaMultiplier = 1.15f)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Box(modifier = Modifier.align(Alignment.CenterHorizontally).width(38.dp).height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.45f)))
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.widget_gallery), fontFamily = SfProDisplay, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
                Text(stringResource(R.string.close), fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = IosColors.Blue, modifier = Modifier.clickable(onClick = onDismiss))
            }
            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Real Android System Widget picker button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(RoundedCornerShape(22.dp), accentTint = IosColors.Blue.copy(alpha = 0.35f))
                        .clickable {
                            onDismiss()
                            onPickAndroidWidget()
                        }
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Widgets, null, tint = IosColors.Blue, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(stringResource(R.string.widget_android_host), fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color.White)
                    }
                    Icon(Icons.Rounded.Add, null, tint = Color.White)
                }

                entries.forEach { (type, titleRes, iconPair) ->
                    WidgetPickerRow(
                        title = stringResource(titleRes),
                        icon = iconPair.first,
                        accent = iconPair.second,
                        onSelectSize = { size ->
                            onAddWidget(type, size)
                            onDismiss()
                        }
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun WidgetPickerRow(
    title: String,
    icon: ImageVector,
    accent: Color,
    onSelectSize: (WidgetSize) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(RoundedCornerShape(22.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(title, fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Color.White)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SizeAddChip("2×2") { onSelectSize(WidgetSize.SMALL) }
            SizeAddChip("4×2") { onSelectSize(WidgetSize.MEDIUM) }
            SizeAddChip("4×4") { onSelectSize(WidgetSize.LARGE) }
            SizeAddChip("4×6 XL") { onSelectSize(WidgetSize.EXTRA_LARGE) }
        }
    }
}

@Composable
private fun SizeAddChip(label: String, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.16f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text("+ $label", fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color.White)
    }
}
