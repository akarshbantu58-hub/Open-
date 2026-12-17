package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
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
import com.example.model.GlassSettings
import com.example.model.LauncherApp
import com.example.model.WallpaperItem
import com.example.model.WallpaperSource
import com.example.model.WallpaperTarget
import com.example.ui.components.AppIconTile
import com.example.ui.components.ChargingDynamicPill
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.theme.ChargingEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.PlusJakartaFontFamily
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    settings: GlassSettings,
    homeWallpaper: WallpaperItem,
    allWallpapers: List<WallpaperItem>,
    homeApps: List<LauncherApp>,
    dockApps: List<LauncherApp>,
    battery: BatteryTelemetry,
    onLaunchApp: (String) -> Unit,
    onTogglePinDock: (String) -> Unit,
    onTogglePinHome: (String) -> Unit,
    onLockScreen: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenAppLibrary: () -> Unit,
    onPickPhoto: () -> Unit,
    onSelectWallpaper: (String, WallpaperTarget) -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = Color(homeWallpaper.accentColorArgb)
    var selectedAppForOptions by remember { mutableStateOf<LauncherApp?>(null) }

    // Split apps into Home Pages (Page 0 has widgets + 12 apps; subsequent pages have 20 apps)
    val pageChunks = remember(homeApps) {
        if (homeApps.isEmpty()) listOf(emptyList())
        else {
            val first = homeApps.take(12)
            val rest = homeApps.drop(12).chunked(20)
            listOf(first) + rest
        }
    }
    val pagerState = rememberPagerState(pageCount = { pageChunks.size })

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var accum = 0f
                detectVerticalDragGestures(
                    onDragStart = { accum = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        accum += dragAmount
                        if (accum > 110f) {
                            accum = 0f
                            onOpenControlCenter()
                        } else if (accum < -110f) {
                            accum = 0f
                            onOpenAppLibrary()
                        }
                    }
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Home Bar: Lock Pill | Charging Pill | Studio + Control Center
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassCard(
                    shape = CircleShape,
                    tint = accentColor,
                    glassOpacity = 0.16f,
                    contentPadding = PaddingValues(0.dp),
                    onClick = onLockScreen,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_lock_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Lock screen",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                if (settings.showChargingIsland) {
                    ChargingDynamicPill(
                        battery = battery,
                        accentColor = accentColor
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlassCard(
                        shape = CircleShape,
                        tint = accentColor,
                        glassOpacity = 0.16f,
                        contentPadding = PaddingValues(0.dp),
                        onClick = onOpenStudio,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_studio_button")
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = "Wallpaper studio",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    LiquidGlassCard(
                        shape = CircleShape,
                        tint = accentColor,
                        glassOpacity = 0.16f,
                        contentPadding = PaddingValues(0.dp),
                        onClick = onOpenControlCenter,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_control_center_button")
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Control center",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Paged iOS 27 Home Grid + Widgets
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val pageApps = pageChunks.getOrElse(page) { emptyList() }
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Top
                ) {
                    if (page == 0) {
                        HomeGlassWidgetsHeader(
                            settings = settings,
                            battery = battery,
                            allWallpapers = allWallpapers,
                            accentColor = accentColor,
                            onPickPhoto = onPickPhoto,
                            onOpenStudio = onOpenStudio,
                            onSelectWallpaper = { id -> onSelectWallpaper(id, WallpaperTarget.BOTH) }
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    if (pageApps.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            LiquidGlassCard(
                                tint = accentColor,
                                onClick = onOpenAppLibrary
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Rounded.Apps,
                                        contentDescription = "App Library",
                                        tint = Color.White,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Open App Library to pin apps",
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(pageApps, key = { it.packageName }) { app ->
                                AppIconTile(
                                    app = app,
                                    onClick = { onLaunchApp(app.packageName) },
                                    onLongClick = { selectedAppForOptions = app }
                                )
                            }
                        }
                    }
                }
            }

            // Page Dots + Spotlight Search Pill
            if (pageChunks.size > 1) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    repeat(pageChunks.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(if (active) 7.dp else 5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) Color.White else Color.White.copy(alpha = 0.35f)
                                )
                        )
                    }
                }
            }

            LiquidGlassPill(
                tint = accentColor,
                glassOpacity = 0.16f,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
                onClick = onOpenAppLibrary,
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .testTag("home_search_pill")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search apps",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Search & App Library",
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        color = Color.White.copy(alpha = 0.90f)
                    )
                }
            }

            // Floating iOS 27 Liquid Glass Dock
            LiquidGlassCard(
                shape = RoundedCornerShape(30.dp),
                tint = accentColor,
                glassOpacity = 0.22f,
                borderAlpha = 0.55f,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_liquid_dock")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dockApps.forEach { app ->
                        AppIconTile(
                            app = app,
                            showLabel = false,
                            iconSize = 54.dp,
                            onClick = { onLaunchApp(app.packageName) },
                            onLongClick = { selectedAppForOptions = app }
                        )
                    }
                    // Quick App Library Tile if dock has < 4
                    if (dockApps.size < 4) {
                        LiquidGlassCard(
                            shape = RoundedCornerShape(17.dp),
                            tint = LiquidCyan,
                            glassOpacity = 0.24f,
                            contentPadding = PaddingValues(0.dp),
                            onClick = onOpenAppLibrary,
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Apps,
                                    contentDescription = "All Apps",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedAppForOptions?.let { app ->
        val inDock = app.packageName in dockApps.map { it.packageName }
        AlertDialog(
            onDismissRequest = { selectedAppForOptions = null },
            title = { Text(app.label) },
            text = { Text("Manage ${app.label} on your GlassOS Home Screen.") },
            confirmButton = {
                TextButton(onClick = {
                    onTogglePinDock(app.packageName)
                    selectedAppForOptions = null
                }) {
                    Text(if (inDock) "Unpin from Dock" else "Pin to Dock")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onTogglePinHome(app.packageName)
                    selectedAppForOptions = null
                }) {
                    Text("Remove from Home")
                }
            }
        )
    }
}

@Composable
private fun HomeGlassWidgetsHeader(
    settings: GlassSettings,
    battery: BatteryTelemetry,
    allWallpapers: List<WallpaperItem>,
    accentColor: Color,
    onPickPhoto: () -> Unit,
    onOpenStudio: () -> Unit,
    onSelectWallpaper: (String) -> Unit
) {
    val photoPool = remember(allWallpapers, settings.customWallpapers) {
        if (settings.customWallpapers.isNotEmpty()) settings.customWallpapers else allWallpapers
    }
    var photoIdx by remember(photoPool.size) { mutableIntStateOf(0) }
    val activePhoto = photoPool.getOrNull(photoIdx % photoPool.size.coerceAtLeast(1)) ?: allWallpapers.first()

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val timeFmt = remember(settings.use24Hour) {
        SimpleDateFormat(if (settings.use24Hour) "HH:mm" else "h:mm", Locale.getDefault())
    }
    val dayFmt = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left 2x2 Glass Widget: My Photos Frame (cycles photos on tap!)
        LiquidGlassCard(
            shape = RoundedCornerShape(26.dp),
            tint = accentColor,
            glassOpacity = 0.20f,
            contentPadding = PaddingValues(6.dp),
            onClick = {
                if (photoPool.size > 1) {
                    photoIdx = (photoIdx + 1) % photoPool.size
                    onSelectWallpaper(photoPool[photoIdx].id)
                } else {
                    onPickPhoto()
                }
            },
            modifier = Modifier
                .weight(1f)
                .aspectRatio(1.12f)
                .testTag("home_photo_widget")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
            ) {
                when (val src = activePhoto.source) {
                    is WallpaperSource.BuiltIn -> Image(
                        painter = painterResource(id = src.resId),
                        contentDescription = activePhoto.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    is WallpaperSource.CustomFile -> AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(File(src.path))
                            .crossfade(true)
                            .build(),
                        contentDescription = activePhoto.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.62f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (settings.customWallpapers.isNotEmpty()) "My Photos" else "Featured",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = LiquidCyan
                        )
                        Text(
                            text = activePhoto.title,
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = "Add photo",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Right 2x2 Glass Widget: Liquid Glass Time & Power Health
        LiquidGlassCard(
            shape = RoundedCornerShape(26.dp),
            tint = if (battery.effectiveCharging) ChargingEmerald else accentColor,
            glassOpacity = 0.20f,
            contentPadding = PaddingValues(14.dp),
            onClick = onOpenStudio,
            modifier = Modifier
                .weight(1f)
                .aspectRatio(1.12f)
                .testTag("home_clock_widget")
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = dayFmt.format(Date(nowMillis)),
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                    Text(
                        text = timeFmt.format(Date(nowMillis)),
                        fontFamily = settings.clockFontStyle.fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        color = Color.White,
                        letterSpacing = (-1).sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (battery.effectiveCharging) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = "Charging",
                                tint = ChargingEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = "${battery.level}%",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (battery.effectiveCharging) ChargingEmerald else Color.White
                        )
                    }
                    Text(
                        text = "${battery.temperatureC.toInt()}°C",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
            }
        }
    }
}
