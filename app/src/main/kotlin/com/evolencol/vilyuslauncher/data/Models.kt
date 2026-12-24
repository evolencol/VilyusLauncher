package com.evolencol.vilyuslauncher.data

import kotlinx.serialization.Serializable

@Serializable
enum class IconStyle {
    DEFAULT,
    DARK,
    CLEAR,
    TINTED
}

@Serializable
enum class AppearanceMode {
    AUTOMATIC,
    LIGHT,
    DARK
}

@Serializable
enum class AppLanguage {
    SYSTEM,
    ES,
    EN
}

@Serializable
enum class WidgetType {
    CLOCK,
    WEATHER,
    BATTERY,
    CALENDAR,
    MUSIC,
    PHOTOS,
    NOTES,
    SMART_STACK,
    ANDROID_WIDGET
}

@Serializable
enum class WidgetSize(val spanX: Int, val spanY: Int) {
    SMALL(2, 2),
    MEDIUM(4, 2),
    LARGE(4, 4),
    EXTRA_LARGE(4, 6)
}

@Serializable
enum class AppCategory {
    SUGGESTIONS,
    RECENTLY_ADDED,
    SOCIAL,
    ENTERTAINMENT,
    PRODUCTIVITY,
    UTILITIES,
    CREATIVITY,
    GAMES,
    SHOPPING,
    HEALTH,
    TRAVEL,
    OTHER,
    HIDDEN
}

@Serializable
data class AppLaunchEntry(
    val packageName: String,
    val className: String,
    val label: String,
    val category: AppCategory = AppCategory.OTHER,
    val installTime: Long = 0L,
    val launchCount: Int = 0,
    val lastLaunchTime: Long = 0L,
    val isBuiltIn: Boolean = false
)

@Serializable
sealed interface HomeItem {
    val id: String
    val spanX: Int
    val spanY: Int

    @Serializable
    data class AppIcon(
        override val id: String,
        val packageName: String,
        val className: String = "",
        val customLabel: String? = null,
        val isBuiltInShortcut: Boolean = false
    ) : HomeItem {
        override val spanX: Int get() = 1
        override val spanY: Int get() = 1
    }

    @Serializable
    data class Folder(
        override val id: String,
        val name: String,
        val apps: List<AppIcon> = emptyList()
    ) : HomeItem {
        override val spanX: Int get() = 1
        override val spanY: Int get() = 1
    }

    @Serializable
    data class Widget(
        override val id: String,
        val type: WidgetType,
        val size: WidgetSize,
        val androidWidgetId: Int = -1,
        val stackIndex: Int = 0
    ) : HomeItem {
        override val spanX: Int get() = size.spanX
        override val spanY: Int get() = size.spanY
    }
}

@Serializable
data class HomePage(
    val id: String,
    val items: List<HomeItem> = emptyList(),
    val isHidden: Boolean = false
)

@Serializable
data class LauncherSettings(
    val appearanceMode: AppearanceMode = AppearanceMode.DARK,
    val iconStyle: IconStyle = IconStyle.DEFAULT,
    val largeIconsNoLabels: Boolean = false,
    /** iOS 27 Liquid Glass slider: 0f = ultraclear, 1f = fully tinted */
    val liquidGlassLevel: Float = 0.35f,
    val tintHue: Float = 212f,
    val tintSaturation: Float = 0.78f,
    val tintIntensity: Float = 0.65f,
    val wallpaperIndex: Int = 0, // 0 = live Android wallpaper, 1..6 = built-in iOS 27 wallpapers, -1 = custom image
    val wallpaperDim: Float = 0.08f,
    val showBadges: Boolean = true,
    val showSearchPill: Boolean = true,
    val showIosStatusBar: Boolean = true,
    val showDynamicIslandInApp: Boolean = true,
    val enableDynamicIslandOverlay: Boolean = false,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val quickNoteText: String = "",
    val recentSearches: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val lockedPackages: Set<String> = emptySet(),
    val lockScreenClockFontIndex: Int = 0,
    val lockScreenClockColorHex: Long = 0xFFFFFFFF,
    val lockScreenShowWeather: Boolean = true,
    val gridColumns: Int = 4,
    val gridRows: Int = 6,
    val onboardingCompleted: Boolean = false,
    val importedIconPackName: String? = null
)

@Serializable
data class LauncherStateData(
    val pages: List<HomePage> = emptyList(),
    val dock: List<HomeItem.AppIcon> = emptyList(),
    val settings: LauncherSettings = LauncherSettings(),
    val todayWidgets: List<HomeItem.Widget> = listOf(
        HomeItem.Widget("tv_weather", WidgetType.WEATHER, WidgetSize.MEDIUM),
        HomeItem.Widget("tv_battery", WidgetType.BATTERY, WidgetSize.SMALL),
        HomeItem.Widget("tv_calendar", WidgetType.CALENDAR, WidgetSize.SMALL),
        HomeItem.Widget("tv_music", WidgetType.MUSIC, WidgetSize.MEDIUM),
        HomeItem.Widget("tv_photos", WidgetType.PHOTOS, WidgetSize.MEDIUM),
        HomeItem.Widget("tv_notes", WidgetType.NOTES, WidgetSize.MEDIUM)
    )
)

data class NotificationPreview(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val postTime: Long
)

data class WeatherData(
    val temperatureC: Int = 22,
    val highC: Int = 26,
    val lowC: Int = 15,
    val conditionCode: Int = 1,
    val conditionLabel: String = "Partly Cloudy",
    val city: String = "Bogotá",
    val hourlyTemps: List<Int> = listOf(22, 23, 24, 23, 20, 18),
    val isLive: Boolean = false
)

data class CalendarEventPreview(
    val title: String,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val allDay: Boolean
)

data class MediaPlaybackState(
    val isPlaying: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val packageName: String = "",
    val progressFraction: Float = 0f
)

data class ContactResult(
    val id: String,
    val name: String,
    val phone: String
)

enum class BuiltInShortcut(val packageKey: String) {
    SETTINGS("vilyus.builtin.settings"),
    CONTROL_CENTER("vilyus.builtin.controlcenter"),
    LOCK_SCREEN("vilyus.builtin.lockscreen"),
    APP_LIBRARY("vilyus.builtin.applibrary"),
    SPOTLIGHT("vilyus.builtin.spotlight")
}
