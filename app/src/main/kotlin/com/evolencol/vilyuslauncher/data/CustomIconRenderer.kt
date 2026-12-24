package com.evolencol.vilyuslauncher.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

/**
 * Loads and caches app icons with priority:
 * 1) User-imported icon pack PNG (e.g. exported from Figma iOS 27 Icons)
 * 2) Native Android Adaptive/Launcher icon rasterized at high crispness for Moto Edge 60 Fusion (446ppi)
 */
object CustomIconRenderer {
    private val cache = LruCache<String, ImageBitmap>(180)
    private var packFilesMap: Map<String, File>? = null

    fun invalidatePackCache() {
        packFilesMap = null
        cache.evictAll()
    }

    private fun ensurePackIndex(context: Context): Map<String, File> {
        packFilesMap?.let { return it }
        val dir = File(context.filesDir, "imported_icon_pack")
        val map = if (dir.exists()) {
            dir.listFiles()?.associateBy { it.nameWithoutExtension.lowercase() }.orEmpty()
        } else emptyMap()
        packFilesMap = map
        return map
    }

    fun getAppIcon(context: Context, packageName: String, label: String): ImageBitmap? {
        if (packageName.startsWith("vilyus.builtin")) return null
        val key = packageName
        cache.get(key)?.let { return it }

        // 1. Check imported icon pack first (by package name or normalized app label)
        val pack = ensurePackIndex(context)
        val pkgKey = LauncherRepository.normalizeIconKey(packageName)
        val labelKey = LauncherRepository.normalizeIconKey(label)
        val packFile = pack[pkgKey] ?: pack[labelKey]
        if (packFile != null && packFile.exists()) {
            val bmp = BitmapFactory.decodeFile(packFile.absolutePath)
            if (bmp != null) {
                val img = bmp.asImageBitmap()
                cache.put(key, img)
                return img
            }
        }

        // 2. Fallback to Android application icon rasterized crisply
        return try {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            val bmp = drawableToBitmap(drawable, 192)
            val img = bmp.asImageBitmap()
            cache.put(key, img)
            img
        } catch (_: Exception) {
            null
        }
    }

    private fun drawableToBitmap(drawable: Drawable, size: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, size, size, true)
        }
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        if (drawable is AdaptiveIconDrawable) {
            val bg = drawable.background
            val fg = drawable.foreground
            bg?.setBounds(0, 0, size, size)
            bg?.draw(canvas)
            // Slightly inset foreground for authentic iOS squircle framing
            val pad = (size * -0.10f).toInt()
            fg?.setBounds(pad, pad, size - pad, size - pad)
            fg?.draw(canvas)
        } else {
            drawable.setBounds(0, 0, size, size)
            drawable.draw(canvas)
        }
        return bitmap
    }
}
