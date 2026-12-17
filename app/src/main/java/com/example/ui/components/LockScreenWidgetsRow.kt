package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.BatteryTelemetry
import com.example.model.LockWidgetType
import com.example.model.WallpaperItem
import com.example.model.WallpaperSource
import com.example.ui.theme.AmberSunset
import com.example.ui.theme.ChargingEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.PlusJakartaFontFamily
import java.io.File

@Composable
fun LockScreenWidgetsRow(
    widgets: List<LockWidgetType>,
    battery: BatteryTelemetry,
    nextAlarmText: String,
    featuredPhoto: WallpaperItem,
    accentColor: Color,
    onWidgetTap: (LockWidgetType) -> Unit,
    modifier: Modifier = Modifier
) {
    if (widgets.isEmpty()) return

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        widgets.take(4).forEach { widget ->
            when (widget) {
                LockWidgetType.BATTERY_RING -> {
                    val ringColor = if (battery.effectiveCharging) ChargingEmerald else accentColor
                    LiquidGlassCard(
                        shape = CircleShape,
                        tint = ringColor,
                        glassOpacity = 0.18f,
                        contentPadding = PaddingValues(0.dp),
                        onClick = { onWidgetTap(widget) },
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(50.dp)) {
                                drawArc(
                                    color = Color.White.copy(alpha = 0.18f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = ringColor,
                                    startAngle = -90f,
                                    sweepAngle = (battery.level / 100f) * 360f,
                                    useCenter = false,
                                    style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (battery.effectiveCharging) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = "Charging",
                                        tint = ChargingEmerald,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                                Text(
                                    text = "${battery.level}%",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                LockWidgetType.NEXT_ALARM -> {
                    LiquidGlassCard(
                        shape = RoundedCornerShape(22.dp),
                        tint = AmberSunset,
                        glassOpacity = 0.16f,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        onClick = { onWidgetTap(widget) },
                        modifier = Modifier.size(width = 88.dp, height = 64.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Alarm,
                                contentDescription = "Next alarm",
                                tint = AmberSunset,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = nextAlarmText,
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }

                LockWidgetType.PHOTO_MEMORY -> {
                    LiquidGlassCard(
                        shape = RoundedCornerShape(20.dp),
                        tint = accentColor,
                        glassOpacity = 0.18f,
                        contentPadding = PaddingValues(3.dp),
                        onClick = { onWidgetTap(widget) },
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(17.dp))
                        ) {
                            when (val src = featuredPhoto.source) {
                                is WallpaperSource.BuiltIn -> Image(
                                    painter = painterResource(id = src.resId),
                                    contentDescription = featuredPhoto.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                is WallpaperSource.CustomFile -> AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(File(src.path))
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = featuredPhoto.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = "My Photos",
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                                    .size(14.dp)
                            )
                        }
                    }
                }

                LockWidgetType.DEVICE_TEMP -> {
                    LiquidGlassCard(
                        shape = CircleShape,
                        tint = LiquidCyan,
                        glassOpacity = 0.16f,
                        contentPadding = PaddingValues(0.dp),
                        onClick = { onWidgetTap(widget) },
                        modifier = Modifier.size(64.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Thermostat,
                                contentDescription = "Device temperature",
                                tint = LiquidCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${battery.temperatureC.toInt()}°C",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
