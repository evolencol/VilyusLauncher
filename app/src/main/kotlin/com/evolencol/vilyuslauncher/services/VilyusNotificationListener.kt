package com.evolencol.vilyuslauncher.services

import android.app.Notification
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.evolencol.vilyuslauncher.VilyusApp
import com.evolencol.vilyuslauncher.data.NotificationPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class VilyusNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        _isConnected.value = true
        refreshActive()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        _isConnected.value = false
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        sbn?.let { checkMediaNotification(it) }
        refreshActive()
        sbn?.let {
            if (!it.isOngoing) {
                val extras = it.notification.extras
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
                val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
                if (title.isNotEmpty() || text.isNotEmpty()) {
                    _latestBanner.value = NotificationPreview(
                        key = it.key,
                        packageName = it.packageName,
                        appName = resolveAppLabel(it.packageName),
                        title = title,
                        text = text,
                        postTime = it.postTime
                    )
                }
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        refreshActive()
    }

    private fun checkMediaNotification(sbn: StatusBarNotification) {
        val template = sbn.notification.extras.getString(Notification.EXTRA_TEMPLATE)
        if (template?.contains("MediaStyle") == true) {
            val title = sbn.notification.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
            val artist = sbn.notification.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
            val app = application as? VilyusApp
            app?.systemState?.updateMediaFromNotification(
                title = title.ifEmpty { resolveAppLabel(sbn.packageName) },
                artist = artist,
                pkg = sbn.packageName,
                isPlaying = true
            )
        }
    }

    private fun refreshActive() {
        try {
            val active = activeNotifications ?: emptyArray()
            val counts = mutableMapOf<String, Int>()
            val previews = mutableListOf<NotificationPreview>()

            for (sbn in active) {
                val n = sbn.notification
                if (sbn.packageName == packageName) continue
                if ((n.flags and Notification.FLAG_GROUP_SUMMARY) != 0) continue

                counts[sbn.packageName] = (counts[sbn.packageName] ?: 0) + 1

                val extras = n.extras
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
                val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
                    ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
                if (title.isNotEmpty() || text.isNotEmpty()) {
                    previews.add(
                        NotificationPreview(
                            key = sbn.key,
                            packageName = sbn.packageName,
                            appName = resolveAppLabel(sbn.packageName),
                            title = title,
                            text = text,
                            postTime = sbn.postTime
                        )
                    )
                }
            }
            _badgeCounts.value = counts
            _notifications.value = previews.sortedByDescending { it.postTime }.take(20)
        } catch (_: Exception) {
        }
    }

    private fun resolveAppLabel(pkg: String): String = try {
        val ai = packageManager.getApplicationInfo(pkg, 0)
        packageManager.getApplicationLabel(ai).toString()
    } catch (_: Exception) {
        pkg.substringAfterLast('.')
    }

    fun openNotification(key: String) {
        try {
            val sbn = activeNotifications?.firstOrNull { it.key == key }
            sbn?.notification?.contentIntent?.send()
        } catch (_: Exception) {
        }
    }

    companion object {
        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

        private val _badgeCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
        val badgeCounts: StateFlow<Map<String, Int>> = _badgeCounts.asStateFlow()

        private val _notifications = MutableStateFlow<List<NotificationPreview>>(emptyList())
        val notifications: StateFlow<List<NotificationPreview>> = _notifications.asStateFlow()

        private val _latestBanner = MutableStateFlow<NotificationPreview?>(null)
        val latestBanner: StateFlow<NotificationPreview?> = _latestBanner.asStateFlow()

        fun clearBanner() {
            _latestBanner.value = null
        }

        fun clearAllNotifications() {
            _notifications.value = emptyList()
            _badgeCounts.value = emptyMap()
        }
    }
}
