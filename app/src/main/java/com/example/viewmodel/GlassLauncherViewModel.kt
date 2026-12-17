package com.example.viewmodel

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.geometry.Offset
import androidx.core.app.NotificationCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.GlassPreferencesRepository
import com.example.data.InstalledAppsRepository
import com.example.data.WallpaperRepository
import com.example.model.BatteryTelemetry
import com.example.model.ClockFontStyle
import com.example.model.ClockTintOption
import com.example.model.GlassIntensity
import com.example.model.GlassScreenMode
import com.example.model.GlassSettings
import com.example.model.LauncherApp
import com.example.model.LiveNotification
import com.example.model.LockWidgetType
import com.example.model.WallpaperItem
import com.example.model.WallpaperTarget
import com.example.service.DeviceTelemetryMonitor
import com.example.service.NotificationFeedBridge
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GlassLauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val wallpaperRepo = WallpaperRepository(appContext)
    private val appsRepo = InstalledAppsRepository(appContext)
    private val prefsRepo = GlassPreferencesRepository(appContext)
    val telemetryMonitor = DeviceTelemetryMonitor(appContext)

    private val _screenMode = MutableStateFlow(GlassScreenMode.LOCK_SCREEN)
    val screenMode: StateFlow<GlassScreenMode> = _screenMode.asStateFlow()

    private val _isStudioOpen = MutableStateFlow(false)
    val isStudioOpen: StateFlow<Boolean> = _isStudioOpen.asStateFlow()

    private val _isControlCenterOpen = MutableStateFlow(false)
    val isControlCenterOpen: StateFlow<Boolean> = _isControlCenterOpen.asStateFlow()

    private val _isAppLibraryOpen = MutableStateFlow(false)
    val isAppLibraryOpen: StateFlow<Boolean> = _isAppLibraryOpen.asStateFlow()

    private val _installedApps = MutableStateFlow<List<LauncherApp>>(emptyList())
    val installedApps: StateFlow<List<LauncherApp>> = _installedApps.asStateFlow()

    private val _isNotificationAccessGranted = MutableStateFlow(
        NotificationFeedBridge.isNotificationAccessEnabled(appContext)
    )
    val isNotificationAccessGranted: StateFlow<Boolean> = _isNotificationAccessGranted.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isApplyingWallpaper = MutableStateFlow(false)
    val isApplyingWallpaper: StateFlow<Boolean> = _isApplyingWallpaper.asStateFlow()

    private val _mediaVolume = MutableStateFlow(telemetryMonitor.getMusicVolumeFraction())
    val mediaVolume: StateFlow<Float> = _mediaVolume.asStateFlow()

    private val _brightnessFraction = MutableStateFlow(0.82f)
    val brightnessFraction: StateFlow<Float> = _brightnessFraction.asStateFlow()

    val settings: StateFlow<GlassSettings> = prefsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, GlassSettings())

    val allWallpapers: StateFlow<List<WallpaperItem>> = settings
        .map { it.customWallpapers + wallpaperRepo.builtInWallpapers }
        .stateIn(viewModelScope, SharingStarted.Eagerly, wallpaperRepo.builtInWallpapers)

    val activeLockWallpaper: StateFlow<WallpaperItem> = combine(settings, allWallpapers) { s, list ->
        list.firstOrNull { it.id == s.lockWallpaperId } ?: wallpaperRepo.builtInWallpapers.first()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, wallpaperRepo.builtInWallpapers.first())

    val activeHomeWallpaper: StateFlow<WallpaperItem> = combine(settings, allWallpapers) { s, list ->
        val targetId = if (s.linkWallpapers) s.lockWallpaperId else s.homeWallpaperId
        list.firstOrNull { it.id == targetId } ?: wallpaperRepo.builtInWallpapers.first()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, wallpaperRepo.builtInWallpapers.first())

    val dockApps: StateFlow<List<LauncherApp>> = combine(installedApps, settings) { apps, s ->
        if (apps.isEmpty()) emptyList()
        else {
            val map = apps.associateBy { it.packageName }
            val pinned = s.pinnedDockPackages.mapNotNull { map[it] }
            if (pinned.isNotEmpty()) pinned.take(4)
            else appsRepo.pickDefaultDockPackages(apps).mapNotNull { map[it] }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val homeApps: StateFlow<List<LauncherApp>> = combine(installedApps, settings, dockApps) { apps, s, dock ->
        if (apps.isEmpty()) emptyList()
        else {
            val dockSet = dock.map { it.packageName }.toSet()
            val map = apps.associateBy { it.packageName }
            val pinned = s.pinnedHomePackages.mapNotNull { map[it] }.filter { it.packageName !in dockSet }
            if (pinned.isNotEmpty()) pinned
            else apps.filter { it.packageName !in dockSet }.take(24)
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val battery: StateFlow<BatteryTelemetry> = telemetryMonitor.battery
    val parallaxOffset: StateFlow<Offset> = telemetryMonitor.parallaxOffset
    val isFlashlightOn: StateFlow<Boolean> = telemetryMonitor.isFlashlightOn
    val hasFlashlight: StateFlow<Boolean> = telemetryMonitor.hasFlashlight
    val nextAlarmText: StateFlow<String> = telemetryMonitor.nextAlarmText

    private val _inAppAlerts = MutableStateFlow<List<LiveNotification>>(emptyList())

    val notifications: StateFlow<List<LiveNotification>> = combine(
        NotificationFeedBridge.notifications,
        battery,
        _inAppAlerts
    ) { systemNotifs, bat, localAlerts ->
        val result = mutableListOf<LiveNotification>()
        if (bat.effectiveCharging) {
            val sourceTag = if (bat.isDemoChargingActive && !bat.isCharging) "Preview Charging" else bat.chargeSource
            result.add(
                LiveNotification(
                    key = "glassos_charging_live",
                    packageName = appContext.packageName,
                    appName = "GlassOS Power",
                    title = "Charging • ${bat.level}% ($sourceTag)",
                    text = "${String.format("%.1f", bat.temperatureC)}°C • ${bat.healthLabel} battery health",
                    timestampMillis = System.currentTimeMillis(),
                    isChargingAlert = true,
                    isOngoing = true
                )
            )
        }
        result.addAll(localAlerts)
        result.addAll(systemNotifs)
        result.distinctBy { it.key }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        loadApps()
        telemetryMonitor.start()
        createNotificationChannel()
    }

    override fun onCleared() {
        super.onCleared()
        telemetryMonitor.stop()
    }

    fun loadApps() {
        viewModelScope.launch {
            val loaded = appsRepo.loadLaunchableApps()
            _installedApps.value = loaded

            val current = prefsRepo.settingsFlow.first()
            if (current.pinnedDockPackages.isEmpty() && loaded.isNotEmpty()) {
                val defaults = appsRepo.pickDefaultDockPackages(loaded)
                val homeDefaults = loaded
                    .filter { it.packageName !in defaults }
                    .take(16)
                    .map { it.packageName }
                prefsRepo.saveSettings(
                    current.copy(
                        pinnedDockPackages = defaults,
                        pinnedHomePackages = homeDefaults
                    )
                )
            }
        }
    }

    fun refreshSystemStates() {
        _isNotificationAccessGranted.value = NotificationFeedBridge.isNotificationAccessEnabled(appContext)
        telemetryMonitor.refreshAlarm()
        _mediaVolume.value = telemetryMonitor.getMusicVolumeFraction()
    }

    fun unlockToHome() {
        _isControlCenterOpen.value = false
        _isStudioOpen.value = false
        _screenMode.value = GlassScreenMode.HOME_SCREEN
    }

    fun lockToLockScreen() {
        _isControlCenterOpen.value = false
        _isAppLibraryOpen.value = false
        _isStudioOpen.value = false
        _screenMode.value = GlassScreenMode.LOCK_SCREEN
    }

    fun openStudio() {
        _isControlCenterOpen.value = false
        _isAppLibraryOpen.value = false
        _isStudioOpen.value = true
    }

    fun closeStudio() {
        _isStudioOpen.value = false
    }

    fun openControlCenter() {
        _mediaVolume.value = telemetryMonitor.getMusicVolumeFraction()
        _isControlCenterOpen.value = true
    }

    fun closeControlCenter() {
        _isControlCenterOpen.value = false
    }

    fun openAppLibrary() {
        _isControlCenterOpen.value = false
        _isAppLibraryOpen.value = true
    }

    fun closeAppLibrary() {
        _isAppLibraryOpen.value = false
    }

    fun importUserPhotos(uris: List<Uri>, applyTarget: WallpaperTarget = WallpaperTarget.BOTH) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val imported = uris.mapNotNull { wallpaperRepo.importUserWallpaper(it) }
            if (imported.isEmpty()) {
                showStatus("Could not import selected photo")
                return@launch
            }
            val latestId = imported.last().id
            updateSettings { current ->
                val mergedCustom = (imported.reversed() + current.customWallpapers).take(20)
                when (applyTarget) {
                    WallpaperTarget.LOCK -> current.copy(
                        customWallpapers = mergedCustom,
                        lockWallpaperId = latestId
                    )
                    WallpaperTarget.HOME -> current.copy(
                        customWallpapers = mergedCustom,
                        linkWallpapers = false,
                        homeWallpaperId = latestId
                    )
                    WallpaperTarget.BOTH -> current.copy(
                        customWallpapers = mergedCustom,
                        linkWallpapers = true,
                        lockWallpaperId = latestId,
                        homeWallpaperId = latestId
                    )
                }
            }
            showStatus(
                if (imported.size == 1) "Added your photo to GlassOS"
                else "Added ${imported.size} photos to GlassOS"
            )
        }
    }

    fun selectWallpaper(wallpaperId: String, target: WallpaperTarget) {
        updateSettings { current ->
            when (target) {
                WallpaperTarget.LOCK -> current.copy(lockWallpaperId = wallpaperId)
                WallpaperTarget.HOME -> current.copy(
                    linkWallpapers = false,
                    homeWallpaperId = wallpaperId
                )
                WallpaperTarget.BOTH -> current.copy(
                    linkWallpapers = true,
                    lockWallpaperId = wallpaperId,
                    homeWallpaperId = wallpaperId
                )
            }
        }
    }

    fun deleteCustomWallpaper(item: WallpaperItem) {
        viewModelScope.launch {
            wallpaperRepo.deleteCustomWallpaper(item)
            updateSettings { current ->
                val remaining = current.customWallpapers.filterNot { it.id == item.id }
                val fallbackId = wallpaperRepo.builtInWallpapers.first().id
                current.copy(
                    customWallpapers = remaining,
                    lockWallpaperId = if (current.lockWallpaperId == item.id) fallbackId else current.lockWallpaperId,
                    homeWallpaperId = if (current.homeWallpaperId == item.id) fallbackId else current.homeWallpaperId
                )
            }
            showStatus("Removed photo")
        }
    }

    fun applyToAndroidSystemWallpaper(target: WallpaperTarget) {
        viewModelScope.launch {
            _isApplyingWallpaper.value = true
            val lockItem = activeLockWallpaper.value
            val homeItem = activeHomeWallpaper.value
            val ok = when (target) {
                WallpaperTarget.LOCK -> wallpaperRepo.applySystemWallpaper(lockItem, WallpaperTarget.LOCK)
                WallpaperTarget.HOME -> wallpaperRepo.applySystemWallpaper(homeItem, WallpaperTarget.HOME)
                WallpaperTarget.BOTH -> {
                    val a = wallpaperRepo.applySystemWallpaper(lockItem, WallpaperTarget.LOCK)
                    val b = wallpaperRepo.applySystemWallpaper(homeItem, WallpaperTarget.HOME)
                    a || b
                }
            }
            _isApplyingWallpaper.value = false
            showStatus(
                if (ok) "Applied to Android ${target.label}"
                else "Unable to set system wallpaper on this device"
            )
        }
    }

    fun setClockFont(style: ClockFontStyle) = updateSettings { it.copy(clockFontStyle = style) }
    fun setGlassIntensity(intensity: GlassIntensity) = updateSettings { it.copy(glassIntensity = intensity) }
    fun setClockTint(tint: ClockTintOption) = updateSettings { it.copy(clockTint = tint) }
    fun setClockScale(scale: Float) = updateSettings { it.copy(clockScale = scale.coerceIn(0.8f, 1.25f)) }
    fun toggleShowSeconds() = updateSettings { it.copy(showSeconds = !it.showSeconds) }
    fun toggleUse24Hour() = updateSettings { it.copy(use24Hour = !it.use24Hour) }
    fun setHomeBlur(amount: Float) = updateSettings { it.copy(homeBlurAmount = amount.coerceIn(0f, 30f)) }
    fun toggleParallax() = updateSettings { it.copy(parallaxEnabled = !it.parallaxEnabled) }
    fun toggleChargingIsland() = updateSettings { it.copy(showChargingIsland = !it.showChargingIsland) }
    fun toggleLinkWallpapers() = updateSettings { current ->
        val nextLink = !current.linkWallpapers
        current.copy(
            linkWallpapers = nextLink,
            homeWallpaperId = if (nextLink) current.lockWallpaperId else current.homeWallpaperId
        )
    }

    fun toggleLockWidget(widget: LockWidgetType) {
        updateSettings { current ->
            val exists = widget in current.activeLockWidgets
            val updated = if (exists) {
                current.activeLockWidgets.filterNot { it == widget }
            } else {
                (current.activeLockWidgets + widget).take(4)
            }
            current.copy(activeLockWidgets = updated)
        }
    }

    fun togglePinToDock(packageName: String) {
        updateSettings { current ->
            val list = current.pinnedDockPackages.toMutableList()
            if (packageName in list) {
                if (list.size > 1) list.remove(packageName)
            } else {
                if (list.size >= 4) list.removeAt(0)
                list.add(packageName)
            }
            current.copy(pinnedDockPackages = list)
        }
    }

    fun togglePinToHome(packageName: String) {
        updateSettings { current ->
            val list = current.pinnedHomePackages.toMutableList()
            if (packageName in list) {
                list.remove(packageName)
                showStatus("Removed from Home Screen")
            } else {
                list.add(packageName)
                showStatus("Pinned to Home Screen")
            }
            current.copy(pinnedHomePackages = list)
        }
    }

    fun launchApp(packageName: String) {
        val launched = appsRepo.launchApp(packageName)
        if (!launched) showStatus("App cannot be opened directly")
    }

    fun launchCamera() {
        val launched = appsRepo.launchCamera()
        if (!launched) showStatus("No camera app available")
    }

    fun toggleFlashlight() {
        val ok = telemetryMonitor.toggleFlashlight()
        if (!ok) showStatus("Flashlight unavailable on this device")
    }

    fun toggleDemoCharging() {
        val next = !battery.value.isDemoChargingActive
        telemetryMonitor.setDemoCharging(next)
        showStatus(if (next) "Charging preview active" else "Charging preview off")
    }

    fun dismissNotification(key: String) {
        if (key == "glassos_charging_live") {
            if (battery.value.isDemoChargingActive) {
                telemetryMonitor.setDemoCharging(false)
            }
            return
        }
        _inAppAlerts.value = _inAppAlerts.value.filterNot { it.key == key }
        NotificationFeedBridge.dismissFromLockScreen(key)
    }

    fun sendLiveTestNotification(hasPostPermission: Boolean) {
        val now = System.currentTimeMillis()
        val key = "glass_test_$now"
        if (hasPostPermission) {
            val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val notif = NotificationCompat.Builder(appContext, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("GlassOS Live Alert")
                .setContentText("Liquid Glass Lock Screen notifications are active.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()
            nm?.notify((now % 10000).toInt(), notif)
        }
        if (!_isNotificationAccessGranted.value) {
            val alert = LiveNotification(
                key = key,
                packageName = appContext.packageName,
                appName = "GlassOS",
                title = "Lock Screen Notification Preview",
                text = "Tap 'Live Access' above to mirror notifications from all your apps.",
                timestampMillis = now
            )
            _inAppAlerts.value = listOf(alert) + _inAppAlerts.value
        }
    }

    fun openNotificationSettings() {
        NotificationFeedBridge.openNotificationListenerSettings(appContext)
    }

    fun openDefaultLauncherSettings() {
        val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { appContext.startActivity(intent) }
            .onFailure { openSystemSettings() }
    }

    fun openWifiSettings() {
        val intent = Intent(Settings.ACTION_WIFI_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { appContext.startActivity(intent) }
    }

    fun openBluetoothSettings() {
        val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { appContext.startActivity(intent) }
    }

    fun openSystemSettings() {
        val intent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { appContext.startActivity(intent) }
    }

    fun setMediaVolume(fraction: Float) {
        _mediaVolume.value = fraction.coerceIn(0f, 1f)
        telemetryMonitor.setMusicVolumeFraction(fraction)
    }

    fun setBrightness(fraction: Float) {
        _brightnessFraction.value = fraction.coerceIn(0.08f, 1f)
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    private fun updateSettings(transform: (GlassSettings) -> GlassSettings) {
        viewModelScope.launch {
            val current = prefsRepo.settingsFlow.first()
            prefsRepo.saveSettings(transform(current))
        }
    }

    private fun showStatus(msg: String) {
        viewModelScope.launch {
            _statusMessage.value = msg
            delay(2800)
            if (_statusMessage.value == msg) {
                _statusMessage.value = null
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "GlassOS Lock Screen Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Displays interactive lock screen alerts and charging updates"
            }
            nm?.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val CHANNEL_ID = "glassos_alerts"
    }
}
