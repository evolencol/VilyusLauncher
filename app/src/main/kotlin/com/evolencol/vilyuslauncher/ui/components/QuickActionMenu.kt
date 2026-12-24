package com.evolencol.vilyuslauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shortcut
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evolencol.vilyuslauncher.R
import com.evolencol.vilyuslauncher.data.HomeItem
import com.evolencol.vilyuslauncher.ui.theme.IosColors
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import com.evolencol.vilyuslauncher.ui.theme.liquidGlass
import com.evolencol.vilyuslauncher.util.AppShortcutHelper

@Composable
fun QuickActionMenu(
    target: HomeItem.AppIcon,
    appLabel: String,
    isLocked: Boolean,
    onEditHome: () -> Unit,
    onRemoveFromHome: () -> Unit,
    onMoveToNewFolder: () -> Unit,
    onHideApp: () -> Unit,
    onToggleLock: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val shortcuts = remember(target.packageName) {
        if (target.isBuiltInShortcut) emptyList()
        else AppShortcutHelper.getShortcutsForPackage(context, target.packageName)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.48f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        Column(
            modifier = Modifier
                .width(268.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            // Title header
            Text(
                text = appLabel,
                fontFamily = SfProDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
            )

            // Glass Action Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(shape = RoundedCornerShape(22.dp), elevated = true, alphaMultiplier = 1.1f)
            ) {
                if (shortcuts.isNotEmpty()) {
                    shortcuts.forEach { sc ->
                        QuickActionRow(sc.label, Icons.Rounded.Shortcut, Color.White) {
                            AppShortcutHelper.launchShortcut(context, sc)
                            onDismiss()
                        }
                        MenuDivider()
                    }
                }

                QuickActionRow(stringResource(R.string.edit_home_screen), Icons.Rounded.Edit, Color.White) {
                    onEditHome()
                    onDismiss()
                }
                MenuDivider()
                QuickActionRow(stringResource(R.string.create_folder), Icons.Rounded.CreateNewFolder, Color.White) {
                    onMoveToNewFolder()
                    onDismiss()
                }
                if (!target.isBuiltInShortcut) {
                    MenuDivider()
                    QuickActionRow(
                        if (isLocked) stringResource(R.string.unlock_app) else stringResource(R.string.lock_app),
                        Icons.Rounded.Fingerprint,
                        IosColors.Blue
                    ) {
                        onToggleLock()
                        onDismiss()
                    }
                    MenuDivider()
                    QuickActionRow(stringResource(R.string.hide_app), Icons.Rounded.VisibilityOff, Color.White) {
                        onHideApp()
                        onDismiss()
                    }
                    MenuDivider()
                    QuickActionRow(stringResource(R.string.share), Icons.Rounded.Share, Color.White) {
                        onShare()
                        onDismiss()
                    }
                    MenuDivider()
                    QuickActionRow(stringResource(R.string.app_info), Icons.Rounded.Info, Color.White) {
                        onAppInfo()
                        onDismiss()
                    }
                }
                MenuDivider()
                QuickActionRow(stringResource(R.string.remove_from_home), Icons.Rounded.RemoveCircleOutline, IosColors.Orange) {
                    onRemoveFromHome()
                    onDismiss()
                }
                if (!target.isBuiltInShortcut) {
                    MenuDivider()
                    QuickActionRow(stringResource(R.string.uninstall), Icons.Rounded.Delete, IosColors.Red) {
                        onUninstall()
                        onDismiss()
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionRow(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp)
    ) {
        Text(
            text = label,
            fontFamily = SfProDisplay,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = tint
        )
        Icon(icon, null, tint = tint, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(color = Color.White.copy(alpha = 0.14f), thickness = 0.5.dp)
}
