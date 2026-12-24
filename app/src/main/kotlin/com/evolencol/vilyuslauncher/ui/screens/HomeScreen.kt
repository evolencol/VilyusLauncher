package com.evolencol.vilyuslauncher.ui.screens

import android.appwidget.AppWidgetHost
import android.net.Uri
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Redo
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evolencol.vilyuslauncher.R
import com.evolencol.vilyuslauncher.data.CalendarEventPreview
import com.evolencol.vilyuslauncher.data.HomeItem
import com.evolencol.vilyuslauncher.data.HomePage
import com.evolencol.vilyuslauncher.data.LauncherSettings
import com.evolencol.vilyuslauncher.data.MediaPlaybackState
import com.evolencol.vilyuslauncher.data.WeatherData
import com.evolencol.vilyuslauncher.data.WidgetSize
import com.evolencol.vilyuslauncher.ui.components.IosAppIcon
import com.evolencol.vilyuslauncher.ui.components.IosFolderPreviewIcon
import com.evolencol.vilyuslauncher.ui.components.IosWidgetCard
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import com.evolencol.vilyuslauncher.ui.theme.liquidGlass

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomePageContent(
    page: HomePage,
    settings: LauncherSettings,
    tintColor: Color,
    badgeCounts: Map<String, Int>,
    labelLookup: (String) -> String,
    weather: WeatherData,
    batteryLevel: Int,
    isCharging: Boolean,
    calendarEvents: List<CalendarEventPreview>,
    mediaState: MediaPlaybackState,
    recentPhotos: List<Uri>,
    isEditMode: Boolean,
    appWidgetHost: AppWidgetHost?,
    onEnterEditMode: () -> Unit,
    onLaunchApp: (HomeItem.AppIcon) -> Unit,
    onLongClickApp: (HomeItem.AppIcon) -> Unit,
    onOpenFolder: (HomeItem.Folder) -> Unit,
    onRemoveItem: (HomeItem) -> Unit,
    onReorderItem: (String, Int) -> Unit,
    onPlayPause: () -> Unit,
    onPrevTrack: () -> Unit,
    onNextTrack: () -> Unit,
    onNoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleItems = remember(page.items, settings.hiddenPackages) {
        page.items.filterNot { item ->
            item is HomeItem.AppIcon && item.packageName in settings.hiddenPackages
        }
    }

    // Build rows packing 4 columns cleanly (widgets occupy 2 or 4 cols)
    val rows = remember(visibleItems) { packGridRows(visibleItems, 4) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
                onLongClick = onEnterEditMode
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        rows.forEach { rowItems ->
            val hasWidget = rowItems.any { it is HomeItem.Widget }
            if (hasWidget && rowItems.size == 1 && (rowItems[0] as HomeItem.Widget).size != WidgetSize.SMALL) {
                val w = rowItems[0] as HomeItem.Widget
                val idx = page.items.indexOfFirst { it.id == w.id }
                Box(modifier = Modifier.fillMaxWidth()) {
                    IosWidgetCard(
                        widget = w,
                        weather = weather,
                        batteryLevel = batteryLevel,
                        isCharging = isCharging,
                        calendarEvents = calendarEvents,
                        mediaState = mediaState,
                        recentPhotos = recentPhotos,
                        quickNoteText = settings.quickNoteText,
                        isEditMode = isEditMode,
                        onPlayPause = onPlayPause,
                        onPrevTrack = onPrevTrack,
                        onNextTrack = onNextTrack,
                        onNoteClick = onNoteClick,
                        onRemoveClick = if (isEditMode) ({ onRemoveItem(w) }) else null,
                        onLongClick = onEnterEditMode,
                        appWidgetHost = appWidgetHost
                    )
                    if (isEditMode) {
                        EditOrderPills(
                            canMoveBack = idx > 0,
                            canMoveForward = idx < page.items.lastIndex,
                            onMoveBack = { onReorderItem(w.id, -1) },
                            onMoveForward = { onReorderItem(w.id, 1) },
                            modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    var colsUsed = 0
                    rowItems.forEach { item ->
                        val weight = item.spanX.coerceAtMost(4).toFloat()
                        colsUsed += item.spanX.coerceAtMost(4)
                        val idx = page.items.indexOfFirst { it.id == item.id }

                        Box(
                            contentAlignment = Alignment.TopCenter,
                            modifier = Modifier.weight(weight)
                        ) {
                            when (item) {
                                is HomeItem.AppIcon -> {
                                    IosAppIcon(
                                        packageName = item.packageName,
                                        label = item.customLabel ?: labelLookup(item.packageName),
                                        iconStyle = settings.iconStyle,
                                        tintColor = tintColor,
                                        tintIntensity = settings.tintIntensity,
                                        largeNoLabels = settings.largeIconsNoLabels,
                                        badgeCount = if (settings.showBadges) badgeCounts[item.packageName] ?: 0 else 0,
                                        isEditMode = isEditMode,
                                        jiggleSeed = idx,
                                        onClick = { if (!isEditMode) onLaunchApp(item) },
                                        onLongClick = {
                                            if (isEditMode) onReorderItem(item.id, 1) else onLongClickApp(item)
                                        },
                                        onRemoveClick = if (isEditMode) ({ onRemoveItem(item) }) else null
                                    )
                                }
                                is HomeItem.Folder -> {
                                    IosFolderPreviewIcon(
                                        folder = item,
                                        iconStyle = settings.iconStyle,
                                        tintColor = tintColor,
                                        tintIntensity = settings.tintIntensity,
                                        largeNoLabels = settings.largeIconsNoLabels,
                                        labelLookup = labelLookup,
                                        isEditMode = isEditMode,
                                        onClick = { onOpenFolder(item) },
                                        onLongClick = onEnterEditMode,
                                        onRemoveClick = if (isEditMode) ({ onRemoveItem(item) }) else null
                                    )
                                }
                                is HomeItem.Widget -> {
                                    IosWidgetCard(
                                        widget = item,
                                        weather = weather,
                                        batteryLevel = batteryLevel,
                                        isCharging = isCharging,
                                        calendarEvents = calendarEvents,
                                        mediaState = mediaState,
                                        recentPhotos = recentPhotos,
                                        quickNoteText = settings.quickNoteText,
                                        isEditMode = isEditMode,
                                        onPlayPause = onPlayPause,
                                        onPrevTrack = onPrevTrack,
                                        onNextTrack = onNextTrack,
                                        onNoteClick = onNoteClick,
                                        onRemoveClick = if (isEditMode) ({ onRemoveItem(item) }) else null,
                                        onLongClick = onEnterEditMode,
                                        appWidgetHost = appWidgetHost
                                    )
                                }
                            }

                            if (isEditMode && item !is HomeItem.Widget) {
                                EditOrderPills(
                                    canMoveBack = idx > 0,
                                    canMoveForward = idx < page.items.lastIndex,
                                    onMoveBack = { onReorderItem(item.id, -1) },
                                    onMoveForward = { onReorderItem(item.id, 1) },
                                    compact = true,
                                    modifier = Modifier.align(Alignment.BottomCenter).padding(top = 60.dp)
                                )
                            }
                        }
                    }
                    if (colsUsed < 4) {
                        Spacer(modifier = Modifier.weight((4 - colsUsed).toFloat()))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun EditOrderPills(
    canMoveBack: Boolean,
    canMoveForward: Boolean,
    onMoveBack: () -> Unit,
    onMoveForward: () -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.55f))
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Icon(
            Icons.Rounded.ArrowBack,
            contentDescription = "Move back",
            tint = Color.White.copy(alpha = if (canMoveBack) 1f else 0.3f),
            modifier = Modifier
                .size(if (compact) 14.dp else 18.dp)
                .clickable(enabled = canMoveBack, onClick = onMoveBack)
        )
        Icon(
            Icons.Rounded.ArrowForward,
            contentDescription = "Move forward",
            tint = Color.White.copy(alpha = if (canMoveForward) 1f else 0.3f),
            modifier = Modifier
                .size(if (compact) 14.dp else 18.dp)
                .clickable(enabled = canMoveForward, onClick = onMoveForward)
        )
    }
}

private fun packGridRows(items: List<HomeItem>, cols: Int): List<List<HomeItem>> {
    val result = mutableListOf<List<HomeItem>>()
    var currentRow = mutableListOf<HomeItem>()
    var used = 0
    for (item in items) {
        val span = item.spanX.coerceIn(1, cols)
        if (used + span > cols && currentRow.isNotEmpty()) {
            result.add(currentRow)
            currentRow = mutableListOf()
            used = 0
        }
        currentRow.add(item)
        used += span
        if (used >= cols) {
            result.add(currentRow)
            currentRow = mutableListOf()
            used = 0
        }
    }
    if (currentRow.isNotEmpty()) result.add(currentRow)
    return result
}

@Composable
fun EditModeTopToolbar(
    canUndo: Boolean,
    canRedo: Boolean,
    onAddWidget: () -> Unit,
    onCustomize: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .liquidGlass(CircleShape, alphaMultiplier = 0.95f)
                    .clickable(onClick = onAddWidget)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Icon(Icons.Rounded.Add, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.widgets), fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.White)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .liquidGlass(CircleShape, alphaMultiplier = 0.95f)
                    .clickable(onClick = onCustomize)
            ) {
                Icon(Icons.Rounded.Palette, null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }

        // iOS 27 Undo / Redo pill!
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .liquidGlass(CircleShape, alphaMultiplier = 0.9f)
                .padding(horizontal = 4.dp, vertical = 3.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(enabled = canUndo, onClick = onUndo)
            ) {
                Icon(
                    Icons.Rounded.Undo,
                    contentDescription = stringResource(R.string.undo),
                    tint = Color.White.copy(alpha = if (canUndo) 1f else 0.3f),
                    modifier = Modifier.size(17.dp)
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(enabled = canRedo, onClick = onRedo)
            ) {
                Icon(
                    Icons.Rounded.Redo,
                    contentDescription = stringResource(R.string.redo),
                    tint = Color.White.copy(alpha = if (canRedo) 1f else 0.3f),
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .liquidGlass(CircleShape, alphaMultiplier = 1.0f)
                .clickable(onClick = onDone)
                .padding(horizontal = 16.dp, vertical = 7.dp)
        ) {
            Text(stringResource(R.string.done), fontFamily = SfProDisplay, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
        }
    }
}

@Composable
fun SearchPillAndPageDots(
    pageCount: Int,
    currentPageIndex: Int,
    showSearchPill: Boolean,
    isEditMode: Boolean,
    onSearchClick: () -> Unit,
    onPageManagerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        if (isEditMode) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .liquidGlass(CircleShape, alphaMultiplier = 0.9f)
                    .clickable(onClick = onPageManagerClick)
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                repeat(pageCount.coerceAtLeast(1)) { idx ->
                    Box(
                        modifier = Modifier
                            .size(if (idx == currentPageIndex) 7.dp else 5.5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = if (idx == currentPageIndex) 1f else 0.4f))
                    )
                }
            }
        } else if (showSearchPill) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .liquidGlass(CircleShape, alphaMultiplier = 0.85f)
                    .clickable(onClick = onSearchClick)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Rounded.Search, null, tint = Color.White.copy(alpha = 0.92f), modifier = Modifier.size(13.dp))
                Text(
                    text = stringResource(R.string.search),
                    fontFamily = SfProDisplay,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(pageCount.coerceAtLeast(1)) { idx ->
                    Box(
                        modifier = Modifier
                            .size(if (idx == currentPageIndex) 7.dp else 5.5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = if (idx == currentPageIndex) 1f else 0.4f))
                    )
                }
            }
        }
    }
}

@Composable
fun IosLiquidGlassDock(
    dockApps: List<HomeItem.AppIcon>,
    settings: LauncherSettings,
    tintColor: Color,
    badgeCounts: Map<String, Int>,
    labelLookup: (String) -> String,
    isEditMode: Boolean,
    onLaunchApp: (HomeItem.AppIcon) -> Unit,
    onLongClickApp: (HomeItem.AppIcon) -> Unit,
    onRemoveApp: (HomeItem.AppIcon) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .liquidGlass(shape = RoundedCornerShape(34.dp), elevated = true, alphaMultiplier = 0.95f)
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            dockApps.take(4).forEachIndexed { idx, item ->
                IosAppIcon(
                    packageName = item.packageName,
                    label = item.customLabel ?: labelLookup(item.packageName),
                    iconStyle = settings.iconStyle,
                    tintColor = tintColor,
                    tintIntensity = settings.tintIntensity,
                    largeNoLabels = true,
                    showLabel = false,
                    iconSize = 60.dp,
                    badgeCount = if (settings.showBadges) badgeCounts[item.packageName] ?: 0 else 0,
                    isEditMode = isEditMode,
                    jiggleSeed = idx + 10,
                    onClick = { if (!isEditMode) onLaunchApp(item) },
                    onLongClick = { onLongClickApp(item) },
                    onRemoveClick = if (isEditMode) ({ onRemoveApp(item) }) else null
                )
            }
        }
    }
}
