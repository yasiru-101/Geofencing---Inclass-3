package com.example.geofencealert

object GeofenceConstants {
    // Unique ID for the fixed geofence
    const val GEOFENCE_ID = "CAMPUS_GEOFENCE_001"
    const val GEOFENCE_NAME = "Main Campus / Lab Zone"

    // Fixed Geographic Coordinates (Colombo campus example coords)
    const val GEOFENCE_LATITUDE = 6.927079
    const val GEOFENCE_LONGITUDE = 79.861244

    // Geofence Radius in meters
    const val GEOFENCE_RADIUS_IN_METERS = 150.0f

    // Geofence Expiration: 24 hours in milliseconds
    const val GEOFENCE_EXPIRATION_IN_MILLISECONDS = 24 * 60 * 60 * 1000L

    // Notification Channel Configuration
    const val NOTIFICATION_CHANNEL_ID = "geofence_alert_channel"
    const val NOTIFICATION_CHANNEL_NAME = "Geofence Alerts"
    const val NOTIFICATION_CHANNEL_DESC = "Notifications triggered upon entering or exiting geofenced zones"
    const val NOTIFICATION_ID = 1001

    // Local Broadcast Action to update UI in real-time
    const val ACTION_GEOFENCE_EVENT = "com.example.geofencealert.ACTION_GEOFENCE_EVENT"
    const val EXTRA_GEOFENCE_LOG = "extra_geofence_log"
}
