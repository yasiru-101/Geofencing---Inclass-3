# Task 1: Project Setup, Gradle Dependencies & Manifest Configuration

**Assigned To:** Person 1  
**Estimated Time:** 10 - 12 Minutes  
**Prerequisites:** Android Studio installed with Kotlin support.

---

## Objective
Initialize the Android Studio project, add the required Google Play Services Location dependency, configure all permissions (foreground location, background location, notifications), declare the `GeofenceBroadcastReceiver` in `AndroidManifest.xml`, and define the shared `GeofenceConstants.kt` file.

---

## Step 1: Create New Project in Android Studio
1. Open **Android Studio** $\rightarrow$ Click **New Project**.
2. Select **Empty Views Activity** (or **Phone and Tablet** $\rightarrow$ **Empty Views Activity** with XML layout).
3. Set the following configuration:
   - **Name:** `GeofenceAlertApp` (or your preferred group app name)
   - **Package name:** `com.example.geofencealert`
   - **Language:** `Kotlin`
   - **Minimum SDK:** `API 26: Android 8.0 (Oreo)` or `API 24: Android 7.0`
   - **Build configuration language:** `Kotlin DSL (build.gradle.kts)` or `Groovy (build.gradle)`
4. Click **Finish** and wait for Gradle Sync to complete.

---

## Step 2: Add Dependencies in `build.gradle` / `build.gradle.kts`

### Option A: If using `build.gradle.kts` (Module :app)
Open `app/build.gradle.kts` and add the Google Play Services Location and Activity KTX dependencies inside the `dependencies { ... }` block:

```kotlin
dependencies {
    // AndroidX Core & UI
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.activity:activity-ktx:1.9.0")

    // Google Play Services Location (Includes Geofencing API)
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Testing (default)
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}
```

### Option B: If using `build.gradle` (Groovy - Module :app)
```groovy
dependencies {
    implementation 'androidx.core:core-ktx:1.13.1'
    implementation 'androidx.appcompat:appcompat:1.7.0'
    implementation 'com.google.android.material:material:1.12.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'androidx.activity:activity-ktx:1.9.0'

    // Google Play Services Location (Includes Geofencing API)
    implementation 'com.google.android.gms:play-services-location:21.3.0'

    testImplementation 'junit:junit:4.13.2'
    androidTestImplementation 'androidx.test.ext:junit:1.2.1'
    androidTestImplementation 'androidx.test.espresso:espresso-core:3.6.1'
}
```

> **Important:** Click **"Sync Now"** in the top bar of Android Studio to download the Play Services Location library.

---

## Step 3: Configure `AndroidManifest.xml`
Open `app/src/main/AndroidManifest.xml` and update it with:
1. Foreground location permissions (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`).
2. Background location permission (`ACCESS_BACKGROUND_LOCATION`) for reliable transitions when app is backgrounded.
3. Notification permission (`POST_NOTIFICATIONS`) for Android 13+ (API 33+).
4. BroadcastReceiver declaration for `GeofenceBroadcastReceiver` with `android:exported="true"`.

Here is the complete `AndroidManifest.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    package="com.example.geofencealert">

    <!-- Location Permissions -->
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
    <!-- Background Location required for Android 10 (API 29) and higher -->
    <uses-permission android:name="android.permission.ACCESS_BACKGROUND_LOCATION" />

    <!-- Notification Permission for Android 13 (API 33) and higher -->
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

    <application
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.Material3.DayNight.NoActionBar"
        tools:targetApi="31">

        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <!-- BroadcastReceiver for handling Geofence ENTER/EXIT triggers -->
        <receiver
            android:name=".GeofenceBroadcastReceiver"
            android:enabled="true"
            android:exported="true" />

    </application>

</manifest>
```

---

## Step 4: Create `GeofenceConstants.kt`
Create a new Kotlin file named `GeofenceConstants.kt` under package `com.example.geofencealert`:

**File Path:** `app/src/main/java/com/example/geofencealert/GeofenceConstants.kt`

```kotlin
package com.example.geofencealert

object GeofenceConstants {
    // Unique ID for the fixed geofence
    const val GEOFENCE_ID = "CAMPUS_GEOFENCE_001"
    const val GEOFENCE_NAME = "Main Campus / Lab Zone"

    // Fixed Geographic Coordinates (You can adjust this to your campus coordinates)
    // Default example: Latitude: 6.9271, Longitude: 79.8612 (Colombo) or custom coords
    const val GEOFENCE_LATITUDE = 6.927079
    const val GEOFENCE_LONGITUDE = 79.861244

    // Geofence Radius in meters
    const val GEOFENCE_RADIUS_IN_METERS = 150.0f

    // Geofence Expiration: 24 hours in milliseconds (or Geofence.NEVER_EXPIRE)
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
```

---

## Verification & Hand-off to Person 2
1. Perform a Gradle Sync $\rightarrow$ Ensure there are zero errors.
2. Build the project (`Build` $\rightarrow$ `Make Project` or `Ctrl + F9`).
3. Note: `GeofenceBroadcastReceiver` will be marked red in `AndroidManifest.xml` until Person 4 creates the class; that is expected.
4. Pass the project to **Person 2** to build the UI Layout.
