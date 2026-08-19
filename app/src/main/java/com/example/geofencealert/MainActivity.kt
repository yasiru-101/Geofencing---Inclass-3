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
