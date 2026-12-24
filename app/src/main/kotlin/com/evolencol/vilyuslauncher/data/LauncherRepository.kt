package com.evolencol.vilyuslauncher.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID
import java.util.zip.ZipInputStream

class LauncherRepository(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    private val stateFile = File(context.filesDir, "vilyus_launcher_state.json")
    val iconPackDir = File(context.filesDir, "imported_icon_pack").apply { mkdirs() }

    private val _state = MutableStateFlow(loadStateFromDisk())
    val state: StateFlow<LauncherStateData> = _state.asStateFlow()

    private val _installedApps = MutableStateFlow<List<AppLaunchEntry>>(emptyList())
    val installedApps: StateFlow<List<AppLaunchEntry>> = _installedApps.asStateFlow()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private val undoStack = ArrayDeque<LauncherStateData>()
    private val redoStack = ArrayDeque<LauncherStateData>()
    private val maxHistory = 25

    private val launchCountsPrefs = context.getSharedPreferences("vilyus_usage", Context.MODE_PRIVATE)

    private fun loadStateFromDisk(): LauncherStateData {
        return try {
            if (stateFile.exists()) {
                json.decodeFromString<LauncherStateData>(stateFile.readText())
            } else {
                LauncherStateData()
            }
        } catch (_: Exception) {
            LauncherStateData()
        }
    }

    private fun persistState(data: LauncherStateData) {
        try {
            val tmp = File(context.filesDir, "vilyus_launcher_state.json.tmp")
            tmp.writeText(json.encodeToString(data))
            tmp.renameTo(stateFile)
        } catch (_: Exception) {
        }
    }

    fun updateState(recordUndo: Boolean = false, transform: (LauncherStateData) -> LauncherStateData) {
        val current = _state.value
        val next = transform(current)
        if (next == current) return
        if (recordUndo) {
            undoStack.addLast(current)
            if (undoStack.size > maxHistory) undoStack.removeFirst()
            redoStack.clear()
            _canUndo.value = undoStack.isNotEmpty()
            _canRedo.value = false
        }
        _state.value = next
        persistState(next)
    }

    fun undo() {
        val prev = undoStack.removeLastOrNull() ?: return
        redoStack.addLast(_state.value)
        _state.value = prev
        persistState(prev)
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        undoStack.addLast(_state.value)
        _state.value = next
        persistState(next)
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    suspend fun loadInstalledApps(forceRebuildDefaultLayout: Boolean = false) = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(intent, 0)
        val selfPkg = context.packageName

        val apps = resolveInfos
            .filter { it.activityInfo.packageName != selfPkg }
            .distinctBy { it.activityInfo.packageName }
            .map { ri ->
                val pkg = ri.activityInfo.packageName
                val cls = ri.activityInfo.name
                val label = ri.loadLabel(pm).toString()
                val installTime = try {
                    pm.getPackageInfo(pkg, 0).firstInstallTime
                } catch (_: Exception) {
                    0L
                }
                val cat = AppCategories.resolveCategory(pm, pkg, label)
                AppLaunchEntry(
                    packageName = pkg,
                    className = cls,
                    label = label,
                    category = cat,
                    installTime = installTime,
                    launchCount = launchCountsPrefs.getInt("cnt_$pkg", 0),
                    lastLaunchTime = launchCountsPrefs.getLong("ts_$pkg", 0L),
                    isBuiltIn = false
                )
            }
            .sortedBy { it.label.lowercase() }

        val builtIns = listOf(
            AppLaunchEntry(BuiltInShortcut.SETTINGS.packageKey, "", "Vilyus Settings", AppCategory.UTILITIES, isBuiltIn = true),
            AppLaunchEntry(BuiltInShortcut.CONTROL_CENTER.packageKey, "", "Control Center", AppCategory.UTILITIES, isBuiltIn = true),
            AppLaunchEntry(BuiltInShortcut.LOCK_SCREEN.packageKey, "", "Lock Screen", AppCategory.UTILITIES, isBuiltIn = true),
            AppLaunchEntry(BuiltInShortcut.APP_LIBRARY.packageKey, "", "App Library", AppCategory.UTILITIES, isBuiltIn = true)
        )

        val allApps = apps + builtIns
        _installedApps.value = allApps

        if (_state.value.pages.isEmpty() || forceRebuildDefaultLayout) {
            val defaultLayout = buildInitialIosLayout(apps, _state.value.settings)
            _state.value = defaultLayout
            persistState(defaultLayout)
        }
    }

    private fun buildInitialIosLayout(
        apps: List<AppLaunchEntry>,
        existingSettings: LauncherSettings
    ): LauncherStateData {
        // Pick classic iOS dock apps (Phone, Browser/Messages, Camera, Music/Settings)
        val dockCandidates = listOf(
            apps.find { it.packageName.contains("dialer") || it.packageName.contains("phone") || it.packageName.contains("telecom") },
            apps.find { it.packageName.contains("messaging") || it.packageName.contains("mms") || it.packageName.contains("whatsapp") },
            apps.find { it.packageName.contains("chrome") || it.packageName.contains("browser") || it.packageName.contains("safari") },
            apps.find { it.packageName.contains("camera") || it.packageName.contains("music") || it.packageName.contains("spotify") }
        ).filterNotNull().distinctBy { it.packageName }.toMutableList()

        // Fill remaining dock slots up to 4
        for (app in apps) {
            if (dockCandidates.size >= 4) break
            if (dockCandidates.none { it.packageName == app.packageName }) {
                dockCandidates.add(app)
            }
        }
        val dockSet = dockCandidates.map { it.packageName }.toSet()
        val dockItems = dockCandidates.take(4).map {
            HomeItem.AppIcon(
                id = "dock_${it.packageName}",
                packageName = it.packageName,
                className = it.className
            )
        }

        // First page: Authentic iOS 27 hero page with Weather + Clock/Calendar widgets + crisp apps + Vilyus Settings shortcut
        val remainingApps = apps.filter { it.packageName !in dockSet }
        val page1Items = mutableListOf<HomeItem>(
            HomeItem.Widget("w_p1_weather", WidgetType.WEATHER, WidgetSize.SMALL),
            HomeItem.Widget("w_p1_calendar", WidgetType.CALENDAR, WidgetSize.SMALL),
            HomeItem.AppIcon("bi_settings", BuiltInShortcut.SETTINGS.packageKey, isBuiltInShortcut = true),
            HomeItem.AppIcon("bi_cc", BuiltInShortcut.CONTROL_CENTER.packageKey, isBuiltInShortcut = true),
            HomeItem.AppIcon("bi_lock", BuiltInShortcut.LOCK_SCREEN.packageKey, isBuiltInShortcut = true)
        )
        // Add up to 13 more apps to page 1 (2 widgets take 8 cells, 16 cells left = 24 total in 4x6)
        remainingApps.take(13).forEach { app ->
            page1Items.add(HomeItem.AppIcon("app_${app.packageName}", app.packageName, app.className))
        }

        val pages = mutableListOf(HomePage(id = "page_1", items = page1Items))

        // Group remaining apps into pages of 20 (with a Smart Stack widget on page 2)
        val rest = remainingApps.drop(13)
        if (rest.isNotEmpty()) {
            val page2Items = mutableListOf<HomeItem>(
                HomeItem.Widget("w_p2_stack", WidgetType.SMART_STACK, WidgetSize.MEDIUM)
            )
            // Create a neat "Essentials" folder if there are enough apps
            val extras = rest.take(12).map {
                HomeItem.AppIcon("app_${it.packageName}", it.packageName, it.className)
            }
            page2Items.addAll(extras)
            pages.add(HomePage(id = "page_2", items = page2Items))

            var pageIdx = 3
            rest.drop(12).chunked(24).take(6).forEach { chunk ->
                val items = chunk.map {
                    HomeItem.AppIcon("app_${it.packageName}", it.packageName, it.className)
                }
                pages.add(HomePage(id = "page_$pageIdx", items = items))
                pageIdx++
            }
        }

        return LauncherStateData(
            pages = pages,
            dock = dockItems,
            settings = existingSettings
        )
    }

    fun recordAppLaunch(packageName: String) {
        if (packageName.startsWith("vilyus.builtin")) return
        val newCount = launchCountsPrefs.getInt("cnt_$packageName", 0) + 1
        val now = System.currentTimeMillis()
        launchCountsPrefs.edit()
            .putInt("cnt_$packageName", newCount)
            .putLong("ts_$packageName", now)
            .apply()
        _installedApps.value = _installedApps.value.map {
            if (it.packageName == packageName) it.copy(launchCount = newCount, lastLaunchTime = now) else it
        }
    }

    fun launchApp(packageName: String, className: String = ""): Boolean {
        return try {
            val pm = context.packageManager
            val intent = if (className.isNotEmpty()) {
                Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    setClassName(packageName, className)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                }
            } else {
                pm.getLaunchIntentForPackage(packageName)?.apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                }
            }
            if (intent != null) {
                context.startActivity(intent)
                recordAppLaunch(packageName)
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    fun openAppInfo(packageName: String) {
        try {
            val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun uninstallApp(packageName: String) {
        try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.parse("package:$packageName")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun newId(prefix: String = "item"): String = "${prefix}_${UUID.randomUUID().toString().take(8)}"

    /**
     * Imports a user-supplied ZIP icon pack (e.g., exported from the user's Figma iOS 27 Icons link).
     * Files inside the zip named `<packageName>.png` or `<app_label>.png` automatically override app icons!
     */
    suspend fun importIconPackZip(uri: Uri): Int = withContext(Dispatchers.IO) {
        clearIconPack()
        var importedCount = 0
        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ZipInputStream(stream).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        if (!entry.isDirectory) {
                            val baseName = File(entry.name).name.lowercase()
                            if (baseName.endsWith(".png") || baseName.endsWith(".webp") || baseName.endsWith(".jpg")) {
                                val normalized = normalizeIconKey(baseName.substringBeforeLast("."))
                                val outFile = File(iconPackDir, "$normalized.png")
                                outFile.outputStream().use { out -> zip.copyTo(out) }
                                importedCount++
                            }
                        }
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            }
            if (importedCount > 0) {
                CustomIconRenderer.invalidatePackCache()
                updateState { it.copy(settings = it.settings.copy(importedIconPackName = "Custom Pack ($importedCount icons)")) }
            }
        } catch (_: Exception) {
        }
        importedCount
    }

    fun clearIconPack() {
        iconPackDir.listFiles()?.forEach { it.delete() }
        CustomIconRenderer.invalidatePackCache()
        updateState { it.copy(settings = it.settings.copy(importedIconPackName = null)) }
    }

    suspend fun resetLayout() {
        loadInstalledApps(forceRebuildDefaultLayout = true)
    }

    companion object {
        fun normalizeIconKey(raw: String): String =
            raw.lowercase()
                .replace(Regex("[^a-z0-9._-]"), "_")
                .trim('_')
    }
}
