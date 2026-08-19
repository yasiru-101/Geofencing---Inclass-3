# Task 4: BroadcastReceiver & Notification System

**Assigned To:** Person 4  
**Estimated Time:** 12 - 15 Minutes  
**Prerequisites:** Tasks 1, 2, and 3 completed.

---

## Objective
1. Create `NotificationHelper.kt` to handle Android Notification Channels (API 26+) and dispatch heads-up, high-priority notifications.
2. Create `GeofenceBroadcastReceiver.kt` to capture Geofencing events, parse `ENTER` and `EXIT` transitions, fire both Toasts and System Notifications, and broadcast the transition event to the UI.

---

## Step 1: Create `NotificationHelper.kt`

Create a new Kotlin file named `NotificationHelper.kt`:

**File Path:** `app/src/main/java/com/example/geofencealert/NotificationHelper.kt`

```kotlin
package com.example.geofencealert

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Color
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class NotificationHelper(base: Context) : ContextWrapper(base) {

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                GeofenceConstants.NOTIFICATION_CHANNEL_ID,
                GeofenceConstants.NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = GeofenceConstants.NOTIFICATION_CHANNEL_DESC
                enableLights(true)
                lightColor = Color.BLUE
                enableVibration(true)
                vibrationPattern = longArrayOf(100, 200, 300, 400, 500)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }

            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    /**
     * Dispatches a high-priority heads-up notification with sound and vibration
     */
    fun sendHighPriorityNotification(title: String, body: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val pendingIntent = PendingIntent.getActivity(this, 0, intent, flags)

        val notification = NotificationCompat.Builder(this, GeofenceConstants.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_map)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setColor(Color.parseColor("#2563EB"))
            .build()

        try {
            NotificationManagerCompat.from(this).notify(GeofenceConstants.NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            // SecurityException will occur if POST_NOTIFICATIONS is denied on Android 13+
            e.printStackTrace()
        }
    }
}
```

---

## Step 2: Create `GeofenceBroadcastReceiver.kt`

Create a new Kotlin file named `GeofenceBroadcastReceiver.kt`:

**File Path:** `app/src/main/java/com/example/geofencealert/GeofenceBroadcastReceiver.kt`

```kotlin
package com.example.geofencealert

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofenceStatusCodes
import com.google.android.gms.location.GeofencingEvent

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "GeofenceReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent) ?: run {
            Log.e(TAG, "GeofencingEvent is null in BroadcastReceiver")
            return
        }

        // Handle possible geofence errors
        if (geofencingEvent.hasError()) {
            val errorMessage = GeofenceStatusCodes.getStatusCodeString(geofencingEvent.errorCode)
            Log.e(TAG, "Geofencing error: $errorMessage (Code: ${geofencingEvent.errorCode})")
            sendBroadcastToUI(context, "❌ Error in Geofence Event: $errorMessage")
            return
        }

        // Identify the transition type (ENTER, EXIT, DWELL)
        val transitionType = geofencingEvent.geofenceTransition
        val triggeringGeofences = geofencingEvent.triggeringGeofences ?: emptyList()
        val geofenceId = triggeringGeofences.firstOrNull()?.requestId ?: GeofenceConstants.GEOFENCE_ID

        val notificationHelper = NotificationHelper(context)

        when (transitionType) {
            Geofence.GEOFENCE_TRANSITION_ENTER -> {
                val title = "📍 Geofence Entered!"
                val message = "You have ENTERED ${GeofenceConstants.GEOFENCE_NAME} ($geofenceId)"

                Log.d(TAG, message)
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                notificationHelper.sendHighPriorityNotification(title, message)
                sendBroadcastToUI(context, "🟢 ENTER TRANSITION: Inside $geofenceId")
            }

            Geofence.GEOFENCE_TRANSITION_EXIT -> {
                val title = "🚶 Geofence Exited!"
                val message = "You have EXITED ${GeofenceConstants.GEOFENCE_NAME} ($geofenceId)"

                Log.d(TAG, message)
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                notificationHelper.sendHighPriorityNotification(title, message)
                sendBroadcastToUI(context, "🔴 EXIT TRANSITION: Left $geofenceId")
            }

            Geofence.GEOFENCE_TRANSITION_DWELL -> {
                val message = "⏳ DWELLING inside ${GeofenceConstants.GEOFENCE_NAME} ($geofenceId)"
                Log.d(TAG, message)
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                sendBroadcastToUI(context, "🟡 DWELL TRANSITION: Staying inside $geofenceId")
            }

            else -> {
                val unknownMsg = "⚠️ Unknown Geofence Transition: $transitionType"
                Log.w(TAG, unknownMsg)
                sendBroadcastToUI(context, unknownMsg)
            }
        }
    }

    /**
     * Broadcasts the transition message to update the on-screen live log in MainActivity
     */
    private fun sendBroadcastToUI(context: Context, logText: String) {
        val uiIntent = Intent(GeofenceConstants.ACTION_GEOFENCE_EVENT).apply {
            putExtra(GeofenceConstants.EXTRA_GEOFENCE_LOG, logText)
            setPackage(context.packageName)
        }
        context.sendBroadcast(uiIntent)
    }
}
```

---

## Verification & Hand-off to Person 5
1. Ensure the red warning on `<receiver android:name=".GeofenceBroadcastReceiver" ... />` in `AndroidManifest.xml` is now completely resolved.
2. Build the project (`Build` $\rightarrow$ `Make Project`). Verify that all classes (`GeofenceConstants`, `GeofenceHelper`, `NotificationHelper`, `GeofenceBroadcastReceiver`) compile cleanly.
3. Pass the project to **Person 5** to assemble `MainActivity.kt` and run the full emulator testing sequence.
