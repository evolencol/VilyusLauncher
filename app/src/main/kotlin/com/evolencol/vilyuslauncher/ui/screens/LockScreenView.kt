package com.evolencol.vilyuslauncher.ui.screens

import android.content.Intent
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evolencol.vilyuslauncher.R
import com.evolencol.vilyuslauncher.data.NotificationPreview
import com.evolencol.vilyuslauncher.data.WeatherData
import com.evolencol.vilyuslauncher.services.VilyusNotificationListener
import com.evolencol.vilyuslauncher.ui.theme.IosColors
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import com.evolencol.vilyuslauncher.ui.theme.liquidGlass
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LockScreenView(
    clockFontIndex: Int,
    clockColor: Color,
    showWeather: Boolean,
    weather: WeatherData,
    notifications: List<NotificationPreview>,
    torchOn: Boolean,
    onToggleTorch: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var now by remember { mutableStateOf(Date()) }
    var dragAccum by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(15_000)
        }
    }

    val dateStr = remember(now) {
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now)
    }
    val timeStr = remember(now) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
    }

    val (clockWeight, clockStyle) = when (clockFontIndex % 3) {
        0 -> FontWeight.Bold to FontStyle.Normal
        1 -> FontWeight.Medium to FontStyle.Normal
        else -> FontWeight.Light to FontStyle.Italic
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.55f))
                )
            )
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (dragAccum < -140f) onDismiss()
                        dragAccum = 0f
                    }
                ) { _, dragAmount ->
                    dragAccum += dragAmount
                }
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
            Spacer(Modifier.height(18.dp))
            Icon(Icons.Rounded.LockOpen, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(10.dp))

            // Date + Weather inline widget
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = dateStr,
                    fontFamily = SfProDisplay,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = Color.White.copy(alpha = 0.92f)
                )
                if (showWeather) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WbSunny, null, tint = IosColors.Yellow, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("${weather.temperatureC}°", fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Color.White)
                    }
                }
            }

            // Giant iOS 27 Liquid Glass Clock
            Text(
                text = timeStr,
                fontFamily = SfProDisplay,
                fontWeight = clockWeight,
                fontStyle = clockStyle,
                fontSize = 96.sp,
                color = clockColor.copy(alpha = 0.92f),
                letterSpacing = (-3).sp
            )

            Spacer(Modifier.height(18.dp))

            // Stacked Liquid Glass Notifications
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.notifications),
                    fontFamily = SfProDisplay,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )
                if (notifications.isNotEmpty()) {
                    Text(
                        stringResource(R.string.clear_all),
                        fontFamily = SfProDisplay,
                        fontSize = 13.sp,
                        color = IosColors.Blue,
                        modifier = Modifier.clickable { VilyusNotificationListener.clearAllNotifications() }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            if (notifications.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(RoundedCornerShape(22.dp))
                        .padding(vertical = 22.dp)
                ) {
                    Text(stringResource(R.string.no_notifications), fontFamily = SfProDisplay, fontSize = 14.sp, color = Color.White.copy(alpha = 0.65f))
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    items(notifications.take(8), key = { it.key }) { n ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(RoundedCornerShape(22.dp))
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(n.appName, fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color.White.copy(alpha = 0.78f))
                                Text(
                                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(n.postTime)),
                                    fontFamily = SfProDisplay,
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.58f)
                                )
                            }
                            if (n.title.isNotEmpty()) {
                                Text(n.title, fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (n.text.isNotEmpty()) {
                                Text(n.text, fontFamily = SfProDisplay, fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            if (notifications.isEmpty()) Spacer(Modifier.weight(1f))

            // Bottom Flashlight & Camera Glass Circles
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(54.dp)
                        .liquidGlass(CircleShape)
                        .background(if (torchOn) Color.White else Color.Transparent, CircleShape)
                        .clickable(onClick = onToggleTorch)
                ) {
                    Icon(Icons.Rounded.FlashlightOn, null, tint = if (torchOn) Color.Black else Color.White, modifier = Modifier.size(24.dp))
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(54.dp)
                        .liquidGlass(CircleShape)
                        .clickable {
                            try {
                                context.startActivity(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                })
                            } catch (_: Exception) {}
                        }
                ) {
                    Icon(Icons.Rounded.CameraAlt, null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
            }

            Text(
                stringResource(R.string.slide_to_unlock),
                fontFamily = SfProDisplay,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.65f),
                modifier = Modifier.clickable(onClick = onDismiss)
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .width(136.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.85f))
                    .clickable(onClick = onDismiss)
            )
        }
    }
}
