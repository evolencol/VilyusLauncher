package com.evolencol.vilyuslauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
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
import com.evolencol.vilyuslauncher.data.HomePage
import com.evolencol.vilyuslauncher.ui.theme.IosColors
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import com.evolencol.vilyuslauncher.ui.theme.liquidGlass

@Composable
fun PageManagerSheet(
    pages: List<HomePage>,
    onTogglePageHidden: (String) -> Unit,
    onAddPage: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss)
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                .liquidGlass(RoundedCornerShape(32.dp), elevated = true, alphaMultiplier = 1.15f)
                .padding(20.dp)
        ) {
            Text(stringResource(R.string.edit_pages), fontFamily = SfProDisplay, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pages.chunked(3).forEachIndexed { rowIdx, rowPages ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        rowPages.forEachIndexed { colIdx, page ->
                            val number = rowIdx * 3 + colIdx + 1
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onTogglePageHidden(page.id) }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.55f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = if (page.isHidden) 0.06f else 0.20f))
                                        .border(
                                            1.5.dp,
                                            if (page.isHidden) Color.White.copy(alpha = 0.2f) else IosColors.Blue,
                                            RoundedCornerShape(16.dp)
                                        )
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("$number", fontFamily = SfProDisplay, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                                        Text("${page.items.size} items", fontFamily = SfProDisplay, fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Icon(
                                    if (page.isHidden) Icons.Rounded.RadioButtonUnchecked else Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (page.isHidden) Color.White.copy(alpha = 0.45f) else Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        repeat(3 - rowPages.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable(onClick = onAddPage)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.Add, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Text("Page", fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.White)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(IosColors.Blue)
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(stringResource(R.string.done), fontFamily = SfProDisplay, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                }
            }
        }
    }
}
