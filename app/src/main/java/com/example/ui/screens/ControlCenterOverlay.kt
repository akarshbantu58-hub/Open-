package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BatteryTelemetry
import com.example.model.GlassSettings
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.AmberSunset
import com.example.ui.theme.ChargingEmerald
import com.example.ui.theme.GlacierBlue
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.PlusJakartaFontFamily

@Composable
fun ControlCenterOverlay(
    settings: GlassSettings,
    battery: BatteryTelemetry,
    accentColor: Color,
    isFlashlightOn: Boolean,
    brightness: Float,
    mediaVolume: Float,
    onClose: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onMediaVolumeChange: (Float) -> Unit,
    onToggleFlashlight: () -> Unit,
    onToggleDemoCharging: () -> Unit,
    onToggleParallax: () -> Unit,
    onOpenStudio: () -> Unit,
    onLockScreen: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenDefaultHome: () -> Unit,
    onOpenSystemSettings: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Control Center",
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = Color.White
                )

                LiquidGlassCard(
                    shape = CircleShape,
                    tint = accentColor,
                    glassOpacity = 0.22f,
                    contentPadding = PaddingValues(0.dp),
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_control_center_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Control Center",
                            tint = Color.White
                        )
                    }
                }
            }

            // Connectivity & System Shortcuts Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidGlassCard(
                    tint = GlacierBlue,
                    glassOpacity = 0.20f,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ControlIconPill(
                                icon = Icons.Rounded.Wifi,
                                label = "Wi-Fi",
                                active = true,
                                activeColor = GlacierBlue,
                                onClick = onOpenWifi
                            )
                            ControlIconPill(
                                icon = Icons.Rounded.Bluetooth,
                                label = "Bluetooth",
                                active = true,
                                activeColor = GlacierBlue,
                                onClick = onOpenBluetooth
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ControlIconPill(
                                icon = Icons.Rounded.Home,
                                label = "Set Home",
                                active = false,
                                activeColor = LiquidCyan,
                                onClick = onOpenDefaultHome
                            )
                            ControlIconPill(
                                icon = Icons.Rounded.Settings,
                                label = "Settings",
                                active = false,
                                activeColor = Color.White,
                                onClick = onOpenSystemSettings
                            )
                        }
                    }
                }

                // Right Column: Lock & Wallpaper Studio Quick Cards
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LiquidGlassCard(
                        tint = accentColor,
                        glassOpacity = 0.22f,
                        onClick = onOpenStudio,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cc_open_studio_card")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = "Wallpaper Studio",
                                tint = LiquidCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Wallpaper Studio",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "Photos & Liquid Clock",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                            }
                        }
                    }

                    LiquidGlassCard(
                        tint = Color.White,
                        glassOpacity = 0.18f,
                        onClick = onLockScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cc_lock_screen_card")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Lock Screen",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Lock Screen",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "Preview lock view",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                            }
                        }
                    }
                }
            }

            // Brightness & Media Volume Glass Sliders
            LiquidGlassCard(
                tint = accentColor,
                glassOpacity = 0.18f,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.BrightnessHigh,
                            contentDescription = "Screen brightness",
                            tint = AmberSunset,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Slider(
                            value = brightness,
                            onValueChange = onBrightnessChange,
                            valueRange = 0.15f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = AmberSunset,
                                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = "Media volume",
                            tint = LiquidCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Slider(
                            value = mediaVolume,
                            onValueChange = onMediaVolumeChange,
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = LiquidCyan,
                                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Feature Toggles Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ToggleTile(
                    icon = if (isFlashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    title = "Torch",
                    subtitle = if (isFlashlightOn) "On" else "Off",
                    active = isFlashlightOn,
                    activeColor = AmberSunset,
                    onClick = onToggleFlashlight,
                    modifier = Modifier.weight(1f)
                )

                ToggleTile(
                    icon = Icons.Rounded.Bolt,
                    title = "Charge Pill",
                    subtitle = if (battery.effectiveCharging) "${battery.level}% Active" else "Preview",
                    active = battery.effectiveCharging,
                    activeColor = ChargingEmerald,
                    onClick = onToggleDemoCharging,
                    modifier = Modifier.weight(1f)
                )

                ToggleTile(
                    icon = Icons.Rounded.Sensors,
                    title = "Parallax",
                    subtitle = if (settings.parallaxEnabled) "3D Tilt" else "Static",
                    active = settings.parallaxEnabled,
                    activeColor = LiquidCyan,
                    onClick = onToggleParallax,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ControlIconPill(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        LiquidGlassCard(
            shape = CircleShape,
            tint = if (active) activeColor else Color.White,
            glassOpacity = if (active) 0.42f else 0.14f,
            contentPadding = PaddingValues(0.dp),
            onClick = onClick,
            modifier = Modifier.size(48.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontFamily = PlusJakartaFontFamily,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun ToggleTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        shape = RoundedCornerShape(22.dp),
        tint = if (active) activeColor else Color.White,
        glassOpacity = if (active) 0.30f else 0.14f,
        contentPadding = PaddingValues(12.dp),
        onClick = onClick,
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (active) activeColor else Color.White,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontFamily = PlusJakartaFontFamily,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}
