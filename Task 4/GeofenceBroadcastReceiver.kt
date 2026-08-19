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
