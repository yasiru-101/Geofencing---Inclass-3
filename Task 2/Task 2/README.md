# Task 2: UI Layout & Status Logging Interface

**Assigned To:** Person 2  
**Estimated Time:** 10 - 12 Minutes  
**Prerequisites:** Task 1 completed (Project created, dependencies synced, `GeofenceConstants.kt` present).

---

## Objective
Build an intuitive, informative Material Design layout (`activity_main.xml`) that clearly displays the active geofence parameters (location coordinates, radius, status) and provides a real-time event log area on screen. Setup the initial UI binding and logging helper in `MainActivity.kt`.

---

## Step 1: Create the Main UI Layout (`res/layout/activity_main.xml`)

Open `app/src/main/res/layout/activity_main.xml` and replace its content with the following XML layout:

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.coordinatorlayout.widget.CoordinatorLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#F5F7FA"
    tools:context=".MainActivity">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical"
        android:padding="16dp">

        <!-- App Header -->
        <TextView
            android:id="@+id/tvHeaderTitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="📍 Geofence Alert Monitor"
            android:textColor="#1E293B"
            android:textSize="22sp"
            android:textStyle="bold"
            android:paddingBottom="4dp" />

        <TextView
            android:id="@+id/tvHeaderSubtitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Group 5 · Mobile Application Development"
            android:textColor="#64748B"
            android:textSize="13sp"
            android:paddingBottom="12dp" />

        <!-- Card 1: Active Geofence Details -->
        <com.google.android.material.card.MaterialCardView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginBottom="12dp"
            app:cardCornerRadius="12dp"
            app:cardElevation="3dp"
            app:strokeColor="#CBD5E1"
            app:strokeWidth="1dp"
            app:cardBackgroundColor="#FFFFFF">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:padding="16dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal"
                    android:gravity="center_vertical">

                    <TextView
                        android:id="@+id/tvGeofenceTitle"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="Active Geofence Target"
                        android:textColor="#0F172A"
                        android:textSize="16sp"
                        android:textStyle="bold" />

                    <!-- Status Badge -->
                    <TextView
                        android:id="@+id/tvStatusBadge"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="#EF4444"
                        android:text=" INACTIVE "
                        android:textColor="#FFFFFF"
                        android:textSize="11sp"
                        android:textStyle="bold"
                        android:paddingStart="8dp"
                        android:paddingEnd="8dp"
                        android:paddingTop="2dp"
                        android:paddingBottom="2dp" />
                </LinearLayout>

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="8dp"
                    android:layout_marginBottom="8dp"
                    android:background="#E2E8F0" />

                <!-- Geofence Metadata Fields -->
                <TextView
                    android:id="@+id/tvGeofenceName"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="🏷️ Name: Main Campus / Lab Zone"
                    android:textColor="#334155"
                    android:textSize="14sp"
                    android:paddingBottom="4dp" />

                <TextView
                    android:id="@+id/tvGeofenceId"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="🆔 ID: CAMPUS_GEOFENCE_001"
                    android:textColor="#334155"
                    android:textSize="14sp"
                    android:paddingBottom="4dp" />

                <TextView
                    android:id="@+id/tvGeofenceCoords"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="🌐 Coordinates: 6.927079, 79.861244"
                    android:textColor="#334155"
                    android:textSize="14sp"
                    android:paddingBottom="4dp" />

                <TextView
                    android:id="@+id/tvGeofenceRadius"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="📏 Radius: 150 meters"
                    android:textColor="#334155"
                    android:textSize="14sp"
                    android:paddingBottom="4dp" />

                <TextView
                    android:id="@+id/tvGeofenceTriggers"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="⚡ Triggers: ENTER (Entry) &amp; EXIT (Exit)"
                    android:textColor="#2563EB"
                    android:textSize="13sp"
                    android:textStyle="italic" />

            </LinearLayout>
        </com.google.android.material.card.MaterialCardView>

        <!-- Card 2: Control Actions -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:layout_marginBottom="12dp">

            <Button
                android:id="@+id/btnRegisterGeofence"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:layout_marginEnd="6dp"
                android:backgroundTint="#2563EB"
                android:text="Register Geofence"
                android:textColor="#FFFFFF"
                android:textAllCaps="false" />

            <Button
                android:id="@+id/btnRemoveGeofence"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:layout_marginStart="6dp"
                android:backgroundTint="#64748B"
                android:text="Remove Geofence"
                android:textColor="#FFFFFF"
                android:textAllCaps="false" />
        </LinearLayout>

        <!-- Card 3: Live Event & Transition Log Console -->
        <com.google.android.material.card.MaterialCardView
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1"
            app:cardCornerRadius="12dp"
            app:cardElevation="2dp"
            app:strokeColor="#CBD5E1"
            app:strokeWidth="1dp"
            app:cardBackgroundColor="#0F172A">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:orientation="vertical"
                android:padding="12dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal"
                    android:gravity="center_vertical"
                    android:paddingBottom="8dp">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="📟 Real-Time Transition Log"
                        android:textColor="#38BDF8"
                        android:textSize="14sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/btnClearLogs"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="Clear"
                        android:textColor="#94A3B8"
                        android:textSize="12sp"
                        android:padding="4dp" />
                </LinearLayout>

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:background="#334155"
                    android:layout_marginBottom="8dp" />

                <ScrollView
                    android:id="@+id/scrollLogs"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:fillViewport="true">

                    <TextView
                        android:id="@+id/tvLogs"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:fontFamily="monospace"
                        android:text="[SYSTEM] App initialized. Ready to register geofence.\n"
                        android:textColor="#E2E8F0"
                        android:textSize="12sp"
                        android:lineSpacingExtra="3dp" />
                </ScrollView>

            </LinearLayout>
        </com.google.android.material.card.MaterialCardView>

    </LinearLayout>

</androidx.coordinatorlayout.widget.CoordinatorLayout>
```

---

## Step 2: Initialize UI Views and Logging Helper in `MainActivity.kt`

Open `app/src/main/java/com/example/geofencealert/MainActivity.kt` and add the layout bindings and logging function:

```kotlin
package com.example.geofencealert

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        populateGeofenceInfo()
        setupListeners()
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
        btnClearLogs.setOnClickListener {
            tvLogs.text = ""
            logMessage("Logs cleared.")
        }

        // Temporary stub listeners (to be linked in Task 3 & Task 5)
        btnRegisterGeofence.setOnClickListener {
            logMessage("Register button clicked.")
        }

        btnRemoveGeofence.setOnClickListener {
            logMessage("Remove button clicked.")
        }
    }

    /**
     * Appends timestamped status updates to the in-app terminal log
     */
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

    /**
     * Updates the status badge in the UI
     */
    fun updateStatus(isActive: Boolean) {
        runOnUiThread {
            if (isActive) {
                tvStatusBadge.text = " ACTIVE "
                tvStatusBadge.setBackgroundColor(Color.parseColor("#10B981")) // Emerald Green
            } else {
                tvStatusBadge.text = " INACTIVE "
                tvStatusBadge.setBackgroundColor(Color.parseColor("#EF4444")) // Crimson Red
            }
        }
    }
}
```

---

## Verification & Hand-off to Person 3
1. Run the app on an Android emulator or device.
2. Verify:
   - Header, Geofence information card (with Name, Lat, Lng, Radius), and Action buttons display cleanly.
   - The dark log terminal displays the initial log line: `[SYSTEM] App initialized...`.
   - Clicking **Clear** resets the log console.
3. Pass the project to **Person 3** to implement permissions and the Geofence object builder.
