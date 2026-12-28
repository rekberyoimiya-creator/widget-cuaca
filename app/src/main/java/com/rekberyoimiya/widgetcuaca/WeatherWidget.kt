package com.rekberyoimiya.widgetcuaca

import android.content.Context
import androidx.glance.layout.size
import androidx.glance.layout.height
import androidx.glance.appwidget.SizeMode
import androidx.glance.LocalSize
import androidx.glance.Image
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WeatherWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent { Content() }
    }

    @Composable
    private fun Content() {
        val context = LocalContext.current
        val size = LocalSize.current
        currentState<Preferences>()[WeatherWorker.TICK] // dibaca supaya ikut digambar ulang
        val snapshot = Store.load(context)
        val message = Store.message(context)
        val now = System.currentTimeMillis() / 1000
        val weather = snapshot?.weather
        val condition = weather?.let { Condition.fromCode(it.code) } ?: Condition.CLOUDY
        val phase = weather?.let { phaseAt(now, it.sunrise, it.sunset) } ?: Phase.DAY
        val tall = size.height >= 160.dp

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .cornerRadius(24.dp)
                .background(ImageProvider(Looks.background(condition, phase)))
                .clickable(actionStartActivity<MainActivity>()),
        ) {
            AndroidRemoteViews(
                remoteViews = RemoteViews(context.packageName, Looks.animation(condition, phase)),
                modifier = GlanceModifier.fillMaxSize(),
            )
            Column(
                modifier = GlanceModifier.fillMaxSize()
                    .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 8.dp),
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val time = snapshot?.let { clock(it.updated) }
                    Text(
                        when {
                            snapshot == null -> "Cuaca"
                            message.isEmpty() -> "${snapshot.place} · $time"
                            else -> "Data lama · $time"
                        },
                        style = style(13, FontWeight.Medium),
                        maxLines = 1,
                        modifier = GlanceModifier.defaultWeight(),
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = GlanceModifier.size(48.dp)
                            .clickable(actionRunCallback<RefreshAction>()),
                    ) {
                        Image(
                            ImageProvider(R.drawable.ic_refresh),
                            contentDescription = "Perbarui cuaca",
                            modifier = GlanceModifier.size(18.dp),
                        )
                    }
                }
                if (weather == null) {
                    Text(message.ifEmpty { "Memuat cuaca…" }, style = style(14))
                } else {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("${weather.temp}°", style = style(44, FontWeight.Medium))
                        Column(modifier = GlanceModifier.defaultWeight().padding(start = 12.dp)) {
                            Text(condition.label, style = style(15, FontWeight.Medium), maxLines = 1)
                            Text("↑${weather.max}°  ↓${weather.min}°", style = style(13), maxLines = 1)
                        }
                        Image(
                            ImageProvider(Looks.icon(condition, phase)),
                            contentDescription = condition.label,
                            modifier = GlanceModifier.size(44.dp),
                        )
                    }
                    if (tall) {
                        Spacer(GlanceModifier.defaultWeight())
                        Text(
                            "Terasa ${weather.feels}° · Lembap ${weather.humidity}% · " +
                                "Angin ${weather.wind} km/j",
                            style = style(12),
                            maxLines = 1,
                        )
                        Spacer(GlanceModifier.height(8.dp))
                        val density = context.resources.displayMetrics.density
                        val width = ((size.width.value - 32) * density).toInt().coerceAtLeast(100)
                        val day = trackAt(now, weather.sunrise, weather.sunset).isDay
                        Image(
                            ImageProvider(
                                sunTrack(width, density, now, weather.sunrise, weather.sunset),
                            ),
                            contentDescription = null,
                            modifier = GlanceModifier.fillMaxWidth().height(14.dp).padding(end = 8.dp),
                        )
                        Row(modifier = GlanceModifier.fillMaxWidth().padding(end = 8.dp)) {
                            val start = if (day) weather.sunrise else weather.sunset
                            val end = if (day) weather.sunset else weather.sunrise
                            Text(
                                (if (day) "Terbit " else "Terbenam ") + clock(start * 1000),
                                style = style(11),
                                modifier = GlanceModifier.defaultWeight(),
                            )
                            Text(
                                (if (day) "Terbenam " else "Terbit ") + clock(end * 1000),
                                style = style(11),
                            )
                        }
                    }
                }
            }
        }
    }

    private fun style(size: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
        color = ColorProvider(Color.White),
        fontSize = size.sp,
        fontWeight = weight,
    )
}

fun clock(millis: Long): String = SimpleDateFormat("HH:mm", Locale.US).format(Date(millis))

class RefreshAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) = WeatherWorker.refreshNow(context)
}

class WeatherWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeatherWidget()

    override fun onUpdate(
        context: Context,
        appWidgetManager: android.appwidget.AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        WeatherWorker.schedule(context)
        WeatherWorker.refreshNow(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WeatherWorker.cancel(context)
    }
}
