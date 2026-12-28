package com.rekberyoimiya.widgetcuaca

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader

/** Pemandangan: langit, matahari/bulan sesuai jam, dan tiga lapis bukit. */
fun scene(
    width: Int,
    height: Int,
    condition: Condition,
    phase: Phase,
    track: Track?,
    corner: Float = 0f,
): Bitmap {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val w = width.toFloat()
    val h = height.toFloat()

    // langit atas, langit bawah, bukit jauh, bukit tengah, bukit dekat
    val palette = when (phase) {
        Phase.DAWN -> longArrayOf(0xFF6B4E86, 0xFFE59A7E, 0xFFA8647A, 0xFF69456B, 0xFF33254A)
        Phase.DAY -> longArrayOf(0xFF1666AE, 0xFF7FBCE0, 0xFF4F9A86, 0xFF2F705F, 0xFF17423C)
        Phase.DUSK -> longArrayOf(0xFF8E4468, 0xFFF2A36B, 0xFFB45A5A, 0xFF6E3B5C, 0xFF35234A)
        Phase.NIGHT -> longArrayOf(0xFF070B24, 0xFF2B3C6E, 0xFF26325A, 0xFF18213F, 0xFF0C1126)
    }
    // Cuaca buruk membuat warna memudar ke abu-abu.
    val (gray, amount) = when (condition) {
        Condition.CLEAR -> 0xFF5A6470L to 0f
        Condition.CLOUDY -> 0xFF5A6470L to 0.4f
        Condition.FOG -> 0xFF7D858CL to 0.65f
        Condition.RAIN -> 0xFF3A4654L to 0.6f
        Condition.SNOW -> 0xFF8796ACL to 0.5f
        Condition.STORM -> 0xFF232433L to 0.7f
    }
    // Malam tetap gelap walau berkabut atau bersalju.
    val mix = if (phase == Phase.NIGHT) amount / 2 else amount
    val colors = IntArray(palette.size) { blend(palette[it].toInt(), gray.toInt(), mix) }

    paint.shader = LinearGradient(0f, 0f, 0f, h * 0.75f, colors[0], colors[1], Shader.TileMode.CLAMP)
    canvas.drawRect(0f, 0f, w, h, paint)
    paint.shader = null

    if (track != null && (condition == Condition.CLEAR || condition == Condition.CLOUDY)) {
        // Di separuh kanan supaya tidak menimpa teks.
        val x = w * (0.5f + 0.38f * track.fraction)
        val y = h * (0.62f - 0.34f * kotlin.math.sin(Math.PI * track.fraction).toFloat())
        val r = minOf(w, h) * 0.085f
        paint.color = if (track.isDay) 0x33FFE3A3 else 0x22DCE4FF
        canvas.drawCircle(x, y, r * 1.7f, paint)
        paint.color = if (track.isDay) 0xFFFFE3A3.toInt() else 0xFFE8ECFF.toInt()
        canvas.drawCircle(x, y, r, paint)
    }

    fun hill(color: Int, vararg p: Float) {
        paint.color = color
        val path = Path().apply {
            moveTo(0f, h * p[0])
            cubicTo(w * 0.2f, h * p[1], w * 0.35f, h * p[2], w * 0.55f, h * p[3])
            cubicTo(w * 0.72f, h * p[4], w * 0.85f, h * p[5], w, h * p[6])
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        canvas.drawPath(path, paint)
    }
    hill(colors[2], 0.66f, 0.50f, 0.52f, 0.64f, 0.72f, 0.56f, 0.57f)
    hill(colors[3], 0.77f, 0.67f, 0.66f, 0.75f, 0.83f, 0.71f, 0.74f)
    hill(colors[4], 0.88f, 0.80f, 0.82f, 0.87f, 0.91f, 0.84f, 0.85f)

    if (corner > 0f) {
        val outside = Path().apply {
            fillType = Path.FillType.INVERSE_WINDING
            addRoundRect(RectF(0f, 0f, w, h), corner, corner, Path.Direction.CW)
        }
        paint.color = 0xFF000000.toInt()
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        canvas.drawPath(outside, paint)
    }
    return bitmap
}

private fun blend(a: Int, b: Int, t: Float): Int {
    fun channel(shift: Int): Int {
        val from = (a shr shift) and 0xFF
        val to = (b shr shift) and 0xFF
        return (from + (to - from) * t).toInt() shl shift
    }
    return (0xFF shl 24) or channel(16) or channel(8) or channel(0)
}
