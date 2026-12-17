package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ClockFontStyle
import com.example.model.ClockTintOption
import com.example.model.GlassIntensity
import com.example.model.GlassSettings
import com.example.model.LockWidgetType
import com.example.model.WallpaperItem
import com.example.model.WallpaperSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

private val Context.glassDataStore: DataStore<Preferences> by preferencesDataStore(name = "glass_os_prefs")

class GlassPreferencesRepository(private val context: Context) {

    private val settingsJsonKey = stringPreferencesKey("glass_settings_json")

    val settingsFlow: Flow<GlassSettings> = context.glassDataStore.data.map { prefs ->
        val raw = prefs[settingsJsonKey]
        if (raw.isNullOrBlank()) GlassSettings() else decodeSettings(raw)
    }

    suspend fun saveSettings(settings: GlassSettings) {
        context.glassDataStore.edit { prefs ->
            prefs[settingsJsonKey] = encodeSettings(settings)
        }
    }

    private fun encodeSettings(s: GlassSettings): String {
        val root = JSONObject()
        root.put("lockWallpaperId", s.lockWallpaperId)
        root.put("homeWallpaperId", s.homeWallpaperId)
        root.put("linkWallpapers", s.linkWallpapers)
        root.put("clockFontStyle", s.clockFontStyle.name)
        root.put("glassIntensity", s.glassIntensity.name)
        root.put("clockTint", s.clockTint.name)
        root.put("clockScale", s.clockScale.toDouble())
        root.put("showSeconds", s.showSeconds)
        root.put("use24Hour", s.use24Hour)
        root.put("homeBlurAmount", s.homeBlurAmount.toDouble())
        root.put("parallaxEnabled", s.parallaxEnabled)
        root.put("showChargingIsland", s.showChargingIsland)
        root.put("pinnedDockPackages", JSONArray(s.pinnedDockPackages))
        root.put("pinnedHomePackages", JSONArray(s.pinnedHomePackages))
        root.put("activeLockWidgets", JSONArray(s.activeLockWidgets.map { it.name }))

        val customArr = JSONArray()
        s.customWallpapers.forEach { w ->
            val src = w.source as? WallpaperSource.CustomFile ?: return@forEach
            val obj = JSONObject().apply {
                put("id", w.id)
                put("title", w.title)
                put("path", src.path)
                put("accentColorArgb", w.accentColorArgb)
            }
            customArr.put(obj)
        }
        root.put("customWallpapers", customArr)
        return root.toString()
    }

    private fun decodeSettings(raw: String): GlassSettings {
        return runCatching {
            val root = JSONObject(raw)
            val customList = mutableListOf<WallpaperItem>()
            val customArr = root.optJSONArray("customWallpapers")
            if (customArr != null) {
                for (i in 0 until customArr.length()) {
                    val obj = customArr.getJSONObject(i)
                    val path = obj.optString("path")
                    if (path.isNotBlank() && File(path).exists()) {
                        customList.add(
                            WallpaperItem(
                                id = obj.optString("id"),
                                title = obj.optString("title", "My Photo"),
                                source = WallpaperSource.CustomFile(path),
                                accentColorArgb = obj.optLong("accentColorArgb", 0xFFA5F3FCL),
                                isCustom = true
                            )
                        )
                    }
                }
            }

            val dock = mutableListOf<String>()
            root.optJSONArray("pinnedDockPackages")?.let { arr ->
                for (i in 0 until arr.length()) dock.add(arr.optString(i))
            }

            val home = mutableListOf<String>()
            root.optJSONArray("pinnedHomePackages")?.let { arr ->
                for (i in 0 until arr.length()) home.add(arr.optString(i))
            }

            val widgets = mutableListOf<LockWidgetType>()
            root.optJSONArray("activeLockWidgets")?.let { arr ->
                for (i in 0 until arr.length()) {
                    runCatching { LockWidgetType.valueOf(arr.optString(i)) }
                        .getOrNull()?.let { widgets.add(it) }
                }
            }

            GlassSettings(
                lockWallpaperId = root.optString("lockWallpaperId", "builtin_aurora"),
                homeWallpaperId = root.optString("homeWallpaperId", "builtin_aurora"),
                linkWallpapers = root.optBoolean("linkWallpapers", true),
                clockFontStyle = runCatching {
                    ClockFontStyle.valueOf(root.optString("clockFontStyle", "ROUNDED"))
                }.getOrDefault(ClockFontStyle.ROUNDED),
                glassIntensity = runCatching {
                    GlassIntensity.valueOf(root.optString("glassIntensity", "LIQUID"))
                }.getOrDefault(GlassIntensity.LIQUID),
                clockTint = runCatching {
                    ClockTintOption.valueOf(root.optString("clockTint", "ADAPTIVE"))
                }.getOrDefault(ClockTintOption.ADAPTIVE),
                clockScale = root.optDouble("clockScale", 1.0).toFloat().coerceIn(0.8f, 1.25f),
                showSeconds = root.optBoolean("showSeconds", false),
                use24Hour = root.optBoolean("use24Hour", false),
                homeBlurAmount = root.optDouble("homeBlurAmount", 14.0).toFloat().coerceIn(0f, 32f),
                parallaxEnabled = root.optBoolean("parallaxEnabled", true),
                showChargingIsland = root.optBoolean("showChargingIsland", true),
                pinnedDockPackages = dock.filter { it.isNotBlank() },
                pinnedHomePackages = home.filter { it.isNotBlank() },
                activeLockWidgets = widgets.ifEmpty {
                    listOf(
                        LockWidgetType.BATTERY_RING,
                        LockWidgetType.NEXT_ALARM,
                        LockWidgetType.PHOTO_MEMORY,
                        LockWidgetType.DEVICE_TEMP
                    )
                },
                customWallpapers = customList
            )
        }.getOrDefault(GlassSettings())
    }
}
