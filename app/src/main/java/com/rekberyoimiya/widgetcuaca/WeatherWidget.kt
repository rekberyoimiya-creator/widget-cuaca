package com.rekberyoimiya.widgetcuaca

import android.content.Context
import androidx.glance.layout.height
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.width
import androidx.glance.layout.size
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
        val mascot = weather?.let { mascotFor(it.code, it.temp, phase) } ?: Mascot.NORMAL

        val (skyLayout, skyColor) = Looks.sky(weather?.code, phase)

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .cornerRadius(24.dp)
                .background(ImageProvider(R.drawable.widget_bg))
                .clickable(actionStartActivity<MainActivity>()),
        ) {
            Box(
                modifier = GlanceModifier.fillMaxWidth()
                    .height((size.height.value * 0.5f).dp)
                    .background(ImageProvider(skyColor)),
            ) {
                AndroidRemoteViews(
                    remoteViews = RemoteViews(context.packageName, skyLayout),
                    modifier = GlanceModifier.fillMaxSize(),
                )
            }
            Row(modifier = GlanceModifier.fillMaxSize()) {
                Column(
                    modifier = GlanceModifier.defaultWeight().fillMaxHeight()
                        .padding(start = 16.dp, top = 12.dp, bottom = 12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            snapshot?.place ?: "Cuaca",
                            style = style(13, FontWeight.Medium),
                            maxLines = 1,
                            modifier = GlanceModifier.defaultWeight(),
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = GlanceModifier.size(32.dp)
                                .clickable(actionRunCallback<RefreshAction>()),
                        ) {
                            Image(
                                ImageProvider(R.drawable.ic_refresh),
                                contentDescription = "Perbarui cuaca",
                                modifier = GlanceModifier.size(16.dp),
                            )
                        }
                    }
                    Spacer(GlanceModifier.defaultWeight())
                    if (weather == null) {
                        Text(message.ifEmpty { "Memuat cuaca…" }, style = style(13))
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AndroidRemoteViews(
                                remoteViews = RemoteViews(
                                    context.packageName,
                                    Looks.animation(weather.code, phase),
                                ),
                                modifier = GlanceModifier.width(48.dp).height(36.dp),
                            )
                            Text(
                                "${weather.temp}°",
                                style = style(40, FontWeight.Medium),
                                maxLines = 1,
                                modifier = GlanceModifier.padding(start = 4.dp),
                            )
                        }
                        Text(condition.label, style = style(14, FontWeight.Medium), maxLines = 1)
                        Text(
                            if (message.isEmpty()) "↑${weather.max}°  ↓${weather.min}°"
                            else "Data lama ${clock(snapshot.updated)}",
                            style = style(12),
                            maxLines = 1,
                        )
                        if (tall) {
                            Text(
                                "Terasa ${weather.feels}° · ${weather.humidity}%",
                                style = style(12),
                                maxLines = 1,
                            )
                        }
                    }
                }
                Image(
                    ImageProvider(mascotImage(mascot)),
                    contentDescription = null,
                    modifier = GlanceModifier
                        .width((size.width.value * 0.42f).dp)
                        .fillMaxHeight()
                        .padding(top = 4.dp, bottom = 4.dp, end = 8.dp),
                )
            }
        }
    }

    private fun style(size: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
        color = ColorProvider(Color(0xFF14213D)),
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
