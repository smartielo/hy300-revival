package dev.hy300.revival.launcher

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import kotlin.math.min

class AppIconLoader(
    private val context: Context,
    private val iconSizePx: Int,
) {
    private val cache = object : LruCache<String, Bitmap>(1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount / 1024
    }

    fun load(packageName: String): Drawable? {
        val cached = cache.get(packageName)
        if (cached != null) return BitmapDrawable(context.resources, cached)
        val bitmap = runCatching {
            val source = context.packageManager.getApplicationIcon(packageName)
            rasterize(source)
        }.getOrNull() ?: return null
        cache.put(packageName, bitmap)
        return BitmapDrawable(context.resources, bitmap)
    }

    fun clear() = cache.evictAll()

    private fun rasterize(source: Drawable): Bitmap {
        val bitmap = Bitmap.createBitmap(iconSizePx, iconSizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val width = source.intrinsicWidth.takeIf { it > 0 } ?: iconSizePx
        val height = source.intrinsicHeight.takeIf { it > 0 } ?: iconSizePx
        val scale = min(iconSizePx.toFloat() / width, iconSizePx.toFloat() / height)
        val drawWidth = (width * scale).toInt()
        val drawHeight = (height * scale).toInt()
        val left = (iconSizePx - drawWidth) / 2
        val top = (iconSizePx - drawHeight) / 2
        source.setBounds(left, top, left + drawWidth, top + drawHeight)
        source.draw(canvas)
        return bitmap
    }
}
