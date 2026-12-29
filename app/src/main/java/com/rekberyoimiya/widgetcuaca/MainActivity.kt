package com.rekberyoimiya.widgetcuaca

import android.Manifest
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONObject
import java.net.URL
import kotlin.concurrent.thread

private const val REPO = "rekberyoimiya-creator/widget-cuaca"

class MainActivity : Activity() {
    private var bob: ObjectAnimator? = null
    // Disimpan sebagai properti karena SharedPreferences hanya memegang referensi lemah.
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> render() }

    private var updateTag: String? = null

    /** Membandingkan nomor rilis terbaru di GitHub dengan versi terpasang. */
    private fun checkUpdate() = thread {
        val tag = runCatching {
            JSONObject(URL("https://api.github.com/repos/$REPO/releases/latest").readText())
                .getString("tag_name")
        }.getOrNull() ?: return@thread
        val installed = packageManager.getPackageInfo(packageName, 0).versionName
        val latest = tag.substringAfterLast('.').toIntOrNull() ?: return@thread
        if (latest > (installed?.substringAfterLast('.')?.toIntOrNull() ?: return@thread)) {
            runOnUiThread {
                updateTag = tag
                render()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WeatherWorker.refreshNow(this)
        checkUpdate()
    }

    override fun onResume() {
        super.onResume()
        Store.prefs(this).registerOnSharedPreferenceChangeListener(listener)
        render()
    }

    override fun onPause() {
        Store.prefs(this).unregisterOnSharedPreferenceChangeListener(listener)
        super.onPause()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        val denied = grantResults.isNotEmpty() &&
            grantResults.all { it != PackageManager.PERMISSION_GRANTED }
        // Ditolak permanen: dialog tidak muncul lagi, jadi buka pengaturan.
        if (denied && permissions.none { shouldShowRequestPermissionRationale(it) }) openSettings()
        WeatherWorker.refreshNow(this)
        render()
    }

    private fun render() {
        val snapshot = Store.load(this)
        val message = Store.message(this)
        val now = System.currentTimeMillis() / 1000
        val weather = snapshot?.weather
        val condition = weather?.let { Condition.fromCode(it.code) } ?: Condition.CLOUDY
        val phase = weather?.let { phaseAt(now, it.sunrise, it.sunset) } ?: Phase.DAY

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(24), dp(24), dp(24))
        }
        content.addView(text(snapshot?.place ?: "Widget Cuaca", 20f, bold = true))
        content.addView(
            text(
                when {
                    message.isNotEmpty() -> message
                    snapshot != null -> "Diperbarui ${clock(snapshot.updated)}"
                    else -> "Memuat cuaca…"
                },
                13f,
            ),
        )
        if (weather != null) {
            content.addView(
                text("${weather.temp}°", 96f).apply {
                    typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
                    includeFontPadding = false
                },
                params(top = 16),
            )
            content.addView(
                text("${condition.label}  ·  ↑${weather.max}°  ↓${weather.min}°", 16f),
            )
        }

        // Mascot mengisi sisa ruang dan bergerak naik-turun pelan.
        val mascot = ImageView(this).apply {
            val pose = weather?.let { mascotFor(it.code, it.temp, phase) } ?: Mascot.NORMAL
            setImageResource(mascotImage(pose))
            contentDescription = null
            minimumHeight = dp(220)
        }
        content.addView(mascot, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
        bob?.cancel()
        bob = ObjectAnimator.ofFloat(mascot, View.TRANSLATION_Y, 0f, -dp(8).toFloat()).apply {
            duration = 1600
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            start()
        }

        if (weather != null) {
            val stats = LinearLayout(this).apply {
                setPadding(dp(16), dp(12), dp(16), dp(12))
                background = GradientDrawable().apply {
                    cornerRadius = dp(16).toFloat()
                    setColor(0x80101828.toInt())
                }
            }
            listOf(
                "Terasa" to "${weather.feels}°",
                "Lembap" to "${weather.humidity}%",
                "Angin" to "${weather.wind} km/j",
            ).forEach { (label, value) ->
                val column = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER_HORIZONTAL
                }
                column.addView(text(value, 18f))
                column.addView(text(label, 13f))
                stats.addView(column, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
            }
            content.addView(stats, params(top = 16))
        }

        addActions(content)

        val root = FrameLayout(this)
        val painting = ImageView(this).apply {
            setImageResource(backgroundImage(phase))
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        root.addView(painting, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        root.addView(
            View(this).apply { setBackgroundColor(weatherTint(condition)) },
            FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT),
        )
        if (isWet(condition)) {
            val drops = ImageView(this).apply {
                setImageResource(R.drawable.drops)
                scaleType = ImageView.ScaleType.CENTER_CROP
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            root.addView(drops, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        }
        root.addView(
            View(this).apply { background = topShade() },
            FrameLayout.LayoutParams(MATCH_PARENT, resources.displayMetrics.heightPixels / 2),
        )
        Looks.animation(condition, phase)?.let {
            root.addView(
                layoutInflater.inflate(it, root, false),
                FrameLayout.LayoutParams(MATCH_PARENT, dp(280)),
            )
        }
        root.addView(
            ScrollView(this).apply {
                fitsSystemWindows = true
                isFillViewport = true
                addView(content)
            },
        )
        setContentView(root)
    }

    /** Hanya satu tombol utama: langkah berikutnya yang belum selesai. */
    private fun addActions(content: LinearLayout) {
        val widgets = AppWidgetManager.getInstance(this)
        val provider = ComponentName(this, WeatherWidgetReceiver::class.java)
        when {
            !Locator.hasPermission(this) -> {
                content.addView(text("Izinkan lokasi agar cuaca sesuai tempat Anda.", 15f), params(top = 32))
                content.addView(button("Izinkan lokasi", true) { askForeground() }, params(top = 12))
            }
            !hasBackground() -> {
                content.addView(
                    text("Agar widget ikut berpindah, pilih \"Izinkan sepanjang waktu\".", 15f),
                    params(top = 32),
                )
                content.addView(button("Buka izin lokasi", true) { askBackground() }, params(top = 12))
            }
            widgets.getAppWidgetIds(provider).isEmpty() &&
                widgets.isRequestPinAppWidgetSupported ->
                content.addView(
                    button("Pasang widget", true) {
                        widgets.requestPinAppWidget(provider, null, null)
                    },
                    params(top = 32),
                )
        }
        updateTag?.let { tag ->
            val url = "https://github.com/$REPO/releases/download/$tag/widget-cuaca.apk"
            content.addView(
                button("Unduh pembaruan $tag", true) {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                },
                params(top = 12),
            )
        }
        content.addView(
            button("Perbarui cuaca", false) { WeatherWorker.refreshNow(this) },
            params(top = 12),
        )
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun params(width: Int = MATCH_PARENT, height: Int = WRAP_CONTENT, top: Int = 0) =
        LinearLayout.LayoutParams(width, height).apply { topMargin = dp(top) }

    private fun text(value: String, size: Float, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(Color.WHITE)
        if (bold) typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    private fun button(label: String, primary: Boolean, action: (View) -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 16f
        minHeight = dp(52)
        stateListAnimator = null
        setTextColor(if (primary) 0xFF14213D.toInt() else Color.WHITE)
        val shape = GradientDrawable().apply {
            cornerRadius = dp(16).toFloat()
            setColor(if (primary) Color.WHITE else 0x80101828.toInt())
        }
        background = RippleDrawable(ColorStateList.valueOf(0x33888888), shape, null)
        setOnClickListener(action)
    }

    private fun askForeground() = requestPermissions(
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ),
        1,
    )

    private fun askBackground() {
        if (Build.VERSION.SDK_INT >= 29) {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION), 2)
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
}
