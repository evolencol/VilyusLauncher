package com.evolencol.vilyuslauncher.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import java.io.File

/**
 * Renders either the live Android system wallpaper (index 0, transparent window),
 * a user-picked custom photo (index -1), or one of 6 built-in iOS 27 Liquid Glass wallpapers (1..6).
 */
@Composable
fun WallpaperBackground(
    wallpaperIndex: Int,
    wallpaperDim: Float,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customBitmap = remember(wallpaperIndex) {
        if (wallpaperIndex == -1) {
            val f = File(context.filesDir, "custom_wallpaper.jpg")
            if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
        } else null
    }

    Box(modifier = modifier.fillMaxSize()) {
        when {
            wallpaperIndex == -1 && customBitmap != null -> {
                Image(
                    bitmap = customBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            wallpaperIndex in 1..6 -> {
                ProceduralIosWallpaper(index = wallpaperIndex)
            }
            // index == 0: keep transparent so Android windowShowWallpaper shines directly behind icons!
        }

        if (wallpaperDim > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = wallpaperDim.coerceIn(0f, 0.7f)))
            )
        }
    }
}

@Composable
private fun ProceduralIosWallpaper(index: Int) {
    val palettes = remember {
        listOf(
            // 1: iOS 27 Aurora Blue
            listOf(Color(0xFF040B1A), Color(0xFF0D2E6B), Color(0xFF2F72E8), Color(0xFF6CD4FF)),
            // 2: Liquid Prism
            listOf(Color(0xFF140726), Color(0xFF471C8A), Color(0xFFB13CD9), Color(0xFF5CE1E6)),
            // 3: Solar Amber
            listOf(Color(0xFF1A0A08), Color(0xFF6F1F18), Color(0xFFD95B26), Color(0xFFFFC15E)),
            // 4: Emerald Glass
            listOf(Color(0xFF051814), Color(0xFF0A4D3E), Color(0xFF17A589), Color(0xFF7BE4C8)),
            // 5: Pearl Daylight
            listOf(Color(0xFFDCE8F8), Color(0xFFEFF3FB), Color(0xFFD5E4F7), Color(0xFFB6D2F5)),
            // 6: Graphite Titanium
            listOf(Color(0xFF09090B), Color(0xFF1D1F26), Color(0xFF333844), Color(0xFF565E70))
        )
    }
    val colors = palettes[(index - 1).coerceIn(0, palettes.lastIndex)]

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(colors[0], colors[1], colors[0])
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors[2].copy(alpha = 0.78f), Color.Transparent),
                center = Offset(size.width * 0.25f, size.height * 0.28f),
                radius = size.width * 0.9f
            ),
            radius = size.width * 0.9f,
            center = Offset(size.width * 0.25f, size.height * 0.28f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors[3].copy(alpha = 0.65f), Color.Transparent),
                center = Offset(size.width * 0.82f, size.height * 0.62f),
                radius = size.width * 0.85f
            ),
            radius = size.width * 0.85f,
            center = Offset(size.width * 0.82f, size.height * 0.62f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors[2].copy(alpha = 0.45f), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.92f),
                radius = size.width * 0.7f
            ),
            radius = size.width * 0.7f,
            center = Offset(size.width * 0.5f, size.height * 0.92f)
        )
    }
}
