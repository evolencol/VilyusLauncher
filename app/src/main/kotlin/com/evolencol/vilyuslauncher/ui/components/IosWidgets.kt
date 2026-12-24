package com.evolencol.vilyuslauncher.ui.components

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.evolencol.vilyuslauncher.R
import com.evolencol.vilyuslauncher.data.CalendarEventPreview
import com.evolencol.vilyuslauncher.data.HomeItem
import com.evolencol.vilyuslauncher.data.MediaPlaybackState
import com.evolencol.vilyuslauncher.data.WeatherData
import com.evolencol.vilyuslauncher.data.WidgetSize
import com.evolencol.vilyuslauncher.data.WidgetType
import com.evolencol.vilyuslauncher.ui.theme.IosColors
import com.evolencol.vilyuslauncher.ui.theme.LocalLiquidGlass
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import com.evolencol.vilyuslauncher.ui.theme.liquidGlass
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IosWidgetCard(
    widget: HomeItem.Widget,
    weather: WeatherData,
    batteryLevel: Int,
    isCharging: Boolean,
    calendarEvents: List<CalendarEventPreview>,
    mediaState: MediaPlaybackState,
    recentPhotos: List<Uri>,
    quickNoteText: String,
    isEditMode: Boolean,
    onPlayPause: () -> Unit,
    onPrevTrack: () -> Unit,
    onNextTrack: () -> Unit,
    onNoteClick: () -> Unit,
    onRemoveClick: (() -> Unit)? = null,
    onLongClick: () -> Unit = {},
    appWidgetHost: AppWidgetHost? = null,
    modifier: Modifier = Modifier
) {
    val height: Dp = when (widget.size) {
        WidgetSize.SMALL -> 158.dp
        WidgetSize.MEDIUM -> 158.dp
        WidgetSize.LARGE -> 328.dp
        WidgetSize.EXTRA_LARGE -> 460.dp
    }
    var stackIdx by remember(widget.id) { mutableIntStateOf(widget.stackIndex) }

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .combinedClickable(
                    onClick = {
                        when (widget.type) {
                            WidgetType.NOTES -> onNoteClick()
                            WidgetType.SMART_STACK -> stackIdx = (stackIdx + 1) % 3
                            else -> {}
                        }
                    },
                    onLongClick = onLongClick
                )
        ) {
            when (widget.type) {
                WidgetType.WEATHER -> WeatherWidget(weather, widget.size)
                WidgetType.BATTERY -> BatteryWidget(batteryLevel, isCharging, widget.size)
                WidgetType.CALENDAR -> CalendarWidget(calendarEvents, widget.size)
                WidgetType.CLOCK -> ClockWidget(widget.size)
                WidgetType.MUSIC -> MusicWidget(mediaState, onPlayPause, onPrevTrack, onNextTrack, widget.size)
                WidgetType.PHOTOS -> PhotosWidget(recentPhotos, widget.size)
                WidgetType.NOTES -> NotesWidget(quickNoteText, widget.size)
                WidgetType.SMART_STACK -> SmartStackWidget(
                    stackIdx = stackIdx,
                    weather = weather,
                    batteryLevel = batteryLevel,
                    isCharging = isCharging,
                    calendarEvents = calendarEvents,
                    size = widget.size
                )
                WidgetType.ANDROID_WIDGET -> AndroidHostedWidget(widget.androidWidgetId, appWidgetHost)
            }
        }

        if (isEditMode && onRemoveClick != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-6).dp, y = (-6).dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.88f))
                    .clickable { onRemoveClick() }
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Remove", tint = Color(0xFF1C1C1E), modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun WeatherWidget(weather: WeatherData, size: WidgetSize) {
    val shape = RoundedCornerShape(26.dp)
    val icon = when (weather.conditionCode) {
        0 -> Icons.Rounded.WbSunny
        in 95..99 -> Icons.Rounded.Thunderstorm
        else -> Icons.Rounded.Cloud
    }
    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF1B5DA8).copy(alpha = 0.90f), Color(0xFF4F9CF9).copy(alpha = 0.82f))
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .liquidGlass(shape = shape, accentTint = Color(0xFF1B5DA8), alphaMultiplier = 0.85f)
            .background(gradient)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column {
                    Text(weather.city, fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${weather.temperatureC}°", fontFamily = SfProDisplay, fontWeight = FontWeight.Light, fontSize = 42.sp, color = Color.White, lineHeight = 44.sp)
                }
                Icon(icon, null, tint = if (weather.conditionCode == 0) IosColors.Yellow else Color.White, modifier = Modifier.size(30.dp))
            }
            if (size != WidgetSize.SMALL && weather.hourlyTemps.isNotEmpty()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    weather.hourlyTemps.take(6).forEachIndexed { i, t ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("+${i * 3}h", fontFamily = SfProDisplay, fontSize = 11.sp, color = Color.White.copy(alpha = 0.72f))
                            Text("$t°", fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.White)
                        }
                    }
                }
            }
            Column {
                Text(weather.conditionLabel, fontFamily = SfProDisplay, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = Color.White)
                Text("H:${weather.highC}°  L:${weather.lowC}°", fontFamily = SfProDisplay, fontSize = 12.sp, color = Color.White.copy(alpha = 0.82f))
            }
        }
    }
}

@Composable
private fun BatteryWidget(level: Int, isCharging: Boolean, size: WidgetSize) {
    val ringColor = when {
        isCharging -> IosColors.Green
        level <= 20 -> IosColors.Red
        else -> IosColors.Green
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .liquidGlass(shape = RoundedCornerShape(26.dp), elevated = true)
            .padding(16.dp)
    ) {
        if (size == WidgetSize.SMALL) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp)) {
                    CircularProgressIndicator(
                        progress = { level / 100f },
                        color = ringColor,
                        trackColor = Color.White.copy(alpha = 0.16f),
                        strokeWidth = 6.dp,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (isCharging) {
                        Icon(Icons.Rounded.BatteryChargingFull, null, tint = ringColor, modifier = Modifier.size(26.dp))
                    } else {
                        Text("$level%", fontFamily = SfProDisplay, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    }
                }
                Column {
                    Text("$level%", fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, color = Color.White)
                    Text("Edge 60 Fusion", fontFamily = SfProDisplay, fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.widget_battery), fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color.White)
                    Text("Motorola Edge 60 Fusion", fontFamily = SfProDisplay, fontSize = 13.sp, color = Color.White.copy(alpha = 0.75f))
                    Text(if (isCharging) stringResource(R.string.device_charging) else "68W TurboPower Ready", fontFamily = SfProDisplay, fontSize = 12.sp, color = ringColor)
                }
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(86.dp)) {
                    CircularProgressIndicator(
                        progress = { level / 100f },
                        color = ringColor,
                        trackColor = Color.White.copy(alpha = 0.16f),
                        strokeWidth = 8.dp,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text("$level%", fontFamily = SfProDisplay, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun CalendarWidget(events: List<CalendarEventPreview>, size: WidgetSize) {
    val dayOfWeek = remember { SimpleDateFormat("EEEE", Locale.getDefault()).format(Date()).uppercase() }
    val dayOfMonth = remember { SimpleDateFormat("d", Locale.getDefault()).format(Date()) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .liquidGlass(shape = RoundedCornerShape(26.dp), elevated = true)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(dayOfWeek, fontFamily = SfProDisplay, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = IosColors.Red, maxLines = 1)
                Text(dayOfMonth, fontFamily = SfProDisplay, fontWeight = FontWeight.Light, fontSize = 36.sp, color = Color.White, lineHeight = 38.sp)
            }
            if (events.isEmpty()) {
                Text(
                    stringResource(R.string.no_events_today),
                    fontFamily = SfProDisplay,
                    fontSize = 12.5.sp,
                    color = Color.White.copy(alpha = 0.68f),
                    maxLines = 2
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val maxEvents = if (size == WidgetSize.SMALL) 1 else if (size == WidgetSize.MEDIUM) 2 else 4
                    events.take(maxEvents).forEach { ev ->
                        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ev.startTimeMillis))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.width(3.dp).height(18.dp).clip(CircleShape).background(IosColors.Blue))
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text(ev.title, fontFamily = SfProDisplay, fontWeight = FontWeight.Medium, fontSize = 12.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (size != WidgetSize.SMALL) {
                                    Text(timeStr, fontFamily = SfProDisplay, fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.62f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockWidget(size: WidgetSize) {
    var cal by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            cal = Calendar.getInstance()
            delay(1000)
        }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .liquidGlass(shape = RoundedCornerShape(26.dp), elevated = true)
            .padding(14.dp)
    ) {
        Canvas(modifier = Modifier.size(if (size == WidgetSize.SMALL) 118.dp else 132.dp)) {
            val r = this.size.minDimension / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            drawCircle(color = Color.White.copy(alpha = 0.08f), radius = r, center = center)
            // Hour ticks
            for (i in 0 until 12) {
                val angle = Math.toRadians((i * 30 - 90).toDouble())
                val inner = r * if (i % 3 == 0) 0.78f else 0.85f
                drawLine(
                    color = Color.White.copy(alpha = if (i % 3 == 0) 0.95f else 0.5f),
                    start = Offset(center.x + (inner * cos(angle)).toFloat(), center.y + (inner * sin(angle)).toFloat()),
                    end = Offset(center.x + (r * 0.94f * cos(angle)).toFloat(), center.y + (r * 0.94f * sin(angle)).toFloat()),
                    strokeWidth = if (i % 3 == 0) 4f else 2f,
                    cap = StrokeCap.Round
                )
            }
            val hour = cal.get(Calendar.HOUR)
            val minute = cal.get(Calendar.MINUTE)
            val second = cal.get(Calendar.SECOND)

            val hAngle = Math.toRadians(((hour + minute / 60f) * 30 - 90).toDouble())
            val mAngle = Math.toRadians(((minute + second / 60f) * 6 - 90).toDouble())
            val sAngle = Math.toRadians((second * 6 - 90).toDouble())

            drawLine(
                Color.White,
                center,
                Offset(center.x + (r * 0.48f * cos(hAngle)).toFloat(), center.y + (r * 0.48f * sin(hAngle)).toFloat()),
                strokeWidth = 7f,
                cap = StrokeCap.Round
            )
            drawLine(
                Color.White,
                center,
                Offset(center.x + (r * 0.72f * cos(mAngle)).toFloat(), center.y + (r * 0.72f * sin(mAngle)).toFloat()),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
            drawLine(
                IosColors.Orange,
                center,
                Offset(center.x + (r * 0.82f * cos(sAngle)).toFloat(), center.y + (r * 0.82f * sin(sAngle)).toFloat()),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round
            )
            drawCircle(IosColors.Orange, radius = 5.5f, center = center)
        }
    }
}

@Composable
private fun MusicWidget(
    media: MediaPlaybackState,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    size: WidgetSize
) {
    val bg = Brush.linearGradient(listOf(Color(0xFFFF2D55).copy(alpha = 0.85f), Color(0xFF9C1F44).copy(alpha = 0.88f)))
    Box(
        modifier = Modifier
            .fillMaxSize()
            .liquidGlass(shape = RoundedCornerShape(26.dp), accentTint = IosColors.Pink, alphaMultiplier = 0.85f)
            .background(bg)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(Icons.Rounded.MusicNote, null, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = media.title.ifEmpty { stringResource(R.string.not_playing) },
                            fontFamily = SfProDisplay,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = media.artist.ifEmpty { stringResource(R.string.widget_music) },
                            fontFamily = SfProDisplay,
                            fontSize = 12.5.sp,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrev) {
                    Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(28.dp))
                }
                IconButton(
                    onClick = onPlayPause,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    Icon(if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(28.dp))
                }
                IconButton(onClick = onNext) {
                    Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}

@Composable
private fun PhotosWidget(photos: List<Uri>, size: WidgetSize) {
    val context = LocalContext.current
    val firstUri = photos.firstOrNull()
    val bitmap = remember(firstUri) {
        if (firstUri != null) {
            try {
                context.contentResolver.openInputStream(firstUri)?.use { s ->
                    val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                    BitmapFactory.decodeStream(s, null, opts)?.asImageBitmap()
                }
            } catch (_: Exception) {
                null
            }
        } else null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(26.dp))
            .liquidGlass(shape = RoundedCornerShape(26.dp))
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(Color(0xFF3A1C71), Color(0xFFD76D77), Color(0xFFFFAF7B))))
            )
            Icon(
                Icons.Rounded.PhotoLibrary,
                null,
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.align(Alignment.Center).size(42.dp)
            )
        }
        Text(
            text = stringResource(R.string.widget_photos),
            fontFamily = SfProDisplay,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = Color.White,
            modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)
        )
    }
}

@Composable
private fun NotesWidget(noteText: String, size: WidgetSize) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .liquidGlass(shape = RoundedCornerShape(26.dp), accentTint = IosColors.Yellow.copy(alpha = 0.5f))
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.EditNote, null, tint = IosColors.Yellow, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.widget_notes), fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.White)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = noteText.ifEmpty { stringResource(R.string.quick_note_hint) },
                fontFamily = SfProDisplay,
                fontSize = 13.5.sp,
                color = if (noteText.isEmpty()) Color.White.copy(alpha = 0.58f) else Color.White,
                maxLines = if (size == WidgetSize.SMALL) 4 else 6,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SmartStackWidget(
    stackIdx: Int,
    weather: WeatherData,
    batteryLevel: Int,
    isCharging: Boolean,
    calendarEvents: List<CalendarEventPreview>,
    size: WidgetSize
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when (stackIdx % 3) {
            0 -> WeatherWidget(weather, size)
            1 -> CalendarWidget(calendarEvents, size)
            else -> BatteryWidget(batteryLevel, isCharging, size)
        }
        // iOS Smart Stack vertical pill indicator
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp)
        ) {
            for (i in 0..2) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = if (stackIdx % 3 == i) 12.dp else 4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = if (stackIdx % 3 == i) 0.95f else 0.42f))
                )
            }
        }
    }
}

@Composable
private fun AndroidHostedWidget(widgetId: Int, host: AppWidgetHost?) {
    val context = LocalContext.current
    val glass = LocalLiquidGlass.current
    if (widgetId < 0 || host == null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().liquidGlass(RoundedCornerShape(26.dp))
        ) {
            Text(stringResource(R.string.widget_android_host), fontFamily = SfProDisplay, color = Color.White.copy(alpha = 0.7f))
        }
        return
    }
    val manager = remember { AppWidgetManager.getInstance(context) }
    val info = remember(widgetId) { manager.getAppWidgetInfo(widgetId) }
    if (info == null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().liquidGlass(RoundedCornerShape(26.dp))
        ) {
            Text("Widget unavailable", color = Color.White.copy(alpha = 0.65f))
        }
        return
    }
    AndroidView(
        factory = { ctx ->
            host.createView(ctx, widgetId, info).apply {
                setAppWidget(widgetId, info)
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White.copy(alpha = if (glass.isDark) 0.08f else 0.25f))
    )
}
