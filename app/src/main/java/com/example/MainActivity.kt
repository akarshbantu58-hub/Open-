package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.GlassScreenMode
import com.example.model.WallpaperTarget
import com.example.ui.components.LiquidGlassPill
import com.example.ui.components.WallpaperBackground
import com.example.ui.screens.AppLibrarySheet
import com.example.ui.screens.ControlCenterOverlay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.WallpaperStudioSheet
import com.example.ui.theme.GlassOSTheme
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.viewmodel.GlassLauncherViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            GlassOSTheme {
                GlassOSLauncherApp(
                    onUpdateWindowBrightness = { fraction ->
                        val lp = window.attributes
                        lp.screenBrightness = fraction.coerceIn(0.1f, 1.0f)
                        window.attributes = lp
                    }
                )
            }
        }
    }
}

@Composable
fun GlassOSLauncherApp(
    onUpdateWindowBrightness: (Float) -> Unit,
    viewModel: GlassLauncherViewModel = viewModel()
) {
    val screenMode by viewModel.screenMode.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val allWallpapers by viewModel.allWallpapers.collectAsStateWithLifecycle()
    val activeLockWallpaper by viewModel.activeLockWallpaper.collectAsStateWithLifecycle()
    val activeHomeWallpaper by viewModel.activeHomeWallpaper.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val dockApps by viewModel.dockApps.collectAsStateWithLifecycle()
    val homeApps by viewModel.homeApps.collectAsStateWithLifecycle()
    val battery by viewModel.battery.collectAsStateWithLifecycle()
    val parallaxOffset by viewModel.parallaxOffset.collectAsStateWithLifecycle()
    val isFlashlightOn by viewModel.isFlashlightOn.collectAsStateWithLifecycle()
    val nextAlarmText by viewModel.nextAlarmText.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val isNotificationAccessGranted by viewModel.isNotificationAccessGranted.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isApplyingWallpaper by viewModel.isApplyingWallpaper.collectAsStateWithLifecycle()
    val isStudioOpen by viewModel.isStudioOpen.collectAsStateWithLifecycle()
    val isControlCenterOpen by viewModel.isControlCenterOpen.collectAsStateWithLifecycle()
    val isAppLibraryOpen by viewModel.isAppLibraryOpen.collectAsStateWithLifecycle()
    val mediaVolume by viewModel.mediaVolume.collectAsStateWithLifecycle()
    val brightness by viewModel.brightnessFraction.collectAsStateWithLifecycle()

    var pendingPhotoTarget by remember { mutableStateOf(WallpaperTarget.BOTH) }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importUserPhotos(uris, pendingPhotoTarget)
        }
    }

    // Refresh notification listener & alarm state on resume (e.g. returning from Settings)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemStates()
                viewModel.loadApps()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Back handler when Control Center or Home Screen is active
    BackHandler(enabled = isControlCenterOpen || screenMode == GlassScreenMode.HOME_SCREEN) {
        when {
            isControlCenterOpen -> viewModel.closeControlCenter()
            screenMode == GlassScreenMode.HOME_SCREEN -> viewModel.lockToLockScreen()
        }
    }

    val currentWallpaper = if (screenMode == GlassScreenMode.LOCK_SCREEN || isStudioOpen) {
        activeLockWallpaper
    } else {
        activeHomeWallpaper
    }

    val currentBlur = when {
        isStudioOpen -> 4f
        screenMode == GlassScreenMode.HOME_SCREEN -> settings.homeBlurAmount
        else -> 0f
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Persistent Edge-to-Edge Wallpaper Engine with 3D Parallax & RenderEffect Blur
        WallpaperBackground(
            wallpaper = currentWallpaper,
            parallaxOffset = parallaxOffset,
            parallaxEnabled = settings.parallaxEnabled,
            blurRadiusDp = currentBlur,
            dimAlpha = if (screenMode == GlassScreenMode.HOME_SCREEN) 0.22f else 0.14f
        )

        // Main Lock Screen <-> Home Screen Transition
        AnimatedContent(
            targetState = screenMode,
            transitionSpec = {
                if (targetState == GlassScreenMode.HOME_SCREEN) {
                    (fadeIn(tween(300)) + scaleIn(initialScale = 0.94f, animationSpec = tween(320))) togetherWith
                        (fadeOut(tween(240)) + slideOutVertically(animationSpec = tween(280)) { -it / 4 })
                } else {
                    (fadeIn(tween(300)) + slideInVertically(animationSpec = tween(300)) { -it / 4 }) togetherWith
                        (fadeOut(tween(240)) + scaleOut(targetScale = 0.94f, animationSpec = tween(260)))
                }
            },
            label = "screenModeTransition"
        ) { mode ->
            when (mode) {
                GlassScreenMode.LOCK_SCREEN -> {
                    LockScreen(
                        settings = settings,
                        lockWallpaper = activeLockWallpaper,
                        allWallpapers = allWallpapers,
                        battery = battery,
                        parallaxOffset = parallaxOffset,
                        nextAlarmText = nextAlarmText,
                        notifications = notifications,
                        isNotificationAccessGranted = isNotificationAccessGranted,
                        isFlashlightOn = isFlashlightOn,
                        onUnlock = viewModel::unlockToHome,
                        onOpenStudio = viewModel::openStudio,
                        onPickPhoto = {
                            pendingPhotoTarget = WallpaperTarget.LOCK
                            multiPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onToggleFlashlight = viewModel::toggleFlashlight,
                        onLaunchCamera = viewModel::launchCamera,
                        onToggleDemoCharging = viewModel::toggleDemoCharging,
                        onDismissNotification = viewModel::dismissNotification,
                        onOpenNotificationAccess = viewModel::openNotificationSettings,
                        onSendTestNotification = viewModel::sendLiveTestNotification
                    )
                }

                GlassScreenMode.HOME_SCREEN -> {
                    HomeScreen(
                        settings = settings,
                        homeWallpaper = activeHomeWallpaper,
                        allWallpapers = allWallpapers,
                        homeApps = homeApps,
                        dockApps = dockApps,
                        battery = battery,
                        onLaunchApp = viewModel::launchApp,
                        onTogglePinDock = viewModel::togglePinToDock,
                        onTogglePinHome = viewModel::togglePinToHome,
                        onLockScreen = viewModel::lockToLockScreen,
                        onOpenStudio = viewModel::openStudio,
                        onOpenControlCenter = viewModel::openControlCenter,
                        onOpenAppLibrary = viewModel::openAppLibrary,
                        onPickPhoto = {
                            pendingPhotoTarget = WallpaperTarget.BOTH
                            multiPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onSelectWallpaper = viewModel::selectWallpaper
                    )
                }
            }
        }

        // Control Center Overlay
        AnimatedVisibility(
            visible = isControlCenterOpen,
            enter = fadeIn(tween(220)) + slideInVertically(tween(260)) { -it / 3 },
            exit = fadeOut(tween(200)) + slideOutVertically(tween(220)) { -it / 3 }
        ) {
            ControlCenterOverlay(
                settings = settings,
                battery = battery,
                accentColor = Color(currentWallpaper.accentColorArgb),
                isFlashlightOn = isFlashlightOn,
                brightness = brightness,
                mediaVolume = mediaVolume,
                onClose = viewModel::closeControlCenter,
                onBrightnessChange = {
                    viewModel.setBrightness(it)
                    onUpdateWindowBrightness(it)
                },
                onMediaVolumeChange = viewModel::setMediaVolume,
                onToggleFlashlight = viewModel::toggleFlashlight,
                onToggleDemoCharging = viewModel::toggleDemoCharging,
                onToggleParallax = viewModel::toggleParallax,
                onOpenStudio = viewModel::openStudio,
                onLockScreen = viewModel::lockToLockScreen,
                onOpenWifi = viewModel::openWifiSettings,
                onOpenBluetooth = viewModel::openBluetoothSettings,
                onOpenDefaultHome = viewModel::openDefaultLauncherSettings,
                onOpenSystemSettings = viewModel::openSystemSettings
            )
        }

        // App Library & Spotlight Search Sheet
        AnimatedVisibility(
            visible = isAppLibraryOpen,
            enter = fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 2 },
            exit = fadeOut(tween(200)) + slideOutVertically(tween(220)) { it / 2 }
        ) {
            AppLibrarySheet(
                apps = installedApps,
                settings = settings,
                accentColor = Color(currentWallpaper.accentColorArgb),
                onLaunchApp = viewModel::launchApp,
                onTogglePinHome = viewModel::togglePinToHome,
                onTogglePinDock = viewModel::togglePinToDock,
                onClose = viewModel::closeAppLibrary
            )
        }

        // Liquid Glass Wallpaper & Clock Studio
        AnimatedVisibility(
            visible = isStudioOpen,
            enter = fadeIn(tween(240)) + slideInVertically(tween(280)) { it / 3 },
            exit = fadeOut(tween(200)) + slideOutVertically(tween(240)) { it / 3 }
        ) {
            WallpaperStudioSheet(
                settings = settings,
                allWallpapers = allWallpapers,
                activeLockWallpaper = activeLockWallpaper,
                activeHomeWallpaper = activeHomeWallpaper,
                battery = battery,
                nextAlarmText = nextAlarmText,
                isApplyingWallpaper = isApplyingWallpaper,
                onPickPhotos = { target ->
                    pendingPhotoTarget = target
                    multiPhotoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onSelectWallpaper = viewModel::selectWallpaper,
                onDeleteCustomWallpaper = viewModel::deleteCustomWallpaper,
                onApplySystemWallpaper = viewModel::applyToAndroidSystemWallpaper,
                onSetClockFont = viewModel::setClockFont,
                onSetGlassIntensity = viewModel::setGlassIntensity,
                onSetClockTint = viewModel::setClockTint,
                onSetClockScale = viewModel::setClockScale,
                onToggleShowSeconds = viewModel::toggleShowSeconds,
                onToggleUse24Hour = viewModel::toggleUse24Hour,
                onSetHomeBlur = viewModel::setHomeBlur,
                onToggleParallax = viewModel::toggleParallax,
                onToggleChargingIsland = viewModel::toggleChargingIsland,
                onToggleLinkWallpapers = viewModel::toggleLinkWallpapers,
                onToggleLockWidget = viewModel::toggleLockWidget,
                onOpenDefaultLauncher = viewModel::openDefaultLauncherSettings,
                onClose = viewModel::closeStudio
            )
        }

        // Floating Liquid Glass Status Toast
        AnimatedVisibility(
            visible = statusMessage != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 84.dp)
        ) {
            statusMessage?.let { msg ->
                LiquidGlassPill(
                    tint = LiquidCyan,
                    glassOpacity = 0.34f,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    onClick = viewModel::clearStatusMessage
                ) {
                    Text(
                        text = msg,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}
