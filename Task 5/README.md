# Task 5: Client Integration, Lifecycle Management & Emulator Testing

**Assigned To:** Person 5  
**Estimated Time:** 15 - 18 Minutes  
**Prerequisites:** Tasks 1, 2, 3, and 4 completed.

---

## Objective
1. Complete the full integration in `MainActivity.kt` using `GeofencingClient`, handling registration, removal, and real-time live log UI updates.
2. Execute the end-to-end testing protocol using the Android Studio Emulator's Mock Location tool to demonstrate both **ENTER** and **EXIT** alert triggers.
3. Prepare the 10-minute group demo presentation checklist.

---

## Step 1: Complete `MainActivity.kt` (Full Final Code)

Open `app/src/main/java/com/example/geofencealert/MainActivity.kt` and replace it with the complete, fully integrated code:

```kotlin
package com.example.geofencealert

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.LocationServices
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    // UI Elements
    private lateinit var tvStatusBadge: TextView
    private lateinit var tvGeofenceName: TextView
    private lateinit var tvGeofenceId: TextView
    private lateinit var tvGeofenceCoords: TextView
    private lateinit var tvGeofenceRadius: TextView
    private lateinit var btnRegisterGeofence: Button
    private lateinit var btnRemoveGeofence: Button
    private lateinit var btnClearLogs: TextView
    private lateinit var tvLogs: TextView
    private lateinit var scrollLogs: ScrollView

    // Geofencing APIs
    private lateinit var geofencingClient: GeofencingClient
    private lateinit var geofenceHelper: GeofenceHelper

    // Runtime Permission Launchers
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        val notificationGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions[Manifest.permission.POST_NOTIFICATIONS] ?: false
        } else true

        if (fineLocationGranted || coarseLocationGranted) {
            logMessage("✅ Location permissions granted.")
            checkAndRequestBackgroundLocation()
        } else {
            logMessage("❌ Location permission denied. Cannot register geofence.")
            Toast.makeText(this, "Location permission is required for Geofencing.", Toast.LENGTH_SHORT).show()
        }

        if (!notificationGranted) {
            logMessage("⚠️ Notification permission denied. System alerts will not appear in shade.")
        }
    }

    private val backgroundLocationLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            logMessage("✅ Background location permission granted.")
        } else {
            logMessage("⚠️ Background location denied. Geofences will only trigger while app is open.")
        }
    }

    // Dynamic BroadcastReceiver to receive transition logs from GeofenceBroadcastReceiver
    private val uiLogReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val logMessage = intent?.getStringExtra(GeofenceConstants.EXTRA_GEOFENCE_LOG)
            if (!logMessage.isNullOrEmpty()) {
                logMessage(logMessage)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        geofencingClient = LocationServices.getGeofencingClient(this)
        geofenceHelper = GeofenceHelper(this)

        initViews()
        populateGeofenceInfo()
        setupListeners()

        // Check permissions on initial launch
        checkPermissions()
    }

    private fun initViews() {
        tvStatusBadge = findViewById(R.id.tvStatusBadge)
        tvGeofenceName = findViewById(R.id.tvGeofenceName)
        tvGeofenceId = findViewById(R.id.tvGeofenceId)
        tvGeofenceCoords = findViewById(R.id.tvGeofenceCoords)
        tvGeofenceRadius = findViewById(R.id.tvGeofenceRadius)
        btnRegisterGeofence = findViewById(R.id.btnRegisterGeofence)
        btnRemoveGeofence = findViewById(R.id.btnRemoveGeofence)
        btnClearLogs = findViewById(R.id.btnClearLogs)
        tvLogs = findViewById(R.id.tvLogs)
        scrollLogs = findViewById(R.id.scrollLogs)
    }

    private fun populateGeofenceInfo() {
        tvGeofenceName.text = "🏷️ Name: ${GeofenceConstants.GEOFENCE_NAME}"
        tvGeofenceId.text = "🆔 ID: ${GeofenceConstants.GEOFENCE_ID}"
        tvGeofenceCoords.text = "🌐 Coordinates: ${GeofenceConstants.GEOFENCE_LATITUDE}, ${GeofenceConstants.GEOFENCE_LONGITUDE}"
        tvGeofenceRadius.text = "📏 Radius: ${GeofenceConstants.GEOFENCE_RADIUS_IN_METERS} meters"
    }

    private fun setupListeners() {
        btnRegisterGeofence.setOnClickListener {
            if (checkPermissions()) {
                addGeofence()
            }
        }

        btnRemoveGeofence.setOnClickListener {
            removeGeofence()
        }

        btnClearLogs.setOnClickListener {
            tvLogs.text = ""
            logMessage("Logs cleared.")
        }
    }

    /**
     * Registers the Geofence with Google Play Services GeofencingClient
     */
    private fun addGeofence() {
        val geofence = geofenceHelper.getGeofence()
        val geofencingRequest = geofenceHelper.getGeofencingRequest(geofence)
        val pendingIntent = geofenceHelper.getGeofencePendingIntent()

        // Safety check for location permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            logMessage("❌ Cannot register: Missing ACCESS_FINE_LOCATION permission.")
            return
        }

        logMessage("⏳ Registering geofence with LocationServices...")

        geofencingClient.addGeofences(geofencingRequest, pendingIntent)
            .addOnSuccessListener {
                updateStatus(true)
                logMessage("✅ Geofence [${GeofenceConstants.GEOFENCE_ID}] successfully ACTIVE.")
                Toast.makeText(this, "Geofence registered successfully!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { exception ->
                updateStatus(false)
                val errorMessage = geofenceHelper.getErrorString(exception)
                logMessage("❌ Geofence registration failed: $errorMessage")
                Toast.makeText(this, "Failed to register geofence: $errorMessage", Toast.LENGTH_LONG).show()
            }
    }

    /**
     * Removes the active geofence from monitoring
     */
    private fun removeGeofence() {
        val pendingIntent = geofenceHelper.getGeofencePendingIntent()
        geofencingClient.removeGeofences(pendingIntent)
            .addOnSuccessListener {
                updateStatus(false)
                logMessage("ℹ️ Geofence [${GeofenceConstants.GEOFENCE_ID}] removed.")
                Toast.makeText(this, "Geofence removed.", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { exception ->
                val errorMessage = geofenceHelper.getErrorString(exception)
                logMessage("❌ Failed to remove geofence: $errorMessage")
            }
    }

    private fun checkPermissions(): Boolean {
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
                backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                return false
            }
        }
        return true
    }

    fun logMessage(message: String) {
        val timeStamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val formattedLog = "[$timeStamp] $message\n"
        runOnUiThread {
            tvLogs.append(formattedLog)
            scrollLogs.post {
                scrollLogs.fullScroll(ScrollView.FOCUS_DOWN)
            }
        }
    }

    fun updateStatus(isActive: Boolean) {
        runOnUiThread {
            if (isActive) {
                tvStatusBadge.text = " ACTIVE "
                tvStatusBadge.setBackgroundColor(Color.parseColor("#10B981"))
            } else {
                tvStatusBadge.text = " INACTIVE "
                tvStatusBadge.setBackgroundColor(Color.parseColor("#EF4444"))
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter(GeofenceConstants.ACTION_GEOFENCE_EVENT)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(uiLogReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(uiLogReceiver, filter)
        }
    }

    override fun onStop() {
        super.onStop()
        try {
            unregisterReceiver(uiLogReceiver)
        } catch (e: IllegalArgumentException) {
            // Receiver wasn't registered
        }
    }
}
```

---

## Step 2: Step-by-Step Emulator Testing Procedure

### 1. Launch the Emulator with Google Play Services
- In Android Studio, launch an Android Virtual Device (AVD) (API 30, 31, 33, or 34 with Google Play).
- Install and run the app.
- Grant **"While using the app"** / **"Allow all the time"** location permission and **"Allow"** notifications when prompted.

### 2. Open Emulator Location Mocking Tool
- On the Emulator sidebar, click the **three dots (`...`)** to open **Extended Controls**.
- Select the **Location** tab.

```
+-------------------------------------------------------------+
| Extended Controls -> Location                               |
|                                                             |
| Latitude:  [ 6.920000 ]    Longitude: [ 79.850000 ]         |
| Altitude:  [ 0.0      ]                                     |
|                                                             |
| [ SEND ]                                                    |
+-------------------------------------------------------------+
```

### 3. Step-by-Step Test Sequence

#### Test Step 1: Initial State (Outside Geofence)
1. In Emulator Location controls, enter a point **OUTSIDE** the geofence:
   - **Latitude:** `6.920000`
   - **Longitude:** `79.850000`
2. Click **SEND**.
3. In the app, click **"Register Geofence"**.
4. Confirm in the Log Console:
   `[HH:mm:ss] ✅ Geofence [CAMPUS_GEOFENCE_001] successfully ACTIVE.`
   The Status Badge turns **GREEN (ACTIVE)**.

#### Test Step 2: Simulate ENTER Transition (Crossing Boundary Inside)
1. In Emulator Location controls, enter the **geofence center coordinates**:
   - **Latitude:** `6.927079`
   - **Longitude:** `79.861244`
2. Click **SEND**.
3. Observe immediately:
   - 🔔 **Toast Notification:** *"You have ENTERED Main Campus / Lab Zone (CAMPUS_GEOFENCE_001)"*
   - 📱 **System Notification:** Heads-up alert appears in status bar.
   - 📟 **In-App Log Console:** `[HH:mm:ss] 🟢 ENTER TRANSITION: Inside CAMPUS_GEOFENCE_001`

#### Test Step 3: Simulate EXIT Transition (Crossing Boundary Outside)
1. In Emulator Location controls, enter a coordinate **outside the 150m boundary**:
   - **Latitude:** `6.935000`
   - **Longitude:** `79.870000`
2. Click **SEND**.
3. Observe immediately:
   - 🔔 **Toast Notification:** *"You have EXITED Main Campus / Lab Zone (CAMPUS_GEOFENCE_001)"*
   - 📱 **System Notification:** Exit alert triggered.
   - 📟 **In-App Log Console:** `[HH:mm:ss] 🔴 EXIT TRANSITION: Left CAMPUS_GEOFENCE_001`

#### Test Step 4: Background Test (Bonus Demonstration)
1. Press the **Home** button on the emulator to send the app to the background.
2. Change location from Outside (`6.935000, 79.870000`) to Inside (`6.927079, 79.861244`) and click **SEND**.
3. Confirm that the **System Notification drops down** even while the user is outside the app.

---

## 10-Minute Group Demo Script & Rubric Checklist

| Demo Section | Presenter | Key Points to Showcase |
|---|---|---|
| **1. Overview & Architecture (2 mins)** | Person 1 & 2 | Explain Geofencing vs Continuous Polling (Battery efficiency, event-driven), Show UI layout with active parameters (Lat, Lng, 150m Radius). |
| **2. Permission & Builder Logic (2 mins)** | Person 3 | Highlight Fine/Coarse/Background location handling, `Geofence.Builder()`, and `FLAG_MUTABLE` PendingIntent. |
| **3. Receiver & Notification Channel (2 mins)** | Person 4 | Show `GeofenceBroadcastReceiver` transition decoding and high-priority NotificationChannel setup. |
| **4. Live Mock Location Demo (3 mins)** | Person 5 | Move point from Outside $\rightarrow$ Inside (trigger **ENTER** Toast & notification) $\rightarrow$ Outside (trigger **EXIT** Toast & notification). Show real-time logs. |
| **5. Q&A / Summary (1 min)** | All | Answer lecturer/TA questions. |

---

## Troubleshooting Guide for Demo
- **Error: `Geofence service is currently unavailable` (Code 1000)**:
  - Open Emulator Settings $\rightarrow$ Location $\rightarrow$ Toggle Location "ON".
- **Notifications not showing in status bar on Android 13+**:
  - Open App Settings $\rightarrow$ App Info $\rightarrow$ Permissions $\rightarrow$ Notifications $\rightarrow$ Ensure "Allowed".
- **Delay in transition trigger**:
  - Google Play Services applies battery-saving heuristics. If transition takes a few seconds, toggle mock location or move slightly within the boundary.
