package com.rekberyoimiya.widgetcuaca

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint

/** Garis terbit-terbenam dengan posisi matahari (siang) atau bulan (malam). */
fun sunTrack(width: Int, density: Float, now: Long, sunrise: Long, sunset: Long): Bitmap {
    val height = (14 * density).toInt()
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val progress = trackAt(now, sunrise, sunset)
    val radius = 6 * density
    val y = height / 2f
    val x = radius + (width - 2 * radius) * progress.fraction
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 3 * density
        strokeCap = Paint.Cap.ROUND
        color = 0x55FFFFFF
    }
    canvas.drawLine(radius, y, width - radius, y, paint)
    paint.color = if (progress.isDay) 0xFFFFD54F.toInt() else 0xFFDCE4FF.toInt()
    canvas.drawLine(radius, y, x, y, paint)
    canvas.drawCircle(x, y, radius, paint)
    return bitmap
}
