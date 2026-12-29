package com.rekberyoimiya.widgetcuaca

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable

fun backgroundImage(phase: Phase): Int = when (phase) {
    Phase.DAWN -> R.drawable.bg_dawn
    Phase.DAY -> R.drawable.bg_day
    Phase.DUSK -> R.drawable.bg_dusk
    Phase.NIGHT -> R.drawable.bg_night
}

/** Lapisan warna di atas lukisan sesuai cuaca. */
fun weatherTint(condition: Condition): Int = when (condition) {
    Condition.CLEAR -> 0x00000000
    Condition.CLOUDY -> 0x5969798A
    Condition.FOG -> 0x80A9B2BA.toInt()
    Condition.RAIN -> 0x8C2C4158.toInt()
    Condition.SNOW -> 0x738FA3BC
    Condition.STORM -> 0xA6141628.toInt()
}

fun isWet(condition: Condition) = condition == Condition.RAIN || condition == Condition.STORM

/** Penggelapan di atas supaya teks putih terbaca di langit pucat. */
fun topShade(): GradientDrawable = GradientDrawable(
    GradientDrawable.Orientation.TOP_BOTTOM,
    intArrayOf(0x73000000, 0x40000000, 0x00000000),
)

/** Latar widget: potongan bagian bawah lukisan (bukit), sudut membulat. */
fun widgetBackground(
    context: Context,
    width: Int,
    height: Int,
    condition: Condition,
    phase: Phase,
    corner: Float,
): Bitmap {
    val source = BitmapFactory.decodeResource(context.resources, backgroundImage(phase))
    val cropWidth = minOf(source.width, source.height * width / height)
    val cropHeight = minOf(source.height, cropWidth * height / width)
    val left = (source.width - cropWidth) / 2
    val flat = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(flat)
    val bounds = Rect(0, 0, width, height)
    canvas.drawBitmap(
        source,
        Rect(left, source.height - cropHeight, left + cropWidth, source.height),
        bounds,
        Paint(Paint.FILTER_BITMAP_FLAG),
    )
    canvas.drawColor(weatherTint(condition))
    if (isWet(condition)) {
        val drops = BitmapFactory.decodeResource(context.resources, R.drawable.drops)
        canvas.drawBitmap(
            drops,
            Rect(left, 0, left + cropWidth, cropHeight),
            bounds,
            Paint(Paint.FILTER_BITMAP_FLAG),
        )
    }
    // Teks ada di kiri, jadi sisi kiri digelapkan.
    val shade = Paint().apply {
        shader = LinearGradient(
            0f, 0f, width * 0.75f, 0f, 0x80000000.toInt(), 0, Shader.TileMode.CLAMP,
        )
    }
    canvas.drawRect(bounds, shade)

    val rounded = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = BitmapShader(flat, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    }
    Canvas(rounded).drawRoundRect(RectF(bounds), corner, corner, paint)
    return rounded
}

fun mascotImage(mascot: Mascot): Int = when (mascot) {
    Mascot.NORMAL -> R.drawable.mascot_normal
    Mascot.HUJAN -> R.drawable.mascot_hujan
    Mascot.SALJU -> R.drawable.mascot_salju
    Mascot.PANAS -> R.drawable.mascot_panas
    Mascot.BERAWAN -> R.drawable.mascot_berawan
    Mascot.MENDUNG -> R.drawable.mascot_mendung
    Mascot.BADAI -> R.drawable.mascot_badai
}
