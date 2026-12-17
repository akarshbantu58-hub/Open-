package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BatteryTelemetry
import com.example.ui.theme.ChargingEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.PlusJakartaFontFamily
import kotlin.math.sin

@Composable
fun ChargingDynamicPill(
    battery: BatteryTelemetry,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val isCharging = battery.effectiveCharging

    val infiniteTransition = rememberInfiniteTransition(label = "chargingWave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    val pillTint = if (isCharging) ChargingEmerald else accentColor

    LiquidGlassCard(
        modifier = modifier
            .testTag("charging_dynamic_pill")
            .animateContentSize(animationSpec = spring(stiffness = 380f, dampingRatio = 0.78f))
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(if (expanded || isCharging) 28.dp else 999.dp),
        tint = pillTint,
        glassOpacity = if (isCharging) 0.28f else 0.18f,
        borderAlpha = if (isCharging) 0.75f else 0.45f,
        contentPadding = PaddingValues(
            horizontal = if (expanded || isCharging) 16.dp else 14.dp,
            vertical = if (expanded) 12.dp else 7.dp
        )
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            if (isCharging) ChargingEmerald.copy(alpha = 0.25f)
                            else Color.White.copy(alpha = 0.14f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isCharging) Icons.Rounded.Bolt else Icons.Rounded.BatteryStd,
                        contentDescription = "Battery status",
                        tint = if (isCharging) ChargingEmerald else Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }

                if (isCharging) {
                    Text(
                        text = if (battery.isDemoChargingActive && !battery.isCharging) "Charging Preview" else battery.chargeSource,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                } else {
                    Text(
                        text = "GlassOS",
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }

                Text(
                    text = "${battery.level}%",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (isCharging) ChargingEmerald else Color.White.copy(alpha = 0.9f)
                )
            }

            if (isCharging) {
                Spacer(modifier = Modifier.height(7.dp))
                // Liquid Energy Wave Progress Bar
                Box(
                    modifier = Modifier
                        .width(196.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.Black.copy(alpha = 0.35f))
                ) {
                    val progress = (battery.level / 100f).coerceIn(0.08f, 1f)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(8.dp)
                    ) {
                        val path = Path()
                        val midY = size.height * 0.5f
                        path.moveTo(0f, size.height)
                        path.lineTo(0f, midY)
                        val step = 6f
                        var x = 0f
                        while (x <= size.width + step) {
                            val y = midY + sin((x * 0.09f) + wavePhase) * 2.2f
                            path.lineTo(x, y)
                            x += step
                        }
                        path.lineTo(size.width, size.height)
                        path.close()
                        drawPath(
                            path = path,
                            brush = Brush.horizontalGradient(
                                colors = listOf(LiquidCyan, ChargingEmerald, Color(0xFFA7F3D0))
                            )
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Row(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .width(210.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Thermostat,
                            contentDescription = "Battery temperature",
                            tint = Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${String.format("%.1f", battery.temperatureC)}°C",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryChargingFull,
                            contentDescription = "Battery health",
                            tint = ChargingEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${battery.healthLabel} • ${battery.voltageMv}mV",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}
