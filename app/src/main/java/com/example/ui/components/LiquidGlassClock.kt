package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BatteryTelemetry
import com.example.model.ClockFontStyle
import com.example.model.ClockTintOption
import com.example.model.GlassIntensity
import com.example.ui.theme.ChargingEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LiquidGlassClock(
    fontStyle: ClockFontStyle,
    intensity: GlassIntensity,
    tintOption: ClockTintOption,
    adaptiveAccent: Color,
    clockScale: Float,
    showSeconds: Boolean,
    use24Hour: Boolean,
    battery: BatteryTelemetry,
    nextAlarmText: String,
    parallaxOffset: Offset,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val dateFormatter = remember { SimpleDateFormat("EEEE, MMM d", Locale.getDefault()) }
    val timePattern = if (use24Hour) "HH:mm" else "h:mm"
    val timeFormatter = remember(timePattern) { SimpleDateFormat(timePattern, Locale.getDefault()) }
    val secFormatter = remember { SimpleDateFormat("ss", Locale.getDefault()) }

    val dateObj = remember(nowMillis / 1000L) { Date(nowMillis) }
    val dateString = dateFormatter.format(dateObj)
    val timeString = timeFormatter.format(dateObj)
    val secondsString = secFormatter.format(dateObj)

    val effectiveTint = if (tintOption == ClockTintOption.ADAPTIVE) adaptiveAccent else tintOption.color
    val fontSizeSp = (86f * clockScale).sp

    val glassFillBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = intensity.fillAlphaTop),
            effectiveTint.copy(alpha = (intensity.fillAlphaTop + intensity.fillAlphaBottom) * 0.52f),
            Color.White.copy(alpha = intensity.fillAlphaBottom)
        )
    )

    val specularRimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = intensity.borderAlpha),
            effectiveTint.copy(alpha = intensity.borderAlpha * 0.65f),
            Color.White.copy(alpha = intensity.borderAlpha * 0.30f),
            Color.White.copy(alpha = intensity.borderAlpha * 0.85f)
        ),
        start = Offset(0f, 0f),
        end = Offset(420f + parallaxOffset.x * 4f, 420f + parallaxOffset.y * 4f)
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Date Header with subtle glass drop shadow
        Text(
            text = dateString,
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp,
            letterSpacing = 0.4.sp,
            color = Color.White.copy(alpha = 0.90f),
            style = TextStyle(
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.45f),
                    offset = Offset(0f, 2f),
                    blurRadius = 10f
                )
            )
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Sculpted Liquid Glass Time Numerals
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Layer 1: Ambient Glow + Soft Depth Shadow
                Text(
                    text = timeString,
                    fontFamily = fontStyle.fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSizeSp,
                    letterSpacing = (-2.5).sp,
                    color = effectiveTint.copy(alpha = 0.14f),
                    style = TextStyle(
                        shadow = Shadow(
                            color = effectiveTint.copy(alpha = intensity.glowAlpha),
                            offset = Offset(0f, 8f),
                            blurRadius = 42f
                        )
                    )
                )

                // Layer 2: Etched Liquid Glass Specular Rim Stroke
                Text(
                    text = timeString,
                    fontFamily = fontStyle.fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSizeSp,
                    letterSpacing = (-2.5).sp,
                    style = TextStyle(
                        brush = specularRimBrush,
                        drawStyle = Stroke(
                            width = 3.5f,
                            join = StrokeJoin.Round
                        )
                    )
                )

                // Layer 3: Translucent Glass Body Gradient
                Text(
                    text = timeString,
                    fontFamily = fontStyle.fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSizeSp,
                    letterSpacing = (-2.5).sp,
                    style = TextStyle(brush = glassFillBrush)
                )
            }

            if (showSeconds) {
                Spacer(modifier = Modifier.width(8.dp))
                LiquidGlassPill(
                    tint = effectiveTint,
                    glassOpacity = 0.20f,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    Text(
                        text = secondsString,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White.copy(alpha = 0.95f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Inline Glass Telemetry Pill (Alarm + Battery/Charging)
        LiquidGlassPill(
            tint = if (battery.effectiveCharging) ChargingEmerald else effectiveTint,
            glassOpacity = 0.14f,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = "Next alarm",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = nextAlarmText,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }

                Text(
                    text = "•",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.45f)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (battery.effectiveCharging) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Charging",
                            tint = ChargingEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "${battery.level}%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = if (battery.effectiveCharging) ChargingEmerald else Color.White.copy(alpha = 0.90f)
                    )
                }
            }
        }
    }
}
