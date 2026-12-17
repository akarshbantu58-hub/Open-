package com.example.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.WallpaperItem
import com.example.model.WallpaperSource
import java.io.File

@Composable
fun WallpaperBackground(
    wallpaper: WallpaperItem,
    parallaxOffset: Offset,
    parallaxEnabled: Boolean,
    blurRadiusDp: Float,
    dimAlpha: Float = 0.16f,
    modifier: Modifier = Modifier
) {
    val tx by animateFloatAsState(
        targetValue = if (parallaxEnabled) parallaxOffset.x else 0f,
        animationSpec = spring(stiffness = 180f, dampingRatio = 0.85f),
        label = "parallaxX"
    )
    val ty by animateFloatAsState(
        targetValue = if (parallaxEnabled) parallaxOffset.y else 0f,
        animationSpec = spring(stiffness = 180f, dampingRatio = 0.85f),
        label = "parallaxY"
    )

    val graphicsModifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
            val scale = if (parallaxEnabled) 1.09f else 1.02f
            scaleX = scale
            scaleY = scale
            translationX = tx
            translationY = ty
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadiusDp > 0.5f) {
                val px = blurRadiusDp * density
                renderEffect = RenderEffect
                    .createBlurEffect(px, px, Shader.TileMode.CLAMP)
                    .asComposeRenderEffect()
            }
        }

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF060914))) {
        when (val src = wallpaper.source) {
            is WallpaperSource.BuiltIn -> {
                Image(
                    painter = painterResource(id = src.resId),
                    contentDescription = wallpaper.title,
                    contentScale = ContentScale.Crop,
                    modifier = graphicsModifier
                )
            }
            is WallpaperSource.CustomFile -> {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(File(src.path))
                        .crossfade(300)
                        .build(),
                    contentDescription = wallpaper.title,
                    contentScale = ContentScale.Crop,
                    modifier = graphicsModifier
                )
            }
        }

        // Frosted fallback scrim for API < 31 when blur is requested, plus subtle legibility vignette
        val fallbackBlurScrim = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S && blurRadiusDp > 1f) {
            (blurRadiusDp / 40f).coerceIn(0f, 0.45f)
        } else 0f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = dimAlpha + 0.14f + fallbackBlurScrim),
                            Color.Black.copy(alpha = dimAlpha * 0.5f + fallbackBlurScrim),
                            Color.Black.copy(alpha = dimAlpha + 0.24f + fallbackBlurScrim)
                        )
                    )
                )
        )
    }
}
