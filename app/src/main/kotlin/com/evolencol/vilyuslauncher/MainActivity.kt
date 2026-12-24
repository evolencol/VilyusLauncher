package com.evolencol.vilyuslauncher

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.evolencol.vilyuslauncher.services.DynamicIslandOverlayService
import com.evolencol.vilyuslauncher.ui.screens.LauncherRoot
import com.evolencol.vilyuslauncher.util.LocaleHelper
import kotlinx.coroutines.launch
import java.io.File

/**
 * Main Home Launcher Activity for Vilyus Launcher (iOS 27.3.1 Liquid Glass Edition).
 * Uses FragmentActivity so BiometricPrompt works natively for Locked/Hidden apps.
 */
class MainActivity : FragmentActivity() {

    private val vilyusApp by lazy { application as VilyusApp }
    private lateinit var appWidgetManager: AppWidgetManager
    private lateinit var appWidgetHost: AppWidgetHost

    private val pendingWidgetId = mutableStateOf<Int?>(null)
    private val homeResetTrigger = mutableIntStateOf(0)

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            lifecycleScope.launch { vilyusApp.launcherRepo.loadInstalledApps() }
        }
    }

    private val runtimePermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        lifecycleScope.launch {
            vilyusApp.systemState.refreshWeather()
            vilyusApp.systemState.refreshCalendarEvents()
            vilyusApp.systemState.refreshRecentPhotos()
        }
    }

    private val roleHomeLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { /* Result handled automatically by RoleManager */ }

    private val pickWallpaperLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                val out = File(filesDir, "custom_wallpaper.jpg")
                contentResolver.openInputStream(uri)?.use { input ->
                    out.outputStream().use { output -> input.copyTo(output) }
                }
                vilyusApp.launcherRepo.updateState {
                    it.copy(settings = it.settings.copy(wallpaperIndex = -1))
                }
            } catch (_: Exception) {
            }
        }
    }

    private val pickIconPackLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            lifecycleScope.launch {
                val count = vilyusApp.launcherRepo.importIconPackZip(uri)
                val msg = if (count > 0) "Imported $count icons" else "No PNG/WEBP icons found in ZIP"
                Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val pickAndroidWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data ?: return@registerForActivityResult
        val widgetId = data.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1)
        if (result.resultCode == Activity.RESULT_OK && widgetId != -1) {
            pendingWidgetId.value = widgetId
        } else if (widgetId != -1) {
            appWidgetHost.deleteAppWidgetId(widgetId)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        appWidgetManager = AppWidgetManager.getInstance(this)
        appWidgetHost = AppWidgetHost(this, APPWIDGET_HOST_ID)
        try {
            appWidgetHost.startListening()
        } catch (_: Exception) {
        }

        // Listen for app installs/uninstalls
        val pkgFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(this, packageReceiver, pkgFilter, ContextCompat.RECEIVER_EXPORTED)

        // Initial load of installed apps & live widget data
        lifecycleScope.launch {
            vilyusApp.launcherRepo.loadInstalledApps()
            vilyusApp.systemState.refreshWeather()
            vilyusApp.systemState.refreshCalendarEvents()
            vilyusApp.systemState.refreshRecentPhotos()
        }

        // Start Dynamic Island overlay automatically if previously enabled and allowed
        if (vilyusApp.launcherRepo.state.value.settings.enableDynamicIslandOverlay && Settings.canDrawOverlays(this)) {
            startIslandService()
        }

        setContent {
            val state by vilyusApp.launcherRepo.state.collectAsState()
            val localizedContext = remember(state.settings.language) {
                LocaleHelper.wrapContext(this, state.settings.language)
            }
            CompositionLocalProvider(LocalContext provides localizedContext) {
                LauncherRoot(
                    app = vilyusApp,
                    appWidgetHost = appWidgetHost,
                    pendingAndroidWidgetId = pendingWidgetId.value,
                    onConsumePendingWidgetId = { pendingWidgetId.value = null },
                    onPickAndroidWidget = { launchAndroidWidgetPicker() },
                    onPickCustomWallpaper = { pickWallpaperLauncher.launch("image/*") },
                    onImportIconPack = { pickIconPackLauncher.launch("application/zip") },
                    onRequestDefaultLauncher = { requestDefaultHomeRole() },
                    onRequestRuntimePermissions = { requestAllRuntimePermissions() },
                    onToggleOverlayService = { enabled -> toggleIslandService(enabled) },
                    onAuthenticateBiometric = { title, onSuccess -> promptBiometrics(title, onSuccess) },
                    homeResetTrigger = homeResetTrigger.intValue
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            homeResetTrigger.intValue++
        }
    }

    override fun onResume() {
        super.onResume()
        vilyusApp.systemState.refreshSystemToggles()
        lifecycleScope.launch {
            vilyusApp.systemState.refreshCalendarEvents()
            vilyusApp.systemState.refreshRecentPhotos()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try { unregisterReceiver(packageReceiver) } catch (_: Exception) {}
        try { appWidgetHost.stopListening() } catch (_: Exception) {}
    }

    private fun requestAllRuntimePermissions() {
        runtimePermissionsLauncher.launch(
            arrayOf(
                Manifest.permission.POST_NOTIFICATIONS,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.READ_CALENDAR,
                Manifest.permission.READ_CONTACTS,
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.CAMERA,
                Manifest.permission.BLUETOOTH_CONNECT
            )
        )
    }

    private fun requestDefaultHomeRole() {
        try {
            val rm = getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                roleHomeLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_HOME))
            } else {
                startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
            }
        } catch (_: Exception) {
            try { startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) } catch (_: Exception) {}
        }
    }

    private fun launchAndroidWidgetPicker() {
        try {
            val id = appWidgetHost.allocateAppWidgetId()
            val pickIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            }
            pickAndroidWidgetLauncher.launch(pickIntent)
        } catch (_: Exception) {
            Toast.makeText(this, "Could not open widget picker", Toast.LENGTH_SHORT).show()
        }
    }

    private fun toggleIslandService(enabled: Boolean) {
        if (enabled) {
            if (Settings.canDrawOverlays(this)) {
                startIslandService()
            } else {
                Toast.makeText(this, "Grant 'Display over other apps' first", Toast.LENGTH_LONG).show()
                try {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:$packageName")))
                } catch (_: Exception) {}
            }
        } else {
            stopService(Intent(this, DynamicIslandOverlayService::class.java))
        }
    }

    private fun startIslandService() {
        try {
            ContextCompat.startForegroundService(this, Intent(this, DynamicIslandOverlayService::class.java))
        } catch (_: Exception) {
        }
    }

    private fun promptBiometrics(title: String, onSuccess: () -> Unit) {
        val manager = BiometricManager.from(this)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        if (manager.canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
            onSuccess()
            return
        }
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setAllowedAuthenticators(authenticators)
            .build()
        prompt.authenticate(info)
    }

    companion object {
        private const val APPWIDGET_HOST_ID = 2727
    }
}
