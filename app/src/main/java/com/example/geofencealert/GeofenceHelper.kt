package com.example.geofencealert

import android.app.PendingIntent
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofenceStatusCodes
import com.google.android.gms.location.GeofencingRequest

class GeofenceHelper(base: Context) : ContextWrapper(base) {

    private var pendingIntent: PendingIntent? = null

    /**
     * Builds and returns a GeofencingRequest configured with INITIAL_TRIGGER_ENTER
     */
    fun getGeofencingRequest(geofence: Geofence): GeofencingRequest {
        return GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(geofence)
            .build()
    }

    /**
     * Creates a fixed Geofence using constants (Lat, Long, Radius, Expiration)
     */
    fun getGeofence(
        id: String = GeofenceConstants.GEOFENCE_ID,
        latitude: Double = GeofenceConstants.GEOFENCE_LATITUDE,
        longitude: Double = GeofenceConstants.GEOFENCE_LONGITUDE,
        radius: Float = GeofenceConstants.GEOFENCE_RADIUS_IN_METERS,
        transitionTypes: Int = Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT
    ): Geofence {
        return Geofence.Builder()
            .setRequestId(id)
            .setCircularRegion(latitude, longitude, radius)
            .setExpirationDuration(GeofenceConstants.GEOFENCE_EXPIRATION_IN_MILLISECONDS)
            .setTransitionTypes(transitionTypes)
            .setLoiteringDelay(5000) // 5 seconds for Dwell if used
            .build()
    }

    /**
     * Creates a PendingIntent targeting GeofenceBroadcastReceiver.
     * Note: FLAG_MUTABLE is required on Android 12 (API 31)+ for Geofencing.
     */
    fun getGeofencePendingIntent(): PendingIntent {
        if (pendingIntent != null) {
            return pendingIntent!!
        }

        val intent = Intent(this, GeofenceBroadcastReceiver::class.java)
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        pendingIntent = PendingIntent.getBroadcast(this, 2607, intent, flags)
        return pendingIntent!!
    }

    /**
     * Translates Google Play Services Geofence error codes into readable messages
     */
    fun getErrorString(e: Exception): String {
        return if (e is ApiException) {
            when (e.statusCode) {
                GeofenceStatusCodes.GEOFENCE_NOT_AVAILABLE -> "Geofence service is currently unavailable. Ensure Location is enabled in Settings."
                GeofenceStatusCodes.GEOFENCE_TOO_MANY_GEOFENCES -> "Too many geofences registered across apps."
                GeofenceStatusCodes.GEOFENCE_TOO_MANY_PENDING_INTENTS -> "Too many pending intents provided."
                GeofenceStatusCodes.GEOFENCE_INSUFFICIENT_LOCATION_PERMISSION -> "Insufficient location permissions granted."
                else -> e.localizedMessage ?: "Unknown geofence API error (${e.statusCode})"
            }
        } else {
            e.localizedMessage ?: "Unknown error"
        }
    }
}
