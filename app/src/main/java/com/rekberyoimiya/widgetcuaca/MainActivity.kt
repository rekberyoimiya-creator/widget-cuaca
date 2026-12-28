package com.rekberyoimiya.widgetcuaca

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (24 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            fitsSystemWindows = true
            setPadding(pad, pad, pad, pad)
        }
        status = TextView(this).apply {
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, pad)
        }
        layout.addView(status)
        layout.addView(button("1. Izinkan lokasi") { askForeground() })
        layout.addView(button("2. Izinkan sepanjang waktu") { askBackground() })
        layout.addView(button("3. Perbarui widget") { WeatherWorker.refreshNow(this) })
        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
        showStatus()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        showStatus()
        WeatherWorker.refreshNow(this)
    }

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        setOnClickListener { action() }
    }

    private fun askForeground() {
        if (Locator.hasPermission(this)) {
            openSettings()
        } else {
            requestPermissions(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
                1,
            )
        }
    }

    private fun askBackground() {
        when {
            !Locator.hasPermission(this) -> askForeground()
            Build.VERSION.SDK_INT >= 29 && !hasBackground() ->
                requestPermissions(arrayOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION), 2)
            else -> openSettings()
        }
    }

    private fun hasBackground() = Build.VERSION.SDK_INT < 29 ||
        checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

    private fun openSettings() {
        startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", packageName, null),
            ),
        )
    }

    private fun showStatus() {
        status.text = when {
            !Locator.hasPermission(this) -> "Lokasi belum diizinkan. Tekan tombol 1."
            !hasBackground() -> "Tekan tombol 2, lalu pilih \"Izinkan sepanjang waktu\"."
            else -> "Siap. Tambahkan widget Cuaca ke layar utama."
        }
    }
}
