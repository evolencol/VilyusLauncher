package com.evolencol.vilyuslauncher.ui.screens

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
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evolencol.vilyuslauncher.R
import com.evolencol.vilyuslauncher.ui.theme.IosColors
import com.evolencol.vilyuslauncher.ui.theme.SfProDisplay
import com.evolencol.vilyuslauncher.ui.theme.liquidGlass

@Composable
fun OnboardingScreen(
    onRequestRuntimePermissions: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onFinish: () -> Unit
) {
    val context = LocalContext.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF040B1A), Color(0xFF0D2B63), Color(0xFF05070E))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(76.dp)
                .liquidGlass(RoundedCornerShape(24.dp), accentTint = IosColors.Blue.copy(alpha = 0.45f))
        ) {
            Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(38.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text(
            stringResource(R.string.onboarding_title),
            fontFamily = SfProDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.onboarding_subtitle),
            fontFamily = SfProDisplay,
            fontSize = 14.5.sp,
            color = Color.White.copy(alpha = 0.75f),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OnboardActionCard(Icons.Rounded.VerifiedUser, IosColors.Green, stringResource(R.string.request_all_runtime)) {
                onRequestRuntimePermissions()
            }
            OnboardActionCard(Icons.Rounded.Home, IosColors.Blue, stringResource(R.string.perm_default_home)) {
                onRequestDefaultLauncher()
            }
            OnboardActionCard(Icons.Rounded.Notifications, IosColors.Red, stringResource(R.string.perm_notifications)) {
                openIntent(context, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
            OnboardActionCard(Icons.Rounded.Layers, IosColors.Orange, stringResource(R.string.perm_overlay)) {
                openIntent(context, Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
            }
            OnboardActionCard(Icons.Rounded.Tune, IosColors.Yellow, stringResource(R.string.perm_write_settings)) {
                openIntent(context, Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${context.packageName}")))
            }
            OnboardActionCard(Icons.Rounded.Accessibility, IosColors.Purple, stringResource(R.string.perm_accessibility)) {
                openIntent(context, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
            OnboardActionCard(Icons.Rounded.Notifications, IosColors.Indigo, stringResource(R.string.perm_dnd)) {
                openIntent(context, Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
            }
        }

        Spacer(Modifier.height(16.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(CircleShape)
                .background(IosColors.Blue)
                .clickable(onClick = onFinish)
        ) {
            Text(
                stringResource(R.string.start_using),
                fontFamily = SfProDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.White
            )
        }
    }
}

@Composable
private fun OnboardActionCard(
    icon: ImageVector,
    color: Color,
    title: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(color)
        ) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(title, fontFamily = SfProDisplay, fontWeight = FontWeight.Medium, fontSize = 14.5.sp, color = Color.White, modifier = Modifier.weight(1f))
        Text(stringResource(R.string.allow), fontFamily = SfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = IosColors.Blue)
    }
}

private fun openIntent(context: android.content.Context, intent: Intent) {
    try {
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
    } catch (_: Exception) {
    }
}
