package com.evolencol.vilyuslauncher.ui.screens

import android.app.NotificationManager
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PermDeviceInformation
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import com.evolencol.vilyuslauncher.R
import com.evolencol.vilyuslauncher.data.AppLanguage
import com.evolencol.vilyuslauncher.data.AppearanceMode
import com.evolencol.vilyuslauncher.data.LauncherSettings
import com.evolencol.vilyuslauncher.services.VilyusAccessibilityService
import com.evolencol.vilyuslauncher.ui.theme.IosColors
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import com.evolencol.vilyuslauncher.ui.theme.liquidGlass

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    onUpdateSettings: (LauncherSettings) -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onRequestRuntimePermissions: () -> Unit,
    onToggleOverlayService: (Boolean) -> Unit,
    onImportIconPack: () -> Unit,
    onClearIconPack: () -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenLockScreen: () -> Unit,
    onOpenPageManager: () -> Unit,
    onResetLayout: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isDefaultHome = isDefaultLauncher(context)
    val hasNotifAccess = NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
    val hasOverlay = Settings.canDrawOverlays(context)
    val hasWriteSettings = Settings.System.canWrite(context)
    val hasDnd = (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).isNotificationPolicyAccessGranted
    val hasA11y by VilyusAccessibilityService.isConnected.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0D))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Large iOS Settings Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.settings),
                fontFamily = SfProDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                color = Color.White
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .liquidGlass(CircleShape)
                    .clickable(onClick = onDismiss)
            ) {
                Icon(Icons.Rounded.Close, null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Section 1: Appearance & Liquid Glass
            SettingsSection(stringResource(R.string.settings_appearance)) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.liquid_glass), fontFamily = SfProDisplay, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = Color.White)
                        Text("${(settings.liquidGlassLevel * 100).toInt()}%", fontFamily = SfProDisplay, fontSize = 13.sp, color = Color.White.copy(alpha = 0.65f))
                    }
                    Slider(
                        value = settings.liquidGlassLevel,
                        onValueChange = { onUpdateSettings(settings.copy(liquidGlassLevel = it)) },
                        colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = IosColors.Blue)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.ultraclear), fontFamily = SfProDisplay, fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
                        Text(stringResource(R.string.tinted), fontFamily = SfProDisplay, fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
                    }
                }
                SettingsDivider()
                SettingsRowAction(Icons.Rounded.Palette, IosColors.Purple, stringResource(R.string.customize)) {
                    onDismiss()
                    onOpenCustomize()
                }
                SettingsDivider()
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SettingsIconBadge(Icons.Rounded.DarkMode, IosColors.Indigo)
                        Spacer(Modifier.width(12.dp))
                        Text("Theme", fontFamily = SfProDisplay, fontSize = 15.sp, color = Color.White)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            AppearanceMode.AUTOMATIC to "Auto",
                            AppearanceMode.LIGHT to "Light",
                            AppearanceMode.DARK to "Dark"
                        ).forEach { (mode, lbl) ->
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (settings.appearanceMode == mode) IosColors.Blue else Color.White.copy(alpha = 0.12f))
                                    .clickable { onUpdateSettings(settings.copy(appearanceMode = mode)) }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(lbl, fontFamily = SfProDisplay, fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Section 2: Home Screen & App Library
            SettingsSection(stringResource(R.string.settings_home_screen)) {
                SettingsToggleRow(Icons.Rounded.Notifications, IosColors.Red, stringResource(R.string.show_badges), settings.showBadges) {
                    onUpdateSettings(settings.copy(showBadges = it))
                }
                SettingsDivider()
                SettingsToggleRow(Icons.Rounded.AutoAwesome, IosColors.Cyan, stringResource(R.string.show_search_pill), settings.showSearchPill) {
                    onUpdateSettings(settings.copy(showSearchPill = it))
                }
                SettingsDivider()
                SettingsToggleRow(Icons.Rounded.PermDeviceInformation, IosColors.Blue, stringResource(R.string.show_status_bar_ios), settings.showIosStatusBar) {
                    onUpdateSettings(settings.copy(showIosStatusBar = it))
                }
                SettingsDivider()
                SettingsRowAction(Icons.Rounded.Layers, IosColors.Orange, stringResource(R.string.pages_manager)) {
                    onDismiss()
                    onOpenPageManager()
                }
            }

            // Section 3: Icons & Figma Icon Pack Importer
            SettingsSection(stringResource(R.string.settings_icons)) {
                SettingsRowAction(
                    Icons.Rounded.UploadFile,
                    IosColors.Green,
                    stringResource(R.string.import_icon_pack),
                    subtitle = settings.importedIconPackName ?: "Export PNGs as .ZIP from Figma"
                ) { onImportIconPack() }
                if (settings.importedIconPackName != null) {
                    SettingsDivider()
                    SettingsRowAction(Icons.Rounded.DeleteSweep, IosColors.Red, stringResource(R.string.clear_icon_pack)) {
                        onClearIconPack()
                    }
                }
            }

            // Section 4: Dynamic Island, Control Center & Lock Screen
            SettingsSection(stringResource(R.string.dynamic_island)) {
                SettingsToggleRow(Icons.Rounded.AutoAwesome, Color(0xFF3A3A3C), stringResource(R.string.island_in_app), settings.showDynamicIslandInApp) {
                    onUpdateSettings(settings.copy(showDynamicIslandInApp = it))
                }
                SettingsDivider()
                SettingsToggleRow(Icons.Rounded.Layers, IosColors.Pink, stringResource(R.string.island_overlay), settings.enableDynamicIslandOverlay) { enabled ->
                    onUpdateSettings(settings.copy(enableDynamicIslandOverlay = enabled))
                    onToggleOverlayService(enabled)
                }
                SettingsDivider()
                SettingsRowAction(Icons.Rounded.Tune, IosColors.Blue, stringResource(R.string.open_control_center)) {
                    onDismiss()
                    onOpenControlCenter()
                }
                SettingsDivider()
                SettingsRowAction(Icons.Rounded.Lock, IosColors.Indigo, stringResource(R.string.preview_lock_screen)) {
                    onDismiss()
                    onOpenLockScreen()
                }
            }

            // Section 5: Language (Bilingual ES/EN)
            SettingsSection(stringResource(R.string.settings_language)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SettingsIconBadge(Icons.Rounded.Language, IosColors.Blue)
                        Spacer(Modifier.width(12.dp))
                        Text(stringResource(R.string.settings_language), fontFamily = SfProDisplay, fontSize = 15.sp, color = Color.White)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            AppLanguage.SYSTEM to "Auto",
                            AppLanguage.ES to "ES",
                            AppLanguage.EN to "EN"
                        ).forEach { (lang, lbl) ->
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (settings.language == lang) IosColors.Blue else Color.White.copy(alpha = 0.12f))
                                    .clickable { onUpdateSettings(settings.copy(language = lang)) }
                                    .padding(horizontal = 11.dp, vertical = 5.dp)
                            ) {
                                Text(lbl, fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Section 6: Permissions & Access Hub
            SettingsSection(stringResource(R.string.settings_permissions)) {
                PermissionRow(Icons.Rounded.Home, IosColors.Blue, stringResource(R.string.perm_default_home), isDefaultHome) {
                    onRequestDefaultLauncher()
                }
                SettingsDivider()
                PermissionRow(Icons.Rounded.VerifiedUser, IosColors.Green, stringResource(R.string.perm_runtime_group), false) {
                    onRequestRuntimePermissions()
                }
                SettingsDivider()
                PermissionRow(Icons.Rounded.Notifications, IosColors.Red, stringResource(R.string.perm_notifications), hasNotifAccess) {
                    safeStart(context, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                }
                SettingsDivider()
                PermissionRow(Icons.Rounded.Layers, IosColors.Orange, stringResource(R.string.perm_overlay), hasOverlay) {
                    safeStart(context, Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
                }
                SettingsDivider()
                PermissionRow(Icons.Rounded.Tune, IosColors.Yellow, stringResource(R.string.perm_write_settings), hasWriteSettings) {
                    safeStart(context, Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${context.packageName}")))
                }
                SettingsDivider()
                PermissionRow(Icons.Rounded.Accessibility, IosColors.Purple, stringResource(R.string.perm_accessibility), hasA11y) {
                    safeStart(context, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
                SettingsDivider()
                PermissionRow(Icons.Rounded.DarkMode, IosColors.Indigo, stringResource(R.string.perm_dnd), hasDnd) {
                    safeStart(context, Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                }
            }

            // Section 7: Reset & About
            SettingsSection(stringResource(R.string.settings_about)) {
                SettingsRowAction(Icons.Rounded.Restore, IosColors.Orange, stringResource(R.string.reset_layout)) {
                    onResetLayout()
                    onDismiss()
                }
                SettingsDivider()
                SettingsRowAction(
                    Icons.Rounded.Info,
                    IosColors.Gray,
                    "Vilyus Launcher v1.0.0",
                    subtitle = "iOS 27.3.1 Liquid Glass • Moto Edge 60 Fusion (1220×2712, 120Hz)"
                ) {}
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column {
        Text(
            text = title.uppercase(),
            fontFamily = SfProDisplay,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.55f),
            modifier = Modifier.padding(start = 16.dp, bottom = 6.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF1C1C1E))
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(color = Color.White.copy(alpha = 0.1f), thickness = 0.5.dp, modifier = Modifier.padding(start = 58.dp))
}

@Composable
private fun SettingsIconBadge(icon: ImageVector, bgColor: Color) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    color: Color,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            SettingsIconBadge(icon, color)
            Spacer(Modifier.width(12.dp))
            Text(title, fontFamily = SfProDisplay, fontSize = 15.sp, color = Color.White)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = IosColors.Green, checkedThumbColor = Color.White)
        )
    }
}

@Composable
private fun SettingsRowAction(
    icon: ImageVector,
    color: Color,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            SettingsIconBadge(icon, color)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontFamily = SfProDisplay, fontSize = 15.sp, color = Color.White)
                if (subtitle != null) {
                    Text(subtitle, fontFamily = SfProDisplay, fontSize = 12.sp, color = Color.White.copy(alpha = 0.55f))
                }
            }
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = Color.White.copy(alpha = 0.35f))
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    color: Color,
    title: String,
    granted: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            SettingsIconBadge(icon, color)
            Spacer(Modifier.width(12.dp))
            Text(title, fontFamily = SfProDisplay, fontSize = 14.sp, color = Color.White)
        }
        if (granted) {
            Icon(Icons.Rounded.CheckCircle, null, tint = IosColors.Green, modifier = Modifier.size(20.dp))
        } else {
            Text(stringResource(R.string.allow), fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = IosColors.Blue)
        }
    }
}

private fun isDefaultLauncher(context: Context): Boolean {
    return try {
        val rm = context.getSystemService(RoleManager::class.java)
        rm?.isRoleHeld(RoleManager.ROLE_HOME) == true
    } catch (_: Exception) {
        false
    }
}

private fun safeStart(context: Context, intent: Intent) {
    try {
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
    } catch (_: Exception) {
    }
}
