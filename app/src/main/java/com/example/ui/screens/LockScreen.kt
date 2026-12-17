package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.BatteryTelemetry
import com.example.model.GlassSettings
import com.example.model.LiveNotification
import com.example.model.LockWidgetType
import com.example.model.WallpaperItem
import com.example.ui.components.ChargingDynamicPill
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassClock
import com.example.ui.components.LiquidGlassPill
import com.example.ui.components.LockScreenWidgetsRow
import com.example.ui.theme.AmberSunset
import com.example.ui.theme.ChargingEmerald
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.PlusJakartaFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LockScreen(
    settings: GlassSettings,
    lockWallpaper: WallpaperItem,
    allWallpapers: List<WallpaperItem>,
    battery: BatteryTelemetry,
    parallaxOffset: Offset,
    nextAlarmText: String,
    notifications: List<LiveNotification>,
    isNotificationAccessGranted: Boolean,
    isFlashlightOn: Boolean,
    onUnlock: () -> Unit,
    onOpenStudio: () -> Unit,
    onPickPhoto: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onLaunchCamera: () -> Unit,
    onToggleDemoCharging: () -> Unit,
    onDismissNotification: (String) -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onSendTestNotification: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val adaptiveAccent = Color(lockWallpaper.accentColorArgb)

    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onSendTestNotification(granted)
    }

    val pulseTransition = rememberInfiniteTransition(label = "unlockHint")
    val arrowBounce by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrowBounce"
    )

    val featuredPhoto = remember(allWallpapers, settings.customWallpapers) {
        settings.customWallpapers.firstOrNull() ?: lockWallpaper
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onOpenStudio()
                }
            )
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (dragOffsetY < -140f) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUnlock()
                        }
                        dragOffsetY = 0f
                    },
                    onDragCancel = { dragOffsetY = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        val next = (dragOffsetY + dragAmount).coerceIn(-360f, 40f)
                        dragOffsetY = next
                    }
                )
            }
            .offset { IntOffset(0, (dragOffsetY * 0.45f).roundToInt()) }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Lock Screen Controls + Charging Dynamic Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassCard(
                    shape = CircleShape,
                    tint = adaptiveAccent,
                    glassOpacity = 0.16f,
                    contentPadding = PaddingValues(0.dp),
                    onClick = onOpenStudio,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("lock_open_studio_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Customize lock screen",
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                if (settings.showChargingIsland) {
                    ChargingDynamicPill(
                        battery = battery,
                        accentColor = adaptiveAccent
                    )
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }

                LiquidGlassCard(
                    shape = CircleShape,
                    tint = adaptiveAccent,
                    glassOpacity = 0.16f,
                    contentPadding = PaddingValues(0.dp),
                    onClick = onPickPhoto,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("lock_pick_photo_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = "Choose my wallpaper photo",
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Signature iOS 27 Liquid Glass Clock
            LiquidGlassClock(
                fontStyle = settings.clockFontStyle,
                intensity = settings.glassIntensity,
                tintOption = settings.clockTint,
                adaptiveAccent = adaptiveAccent,
                clockScale = settings.clockScale,
                showSeconds = settings.showSeconds,
                use24Hour = settings.use24Hour,
                battery = battery,
                nextAlarmText = nextAlarmText,
                parallaxOffset = parallaxOffset,
                modifier = Modifier.testTag("liquid_glass_clock")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Lock Screen Glass Widgets Row
            LockScreenWidgetsRow(
                widgets = settings.activeLockWidgets,
                battery = battery,
                nextAlarmText = nextAlarmText,
                featuredPhoto = featuredPhoto,
                accentColor = adaptiveAccent,
                onWidgetTap = { widget ->
                    when (widget) {
                        LockWidgetType.BATTERY_RING -> onToggleDemoCharging()
                        LockWidgetType.PHOTO_MEMORY -> onPickPhoto()
                        else -> onOpenStudio()
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Live Notifications & Charging Alerts Stack
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(notifications, key = { it.key }) { notif ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + slideInVertically { it / 2 },
                        exit = fadeOut()
                    ) {
                        NotificationGlassItem(
                            notification = notif,
                            accentColor = if (notif.isChargingAlert) ChargingEmerald else adaptiveAccent,
                            onDismiss = { onDismissNotification(notif.key) }
                        )
                    }
                }

                if (!isNotificationAccessGranted) {
                    item(key = "notif_access_prompt") {
                        LiquidGlassCard(
                            tint = adaptiveAccent,
                            glassOpacity = 0.16f,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = "Notifications",
                                        tint = LiquidCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Live Notifications",
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.5.sp,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Mirror real app & charging alerts here",
                                            fontFamily = PlusJakartaFontFamily,
                                            fontSize = 11.5.sp,
                                            color = Color.White.copy(alpha = 0.72f)
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    LiquidGlassPill(
                                        tint = LiquidCyan,
                                        glassOpacity = 0.24f,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                        onClick = {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                val granted = ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.POST_NOTIFICATIONS
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (granted) onSendTestNotification(true)
                                                else notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else {
                                                onSendTestNotification(true)
                                            }
                                        },
                                        modifier = Modifier.testTag("lock_test_alert_button")
                                    ) {
                                        Text(
                                            text = "Test",
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.5.sp,
                                            color = Color.White
                                        )
                                    }

                                    LiquidGlassPill(
                                        tint = Color.White,
                                        glassOpacity = 0.24f,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                        onClick = onOpenNotificationAccess,
                                        modifier = Modifier.testTag("lock_enable_notif_button")
                                    ) {
                                        Text(
                                            text = "Enable",
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.5.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Lock Screen Quick Actions & Unlock Trigger
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassCard(
                    shape = CircleShape,
                    tint = if (isFlashlightOn) AmberSunset else Color.White,
                    glassOpacity = if (isFlashlightOn) 0.36f else 0.16f,
                    contentPadding = PaddingValues(0.dp),
                    onClick = onToggleFlashlight,
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("lock_flashlight_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFlashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                            contentDescription = "Toggle flashlight",
                            tint = if (isFlashlightOn) AmberSunset else Color.White,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }

                LiquidGlassPill(
                    tint = adaptiveAccent,
                    glassOpacity = 0.20f,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUnlock()
                    },
                    modifier = Modifier.testTag("unlock_to_home_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Unlock",
                            tint = Color.White,
                            modifier = Modifier
                                .size(18.dp)
                                .offset(y = arrowBounce.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Swipe up or tap to unlock",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = Color.White
                        )
                    }
                }

                LiquidGlassCard(
                    shape = CircleShape,
                    tint = Color.White,
                    glassOpacity = 0.16f,
                    contentPadding = PaddingValues(0.dp),
                    onClick = onLaunchCamera,
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("lock_camera_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "Open camera",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .width(128.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.55f))
            )
        }
    }
}

@Composable
private fun NotificationGlassItem(
    notification: LiveNotification,
    accentColor: Color,
    onDismiss: () -> Unit
) {
    val relativeTime = remember(notification.timestampMillis) {
        DateUtils.getRelativeTimeSpanString(
            notification.timestampMillis,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS
        ).toString()
    }

    LiquidGlassCard(
        shape = RoundedCornerShape(24.dp),
        tint = accentColor,
        glassOpacity = if (notification.isChargingAlert) 0.24f else 0.18f,
        borderAlpha = if (notification.isChargingAlert) 0.70f else 0.45f,
        contentPadding = PaddingValues(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (notification.isChargingAlert) ChargingEmerald.copy(alpha = 0.24f)
                        else accentColor.copy(alpha = 0.22f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (notification.isChargingAlert) Icons.Rounded.Bolt else Icons.Rounded.NotificationsActive,
                    contentDescription = notification.appName,
                    tint = if (notification.isChargingAlert) ChargingEmerald else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notification.appName,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = relativeTime,
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.58f)
                    )
                }

                Text(
                    text = notification.title,
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (notification.text.isNotBlank()) {
                    Text(
                        text = notification.text,
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 12.5.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss notification",
                    tint = Color.White.copy(alpha = 0.70f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
