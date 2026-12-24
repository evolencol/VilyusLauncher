package com.evolencol.vilyuslauncher.util

import android.content.Context
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.os.Process

data class AppShortcutItem(
    val id: String,
    val label: String,
    val packageName: String,
    val info: ShortcutInfo
)

object AppShortcutHelper {
    fun getShortcutsForPackage(context: Context, packageName: String): List<AppShortcutItem> {
        return try {
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
                ?: return emptyList()
            if (!launcherApps.hasShortcutHostPermission()) return emptyList()
            val query = LauncherApps.ShortcutQuery().apply {
                setPackage(packageName)
                setQueryFlags(
                    LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
                )
            }
            val list = launcherApps.getShortcuts(query, Process.myUserHandle()) ?: emptyList()
            list.take(4).map { info ->
                AppShortcutItem(
                    id = info.id,
                    label = info.shortLabel?.toString()
                        ?: info.longLabel?.toString()
                        ?: info.id,
                    packageName = packageName,
                    info = info
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun launchShortcut(context: Context, item: AppShortcutItem) {
        try {
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
                ?: return
            launcherApps.startShortcut(
                item.packageName,
                item.id,
                null,
                null,
                Process.myUserHandle()
            )
        } catch (_: Exception) {
        }
    }
}
