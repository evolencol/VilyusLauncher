package com.evolencol.vilyuslauncher.ui.screens

import android.appwidget.AppWidgetHost
import android.content.Intent
import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.evolencol.vilyuslauncher.R
import com.evolencol.vilyuslauncher.VilyusApp
import com.evolencol.vilyuslauncher.data.AppearanceMode
import com.evolencol.vilyuslauncher.data.BuiltInShortcut
import com.evolencol.vilyuslauncher.data.HomeItem
import com.evolencol.vilyuslauncher.data.HomePage
import com.evolencol.vilyuslauncher.data.LauncherSettings
import com.evolencol.vilyuslauncher.data.WidgetSize
import com.evolencol.vilyuslauncher.data.WidgetType
import com.evolencol.vilyuslauncher.services.VilyusNotificationListener
import com.evolencol.vilyuslauncher.ui.components.FolderOverlay
import com.evolencol.vilyuslauncher.ui.components.IosTopBarWithDynamicIsland
import com.evolencol.vilyuslauncher.ui.components.QuickActionMenu
import com.evolencol.vilyuslauncher.ui.components.WallpaperBackground
import com.evolencol.vilyuslauncher.ui.theme.LiquidGlassConfig
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import com.evolencol.vilyuslauncher.ui.theme.VilyusLauncherTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherRoot(
    app: VilyusApp,
    appWidgetHost: AppWidgetHost,
    pendingAndroidWidgetId: Int?,
    onConsumePendingWidgetId: () -> Unit,
    onPickAndroidWidget: () -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onImportIconPack: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onRequestRuntimePermissions: () -> Unit,
    onToggleOverlayService: (Boolean) -> Unit,
    onAuthenticateBiometric: (title: String, onSuccess: () -> Unit) -> Unit,
    homeResetTrigger: Int
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val state by app.launcherRepo.state.collectAsState()
    val allApps by app.launcherRepo.installedApps.collectAsState()
    val canUndo by app.launcherRepo.canUndo.collectAsState()
    val canRedo by app.launcherRepo.canRedo.collectAsState()

    val badgeCounts by VilyusNotificationListener.badgeCounts.collectAsState()
    val notifications by VilyusNotificationListener.notifications.collectAsState()
    val latestBanner by VilyusNotificationListener.latestBanner.collectAsState()

    val batteryLevel by app.systemState.batteryLevel.collectAsState()
    val isCharging by app.systemState.isCharging.collectAsState()
    val wifiEnabled by app.systemState.wifiEnabled.collectAsState()
    val btEnabled by app.systemState.bluetoothEnabled.collectAsState()
    val airplaneMode by app.systemState.airplaneMode.collectAsState()
    val rotationLocked by app.systemState.rotationLocked.collectAsState()
    val dndEnabled by app.systemState.dndEnabled.collectAsState()
    val torchOn by app.systemState.torchOn.collectAsState()
    val brightness by app.systemState.brightness.collectAsState()
    val volume by app.systemState.volume.collectAsState()
    val weather by app.systemState.weather.collectAsState()
    val calendarEvents by app.systemState.calendarEvents.collectAsState()
    val recentPhotos by app.systemState.recentPhotos.collectAsState()
    val mediaState by app.systemState.mediaState.collectAsState()

    val settings = state.settings
    val isDark = when (settings.appearanceMode) {
        AppearanceMode.DARK -> true
        AppearanceMode.LIGHT -> false
        AppearanceMode.AUTOMATIC -> true
    }
    val tintColor = remember(settings.tintHue, settings.tintSaturation) {
        Color.hsv(settings.tintHue.coerceIn(0f, 360f), settings.tintSaturation.coerceIn(0f, 1f), 0.95f)
    }
    val glassConfig = remember(settings.liquidGlassLevel, isDark, tintColor, settings.iconStyle) {
        LiquidGlassConfig(
            clarityToTint = settings.liquidGlassLevel,
            isDark = isDark,
            tintColor = tintColor,
            tintEnabled = settings.iconStyle == com.evolencol.vilyuslauncher.data.IconStyle.TINTED
        )
    }

    var isEditMode by remember { mutableStateOf(false) }
    var showSpotlight by remember { mutableStateOf(false) }
    var showControlCenter by remember { mutableStateOf(false) }
    var showLockScreen by remember { mutableStateOf(false) }
    var showCustomize by remember { mutableStateOf(false) }
    var showWidgetGallery by remember { mutableStateOf(false) }
    var showPageManager by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var openFolderId by remember { mutableStateOf<String?>(null) }
    var quickActionApp by remember { mutableStateOf<HomeItem.AppIcon?>(null) }

    val visiblePages = remember(state.pages) {
        val v = state.pages.filter { !it.isHidden }
        v.ifEmpty { listOf(HomePage("empty_home")) }
    }
    // Pager layout: [0 = Today View] | [1..visiblePages.size = Home Pages] | [last = App Library]
    val totalPagerCount = 1 + visiblePages.size + 1
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { totalPagerCount })

    // Home button resets back to Home Page 1 and closes overlays
    LaunchedEffect(homeResetTrigger) {
        if (homeResetTrigger > 0) {
            isEditMode = false
            showSpotlight = false
            showControlCenter = false
            showCustomize = false
            showWidgetGallery = false
            showPageManager = false
            showSettings = false
            openFolderId = null
            quickActionApp = null
            if (!showLockScreen && pagerState.currentPage != 1) {
                pagerState.animateScrollToPage(1)
            }
        }
    }

    // Add newly selected Android AppWidget to current home page
    LaunchedEffect(pendingAndroidWidgetId) {
        val wid = pendingAndroidWidgetId ?: return@LaunchedEffect
        val targetPageIdx = (pagerState.currentPage - 1).coerceIn(0, visiblePages.lastIndex)
        val targetPageId = visiblePages.getOrNull(targetPageIdx)?.id
        if (targetPageId != null) {
            app.launcherRepo.updateState(recordUndo = true) { data ->
                data.copy(
                    pages = data.pages.map { p ->
                        if (p.id == targetPageId) {
                            p.copy(
                                items = listOf(
                                    HomeItem.Widget(
                                        id = app.launcherRepo.newId("aw"),
                                        type = WidgetType.ANDROID_WIDGET,
                                        size = WidgetSize.MEDIUM,
                                        androidWidgetId = wid
                                    )
                                ) + p.items
                            )
                        } else p
                    }
                )
            }
        }
        onConsumePendingWidgetId()
    }

    // Auto-clear Dynamic Island banner after 3.5s
    LaunchedEffect(latestBanner) {
        if (latestBanner != null) {
            delay(3500)
            VilyusNotificationListener.clearBanner()
        }
    }

    val labelMap = remember(allApps) {
        allApps.associate { it.packageName to it.label }
    }
    val labelLookup: (String) -> String = { pkg -> labelMap[pkg] ?: pkg.substringAfterLast('.') }

    val launchItem: (HomeItem.AppIcon) -> Unit = { item ->
        when (item.packageName) {
            BuiltInShortcut.SETTINGS.packageKey -> showSettings = true
            BuiltInShortcut.CONTROL_CENTER.packageKey -> {
                app.systemState.refreshSystemToggles()
                showControlCenter = true
            }
            BuiltInShortcut.LOCK_SCREEN.packageKey -> showLockScreen = true
            BuiltInShortcut.APP_LIBRARY.packageKey -> scope.launch { pagerState.animateScrollToPage(totalPagerCount - 1) }
            BuiltInShortcut.SPOTLIGHT.packageKey -> showSpotlight = true
            else -> {
                if (item.packageName in settings.lockedPackages) {
                    onAuthenticateBiometric("Unlock ${labelLookup(item.packageName)}") {
                        app.launcherRepo.launchApp(item.packageName, item.className)
                    }
                } else {
                    app.launcherRepo.launchApp(item.packageName, item.className)
                }
            }
        }
    }

    BackHandler(
        enabled = isEditMode || showSpotlight || showControlCenter || showCustomize ||
            showWidgetGallery || showPageManager || showSettings || openFolderId != null ||
            quickActionApp != null || pagerState.currentPage != 1
    ) {
        when {
            quickActionApp != null -> quickActionApp = null
            openFolderId != null -> openFolderId = null
            showCustomize -> showCustomize = false
            showWidgetGallery -> showWidgetGallery = false
            showPageManager -> showPageManager = false
            showSettings -> showSettings = false
            showControlCenter -> showControlCenter = false
            showSpotlight -> showSpotlight = false
            isEditMode -> isEditMode = false
            pagerState.currentPage != 1 -> scope.launch { pagerState.animateScrollToPage(1) }
        }
    }

    VilyusLauncherTheme(darkTheme = isDark, liquidGlass = glassConfig) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Wallpaper Layer
            WallpaperBackground(
                wallpaperIndex = settings.wallpaperIndex,
                wallpaperDim = settings.wallpaperDim
            )

            // Main Launcher Layout (swipe down anywhere -> Spotlight, top-right -> Control Center)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        var totalDrag = 0f
                        var startX = 0f
                        detectVerticalDragGestures(
                            onDragStart = { offset ->
                                totalDrag = 0f
                                startX = offset.x
                            },
                            onDragEnd = {
                                if (totalDrag > 150f && !isEditMode) {
                                    if (startX > size.width * 0.68f) {
                                        app.systemState.refreshSystemToggles()
                                        showControlCenter = true
                                    } else {
                                        showSpotlight = true
                                    }
                                }
                            }
                        ) { _, dragAmount ->
                            totalDrag += dragAmount
                        }
                    }
            ) {
                // Status Bar + Dynamic Island (calibrated for Moto Edge 60 Fusion punch-hole)
                IosTopBarWithDynamicIsland(
                    showStatusBar = settings.showIosStatusBar,
                    showDynamicIsland = settings.showDynamicIslandInApp,
                    batteryLevel = batteryLevel,
                    isCharging = isCharging,
                    wifiEnabled = wifiEnabled,
                    mediaState = mediaState,
                    latestBanner = latestBanner,
                    onPlayPause = { app.systemState.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                    onPrev = { app.systemState.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) },
                    onNext = { app.systemState.sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) },
                    onOpenControlCenter = {
                        app.systemState.refreshSystemToggles()
                        showControlCenter = true
                    },
                    onBannerClick = {
                        latestBanner?.let { app.launcherRepo.launchApp(it.packageName) }
                        VilyusNotificationListener.clearBanner()
                    }
                )

                // Edit Mode Toolbar (iOS 27 Undo / Redo + Add Widget + Customize + Done)
                AnimatedVisibility(visible = isEditMode) {
                    EditModeTopToolbar(
                        canUndo = canUndo,
                        canRedo = canRedo,
                        onAddWidget = { showWidgetGallery = true },
                        onCustomize = { showCustomize = true },
                        onUndo = { app.launcherRepo.undo() },
                        onRedo = { app.launcherRepo.redo() },
                        onDone = { isEditMode = false }
                    )
                }

                // Horizontal Pager: Today View | Home Pages | App Library
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) { pageIdx ->
                    when (pageIdx) {
                        0 -> TodayViewScreen(
                            widgets = state.todayWidgets,
                            settings = settings,
                            weather = weather,
                            batteryLevel = batteryLevel,
                            isCharging = isCharging,
                            calendarEvents = calendarEvents,
                            mediaState = mediaState,
                            recentPhotos = recentPhotos,
                            appWidgetHost = appWidgetHost,
                            onSearchClick = { showSpotlight = true },
                            onAddWidgetClick = { showWidgetGallery = true },
                            onRemoveWidget = { w ->
                                app.launcherRepo.updateState(recordUndo = true) { data ->
                                    data.copy(todayWidgets = data.todayWidgets.filterNot { it.id == w.id })
                                }
                            },
                            onPlayPause = { app.systemState.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                            onPrevTrack = { app.systemState.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) },
                            onNextTrack = { app.systemState.sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) },
                            onNoteClick = { showNoteDialog = true }
                        )
                        totalPagerCount - 1 -> AppLibraryScreen(
                            allApps = allApps,
                            settings = settings,
                            tintColor = tintColor,
                            badgeCounts = badgeCounts,
                            onLaunchApp = { entry ->
                                if (entry.packageName in settings.lockedPackages) {
                                    onAuthenticateBiometric("Unlock ${entry.label}") {
                                        app.launcherRepo.launchApp(entry.packageName, entry.className)
                                    }
                                } else {
                                    app.launcherRepo.launchApp(entry.packageName, entry.className)
                                }
                            },
                            onUnlockHidden = { onUnlocked ->
                                onAuthenticateBiometric("Unlock Hidden Apps", onUnlocked)
                            }
                        )
                        else -> {
                            val homePage = visiblePages[pageIdx - 1]
                            HomePageContent(
                                page = homePage,
                                settings = settings,
                                tintColor = tintColor,
                                badgeCounts = badgeCounts,
                                labelLookup = labelLookup,
                                weather = weather,
                                batteryLevel = batteryLevel,
                                isCharging = isCharging,
                                calendarEvents = calendarEvents,
                                mediaState = mediaState,
                                recentPhotos = recentPhotos,
                                isEditMode = isEditMode,
                                appWidgetHost = appWidgetHost,
                                onEnterEditMode = { isEditMode = true },
                                onLaunchApp = launchItem,
                                onLongClickApp = { quickActionApp = it },
                                onOpenFolder = { openFolderId = it.id },
                                onRemoveItem = { removed ->
                                    app.launcherRepo.updateState(recordUndo = true) { data ->
                                        data.copy(
                                            pages = data.pages.map { p ->
                                                if (p.id == homePage.id) p.copy(items = p.items.filterNot { it.id == removed.id }) else p
                                            }
                                        )
                                    }
                                },
                                onReorderItem = { itemId, delta ->
                                    app.launcherRepo.updateState(recordUndo = true) { data ->
                                        data.copy(
                                            pages = data.pages.map { p ->
                                                if (p.id == homePage.id) {
                                                    val list = p.items.toMutableList()
                                                    val idx = list.indexOfFirst { it.id == itemId }
                                                    val target = (idx + delta).coerceIn(0, list.lastIndex)
                                                    if (idx >= 0 && target != idx) {
                                                        val moving = list.removeAt(idx)
                                                        list.add(target, moving)
                                                    }
                                                    p.copy(items = list)
                                                } else p
                                            }
                                        )
                                    }
                                },
                                onPlayPause = { app.systemState.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                                onPrevTrack = { app.systemState.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) },
                                onNextTrack = { app.systemState.sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) },
                                onNoteClick = { showNoteDialog = true }
                            )
                        }
                    }
                }

                // Bottom Search Pill & Dock (visible only on Home Pages)
                val onHomePages = pagerState.currentPage in 1..visiblePages.size
                if (onHomePages) {
                    SearchPillAndPageDots(
                        pageCount = visiblePages.size,
                        currentPageIndex = pagerState.currentPage - 1,
                        showSearchPill = settings.showSearchPill,
                        isEditMode = isEditMode,
                        onSearchClick = { showSpotlight = true },
                        onPageManagerClick = { showPageManager = true }
                    )
                    IosLiquidGlassDock(
                        dockApps = state.dock,
                        settings = settings,
                        tintColor = tintColor,
                        badgeCounts = badgeCounts,
                        labelLookup = labelLookup,
                        isEditMode = isEditMode,
                        onLaunchApp = launchItem,
                        onLongClickApp = { quickActionApp = it },
                        onRemoveApp = { rem ->
                            app.launcherRepo.updateState(recordUndo = true) { data ->
                                data.copy(dock = data.dock.filterNot { it.id == rem.id })
                            }
                        },
                        modifier = Modifier.navigationBarsPadding()
                    )
                } else {
                    Spacer(Modifier.navigationBarsPadding())
                }
            }

            // Open Folder Overlay
            openFolderId?.let { fId ->
                val folder = state.pages.flatMap { it.items }.filterIsInstance<HomeItem.Folder>().firstOrNull { it.id == fId }
                if (folder != null) {
                    FolderOverlay(
                        folder = folder,
                        iconStyle = settings.iconStyle,
                        tintColor = tintColor,
                        tintIntensity = settings.tintIntensity,
                        largeNoLabels = settings.largeIconsNoLabels,
                        badgeCounts = badgeCounts,
                        labelLookup = labelLookup,
                        isEditMode = isEditMode,
                        onRename = { newName ->
                            app.launcherRepo.updateState(recordUndo = true) { data ->
                                data.copy(
                                    pages = data.pages.map { p ->
                                        p.copy(items = p.items.map { if (it is HomeItem.Folder && it.id == fId) it.copy(name = newName) else it })
                                    }
                                )
                            }
                        },
                        onLaunchApp = launchItem,
                        onRemoveApp = { rem ->
                            app.launcherRepo.updateState(recordUndo = true) { data ->
                                data.copy(
                                    pages = data.pages.map { p ->
                                        p.copy(items = p.items.map {
                                            if (it is HomeItem.Folder && it.id == fId) it.copy(apps = it.apps.filterNot { a -> a.id == rem.id }) else it
                                        })
                                    }
                                )
                            }
                        },
                        onDismiss = { openFolderId = null }
                    )
                }
            }

            // Haptic Touch Quick Action Menu
            quickActionApp?.let { target ->
                QuickActionMenu(
                    target = target,
                    appLabel = labelLookup(target.packageName),
                    isLocked = target.packageName in settings.lockedPackages,
                    onEditHome = { isEditMode = true },
                    onRemoveFromHome = {
                        app.launcherRepo.updateState(recordUndo = true) { data ->
                            data.copy(
                                pages = data.pages.map { p -> p.copy(items = p.items.filterNot { it.id == target.id }) },
                                dock = data.dock.filterNot { it.id == target.id }
                            )
                        }
                    },
                    onMoveToNewFolder = {
                        val folderName = context.getString(R.string.folder_default_name)
                        app.launcherRepo.updateState(recordUndo = true) { data ->
                            data.copy(
                                pages = data.pages.map { p ->
                                    if (p.items.any { it.id == target.id }) {
                                        p.copy(items = p.items.map {
                                            if (it.id == target.id) HomeItem.Folder(app.launcherRepo.newId("fld"), folderName, listOf(target)) else it
                                        })
                                    } else p
                                }
                            )
                        }
                    },
                    onHideApp = {
                        app.launcherRepo.updateState(recordUndo = true) { data ->
                            data.copy(settings = data.settings.copy(hiddenPackages = data.settings.hiddenPackages + target.packageName))
                        }
                    },
                    onToggleLock = {
                        app.launcherRepo.updateState { data ->
                            val cur = data.settings.lockedPackages
                            val next = if (target.packageName in cur) cur - target.packageName else cur + target.packageName
                            data.copy(settings = data.settings.copy(lockedPackages = next))
                        }
                    },
                    onAppInfo = { app.launcherRepo.openAppInfo(target.packageName) },
                    onUninstall = { app.launcherRepo.uninstallApp(target.packageName) },
                    onShare = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "https://play.google.com/store/apps/details?id=${target.packageName}")
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        context.startActivity(Intent.createChooser(sendIntent, labelLookup(target.packageName)).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        })
                    },
                    onDismiss = { quickActionApp = null }
                )
            }

            // Customize Sheet
            AnimatedVisibility(visible = showCustomize, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
                CustomizeSheet(
                    settings = settings,
                    onUpdateSettings = { next -> app.launcherRepo.updateState { it.copy(settings = next) } },
                    onPickCustomWallpaper = onPickCustomWallpaper,
                    onDismiss = { showCustomize = false }
                )
            }

            // Widget Gallery Sheet
            AnimatedVisibility(visible = showWidgetGallery, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
                WidgetGallerySheet(
                    onAddWidget = { type, size ->
                        val pageIdx = (pagerState.currentPage - 1).coerceIn(0, visiblePages.lastIndex)
                        val targetPageId = visiblePages.getOrNull(pageIdx)?.id
                        val newWidget = HomeItem.Widget(app.launcherRepo.newId("w"), type, size)
                        app.launcherRepo.updateState(recordUndo = true) { data ->
                            if (pagerState.currentPage == 0) {
                                data.copy(todayWidgets = listOf(newWidget) + data.todayWidgets)
                            } else {
                                data.copy(
                                    pages = data.pages.map { p ->
                                        if (p.id == targetPageId) p.copy(items = listOf(newWidget) + p.items) else p
                                    }
                                )
                            }
                        }
                    },
                    onPickAndroidWidget = onPickAndroidWidget,
                    onDismiss = { showWidgetGallery = false }
                )
            }

            // Page Manager Sheet
            AnimatedVisibility(visible = showPageManager, enter = fadeIn(), exit = fadeOut()) {
                PageManagerSheet(
                    pages = state.pages,
                    onTogglePageHidden = { pid ->
                        app.launcherRepo.updateState(recordUndo = true) { data ->
                            data.copy(pages = data.pages.map { if (it.id == pid) it.copy(isHidden = !it.isHidden) else it })
                        }
                    },
                    onAddPage = {
                        app.launcherRepo.updateState(recordUndo = true) { data ->
                            data.copy(pages = data.pages + HomePage(id = app.launcherRepo.newId("page")))
                        }
                    },
                    onDismiss = { showPageManager = false }
                )
            }

            // Spotlight Search
            AnimatedVisibility(visible = showSpotlight, enter = fadeIn(), exit = fadeOut()) {
                SpotlightScreen(
                    allApps = allApps,
                    settings = settings,
                    tintColor = tintColor,
                    searchContacts = { app.systemState.searchContacts(it) },
                    onLaunchApp = { entry -> app.launcherRepo.launchApp(entry.packageName, entry.className) },
                    onAddRecentSearch = { q ->
                        app.launcherRepo.updateState { data ->
                            val next = (listOf(q) + data.settings.recentSearches).distinct().take(6)
                            data.copy(settings = data.settings.copy(recentSearches = next))
                        }
                    },
                    onDismiss = { showSpotlight = false }
                )
            }

            // Control Center
            AnimatedVisibility(visible = showControlCenter, enter = slideInVertically { -it } + fadeIn(), exit = slideOutVertically { -it } + fadeOut()) {
                ControlCenterScreen(
                    wifiEnabled = wifiEnabled,
                    bluetoothEnabled = btEnabled,
                    airplaneMode = airplaneMode,
                    rotationLocked = rotationLocked,
                    dndEnabled = dndEnabled,
                    torchOn = torchOn,
                    isDark = isDark,
                    batteryLevel = batteryLevel,
                    brightness = brightness,
                    volume = volume,
                    mediaState = mediaState,
                    onBrightnessChange = { app.systemState.setBrightness(it) },
                    onVolumeChange = { app.systemState.setVolume(it) },
                    onToggleTorch = { app.systemState.toggleTorch() },
                    onToggleRotation = { app.systemState.toggleRotationLock() },
                    onToggleDnd = { app.systemState.toggleDnd() },
                    onToggleDarkMode = {
                        val nextMode = if (isDark) AppearanceMode.LIGHT else AppearanceMode.DARK
                        app.launcherRepo.updateState { it.copy(settings = it.settings.copy(appearanceMode = nextMode)) }
                    },
                    onOpenSystemPanel = { action -> app.systemState.openSystemPanel(action) },
                    onPlayPause = { app.systemState.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                    onPrevTrack = { app.systemState.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) },
                    onNextTrack = { app.systemState.sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) },
                    onOpenLockScreenPreview = { showLockScreen = true },
                    onDismiss = { showControlCenter = false }
                )
            }

            // Settings Screen
            AnimatedVisibility(visible = showSettings, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
                SettingsScreen(
                    settings = settings,
                    onUpdateSettings = { next -> app.launcherRepo.updateState { it.copy(settings = next) } },
                    onRequestDefaultLauncher = onRequestDefaultLauncher,
                    onRequestRuntimePermissions = onRequestRuntimePermissions,
                    onToggleOverlayService = onToggleOverlayService,
                    onImportIconPack = onImportIconPack,
                    onClearIconPack = { app.launcherRepo.clearIconPack() },
                    onOpenCustomize = { showCustomize = true },
                    onOpenControlCenter = { showControlCenter = true },
                    onOpenLockScreen = { showLockScreen = true },
                    onOpenPageManager = { showPageManager = true },
                    onResetLayout = { scope.launch { app.launcherRepo.resetLayout() } },
                    onDismiss = { showSettings = false }
                )
            }

            // Lock Screen View
            AnimatedVisibility(visible = showLockScreen, enter = fadeIn(), exit = slideOutVertically { -it } + fadeOut()) {
                LockScreenView(
                    clockFontIndex = settings.lockScreenClockFontIndex,
                    clockColor = Color(settings.lockScreenClockColorHex),
                    showWeather = settings.lockScreenShowWeather,
                    weather = weather,
                    notifications = notifications,
                    torchOn = torchOn,
                    onToggleTorch = { app.systemState.toggleTorch() },
                    onDismiss = { showLockScreen = false }
                )
            }

            // First-launch Onboarding & Permissions Wizard
            if (!settings.onboardingCompleted) {
                OnboardingScreen(
                    onRequestRuntimePermissions = onRequestRuntimePermissions,
                    onRequestDefaultLauncher = onRequestDefaultLauncher,
                    onFinish = {
                        app.launcherRepo.updateState { it.copy(settings = it.settings.copy(onboardingCompleted = true)) }
                    }
                )
            }

            // Quick Note Editor Dialog
            if (showNoteDialog) {
                var draft by remember(settings.quickNoteText) { mutableStateOf(settings.quickNoteText) }
                AlertDialog(
                    onDismissRequest = { showNoteDialog = false },
                    title = { Text(stringResource(R.string.widget_notes), fontFamily = SfProDisplay) },
                    text = {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            modifier = Modifier.fillMaxWidth().height(120.dp),
                            placeholder = { Text(stringResource(R.string.quick_note_hint)) }
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            app.launcherRepo.updateState { it.copy(settings = it.settings.copy(quickNoteText = draft)) }
                            showNoteDialog = false
                        }) { Text(stringResource(R.string.save)) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showNoteDialog = false }) { Text(stringResource(R.string.cancel)) }
                    }
                )
            }
        }
    }
}
