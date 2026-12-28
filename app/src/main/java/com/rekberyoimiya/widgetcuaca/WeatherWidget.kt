package com.rekberyoimiya.widgetcuaca

import android.content.Context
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
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent { Content() }
    }

    @Composable
    private fun Content() {
        val context = LocalContext.current
        val state = currentState<Preferences>()
        val snapshot = Keys.load(state)
        val now = System.currentTimeMillis() / 1000
        val weather = snapshot?.weather
        val condition = weather?.let { Condition.fromCode(it.code) } ?: Condition.CLOUDY
        val phase = weather?.let { phaseAt(now, it.sunrise, it.sunset) } ?: Phase.DAY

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
            Column(modifier = GlanceModifier.fillMaxSize().padding(16.dp)) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        snapshot?.place ?: "Widget Cuaca",
                        style = style(14, FontWeight.Medium),
                        maxLines = 1,
                        modifier = GlanceModifier.defaultWeight(),
                    )
                    Text(
                        "⟳",
                        style = style(22),
                        modifier = GlanceModifier
                            .padding(horizontal = 8.dp)
                            .clickable(actionRunCallback<RefreshAction>()),
                    )
                }
                Spacer(GlanceModifier.defaultWeight())
                if (snapshot == null || weather == null) {
                    Text(
                        state[Keys.message]?.ifEmpty { null } ?: "Memuat cuaca…",
                        style = style(14),
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${weather.temp}°", style = style(42, FontWeight.Bold))
                        Column(modifier = GlanceModifier.padding(start = 12.dp)) {
                            Text(condition.label, style = style(15, FontWeight.Medium))
                            Text("↑${weather.max}°  ↓${weather.min}°", style = style(13))
                        }
                    }
                    Text(
                        "Terasa ${weather.feels}° · Lembap ${weather.humidity}% · " +
                            "Angin ${weather.wind} km/j",
                        style = style(12),
                        maxLines = 1,
                    )
                    val time = SimpleDateFormat("HH:mm", Locale.US).format(Date(snapshot.updated))
                    val error = state[Keys.message].orEmpty()
                    Text(
                        if (error.isEmpty()) "Diperbarui $time" else "$error (data $time)",
                        style = style(10),
                        maxLines = 1,
                    )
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
