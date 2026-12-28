package com.rekberyoimiya.widgetcuaca

import android.graphics.drawable.GradientDrawable

/** Latar polos dua warna; mascot yang jadi pusat perhatian. */
fun sky(condition: Condition, phase: Phase, corner: Float = 0f): GradientDrawable {
    val colors = when {
        condition == Condition.STORM -> intArrayOf(0xFF1F2135.toInt(), 0xFF3D4163.toInt())
        phase == Phase.NIGHT -> intArrayOf(0xFF0D1330.toInt(), 0xFF2C3A6B.toInt())
        condition == Condition.RAIN -> intArrayOf(0xFF2F4A63.toInt(), 0xFF4F6F8A.toInt())
        condition != Condition.CLEAR -> intArrayOf(0xFF516980.toInt(), 0xFF7A91A6.toInt())
        phase == Phase.DAWN -> intArrayOf(0xFF6A5A93.toInt(), 0xFFC97F7C.toInt())
        phase == Phase.DUSK -> intArrayOf(0xFF6E4474.toInt(), 0xFFCF7A5C.toInt())
        else -> intArrayOf(0xFF2272B9.toInt(), 0xFF5AA3D6.toInt())
    }
    return GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors).apply {
        cornerRadius = corner
    }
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
