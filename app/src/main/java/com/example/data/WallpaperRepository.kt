package com.example.data

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.R
import com.example.model.WallpaperItem
import com.example.model.WallpaperSource
import com.example.model.WallpaperTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

class WallpaperRepository(private val context: Context) {

    val builtInWallpapers: List<WallpaperItem> = listOf(
        WallpaperItem(
            id = "builtin_aurora",
            title = "Liquid Aurora",
            source = WallpaperSource.BuiltIn(R.drawable.img_wall_liquid_aurora_1797519862041),
            accentColorArgb = 0xFF67E8F9L
        ),
        WallpaperItem(
            id = "builtin_dunes",
            title = "Prism Dunes",
            source = WallpaperSource.BuiltIn(R.drawable.img_wall_prism_dunes_1797519862368),
            accentColorArgb = 0xFFFDBA74L
        ),
        WallpaperItem(
            id = "builtin_emerald",
            title = "Abyssal Glass",
            source = WallpaperSource.BuiltIn(R.drawable.img_wall_emerald_depths_1797519861782),
            accentColorArgb = 0xFF5EEAD4L
        ),
        WallpaperItem(
            id = "builtin_crimson",
            title = "Crimson Silk",
            source = WallpaperSource.BuiltIn(R.drawable.img_wall_crimson_silk_1797519863863),
            accentColorArgb = 0xFFFDA4AFL
        )
    )

    private val customDir: File
        get() = File(context.filesDir, "wallpapers").apply { if (!exists()) mkdirs() }

    suspend fun importUserWallpaper(uri: Uri, labelPrefix: String = "My Photo"): WallpaperItem? =
        withContext(Dispatchers.IO) {
            runCatching {
                val id = "custom_${System.currentTimeMillis()}"
                val outFile = File(customDir, "$id.jpg")

                // Decode bounded bitmap to avoid OOM on huge camera photos while keeping sharp 1440px quality
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                }
                val maxDim = max(boundsOpts.outWidth, boundsOpts.outHeight).coerceAtLeast(1)
                var sample = 1
                while (maxDim / sample > 2200) sample *= 2

                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@withContext null

                FileOutputStream(outFile).use { fos ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 92, fos)
                }

                val accent = sampleDominantLuminousColor(bitmap)
                bitmap.recycle()

                val existingCount = customDir.listFiles()?.size ?: 1
                WallpaperItem(
                    id = id,
                    title = "$labelPrefix $existingCount",
                    source = WallpaperSource.CustomFile(outFile.absolutePath),
                    accentColorArgb = accent,
                    isCustom = true
                )
            }.getOrNull()
        }

    suspend fun deleteCustomWallpaper(item: WallpaperItem) = withContext(Dispatchers.IO) {
        val src = item.source
        if (src is WallpaperSource.CustomFile) {
            runCatching { File(src.path).delete() }
        }
    }

    suspend fun applySystemWallpaper(
        wallpaper: WallpaperItem,
        target: WallpaperTarget
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = loadWallpaperBitmap(wallpaper) ?: return@withContext false
            val wm = WallpaperManager.getInstance(context)
            val flags = when (target) {
                WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                WallpaperTarget.BOTH -> WallpaperManager.FLAG_LOCK or WallpaperManager.FLAG_SYSTEM
            }
            wm.setBitmap(bitmap, null, true, flags)
            bitmap.recycle()
            true
        }.getOrDefault(false)
    }

    private fun loadWallpaperBitmap(item: WallpaperItem): Bitmap? {
        return when (val src = item.source) {
            is WallpaperSource.BuiltIn -> BitmapFactory.decodeResource(context.resources, src.resId)
            is WallpaperSource.CustomFile -> BitmapFactory.decodeFile(src.path)
        }
    }

    private fun sampleDominantLuminousColor(bitmap: Bitmap): Long {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 0 || h <= 0) return 0xFFA5F3FCL

        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0L

        val stepX = (w / 16).coerceAtLeast(1)
        val stepY = (h / 16).coerceAtLeast(1)
        for (y in 0 until h step stepY) {
            for (x in 0 until w step stepX) {
                val pixel = bitmap.getPixel(x, y)
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF
                // Boost bright/saturated pixels for luminous liquid glass tinting
                val maxC = max(r, max(g, b))
                val minC = minOf(r, g, b)
                val weight = 1L + ((maxC - minC) / 32L)
                rSum += r * weight
                gSum += g * weight
                bSum += b * weight
                count += weight
            }
        }
        if (count == 0L) return 0xFFA5F3FCL

        val rAvg = ((rSum / count).toInt().coerceIn(90, 255) + 45).coerceAtMost(255)
        val gAvg = ((gSum / count).toInt().coerceIn(90, 255) + 45).coerceAtMost(255)
        val bAvg = ((bSum / count).toInt().coerceIn(90, 255) + 45).coerceAtMost(255)
        return (0xFFL shl 24) or (rAvg.toLong() shl 16) or (gAvg.toLong() shl 8) or bAvg.toLong()
    }
}
