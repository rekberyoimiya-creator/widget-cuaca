# Glance dan WorkManager menyimpan nama kelas, jadi nama tidak boleh diacak antar versi.
-dontobfuscate
# Dibuat lewat refleksi saat tombol widget ditekan.
-keep class * implements androidx.glance.appwidget.action.ActionCallback { <init>(); }
