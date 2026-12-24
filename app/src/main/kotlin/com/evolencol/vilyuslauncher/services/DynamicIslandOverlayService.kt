package com.evolencol.vilyuslauncher.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.evolencol.vilyuslauncher.VilyusApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Floating system-wide Dynamic Island pill overlay calibrated around the centered punch-hole
 * camera of the Motorola Edge 60 Fusion (1220x2712, 446ppi).
 */
class DynamicIslandOverlayService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var windowManager: WindowManager? = null
    private var islandView: LinearLayout? = null
    private var labelView: TextView? = null
    private var params: WindowManager.LayoutParams? = null
    private var expanded = false

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(NOTIF_ID, buildForegroundNotification())

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        buildOverlay()
        observeSystemState()
    }

    private fun buildOverlay() {
        val density = resources.displayMetrics.density
        val baseWidth = (118 * density).toInt()
        val baseHeight = (34 * density).toInt()
        val topOffset = (10 * density).toInt()

        val bg = GradientDrawable().apply {
            setColor(Color.BLACK)
            cornerRadius = 22f * density
            setStroke((1 * density).toInt(), Color.argb(65, 255, 255, 255))
        }

        labelView = TextView(this).apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setSingleLine(true)
            gravity = Gravity.CENTER
            text = ""
            visibility = View.GONE
            setPadding((14 * density).toInt(), 0, (14 * density).toInt(), 0)
        }

        islandView = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = bg
            elevation = 12f * density
            addView(labelView)
            setOnClickListener {
                expanded = !expanded
                updatePillSize()
            }
        }

        params = WindowManager.LayoutParams(
            baseWidth,
            baseHeight,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = topOffset
        }

        try {
            windowManager?.addView(islandView, params)
        } catch (_: Exception) {
            stopSelf()
        }
    }

    private fun updatePillSize(hasContent: Boolean = expanded) {
        val density = resources.displayMetrics.density
        val p = params ?: return
        val v = islandView ?: return
        when {
            expanded -> {
                p.width = (296 * density).toInt()
                p.height = (58 * density).toInt()
                labelView?.visibility = View.VISIBLE
            }
            hasContent -> {
                p.width = (206 * density).toInt()
                p.height = (36 * density).toInt()
                labelView?.visibility = View.VISIBLE
            }
            else -> {
                p.width = (118 * density).toInt()
                p.height = (34 * density).toInt()
                labelView?.visibility = View.GONE
            }
        }
        try {
            windowManager?.updateViewLayout(v, p)
        } catch (_: Exception) {
        }
    }

    private fun observeSystemState() {
        val app = application as? VilyusApp ?: return
        scope.launch {
            combine(
                app.systemState.isCharging,
                app.systemState.batteryLevel,
                app.systemState.mediaState,
                VilyusNotificationListener.latestBanner
            ) { charging, level, media, banner ->
                when {
                    banner != null -> "🔔 ${banner.title.ifEmpty { banner.appName }}"
                    media.isPlaying && media.title.isNotEmpty() -> "♪ ${media.title}"
                    charging -> "⚡ $level%"
                    else -> ""
                }
            }.collect { msg ->
                labelView?.text = msg
                updatePillSize(hasContent = msg.isNotEmpty())
                if (msg.startsWith("🔔")) {
                    delay(3500)
                    VilyusNotificationListener.clearBanner()
                }
            }
        }
    }

    private fun createChannel() {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Dynamic Island",
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            setShowBadge(false)
        }
        nm.createNotificationChannel(channel)
    }

    private fun buildForegroundNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Vilyus Dynamic Island")
            .setContentText("Active around front camera cutout")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
        islandView?.let {
            try {
                windowManager?.removeView(it)
            } catch (_: Exception) {
            }
        }
        islandView = null
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "vilyus_dynamic_island"
        private const val NOTIF_ID = 2701
    }
}
