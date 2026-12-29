package com.rekberyoimiya.widgetcuaca

fun mascotImage(mascot: Mascot): Int = when (mascot) {
    Mascot.NORMAL -> R.drawable.mascot_normal
    Mascot.HUJAN -> R.drawable.mascot_hujan
    Mascot.SALJU -> R.drawable.mascot_salju
    Mascot.PANAS -> R.drawable.mascot_panas
    Mascot.BERAWAN -> R.drawable.mascot_berawan
    Mascot.MENDUNG -> R.drawable.mascot_mendung
    Mascot.BADAI -> R.drawable.mascot_badai
}
