package com.evolencol.vilyuslauncher.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationManager
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.database.Cursor
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.location.Geocoder
import android.location.LocationManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.provider.CalendarContract
import android.provider.ContactsContract
import android.provider.MediaStore
import android.provider.Settings
import android.view.KeyEvent
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

class SystemStateRepository(private val context: Context) {

    private val _batteryLevel = MutableStateFlow(85)
    val batteryLevel: StateFlow<Int> = _batteryLevel.asStateFlow()

    private val _isCharging = MutableStateFlow(false)
    val isCharging: StateFlow<Boolean> = _isCharging.asStateFlow()

    private val _wifiEnabled = MutableStateFlow(true)
    val wifiEnabled: StateFlow<Boolean> = _wifiEnabled.asStateFlow()

    private val _wifiSsid = MutableStateFlow("Wi-Fi")
    val wifiSsid: StateFlow<String> = _wifiSsid.asStateFlow()

    private val _bluetoothEnabled = MutableStateFlow(false)
    val bluetoothEnabled: StateFlow<Boolean> = _bluetoothEnabled.asStateFlow()

    private val _airplaneMode = MutableStateFlow(false)
    val airplaneMode: StateFlow<Boolean> = _airplaneMode.asStateFlow()

    private val _rotationLocked = MutableStateFlow(false)
    val rotationLocked: StateFlow<Boolean> = _rotationLocked.asStateFlow()

    private val _dndEnabled = MutableStateFlow(false)
    val dndEnabled: StateFlow<Boolean> = _dndEnabled.asStateFlow()

    private val _torchOn = MutableStateFlow(false)
    val torchOn: StateFlow<Boolean> = _torchOn.asStateFlow()

    private val _brightness = MutableStateFlow(0.65f)
    val brightness: StateFlow<Float> = _brightness.asStateFlow()

    private val _volume = MutableStateFlow(0.55f)
    val volume: StateFlow<Float> = _volume.asStateFlow()

    private val _weather = MutableStateFlow(WeatherData())
    val weather: StateFlow<WeatherData> = _weather.asStateFlow()

    private val _calendarEvents = MutableStateFlow<List<CalendarEventPreview>>(emptyList())
    val calendarEvents: StateFlow<List<CalendarEventPreview>> = _calendarEvents.asStateFlow()

    private val _recentPhotos = MutableStateFlow<List<Uri>>(emptyList())
    val recentPhotos: StateFlow<List<Uri>> = _recentPhotos.asStateFlow()

    private val _mediaState = MutableStateFlow(MediaPlaybackState())
    val mediaState: StateFlow<MediaPlaybackState> = _mediaState.asStateFlow()

    private var cameraIdWithFlash: String? = null

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            intent ?: return
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            if (level >= 0) {
                _batteryLevel.value = (level * 100) / scale
            }
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            _isCharging.value = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
        }
    }

    init {
        try {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            ContextCompat.registerReceiver(context, batteryReceiver, filter, ContextCompat.RECEIVER_EXPORTED)
        } catch (_: Exception) {
        }
        findFlashCamera()
        refreshSystemToggles()
    }

    private fun findFlashCamera() {
        try {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            cameraIdWithFlash = cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (_: Exception) {
        }
    }

    fun refreshSystemToggles() {
        try {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            _wifiEnabled.value = wm?.isWifiEnabled == true
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val caps = cm?.getNetworkCapabilities(cm.activeNetwork)
            _wifiSsid.value = if (caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true) "Wi-Fi" else "5G / LTE"
        } catch (_: Exception) {
        }

        try {
            val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            _bluetoothEnabled.value = bm?.adapter?.isEnabled == true
        } catch (_: Exception) {
        }

        try {
            _airplaneMode.value = Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.AIRPLANE_MODE_ON,
                0
            ) == 1
        } catch (_: Exception) {
        }

        try {
            val accel = Settings.System.getInt(
                context.contentResolver,
                Settings.System.ACCELEROMETER_ROTATION,
                1
            )
            _rotationLocked.value = accel == 0
        } catch (_: Exception) {
        }

        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            _dndEnabled.value = nm != null && nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
        } catch (_: Exception) {
        }

        try {
            val rawBright = Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                160
            )
            _brightness.value = (rawBright / 255f).coerceIn(0.02f, 1f)
        } catch (_: Exception) {
        }

        try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            if (am != null) {
                val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
                _volume.value = cur.toFloat() / max.toFloat()
            }
        } catch (_: Exception) {
        }
    }

    fun toggleTorch() {
        val camId = cameraIdWithFlash ?: return
        try {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val next = !_torchOn.value
            cm.setTorchMode(camId, next)
            _torchOn.value = next
        } catch (_: Exception) {
        }
    }

    fun setBrightness(fraction: Float) {
        val clamped = fraction.coerceIn(0.02f, 1f)
        _brightness.value = clamped
        if (Settings.System.canWrite(context)) {
            try {
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS,
                    (clamped * 255).toInt()
                )
            } catch (_: Exception) {
            }
        }
    }

    fun setVolume(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        _volume.value = clamped
        try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, (clamped * max).toInt(), 0)
        } catch (_: Exception) {
        }
    }

    fun toggleRotationLock() {
        if (!Settings.System.canWrite(context)) {
            openWriteSettings()
            return
        }
        try {
            val nextLocked = !_rotationLocked.value
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.ACCELEROMETER_ROTATION,
                if (nextLocked) 0 else 1
            )
            _rotationLocked.value = nextLocked
        } catch (_: Exception) {
        }
    }

    fun toggleDnd() {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (!nm.isNotificationPolicyAccessGranted) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                )
            } catch (_: Exception) {
            }
            return
        }
        val next = !_dndEnabled.value
        nm.setInterruptionFilter(
            if (next) NotificationManager.INTERRUPTION_FILTER_PRIORITY
            else NotificationManager.INTERRUPTION_FILTER_ALL
        )
        _dndEnabled.value = next
    }

    fun sendMediaKey(keyCode: Int) {
        try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
            if (keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) {
                _mediaState.value = _mediaState.value.copy(isPlaying = !_mediaState.value.isPlaying)
            }
        } catch (_: Exception) {
        }
    }

    fun updateMediaFromNotification(title: String, artist: String, pkg: String, isPlaying: Boolean) {
        _mediaState.value = MediaPlaybackState(
            isPlaying = isPlaying,
            title = title,
            artist = artist,
            packageName = pkg
        )
    }

    fun openSystemPanel(action: String) {
        try {
            context.startActivity(Intent(action).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK })
        } catch (_: Exception) {
        }
    }

    fun openWriteSettings() {
        try {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                    data = Uri.parse("package:${context.packageName}")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
            )
        } catch (_: Exception) {
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun refreshWeather() = withContext(Dispatchers.IO) {
        var lat = 4.7110 // Bogotá default fallback (user location Colombia)
        var lon = -74.0721
        var cityName = "Bogotá"

        val hasLoc = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasLoc) {
            try {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                val loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                if (loc != null) {
                    lat = loc.latitude
                    lon = loc.longitude
                    @Suppress("DEPRECATION")
                    val addrs = Geocoder(context, Locale.getDefault()).getFromLocation(lat, lon, 1)
                    if (!addrs.isNullOrEmpty()) {
                        cityName = addrs[0].locality ?: addrs[0].subAdminArea ?: addrs[0].adminArea ?: cityName
                    }
                }
            } catch (_: Exception) {
            }
        }

        try {
            val urlStr = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,weather_code&daily=temperature_2m_max,temperature_2m_min" +
                "&hourly=temperature_2m&forecast_days=1&timezone=auto"
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
            }
            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader().readText()
                val root = JSONObject(body)
                val current = root.getJSONObject("current")
                val temp = Math.round(current.getDouble("temperature_2m")).toInt()
                val code = current.getInt("weather_code")
                val daily = root.getJSONObject("daily")
                val high = Math.round(daily.getJSONArray("temperature_2m_max").getDouble(0)).toInt()
                val low = Math.round(daily.getJSONArray("temperature_2m_min").getDouble(0)).toInt()
                val hourlyArr = root.getJSONObject("hourly").getJSONArray("temperature_2m")
                val hourly = (0 until minOf(6, hourlyArr.length())).map { idx ->
                    Math.round(hourlyArr.getDouble(idx * 3 % hourlyArr.length())).toInt()
                }
                _weather.value = WeatherData(
                    temperatureC = temp,
                    highC = high,
                    lowC = low,
                    conditionCode = code,
                    conditionLabel = wmoLabel(code),
                    city = cityName,
                    hourlyTemps = if (hourly.isNotEmpty()) hourly else listOf(temp),
                    isLive = true
                )
            }
            conn.disconnect()
        } catch (_: Exception) {
            // Keep clean fallback
        }
    }

    private fun wmoLabel(code: Int): String = when (code) {
        0 -> "Clear"
        1, 2 -> "Partly Cloudy"
        3 -> "Cloudy"
        45, 48 -> "Fog"
        51, 53, 55, 61, 63, 65 -> "Rain"
        71, 73, 75 -> "Snow"
        80, 81, 82 -> "Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Clear"
    }

    suspend fun refreshCalendarEvents() = withContext(Dispatchers.IO) {
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED
        if (!hasPerm) return@withContext
        val list = mutableListOf<CalendarEventPreview>()
        var cursor: Cursor? = null
        try {
            val now = System.currentTimeMillis()
            val endWindow = now + 7L * 24 * 60 * 60 * 1000
            val uri = CalendarContract.Events.CONTENT_URI
            val projection = arrayOf(
                CalendarContract.Events.TITLE,
                CalendarContract.Events.DTSTART,
                CalendarContract.Events.DTEND,
                CalendarContract.Events.ALL_DAY
            )
            cursor = context.contentResolver.query(
                uri,
                projection,
                "${CalendarContract.Events.DTSTART} >= ? AND ${CalendarContract.Events.DTSTART} <= ?",
                arrayOf(now.toString(), endWindow.toString()),
                "${CalendarContract.Events.DTSTART} ASC"
            )
            while (cursor != null && cursor.moveToNext() && list.size < 5) {
                val title = cursor.getString(0) ?: continue
                val start = cursor.getLong(1)
                val end = cursor.getLong(2)
                val allDay = cursor.getInt(3) == 1
                list.add(CalendarEventPreview(title, start, end, allDay))
            }
        } catch (_: Exception) {
        } finally {
            cursor?.close()
        }
        _calendarEvents.value = list
    }

    suspend fun refreshRecentPhotos() = withContext(Dispatchers.IO) {
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, "android.permission.READ_MEDIA_VISUAL_USER_SELECTED") == PackageManager.PERMISSION_GRANTED
        if (!hasPerm) return@withContext
        val photos = mutableListOf<Uri>()
        var cursor: Cursor? = null
        try {
            val projection = arrayOf(MediaStore.Images.Media._ID)
            cursor = context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                "${MediaStore.Images.Media.DATE_ADDED} DESC"
            )
            while (cursor != null && cursor.moveToNext() && photos.size < 6) {
                val id = cursor.getLong(0)
                photos.add(Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id.toString()))
            }
        } catch (_: Exception) {
        } finally {
            cursor?.close()
        }
        _recentPhotos.value = photos
    }

    suspend fun searchContacts(query: String): List<ContactResult> = withContext(Dispatchers.IO) {
        if (query.length < 2) return@withContext emptyList()
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        if (!hasPerm) return@withContext emptyList()
        val results = mutableListOf<ContactResult>()
        var cursor: Cursor? = null
        try {
            cursor = context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?",
                arrayOf("%$query%"),
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            )
            while (cursor != null && cursor.moveToNext() && results.size < 5) {
                results.add(
                    ContactResult(
                        id = cursor.getString(0) ?: "",
                        name = cursor.getString(1) ?: "",
                        phone = cursor.getString(2) ?: ""
                    )
                )
            }
        } catch (_: Exception) {
        } finally {
            cursor?.close()
        }
        results.distinctBy { it.id }
    }
}
