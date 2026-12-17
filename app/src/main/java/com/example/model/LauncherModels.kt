package com.example.model

import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.example.ui.theme.AmberSunset
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.GlacierBlue
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.SpaceGroteskFontFamily

enum class GlassScreenMode {
    LOCK_SCREEN,
    HOME_SCREEN
}

enum class ClockFontStyle(val displayName: String, val fontFamily: FontFamily) {
    ROUNDED("Liquid Rounded", OutfitFontFamily),
    MODERN("SF Geometric", PlusJakartaFontFamily),
    TECH("Prism Tech", SpaceGroteskFontFamily),
    EDITORIAL("Editorial", PlayfairFontFamily),
    MONO("Telemetry", JetBrainsMonoFontFamily)
}

enum class GlassIntensity(
    val displayName: String,
    val fillAlphaTop: Float,
    val fillAlphaBottom: Float,
    val borderAlpha: Float,
    val glowAlpha: Float
) {
    CRYSTAL("Crystal", 0.72f, 0.28f, 0.85f, 0.35f),
    LIQUID("Liquid", 0.88f, 0.42f, 0.95f, 0.55f),
    FROSTED("Frosted", 0.92f, 0.65f, 0.75f, 0.25f),
    LUMINOUS("Luminous", 0.98f, 0.78f, 1.0f, 0.70f)
}

enum class ClockTintOption(val displayName: String, val color: Color) {
    ADAPTIVE("Adaptive", Color(0xFFA5F3FC)),
    ICE_WHITE("Crystal White", Color(0xFFFFFFFF)),
    GLACIER_CYAN("Glacier", LiquidCyan),
    AURORA_VIOLET("Aurora", AuroraViolet),
    AMBER_GOLD("Amber", AmberSunset),
    ROSE_QUARTZ("Rose", RoseQuartz)
}

enum class WallpaperTarget(val label: String) {
    LOCK("Lock Screen"),
    HOME("Home Screen"),
    BOTH("Both Screens")
}

sealed class WallpaperSource {
    data class BuiltIn(@DrawableRes val resId: Int) : WallpaperSource()
    data class CustomFile(val path: String) : WallpaperSource()
}

data class WallpaperItem(
    val id: String,
    val title: String,
    val source: WallpaperSource,
    val accentColorArgb: Long,
    val isCustom: Boolean = false
)

enum class AppCategory(val title: String) {
    COMMUNICATION("Social & Messages"),
    MEDIA("Media & Camera"),
    PRODUCTIVITY("Productivity"),
    UTILITIES("System & Tools")
}

data class LauncherApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: Drawable?,
    val category: AppCategory
)

data class BatteryTelemetry(
    val level: Int = 84,
    val isCharging: Boolean = false,
    val chargeSource: String = "On Battery",
    val temperatureC: Float = 31.2f,
    val voltageMv: Int = 4180,
    val healthLabel: String = "Good",
    val isDemoChargingActive: Boolean = false
) {
    val effectiveCharging: Boolean get() = isCharging || isDemoChargingActive
}

data class LiveNotification(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val timestampMillis: Long,
    val isChargingAlert: Boolean = false,
    val isOngoing: Boolean = false
)

enum class LockWidgetType(val label: String) {
    BATTERY_RING("Battery"),
    NEXT_ALARM("Next Alarm"),
    PHOTO_MEMORY("My Photos"),
    DEVICE_TEMP("Thermal")
}

data class GlassSettings(
    val lockWallpaperId: String = "builtin_aurora",
    val homeWallpaperId: String = "builtin_aurora",
    val linkWallpapers: Boolean = true,
    val clockFontStyle: ClockFontStyle = ClockFontStyle.ROUNDED,
    val glassIntensity: GlassIntensity = GlassIntensity.LIQUID,
    val clockTint: ClockTintOption = ClockTintOption.ADAPTIVE,
    val clockScale: Float = 1.0f,
    val showSeconds: Boolean = false,
    val use24Hour: Boolean = false,
    val homeBlurAmount: Float = 14f,
    val parallaxEnabled: Boolean = true,
    val showChargingIsland: Boolean = true,
    val pinnedDockPackages: List<String> = emptyList(),
    val pinnedHomePackages: List<String> = emptyList(),
    val activeLockWidgets: List<LockWidgetType> = listOf(
        LockWidgetType.BATTERY_RING,
        LockWidgetType.NEXT_ALARM,
        LockWidgetType.PHOTO_MEMORY,
        LockWidgetType.DEVICE_TEMP
    ),
    val customWallpapers: List<WallpaperItem> = emptyList()
)
