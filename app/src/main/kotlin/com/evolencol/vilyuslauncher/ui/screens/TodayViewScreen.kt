package com.evolencol.vilyuslauncher.ui.screens

import android.appwidget.AppWidgetHost
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evolencol.vilyuslauncher.R
import com.evolencol.vilyuslauncher.data.CalendarEventPreview
import com.evolencol.vilyuslauncher.data.HomeItem
import com.evolencol.vilyuslauncher.data.LauncherSettings
import com.evolencol.vilyuslauncher.data.MediaPlaybackState
import com.evolencol.vilyuslauncher.data.WeatherData
import com.evolencol.vilyuslauncher.data.WidgetSize
import com.evolencol.vilyuslauncher.ui.components.IosWidgetCard
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import com.evolencol.vilyuslauncher.ui.theme.liquidGlass

@Composable
fun TodayViewScreen(
    widgets: List<HomeItem.Widget>,
    settings: LauncherSettings,
    weather: WeatherData,
    batteryLevel: Int,
    isCharging: Boolean,
    calendarEvents: List<CalendarEventPreview>,
    mediaState: MediaPlaybackState,
    recentPhotos: List<Uri>,
    appWidgetHost: AppWidgetHost?,
    onSearchClick: () -> Unit,
    onAddWidgetClick: () -> Unit,
    onRemoveWidget: (HomeItem.Widget) -> Unit,
    onPlayPause: () -> Unit,
    onPrevTrack: () -> Unit,
    onNextTrack: () -> Unit,
    onNoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // iOS Search Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(RoundedCornerShape(18.dp), alphaMultiplier = 0.85f)
                .clickable(onClick = onSearchClick)
                .padding(horizontal = 14.dp, vertical = 11.dp)
        ) {
            Icon(Icons.Rounded.Search, null, tint = Color.White.copy(alpha = 0.72f), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.search),
                fontFamily = SfProDisplay,
                fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.72f)
            )
        }

        // Pack small widgets side-by-side
        val smalls = widgets.filter { it.size == WidgetSize.SMALL }
        val fulls = widgets.filter { it.size != WidgetSize.SMALL }

        fulls.take(1).forEach { w ->
            IosWidgetCard(
                widget = w,
                weather = weather,
                batteryLevel = batteryLevel,
                isCharging = isCharging,
                calendarEvents = calendarEvents,
                mediaState = mediaState,
                recentPhotos = recentPhotos,
                quickNoteText = settings.quickNoteText,
                isEditMode = false,
                onPlayPause = onPlayPause,
                onPrevTrack = onPrevTrack,
                onNextTrack = onNextTrack,
                onNoteClick = onNoteClick,
                appWidgetHost = appWidgetHost
            )
        }

        smalls.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { w ->
                    IosWidgetCard(
                        widget = w,
                        weather = weather,
                        batteryLevel = batteryLevel,
                        isCharging = isCharging,
                        calendarEvents = calendarEvents,
                        mediaState = mediaState,
                        recentPhotos = recentPhotos,
                        quickNoteText = settings.quickNoteText,
                        isEditMode = false,
                        onPlayPause = onPlayPause,
                        onPrevTrack = onPrevTrack,
                        onNextTrack = onNextTrack,
                        onNoteClick = onNoteClick,
                        appWidgetHost = appWidgetHost,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        fulls.drop(1).forEach { w ->
            IosWidgetCard(
                widget = w,
                weather = weather,
                batteryLevel = batteryLevel,
                isCharging = isCharging,
                calendarEvents = calendarEvents,
                mediaState = mediaState,
                recentPhotos = recentPhotos,
                quickNoteText = settings.quickNoteText,
                isEditMode = false,
                onPlayPause = onPlayPause,
                onPrevTrack = onPrevTrack,
                onNextTrack = onNextTrack,
                onNoteClick = onNoteClick,
                appWidgetHost = appWidgetHost
            )
        }

        // Bottom Edit/Add Widget pill
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .liquidGlass(CircleShape, alphaMultiplier = 0.9f)
                    .clickable(onClick = onAddWidgetClick)
                    .padding(horizontal = 18.dp, vertical = 9.dp)
            ) {
                Icon(Icons.Rounded.Add, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.add_widget), fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.White)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
