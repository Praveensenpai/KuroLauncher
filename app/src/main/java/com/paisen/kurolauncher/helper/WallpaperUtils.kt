package com.paisen.kurolauncher.helper

import android.app.WallpaperManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Point
import android.net.Uri
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.core.graphics.createBitmap
import com.paisen.kurolauncher.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.ceil
import kotlin.math.pow
import kotlin.math.sqrt

fun setDefaultPitchBlackWallpaper(context: Context) {
    var bitmap: Bitmap? = null
    try {
        val manager = WallpaperManager.getInstance(context)
        bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.default_wallpaper)
            ?: createBitmap(64, 64).apply { eraseColor(android.graphics.Color.BLACK) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            manager.setBitmap(bitmap, null, false, WallpaperManager.FLAG_SYSTEM)
            manager.setBitmap(bitmap, null, false, WallpaperManager.FLAG_LOCK)
        } else {
            manager.setBitmap(bitmap)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    } finally {
        if (bitmap != null && !bitmap.isRecycled) bitmap.recycle()
    }
}

fun setPlainWallpaper(context: Context, color: Int) {
    var bitmap: Bitmap? = null
    try {
        if (color == android.R.color.black) {
            setDefaultPitchBlackWallpaper(context)
            return
        }
        bitmap = createBitmap(64, 64)
        bitmap.eraseColor(context.getColor(color))
        val manager = WallpaperManager.getInstance(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            manager.setBitmap(bitmap, null, false, WallpaperManager.FLAG_SYSTEM)
            manager.setBitmap(bitmap, null, false, WallpaperManager.FLAG_LOCK)
        } else {
            manager.setBitmap(bitmap)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    } finally {
        if (bitmap != null && !bitmap.isRecycled) bitmap.recycle()
    }
}

internal fun calculateSampleSize(
    srcWidth: Int,
    srcHeight: Int,
    reqWidth: Int,
    reqHeight: Int,
): Int {
    if (srcWidth <= 0 || srcHeight <= 0 || reqWidth <= 0 || reqHeight <= 0) return 1
    var inSampleSize = 1
    if (srcHeight > reqHeight || srcWidth > reqWidth) {
        val halfHeight = srcHeight / 2
        val halfWidth = srcWidth / 2
        while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
            inSampleSize *= 2
        }
    }
    return inSampleSize
}

internal fun calculateTargetDimensions(
    srcWidth: Int,
    srcHeight: Int,
    reqWidth: Int,
    reqHeight: Int,
): Pair<Int, Int> {
    if (srcWidth <= 0 || srcHeight <= 0 || reqWidth <= 0 || reqHeight <= 0) {
        return Pair(reqWidth.coerceAtLeast(1), reqHeight.coerceAtLeast(1))
    }
    val scale = maxOf(reqWidth.toFloat() / srcWidth, reqHeight.toFloat() / srcHeight)
    if (scale >= 1f) return Pair(srcWidth, srcHeight)
    val targetWidth = ceil(srcWidth * scale).toInt().coerceAtLeast(1)
    val targetHeight = ceil(srcHeight * scale).toInt().coerceAtLeast(1)
    return Pair(targetWidth, targetHeight)
}

suspend fun getWallpaperBitmap(originalImage: Bitmap, width: Int, height: Int): Bitmap {
    return withContext(Dispatchers.IO) {
        val background = createBitmap(width, height)

        val originalWidth: Float = originalImage.width.toFloat()
        val originalHeight: Float = originalImage.height.toFloat()

        val canvas = Canvas(background)
        val heightScale: Float = height / originalHeight
        val widthScale: Float = width / originalWidth
        val scale = maxOf(heightScale, widthScale)

        val (xTranslation, yTranslation) = if (heightScale > widthScale)
            Pair((width - originalWidth * heightScale) / 2.0f, 0f)
        else
            Pair(0f, (height - originalHeight * widthScale) / 2.0f)

        val transformation = Matrix()
        transformation.postTranslate(xTranslation, yTranslation)
        transformation.preScale(scale, scale)

        val paint = Paint()
        paint.isFilterBitmap = true
        canvas.drawBitmap(originalImage, transformation, paint)

        background
    }
}

private fun decodeScaledBitmapFromUri(
    appContext: Context,
    uri: Uri,
    reqWidth: Int,
    reqHeight: Int,
): Bitmap? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(appContext.contentResolver, uri)
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val (targetW, targetH) = calculateTargetDimensions(
                info.size.width,
                info.size.height,
                reqWidth,
                reqHeight,
            )
            decoder.setTargetSize(targetW, targetH)
        }
    }

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    appContext.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, bounds)
    }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    val decodeOptions = BitmapFactory.Options().apply {
        inSampleSize = calculateSampleSize(bounds.outWidth, bounds.outHeight, reqWidth, reqHeight)
    }
    return appContext.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, decodeOptions)
    }
}

suspend fun setWallpaperFromUri(appContext: Context, uri: Uri): Boolean {
    return withContext(Dispatchers.IO) {
        if (appContext.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE && isTablet(appContext).not())
            return@withContext false

        val (width, height) = getScreenDimensions(appContext)
        if (width <= 0 || height <= 0) return@withContext false

        var originalImageBitmap: Bitmap? = null
        var scaledBitmap: Bitmap? = null
        try {
            originalImageBitmap = decodeScaledBitmapFromUri(appContext, uri, width, height)
                ?: return@withContext false

            scaledBitmap = getWallpaperBitmap(originalImageBitmap, width, height)
            val wallpaperManager = WallpaperManager.getInstance(appContext)
            wallpaperManager.setBitmap(scaledBitmap, null, false, WallpaperManager.FLAG_SYSTEM)
            wallpaperManager.setBitmap(scaledBitmap, null, false, WallpaperManager.FLAG_LOCK)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            if (scaledBitmap != null && scaledBitmap !== originalImageBitmap && !scaledBitmap.isRecycled) {
                scaledBitmap.recycle()
            }
            if (originalImageBitmap != null && !originalImageBitmap.isRecycled) {
                originalImageBitmap.recycle()
            }
        }
    }
}

fun getScreenDimensions(context: Context): Pair<Int, Int> {
    val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    val point = Point()
    windowManager.defaultDisplay.getRealSize(point)
    return Pair(point.x, point.y)
}

fun isTablet(context: Context): Boolean {
    val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    val metrics = DisplayMetrics()
    windowManager.defaultDisplay.getMetrics(metrics)
    val widthInches = metrics.widthPixels / metrics.xdpi
    val heightInches = metrics.heightPixels / metrics.ydpi
    val diagonalInches = sqrt(widthInches.toDouble().pow(2.0) + heightInches.toDouble().pow(2.0))
    return diagonalInches >= 7.0
}
