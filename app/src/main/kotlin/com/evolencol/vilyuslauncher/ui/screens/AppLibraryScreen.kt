package com.evolencol.vilyuslauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evolencol.vilyuslauncher.R
import com.evolencol.vilyuslauncher.data.AppCategory
import com.evolencol.vilyuslauncher.data.AppLaunchEntry
import com.evolencol.vilyuslauncher.data.LauncherSettings
import com.evolencol.vilyuslauncher.ui.components.IosAppIcon
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import com.evolencol.vilyuslauncher.ui.theme.liquidGlass

@Composable
fun AppLibraryScreen(
    allApps: List<AppLaunchEntry>,
    settings: LauncherSettings,
    tintColor: Color,
    badgeCounts: Map<String, Int>,
    onLaunchApp: (AppLaunchEntry) -> Unit,
    onUnlockHidden: ((() -> Unit) -> Unit),
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var expandedCategory by remember { mutableStateOf<Pair<AppCategory, List<AppLaunchEntry>>?>(null) }
    var hiddenUnlocked by remember { mutableStateOf(false) }

    val visibleApps = remember(allApps, settings.hiddenPackages) {
        allApps.filter { !it.isBuiltIn && it.packageName !in settings.hiddenPackages }
    }
    val hiddenApps = remember(allApps, settings.hiddenPackages) {
        allApps.filter { it.packageName in settings.hiddenPackages }
    }

    val groupedCategories = remember(visibleApps) {
        val map = linkedMapOf<AppCategory, List<AppLaunchEntry>>()
        val suggestions = visibleApps.sortedByDescending { it.launchCount * 10L + (it.lastLaunchTime / 1_000_000L) }.take(8)
        if (suggestions.isNotEmpty()) map[AppCategory.SUGGESTIONS] = suggestions

        val recent = visibleApps.sortedByDescending { it.installTime }.take(8)
        if (recent.isNotEmpty()) map[AppCategory.RECENTLY_ADDED] = recent

        val order = listOf(
            AppCategory.SOCIAL, AppCategory.ENTERTAINMENT, AppCategory.PRODUCTIVITY,
            AppCategory.UTILITIES, AppCategory.CREATIVITY, AppCategory.SHOPPING,
            AppCategory.TRAVEL, AppCategory.HEALTH, AppCategory.GAMES, AppCategory.OTHER
        )
        for (cat in order) {
            val apps = visibleApps.filter { it.category == cat }
            if (apps.isNotEmpty()) map[cat] = apps
        }
        map
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            // Search Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(RoundedCornerShape(18.dp), alphaMultiplier = 0.88f)
                    .padding(horizontal = 14.dp, vertical = 11.dp)
            ) {
                Icon(Icons.Rounded.Search, null, tint = Color.White.copy(alpha = 0.72f), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(stringResource(R.string.app_library), fontFamily = SfProDisplay, fontSize = 15.sp, color = Color.White.copy(alpha = 0.65f))
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(fontFamily = SfProDisplay, fontSize = 15.sp, color = Color.White),
                        cursorBrush = SolidColor(Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            if (searchQuery.isNotBlank()) {
                val filtered = visibleApps.filter { it.label.contains(searchQuery, ignoreCase = true) }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filtered, key = { it.packageName }) { app ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onLaunchApp(app) }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            IosAppIcon(
                                packageName = app.packageName,
                                label = app.label,
                                iconStyle = settings.iconStyle,
                                tintColor = tintColor,
                                tintIntensity = settings.tintIntensity,
                                largeNoLabels = true,
                                showLabel = false,
                                iconSize = 46.dp,
                                badgeCount = if (settings.showBadges) badgeCounts[app.packageName] ?: 0 else 0,
                                onClick = { onLaunchApp(app) },
                                onLongClick = {}
                            )
                            Spacer(Modifier.width(14.dp))
                            Text(app.label, fontFamily = SfProDisplay, fontWeight = FontWeight.Medium, fontSize = 16.sp, color = Color.White)
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    val entries = groupedCategories.entries.toList()
                    entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            pair.forEach { (cat, apps) ->
                                CategoryFolderCard(
                                    title = categoryTitle(cat),
                                    apps = apps,
                                    settings = settings,
                                    tintColor = tintColor,
                                    badgeCounts = badgeCounts,
                                    onLaunchApp = onLaunchApp,
                                    onExpand = { expandedCategory = cat to apps },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }

                    // Biometric-Locked Hidden Apps Folder (iOS 27!)
                    if (hiddenApps.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(RoundedCornerShape(24.dp))
                                .clickable {
                                    if (hiddenUnlocked) {
                                        expandedCategory = AppCategory.HIDDEN to hiddenApps
                                    } else {
                                        onUnlockHidden {
                                            hiddenUnlocked = true
                                            expandedCategory = AppCategory.HIDDEN to hiddenApps
                                        }
                                    }
                                }
                                .padding(horizontal = 18.dp, vertical = 14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Lock, null, tint = Color.White, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(stringResource(R.string.cat_hidden), fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color.White)
                                    Text(stringResource(R.string.hidden_locked_hint), fontFamily = SfProDisplay, fontSize = 12.sp, color = Color.White.copy(alpha = 0.65f))
                                }
                            }
                            Text("${hiddenApps.size}", fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.72f))
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }

        // Expanded Category Modal
        expandedCategory?.let { (cat, apps) ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { expandedCategory = null }
                    )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                ) {
                    Text(
                        text = categoryTitle(cat),
                        fontFamily = SfProDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(RoundedCornerShape(34.dp), elevated = true, alphaMultiplier = 1.05f)
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            apps.chunked(4).forEach { row ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    row.forEach { app ->
                                        IosAppIcon(
                                            packageName = app.packageName,
                                            label = app.label,
                                            iconStyle = settings.iconStyle,
                                            tintColor = tintColor,
                                            tintIntensity = settings.tintIntensity,
                                            largeNoLabels = settings.largeIconsNoLabels,
                                            badgeCount = if (settings.showBadges) badgeCounts[app.packageName] ?: 0 else 0,
                                            iconSize = 54.dp,
                                            onClick = {
                                                expandedCategory = null
                                                onLaunchApp(app)
                                            },
                                            onLongClick = {},
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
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
private fun CategoryFolderCard(
    title: String,
    apps: List<AppLaunchEntry>,
    settings: LauncherSettings,
    tintColor: Color,
    badgeCounts: Map<String, Int>,
    onLaunchApp: (AppLaunchEntry) -> Unit,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .liquidGlass(RoundedCornerShape(28.dp), elevated = true)
                .clickable(onClick = onExpand)
                .padding(14.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    apps.getOrNull(0)?.let { app ->
                        IosAppIcon(
                            packageName = app.packageName,
                            label = app.label,
                            iconStyle = settings.iconStyle,
                            tintColor = tintColor,
                            tintIntensity = settings.tintIntensity,
                            largeNoLabels = true,
                            showLabel = false,
                            iconSize = 54.dp,
                            badgeCount = if (settings.showBadges) badgeCounts[app.packageName] ?: 0 else 0,
                            onClick = { onLaunchApp(app) },
                            onLongClick = {}
                        )
                    }
                    apps.getOrNull(1)?.let { app ->
                        IosAppIcon(
                            packageName = app.packageName,
                            label = app.label,
                            iconStyle = settings.iconStyle,
                            tintColor = tintColor,
                            tintIntensity = settings.tintIntensity,
                            largeNoLabels = true,
                            showLabel = false,
                            iconSize = 54.dp,
                            badgeCount = if (settings.showBadges) badgeCounts[app.packageName] ?: 0 else 0,
                            onClick = { onLaunchApp(app) },
                            onLongClick = {}
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    apps.getOrNull(2)?.let { app ->
                        IosAppIcon(
                            packageName = app.packageName,
                            label = app.label,
                            iconStyle = settings.iconStyle,
                            tintColor = tintColor,
                            tintIntensity = settings.tintIntensity,
                            largeNoLabels = true,
                            showLabel = false,
                            iconSize = 54.dp,
                            badgeCount = if (settings.showBadges) badgeCounts[app.packageName] ?: 0 else 0,
                            onClick = { onLaunchApp(app) },
                            onLongClick = {}
                        )
                    }
                    // 4th quadrant: 2x2 mini cluster
                    if (apps.size > 3) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.size(54.dp).clickable(onClick = onExpand)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (i in 3..4) {
                                    apps.getOrNull(i)?.let { app ->
                                        IosAppIcon(
                                            packageName = app.packageName,
                                            label = app.label,
                                            iconStyle = settings.iconStyle,
                                            tintColor = tintColor,
                                            tintIntensity = settings.tintIntensity,
                                            largeNoLabels = true,
                                            showLabel = false,
                                            iconSize = 25.dp,
                                            onClick = onExpand,
                                            onLongClick = {}
                                        )
                                    } ?: Spacer(Modifier.size(25.dp))
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (i in 5..6) {
                                    apps.getOrNull(i)?.let { app ->
                                        IosAppIcon(
                                            packageName = app.packageName,
                                            label = app.label,
                                            iconStyle = settings.iconStyle,
                                            tintColor = tintColor,
                                            tintIntensity = settings.tintIntensity,
                                            largeNoLabels = true,
                                            showLabel = false,
                                            iconSize = 25.dp,
                                            onClick = onExpand,
                                            onLongClick = {}
                                        )
                                    } ?: Spacer(Modifier.size(25.dp))
                                }
                            }
                        }
                    } else {
                        Spacer(Modifier.size(54.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            fontFamily = SfProDisplay,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun categoryTitle(cat: AppCategory): String = when (cat) {
    AppCategory.SUGGESTIONS -> stringResource(R.string.cat_suggestions)
    AppCategory.RECENTLY_ADDED -> stringResource(R.string.cat_recently_added)
    AppCategory.SOCIAL -> stringResource(R.string.cat_social)
    AppCategory.ENTERTAINMENT -> stringResource(R.string.cat_entertainment)
    AppCategory.PRODUCTIVITY -> stringResource(R.string.cat_productivity)
    AppCategory.UTILITIES -> stringResource(R.string.cat_utilities)
    AppCategory.CREATIVITY -> stringResource(R.string.cat_creativity)
    AppCategory.GAMES -> stringResource(R.string.cat_games)
    AppCategory.SHOPPING -> stringResource(R.string.cat_shopping)
    AppCategory.HEALTH -> stringResource(R.string.cat_health)
    AppCategory.TRAVEL -> stringResource(R.string.cat_travel)
    AppCategory.OTHER -> stringResource(R.string.cat_other)
    AppCategory.HIDDEN -> stringResource(R.string.cat_hidden)
}
