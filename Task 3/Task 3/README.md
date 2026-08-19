# Task 3: Runtime Permissions & Geofence Builder Helper

**Assigned To:** Person 3  
**Estimated Time:** 12 - 15 Minutes  
**Prerequisites:** Task 1 and Task 2 completed.

---

## Objective
1. Implement runtime permission handling for Foreground Location, Background Location, and Notifications (Android 13+).
2. Create `GeofenceHelper.kt` to build the `Geofence` entity, `GeofencingRequest`, and the geofence `PendingIntent`.

---

## Step 1: Create `GeofenceHelper.kt`

Create a new Kotlin file named `GeofenceHelper.kt`:

**File Path:** `app/src/main/java/com/example/geofencealert/GeofenceHelper.kt`

```kotlin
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
```

---

## Step 2: Implement Permissions Manager in `MainActivity.kt`

Open `app/src/main/java/com/example/geofencealert/MainActivity.kt` and integrate the permission-checking system:

```kotlin
// Add these imports to MainActivity.kt
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

// Add inside MainActivity class:

    private lateinit var geofenceHelper: GeofenceHelper

    // Modern ActivityResultLauncher for requesting multiple permissions
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        val notificationGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions[Manifest.permission.POST_NOTIFICATIONS] ?: false
        } else true

        if (fineLocationGranted || coarseLocationGranted) {
            logMessage("✅ Foreground Location Permission Granted.")
            checkAndRequestBackgroundLocation()
        } else {
            logMessage("❌ Location Permission Denied. Geofencing cannot operate.")
            Toast.makeText(this, "Location permission is required for Geofencing.", Toast.LENGTH_SHORT).show()
        }

        if (!notificationGranted) {
            logMessage("⚠️ Notification Permission Denied. Alerts won't show in notification shade.")
        }
    }

    private val backgroundLocationLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            logMessage("✅ Background Location Permission Granted.")
        } else {
            logMessage("⚠️ Background Location Denied. Geofences will only trigger while app is in foreground.")
        }
    }

    /**
     * Checks all required permissions before starting geofencing operations
     */
    fun checkAndRequestPermissions(): Boolean {
        val permissionsToRequest = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        return if (permissionsToRequest.isNotEmpty()) {
            logMessage("Requesting required runtime permissions...")
            permissionLauncher.launch(permissionsToRequest.toTypedArray())
            false
        } else {
            checkAndRequestBackgroundLocation()
            true
        }
    }

    private fun checkAndRequestBackgroundLocation(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                logMessage("Requesting Background Location Permission...")
                backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                return false
            }
        }
        return true
    }
```

Make sure to initialize `geofenceHelper = GeofenceHelper(this)` inside `onCreate()` in `MainActivity.kt`.

---

## Verification & Hand-off to Person 4
1. Build the app $\rightarrow$ Check that `GeofenceHelper.kt` compiles without errors.
2. In `MainActivity`, trigger `checkAndRequestPermissions()` on launch or on button click.
3. Test that the runtime permission pop-ups appear on device/emulator and log status updates to the screen.
4. Pass the project to **Person 4** to build the `BroadcastReceiver` and Notification System.
