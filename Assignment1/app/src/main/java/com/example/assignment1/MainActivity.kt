package com.example.assignment1

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*

class MainActivity : AppCompatActivity(), SensorEventListener {

    // ── UI Views ──
    private lateinit var tvX: TextView
    private lateinit var tvY: TextView
    private lateinit var tvZ: TextView
    private lateinit var tvLocation: TextView
    private lateinit var tvStatus: TextView
    private lateinit var btnGetLocation: Button

    // ── Sensor components ──
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    // ── FusedLocationProviderClient (replaces LocationManager) ──
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private lateinit var locationRequest: LocationRequest

    private val LOCATION_PERMISSION_CODE = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        tvX            = findViewById(R.id.tvX)
        tvY            = findViewById(R.id.tvY)
        tvZ            = findViewById(R.id.tvZ)
        tvLocation     = findViewById(R.id.tvLocation)
        tvStatus       = findViewById(R.id.tvStatus)
        btnGetLocation = findViewById(R.id.btnGetLocation)

        // ── Initialize SensorManager ──
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (accelerometer == null) {
            tvStatus.text = "Status: Accelerometer NOT available"
            Toast.makeText(this, "Accelerometer not available", Toast.LENGTH_LONG).show()
        }

        // ── Initialize FusedLocationProviderClient ──
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // ── Build LocationRequest ──
        locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 5000L
        ).apply {
            setMinUpdateIntervalMillis(2000L)
            setWaitForAccurateLocation(false)
        }.build()

        // ── LocationCallback: triggered when location is available ──
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation
                if (location != null) {
                    displayLocation(
                        location.latitude,
                        location.longitude,
                        location.altitude
                    )
                    // Stop updates after getting location
                    fusedLocationClient.removeLocationUpdates(locationCallback)
                } else {
                    tvStatus.text = "Status: Location result was null, retrying..."
                }
            }
        }

        // ── Button: Get GPS Location ──
        btnGetLocation.setOnClickListener {
            checkPermissionAndFetchLocation()
        }
    }

    // ── Register sensor in onResume ──
    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            sensorManager.registerListener(
                this, it, SensorManager.SENSOR_DELAY_NORMAL
            )
        }
    }

    // ── Unregister sensor in onPause ──
    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    // ── Accelerometer data ──
    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            tvX.text = "X: %.4f m/s²".format(event.values[0])
            tvY.text = "Y: %.4f m/s²".format(event.values[1])
            tvZ.text = "Z: %.4f m/s²".format(event.values[2])
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    // ── Check permission then fetch location ──
    private fun checkPermissionAndFetchLocation() {
        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fetchLocation()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                LOCATION_PERMISSION_CODE
            )
        }
    }

    // ── Handle permission result ──
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                fetchLocation()
            } else {
                tvStatus.text = "Status: Location permission denied"
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ── Fetch location using FusedLocationProviderClient ──
    @SuppressLint("MissingPermission")
    private fun fetchLocation() {
        tvStatus.text = "Status: Fetching location..."

        // Try last known location first (instant)
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                displayLocation(location.latitude, location.longitude, location.altitude)
            } else {
                // Last location is null — request fresh update
                tvStatus.text = "Status: Requesting fresh location..."
                fusedLocationClient.requestLocationUpdates(
                    locationRequest,
                    locationCallback,
                    Looper.getMainLooper()
                )
            }
        }.addOnFailureListener {
            tvStatus.text = "Status: Failed to get location"
            Toast.makeText(this, "Location fetch failed: ${it.message}", Toast.LENGTH_LONG).show()
        }
    }

    // ── Display fetched location on screen ──
    private fun displayLocation(lat: Double, lng: Double, alt: Double) {
        tvLocation.text = "Latitude:  $lat\nLongitude: $lng\nAltitude:  $alt m"
        tvStatus.text   = "Status: ✅ Location fetched successfully"
        Toast.makeText(this, "Location fetched!", Toast.LENGTH_SHORT).show()
    }

    // ── Stop location updates when activity is destroyed ──
    override fun onDestroy() {
        super.onDestroy()
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }
}
