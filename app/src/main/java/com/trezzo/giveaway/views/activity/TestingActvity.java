package com.trezzo.giveaway.views.activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.Priority;
import com.google.android.gms.location.SettingsClient;
import com.trezzo.giveaway.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class TestingActvity extends AppCompatActivity {

    private static final String TAG = "LocationActivity";

    // SharedPreferences keys
    private static final String PREFS_NAME     = "location_prefs";
    private static final String KEY_LATITUDE   = "last_latitude";
    private static final String KEY_LONGITUDE  = "last_longitude";
    private static final String KEY_ACCURACY   = "last_accuracy";
    private static final String KEY_PROVIDER   = "last_provider";
    private static final String KEY_TIMESTAMP  = "last_timestamp";
    private static final double NO_VALUE       = Double.MIN_VALUE;

    // Views
//    private Button   btnGetLocation;
//    private TextView tvStatus;
//    private TextView tvCoordinates;

    // Location
    private LocationManager             locationManager;
    private FusedLocationProviderClient fusedLocationClient;
    private SettingsClient              settingsClient;
    private SharedPreferences           prefs;

    private boolean preciseGranted = false;
    private boolean isListening    = false;

    private static final long  MIN_TIME_MS = 500;
    private static final float MIN_DIST_M  = 0;
    private static final long  TIMEOUT_MS  = 60_000;

    private final Handler  timeoutHandler = new Handler(Looper.getMainLooper());
    private Runnable       timeoutRunnable;

    // =========================================================================
    // Location Listeners
    // =========================================================================
    private final LocationListener gpsListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            Log.d(TAG, "GPS: " + location.getLatitude() + ", " + location.getLongitude());
            handleLocationReceived(location);
        }
        @Override public void onProviderEnabled(@NonNull String p)  { setStatus("📡 GPS enabled — locking…"); }
        @Override public void onProviderDisabled(@NonNull String p) { setStatus("⚠ GPS disabled."); }
        @Override public void onStatusChanged(String p, int s, Bundle e) {}
    };

    private final LocationListener networkListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            Log.d(TAG, "Network: " + location.getLatitude() + ", " + location.getLongitude());
            handleLocationReceived(location);
        }
        @Override public void onProviderEnabled(@NonNull String p)  {}
        @Override public void onProviderDisabled(@NonNull String p) {}
        @Override public void onStatusChanged(String p, int s, Bundle e) {}
    };

    // =========================================================================
    // Launchers
    // =========================================================================
    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    this::handlePermissionResult
            );

    private final ActivityResultLauncher<IntentSenderRequest> gpsResolutionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartIntentSenderForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            setStatus("GPS enabled ✓  Acquiring fix…");
                            startListening();
                        } else {
                           // btnGetLocation.setEnabled(true);
                            setStatus("GPS not enabled.");
                            showGpsManualDialog();
                        }
                    }
            );

    // =========================================================================
    // Lifecycle
    // =========================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_testing_actvity);

//        tvStatus       = findViewById(R.id.tv_status);
//        tvCoordinates  = findViewById(R.id.tv_coordinates);
//        btnGetLocation = findViewById(R.id.btn_get_location);

        locationManager     = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        settingsClient      = LocationServices.getSettingsClient(this);
        prefs               = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // Show last saved location on startup if available
        showCachedLocationIfAvailable("Last saved location:");

//        btnGetLocation.setOnClickListener(v -> {
//            tvCoordinates.setText("");
//            btnGetLocation.setEnabled(false);
//            checkPermissions();
//        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopListening();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopListening();
    }

    // =========================================================================
    // SharedPreferences — Save & Load
    // =========================================================================

    /** Save a valid location fix to SharedPreferences. */
    private void saveLocationToPrefs(Location location) {
        String provider = location.getProvider() != null ? location.getProvider() : "unknown";
        prefs.edit()
                .putLong(KEY_LATITUDE,   Double.doubleToRawLongBits(location.getLatitude()))
                .putLong(KEY_LONGITUDE,  Double.doubleToRawLongBits(location.getLongitude()))
                .putFloat(KEY_ACCURACY,  location.getAccuracy())
                .putString(KEY_PROVIDER, provider)
                .putLong(KEY_TIMESTAMP,  System.currentTimeMillis())
                .apply();
        Log.d(TAG, "Location saved to prefs: " + location.getLatitude() + ", " + location.getLongitude());
    }

    /** Returns true if a previously saved location exists in SharedPreferences. */
    private boolean hasCachedLocation() {
        return prefs.contains(KEY_LATITUDE) && prefs.contains(KEY_LONGITUDE);
    }

    /**
     * Reads the last saved location from SharedPreferences and displays it.
     * @param statusPrefix  Message shown above the coordinates (e.g. "Last saved location:")
     */
    private void showCachedLocationIfAvailable(String statusPrefix) {
        if (!hasCachedLocation()) return;

        double lat      = Double.longBitsToDouble(prefs.getLong(KEY_LATITUDE, 0));
        double lon      = Double.longBitsToDouble(prefs.getLong(KEY_LONGITUDE, 0));
        float  accuracy = prefs.getFloat(KEY_ACCURACY, 0f);
        String provider = prefs.getString(KEY_PROVIDER, "unknown").toUpperCase();
        long   savedMs  = prefs.getLong(KEY_TIMESTAMP, 0);

        String timeStr  = new SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault())
                .format(new Date(savedMs));

        setStatus(statusPrefix);
//        tvCoordinates.setText(
//                "Latitude:   " + String.format("%.6f°", lat)
//                        + "\nLongitude:  " + String.format("%.6f°", lon)
//                        + "\nAccuracy:   " + (accuracy > 0 ? String.format("±%.1f m", accuracy) : "n/a")
//                        + "\nProvider:   " + provider
//                        + "\nSaved at:   " + timeStr
//        );
    }

    // =========================================================================
    // STEP 1 — Permissions
    // =========================================================================
    private void checkPermissions() {
        boolean hasFine   = hasPermission(Manifest.permission.ACCESS_FINE_LOCATION);
        boolean hasCoarse = hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION);

        if (hasFine || hasCoarse) {
            preciseGranted = hasFine;
            checkGpsEnabled();
        } else {
            if (shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)) {
                showPermissionRationaleDialog();
            } else {
                permissionLauncher.launch(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                });
            }
        }
    }

    private void handlePermissionResult(@NonNull Map<String, Boolean> result) {
        boolean hasFine   = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION));
        boolean hasCoarse = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));

        if (hasFine || hasCoarse) {
            preciseGranted = hasFine;
            checkGpsEnabled();
        } else {
            //btnGetLocation.setEnabled(true);
            if (!shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)) {
                showPermanentlyDeniedDialog();
            } else {
                setStatus("Permission denied.");
            }
        }
    }

    // =========================================================================
    // STEP 2 — GPS settings check
    // =========================================================================
    private void checkGpsEnabled() {
        setStatus("Checking GPS…");

        LocationRequest req = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 1000L).build();

        settingsClient.checkLocationSettings(
                        new LocationSettingsRequest.Builder()
                                .addLocationRequest(req)
                                .setAlwaysShow(true)
                                .build()
                )
                .addOnSuccessListener(this, r -> {
                    setStatus("GPS is ON ✓");
                    startListening();
                })
                .addOnFailureListener(this, e -> {
                    if (e instanceof ResolvableApiException) {
                        try {
                            gpsResolutionLauncher.launch(
                                    new IntentSenderRequest.Builder(
                                            ((ResolvableApiException) e).getResolution()).build());
                        } catch (Exception ex) {
                            //btnGetLocation.setEnabled(true);
                            setStatus("Cannot show GPS dialog.");
                        }
                    } else {
                      //  btnGetLocation.setEnabled(true);
                        showGpsManualDialog();
                    }
                });
    }

    // =========================================================================
    // STEP 3 — Start listening on GPS + Network simultaneously
    // =========================================================================
    @SuppressLint("MissingPermission")
    private void startListening() {
        if (isListening) return;
        isListening = true;

        setStatus("📡 Acquiring location…");

        boolean gpsEnabled     = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        boolean networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

        // --- Try last known first (instant) ---
        Location bestLast = null;

        if (gpsEnabled) {
            Location last = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (last != null && isFresh(last)) bestLast = last;
        }
        if (networkEnabled) {
            Location last = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (last != null && isFresh(last)) {
                if (bestLast == null || last.getAccuracy() < bestLast.getAccuracy())
                    bestLast = last;
            }
        }

        // Also try fused last location
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, fusedLast -> {
            if (fusedLast != null && isFresh(fusedLast)) {
                handleLocationReceived(fusedLast);
            }
        });

        if (bestLast != null) {
            handleLocationReceived(bestLast);
            return;
        }

        // --- Live listeners ---
        if (gpsEnabled) {
            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER, MIN_TIME_MS, MIN_DIST_M,
                    gpsListener, Looper.getMainLooper());
        }
        if (networkEnabled) {
            locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER, MIN_TIME_MS, MIN_DIST_M,
                    networkListener, Looper.getMainLooper());
        }

        if (!gpsEnabled && !networkEnabled) {
            isListening = false;
          //  btnGetLocation.setEnabled(true);
            setStatus("No location providers available.");
            return;
        }

        // ---- Timeout ----
        // On timeout: stop listening, show cached location if available,
        // otherwise show the generic timeout message.
        timeoutRunnable = () -> {
            stopListening();
          //  btnGetLocation.setEnabled(true);

            if (hasCachedLocation()) {
                // Show the last stored lat/long from SharedPreferences
                showCachedLocationIfAvailable(
                        "⏱ GPS fix timed out. Showing last saved location:");
            } else {
                // No cached data at all
                setStatus("⏱ Could not get fix in 60s and no saved location found.\n"
                        + "Move to open sky and try again.");
              //  tvCoordinates.setText("");
            }
        };
        timeoutHandler.postDelayed(timeoutRunnable, TIMEOUT_MS);
    }

    private void stopListening() {
        if (isListening) {
            locationManager.removeUpdates(gpsListener);
            locationManager.removeUpdates(networkListener);
            isListening = false;
        }
        if (timeoutRunnable != null) {
            timeoutHandler.removeCallbacks(timeoutRunnable);
            timeoutRunnable = null;
        }
    }

    // =========================================================================
    // Handle received location
    // =========================================================================
    private void handleLocationReceived(Location location) {
        stopListening();
      //  btnGetLocation.setEnabled(true);

        // Save to SharedPreferences every time we get a real fix
        saveLocationToPrefs(location);

        displayLocation(location, "✅ Location found");
    }

    private boolean isFresh(Location location) {
        return (System.currentTimeMillis() - location.getTime()) < 2 * 60 * 1000;
    }

    // =========================================================================
    // Display
    // =========================================================================
    private void displayLocation(Location location, String statusMsg) {
        String provider = location.getProvider() != null
                ? location.getProvider().toUpperCase() : "UNKNOWN";
        String accuracy = location.getAccuracy() > 0
                ? String.format("±%.1f m", location.getAccuracy()) : "n/a";

        setStatus(statusMsg + "  [" + provider + "]");
//        tvCoordinates.setText(
//                "Latitude:   " + String.format("%.6f°", location.getLatitude())
//                        + "\nLongitude:  " + String.format("%.6f°", location.getLongitude())
//                        + "\nAccuracy:   " + accuracy
//                        + "\nProvider:   " + provider
//        );
    }

    private void setStatus(String msg) {
       // tvStatus.setText(msg);
    }

    private boolean hasPermission(String perm) {
        return ContextCompat.checkSelfPermission(this, perm) == PackageManager.PERMISSION_GRANTED;
    }

    // =========================================================================
    // Dialogs
    // =========================================================================
    private void showPermissionRationaleDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Location Permission Required")
                .setMessage("Grant location access to get GPS coordinates.")
                .setPositiveButton("OK", (d, w) -> permissionLauncher.launch(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                }))
                .setNegativeButton("Cancel", (d, w) -> {
                  //  btnGetLocation.setEnabled(true);
                    setStatus("Permission not granted.");
                })
                .show();
    }

    private void showGpsManualDialog() {
        new AlertDialog.Builder(this)
                .setTitle("GPS Is Off")
                .setMessage("Enable location: Settings → Location → Turn ON")
                .setPositiveButton("Open Settings", (d, w) ->
                        startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)))
                .setNegativeButton("Cancel", (d, w) -> {
                   // btnGetLocation.setEnabled(true);
                    setStatus("GPS not enabled.");
                })
                .show();
    }

    private void showPermanentlyDeniedDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Permission Denied")
                .setMessage("Enable in: Settings → Apps → [App] → Permissions → Location")
                .setPositiveButton("Open Settings", (d, w) -> openAppSettings())
                .setNegativeButton("Cancel", (d, w) -> {
                  //  btnGetLocation.setEnabled(true);
                    setStatus("Location unavailable.");
                })
                .show();
    }

    private void openAppSettings() {
        startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", getPackageName(), null))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }
}