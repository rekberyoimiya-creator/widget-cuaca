package com.rekberyoimiya.widgetcuaca

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale

data class Place(val lat: Double, val lon: Double, val name: String)

object Locator {
    fun hasPermission(context: Context): Boolean =
        context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    /** Lokasi GPS terbaru; jika gagal, pakai lokasi terakhir yang tersimpan. */
    @SuppressLint("MissingPermission")
    suspend fun locate(context: Context, precise: Boolean): Place? {
        val prefs = context.getSharedPreferences("place", Context.MODE_PRIVATE)
        val location = if (!hasPermission(context)) null else runCatching {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val priority = if (precise) Priority.PRIORITY_HIGH_ACCURACY
            else Priority.PRIORITY_BALANCED_POWER_ACCURACY
            withTimeoutOrNull(20_000) { client.getCurrentLocation(priority, null).await() }
                ?: client.lastLocation.await()
        }.getOrNull()

        if (location != null) {
            val name = placeName(context, location.latitude, location.longitude)
                ?: "Lokasi saya"
            prefs.edit()
                .putString("lat", location.latitude.toString())
                .putString("lon", location.longitude.toString())
                .putString("name", name)
                .apply()
            return Place(location.latitude, location.longitude, name)
        }

        val lat = prefs.getString("lat", null)?.toDoubleOrNull() ?: return null
        val lon = prefs.getString("lon", null)?.toDoubleOrNull() ?: return null
        return Place(lat, lon, prefs.getString("name", null) ?: "Lokasi saya")
    }

    @Suppress("DEPRECATION")
    private fun placeName(context: Context, lat: Double, lon: Double): String? = runCatching {
        val address = Geocoder(context, Locale("id", "ID")).getFromLocation(lat, lon, 1)
            ?.firstOrNull()
        address?.locality ?: address?.subAdminArea ?: address?.adminArea
    }.getOrNull()
}
