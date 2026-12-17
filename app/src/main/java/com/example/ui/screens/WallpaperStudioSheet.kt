package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.BatteryTelemetry
import com.example.model.ClockFontStyle
import com.example.model.ClockTintOption
import com.example.model.GlassIntensity
import com.example.model.GlassSettings
import com.example.model.LockWidgetType
import com.example.model.WallpaperItem
import com.example.model.WallpaperSource
import com.example.model.WallpaperTarget
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassClock
import com.example.ui.components.LiquidGlassPill
import com.example.ui.theme.ChargingEmerald
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.PlusJakartaFontFamily
import java.io.File

@Composable
fun WallpaperStudioSheet(
    settings: GlassSettings,
    allWallpapers: List<WallpaperItem>,
    activeLockWallpaper: WallpaperItem,
    activeHomeWallpaper: WallpaperItem,
    battery: BatteryTelemetry,
    nextAlarmText: String,
    isApplyingWallpaper: Boolean,
    onPickPhotos: (WallpaperTarget) -> Unit,
    onSelectWallpaper: (String, WallpaperTarget) -> Unit,
    onDeleteCustomWallpaper: (WallpaperItem) -> Unit,
    onApplySystemWallpaper: (WallpaperTarget) -> Unit,
    onSetClockFont: (ClockFontStyle) -> Unit,
    onSetGlassIntensity: (GlassIntensity) -> Unit,
    onSetClockTint: (ClockTintOption) -> Unit,
    onSetClockScale: (Float) -> Unit,
    onToggleShowSeconds: () -> Unit,
    onToggleUse24Hour: () -> Unit,
    onSetHomeBlur: (Float) -> Unit,
    onToggleParallax: () -> Unit,
    onToggleChargingIsland: () -> Unit,
    onToggleLinkWallpapers: () -> Unit,
    onToggleLockWidget: (LockWidgetType) -> Unit,
    onOpenDefaultLauncher: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    var editingTarget by remember(settings.linkWallpapers) {
        mutableStateOf(if (settings.linkWallpapers) WallpaperTarget.BOTH else WallpaperTarget.LOCK)
    }

    val previewWallpaper = if (editingTarget == WallpaperTarget.HOME && !settings.linkWallpapers) {
        activeHomeWallpaper
    } else {
        activeLockWallpaper
    }
    val adaptiveAccent = Color(previewWallpaper.accentColorArgb)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.25f))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Studio Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Liquid Glass Studio",
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                    Text(
                        text = "Customize wallpaper, clock & widgets",
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }

                LiquidGlassPill(
                    tint = LiquidCyan,
                    glassOpacity = 0.30f,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    onClick = onClose,
                    modifier = Modifier.testTag("studio_done_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Done",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Done",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Live Liquid Glass Clock Preview Area (shows directly over current wallpaper!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassClock(
                    fontStyle = settings.clockFontStyle,
                    intensity = settings.glassIntensity,
                    tintOption = settings.clockTint,
                    adaptiveAccent = adaptiveAccent,
                    clockScale = (settings.clockScale * 0.78f).coerceAtLeast(0.68f),
                    showSeconds = settings.showSeconds,
                    use24Hour = settings.use24Hour,
                    battery = battery,
                    nextAlarmText = nextAlarmText,
                    parallaxOffset = Offset.Zero
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Scrollable Studio Controls Sheet
            LiquidGlassCard(
                shape = RoundedCornerShape(30.dp),
                tint = adaptiveAccent,
                glassOpacity = 0.28f,
                borderAlpha = 0.55f,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. My Photos & Wallpapers Section
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Wallpapers & My Images",
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )

                            LiquidGlassPill(
                                tint = LiquidCyan,
                                glassOpacity = 0.34f,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                onClick = { onPickPhotos(editingTarget) },
                                modifier = Modifier.testTag("studio_add_photos_button")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = "Add my photos",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Add My Photos",
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Target selector: Link Both vs Lock vs Home
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LiquidGlassPill(
                                tint = if (settings.linkWallpapers) LiquidCyan else Color.White,
                                glassOpacity = if (settings.linkWallpapers) 0.30f else 0.12f,
                                onClick = onToggleLinkWallpapers
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (settings.linkWallpapers) Icons.Rounded.Link else Icons.Rounded.LinkOff,
                                        contentDescription = "Link wallpapers",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (settings.linkWallpapers) "Linked Pair" else "Separate",
                                        fontFamily = PlusJakartaFontFamily,
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                }
                            }

                            if (!settings.linkWallpapers) {
                                listOf(WallpaperTarget.LOCK, WallpaperTarget.HOME).forEach { t ->
                                    val sel = editingTarget == t
                                    LiquidGlassPill(
                                        tint = if (sel) LiquidCyan else Color.White,
                                        glassOpacity = if (sel) 0.34f else 0.12f,
                                        onClick = { editingTarget = t }
                                    ) {
                                        Text(
                                            text = t.label,
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        // Wallpaper Carousel
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(allWallpapers, key = { it.id }) { item ->
                                val isSelected = when (editingTarget) {
                                    WallpaperTarget.HOME -> activeHomeWallpaper.id == item.id
                                    else -> activeLockWallpaper.id == item.id
                                }
                                WallpaperThumbnailCard(
                                    item = item,
                                    isSelected = isSelected,
                                    onSelect = { onSelectWallpaper(item.id, editingTarget) },
                                    onDelete = if (item.isCustom) {
                                        { onDeleteCustomWallpaper(item) }
                                    } else null
                                )
                            }
                        }

                        // Apply to Android System Wallpaper Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LiquidGlassPill(
                                tint = ChargingEmerald,
                                glassOpacity = 0.28f,
                                onClick = {
                                    if (!isApplyingWallpaper) onApplySystemWallpaper(WallpaperTarget.BOTH)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("studio_apply_system_wallpaper")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isApplyingWallpaper) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Wallpaper,
                                            contentDescription = "Apply system wallpaper",
                                            tint = ChargingEmerald,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Set System Wallpaper",
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp,
                                        color = Color.White
                                    )
                                }
                            }

                            LiquidGlassPill(
                                tint = Color.White,
                                glassOpacity = 0.16f,
                                onClick = onOpenDefaultLauncher,
                                modifier = Modifier.testTag("studio_default_launcher_button")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Home,
                                        contentDescription = "Default Launcher",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Default Home",
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // 2. Liquid Glass Clock Typography & Refraction
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Liquid Glass Time",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ClockFontStyle.entries.forEach { font ->
                                val selected = settings.clockFontStyle == font
                                LiquidGlassPill(
                                    tint = if (selected) LiquidCyan else Color.White,
                                    glassOpacity = if (selected) 0.34f else 0.12f,
                                    onClick = { onSetClockFont(font) }
                                ) {
                                    Text(
                                        text = font.displayName,
                                        fontFamily = font.fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Glass Intensity Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassIntensity.entries.forEach { level ->
                                val selected = settings.glassIntensity == level
                                LiquidGlassPill(
                                    tint = if (selected) LiquidCyan else Color.White,
                                    glassOpacity = if (selected) 0.32f else 0.12f,
                                    onClick = { onSetGlassIntensity(level) }
                                ) {
                                    Text(
                                        text = level.displayName,
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Tint Palette Circles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ClockTintOption.entries.forEach { option ->
                                val swatchColor = if (option == ClockTintOption.ADAPTIVE) adaptiveAccent else option.color
                                val selected = settings.clockTint == option
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { onSetClockTint(option) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                            .border(
                                                width = if (selected) 2.5.dp else 1.dp,
                                                color = if (selected) Color.White else Color.White.copy(alpha = 0.35f),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = option.displayName,
                                                tint = Color(0xFF06101F),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Clock Size Slider
                        Column {
                            Text(
                                text = "Clock Scale (${(settings.clockScale * 100).toInt()}%)",
                                fontFamily = PlusJakartaFontFamily,
                                fontSize = 12.5.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Slider(
                                value = settings.clockScale,
                                onValueChange = onSetClockScale,
                                valueRange = 0.8f..1.25f,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.White,
                                    activeTrackColor = LiquidCyan,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                                )
                            )
                        }
                    }

                    // 3. Lock Widgets & Depth/Motion Switches
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Lock Widgets & Glass Motion",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LockWidgetType.entries.forEach { widget ->
                                val active = widget in settings.activeLockWidgets
                                LiquidGlassPill(
                                    tint = if (active) ChargingEmerald else Color.White,
                                    glassOpacity = if (active) 0.30f else 0.12f,
                                    onClick = { onToggleLockWidget(widget) }
                                ) {
                                    Text(
                                        text = widget.label,
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Column {
                            Text(
                                text = "Home Screen Glass Blur (${settings.homeBlurAmount.toInt()}dp)",
                                fontFamily = PlusJakartaFontFamily,
                                fontSize = 12.5.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Slider(
                                value = settings.homeBlurAmount,
                                onValueChange = onSetHomeBlur,
                                valueRange = 0f..28f,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.White,
                                    activeTrackColor = LiquidCyan,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                                )
                            )
                        }

                        StudioSwitchRow("3D Parallax Tilt", settings.parallaxEnabled, onToggleParallax)
                        StudioSwitchRow("Charging Dynamic Pill", settings.showChargingIsland, onToggleChargingIsland)
                        StudioSwitchRow("Show Live Seconds", settings.showSeconds, onToggleShowSeconds)
                        StudioSwitchRow("24-Hour Clock", settings.use24Hour, onToggleUse24Hour)
                    }
                }
            }
        }
    }
}

@Composable
private fun WallpaperThumbnailCard(
    item: WallpaperItem,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Box(
        modifier = Modifier
            .size(width = 92.dp, height = 148.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) LiquidCyan else Color.White.copy(alpha = 0.32f),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onSelect)
    ) {
        when (val src = item.source) {
            is WallpaperSource.BuiltIn -> Image(
                painter = painterResource(id = src.resId),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            is WallpaperSource.CustomFile -> AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(File(src.path))
                    .crossfade(true)
                    .build(),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (onDelete != null) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Delete photo",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 6.dp, vertical = 5.dp)
        ) {
            Text(
                text = item.title,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 10.5.sp,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StudioSwitchRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.5.sp,
            color = Color.White
        )
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = LiquidCyan,
                uncheckedThumbColor = Color.White.copy(alpha = 0.8f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.20f)
            )
        )
    }
}
