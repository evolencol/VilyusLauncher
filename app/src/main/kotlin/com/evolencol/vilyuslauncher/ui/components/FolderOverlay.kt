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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evolencol.vilyuslauncher.data.HomeItem
import com.evolencol.vilyuslauncher.data.IconStyle
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import com.evolencol.vilyuslauncher.ui.theme.liquidGlass

@Composable
fun FolderOverlay(
    folder: HomeItem.Folder,
    iconStyle: IconStyle,
    tintColor: Color,
    tintIntensity: Float,
    largeNoLabels: Boolean,
    badgeCounts: Map<String, Int>,
    labelLookup: (String) -> String,
    isEditMode: Boolean,
    onRename: (String) -> Unit,
    onLaunchApp: (HomeItem.AppIcon) -> Unit,
    onRemoveApp: (HomeItem.AppIcon) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(folder.id, folder.name) { mutableStateOf(folder.name) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (name.isNotBlank() && name != folder.name) onRename(name.trim())
                    onDismiss()
                }
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            BasicTextField(
                value = name,
                onValueChange = {
                    name = it
                    onRename(it)
                },
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = SfProDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 22.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(shape = RoundedCornerShape(36.dp), elevated = true, alphaMultiplier = 1.05f)
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    val rows = folder.apps.chunked(3)
                    rows.forEach { rowApps ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            rowApps.forEach { app ->
                                IosAppIcon(
                                    packageName = app.packageName,
                                    label = labelLookup(app.packageName),
                                    iconStyle = iconStyle,
                                    tintColor = tintColor,
                                    tintIntensity = tintIntensity,
                                    largeNoLabels = largeNoLabels,
                                    badgeCount = badgeCounts[app.packageName] ?: 0,
                                    isEditMode = isEditMode,
                                    onClick = {
                                        onLaunchApp(app)
                                        onDismiss()
                                    },
                                    onLongClick = {},
                                    onRemoveClick = if (isEditMode) ({ onRemoveApp(app) }) else null
                                )
                            }
                            repeat(3 - rowApps.size) {
                                Spacer(Modifier.size(58.dp))
                            }
                        }
                    }
                    if (folder.apps.isEmpty()) {
                        Text(
                            text = "Empty",
                            fontFamily = SfProDisplay,
                            color = Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.align(Alignment.CenterHorizontally).padding(24.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
