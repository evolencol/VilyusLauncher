package com.evolencol.vilyuslauncher.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evolencol.vilyuslauncher.R
import com.evolencol.vilyuslauncher.data.AppLaunchEntry
import com.evolencol.vilyuslauncher.data.ContactResult
import com.evolencol.vilyuslauncher.data.LauncherSettings
import com.evolencol.vilyuslauncher.ui.components.IosAppIcon
import com.evolencol.vilyuslauncher.ui.theme.IosColors
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import com.evolencol.vilyuslauncher.ui.theme.liquidGlass
import com.evolencol.vilyuslauncher.util.MathEvaluator

@Composable
fun SpotlightScreen(
    allApps: List<AppLaunchEntry>,
    settings: LauncherSettings,
    tintColor: Color,
    searchContacts: suspend (String) -> List<ContactResult>,
    onLaunchApp: (AppLaunchEntry) -> Unit,
    onAddRecentSearch: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var contacts by remember { mutableStateOf<List<ContactResult>>(emptyList()) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        try { focusRequester.requestFocus() } catch (_: Exception) {}
    }

    LaunchedEffect(query) {
        contacts = if (query.length >= 2) searchContacts(query) else emptyList()
    }

    val visibleApps = remember(allApps, settings.hiddenPackages) {
        allApps.filter { it.packageName !in settings.hiddenPackages }
    }
    val matchingApps = remember(query, visibleApps) {
        if (query.isBlank()) visibleApps.sortedByDescending { it.launchCount }.take(8)
        else visibleApps.filter { it.label.contains(query, ignoreCase = true) || it.packageName.contains(query, ignoreCase = true) }.take(8)
    }
    val mathResult = remember(query) { MathEvaluator.evaluate(query) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .statusBarsPadding()
            .imePadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        // Spotlight Input Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .liquidGlass(RoundedCornerShape(18.dp), elevated = true, alphaMultiplier = 1.0f)
                    .padding(horizontal = 14.dp, vertical = 11.dp)
            ) {
                Icon(Icons.Rounded.Search, null, tint = Color.White.copy(alpha = 0.78f), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            stringResource(R.string.spotlight_placeholder),
                            fontFamily = SfProDisplay,
                            fontSize = 15.sp,
                            color = Color.White.copy(alpha = 0.58f),
                            maxLines = 1
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(fontFamily = SfProDisplay, fontSize = 16.sp, color = Color.White),
                        cursorBrush = SolidColor(IosColors.Blue),
                        modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
                    )
                }
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }, modifier = Modifier.size(22.dp)) {
                        Icon(Icons.Rounded.Close, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                    }
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.cancel),
                fontFamily = SfProDisplay,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = Color.White,
                modifier = Modifier.clickable(onClick = onDismiss).padding(vertical = 8.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Instant Calculator Answer
            if (mathResult != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(RoundedCornerShape(22.dp), accentTint = IosColors.Orange.copy(alpha = 0.4f))
                        .padding(16.dp)
                ) {
                    Icon(Icons.Rounded.Calculate, null, tint = IosColors.Orange, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(stringResource(R.string.calculator), fontFamily = SfProDisplay, fontSize = 12.sp, color = Color.White.copy(alpha = 0.65f))
                        Text("= $mathResult", fontFamily = SfProDisplay, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Color.White)
                    }
                }
            }

            // Top Hits / Siri Suggestions grid
            Text(
                text = if (query.isBlank()) stringResource(R.string.siri_suggestions) else stringResource(R.string.top_hits),
                fontFamily = SfProDisplay,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                matchingApps.chunked(4).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        row.forEach { app ->
                            IosAppIcon(
                                packageName = app.packageName,
                                label = app.label,
                                iconStyle = settings.iconStyle,
                                tintColor = tintColor,
                                tintIntensity = settings.tintIntensity,
                                largeNoLabels = false,
                                iconSize = 54.dp,
                                onClick = {
                                    if (query.isNotBlank()) onAddRecentSearch(query)
                                    onLaunchApp(app)
                                    onDismiss()
                                },
                                onLongClick = {},
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }

            // Contacts
            if (contacts.isNotEmpty()) {
                Text(
                    stringResource(R.string.contacts),
                    fontFamily = SfProDisplay,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Column(modifier = Modifier.fillMaxWidth().liquidGlass(RoundedCornerShape(22.dp))) {
                    contacts.forEachIndexed { idx, c ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${c.phone}")).apply {
                                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                        })
                                    } catch (_: Exception) {}
                                    onDismiss()
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.Rounded.Person, null, tint = IosColors.Blue, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(c.name, fontFamily = SfProDisplay, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = Color.White)
                                Text(c.phone, fontFamily = SfProDisplay, fontSize = 12.sp, color = Color.White.copy(alpha = 0.65f))
                            }
                            Icon(Icons.Rounded.Call, null, tint = IosColors.Green, modifier = Modifier.size(18.dp))
                        }
                        if (idx < contacts.lastIndex) HorizontalDivider(color = Color.White.copy(alpha = 0.12f), thickness = 0.5.dp)
                    }
                }
            }

            // Web & Play Store search actions
            if (query.isNotBlank()) {
                Column(modifier = Modifier.fillMaxWidth().liquidGlass(RoundedCornerShape(22.dp))) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onAddRecentSearch(query)
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}")).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    })
                                } catch (_: Exception) {}
                                onDismiss()
                            }
                            .padding(horizontal = 16.dp, vertical = 13.dp)
                    ) {
                        Icon(Icons.Rounded.Language, null, tint = IosColors.Blue, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("${stringResource(R.string.search_web)}: \"$query\"", fontFamily = SfProDisplay, fontSize = 15.sp, color = Color.White)
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f), thickness = 0.5.dp)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onAddRecentSearch(query)
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=${Uri.encode(query)}")).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    })
                                } catch (_: Exception) {}
                                onDismiss()
                            }
                            .padding(horizontal = 16.dp, vertical = 13.dp)
                    ) {
                        Icon(Icons.Rounded.Storefront, null, tint = IosColors.Green, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("${stringResource(R.string.search_play_store)}: \"$query\"", fontFamily = SfProDisplay, fontSize = 15.sp, color = Color.White)
                    }
                }
            } else if (settings.recentSearches.isNotEmpty()) {
                Text(
                    stringResource(R.string.recent_searches),
                    fontFamily = SfProDisplay,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Column(modifier = Modifier.fillMaxWidth().liquidGlass(RoundedCornerShape(22.dp))) {
                    settings.recentSearches.take(4).forEachIndexed { idx, rec ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { query = rec }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.Rounded.Search, null, tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(rec, fontFamily = SfProDisplay, fontSize = 15.sp, color = Color.White)
                        }
                        if (idx < settings.recentSearches.take(4).lastIndex) HorizontalDivider(color = Color.White.copy(alpha = 0.12f), thickness = 0.5.dp)
                    }
                }
            }
        }
    }
}
