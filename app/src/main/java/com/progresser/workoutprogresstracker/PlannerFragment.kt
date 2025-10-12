package com.progresser.workoutprogresstracker

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import androidx.camera.view.PreviewView
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.common.util.concurrent.ListenableFuture
import android.location.LocationManager
import android.widget.ImageView
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationRequest
import com.bumptech.glide.Glide


class PlannerFragment : Fragment()  {

    private lateinit var cameraPermissionButton: Button
    private lateinit var locationPermissionButton: Button
    private lateinit var cameraStatusText: TextView
    private lateinit var locationStatusText: TextView
    private lateinit var cameraPreview: View
    private lateinit var locationDataText: TextView

//    private lateinit var mapView: MapView
//    private lateinit var googleMap: GoogleMap
    private lateinit var imgStaticMap: ImageView


    private lateinit var cameraProviderFuture: ListenableFuture<ProcessCameraProvider>

    private val CAMERA_REQUEST = 101
    private val LOCATION_REQUEST = 102

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_planner, container, false)

        // Initialize views
//        mapView = view.findViewById(R.id.mapView)
//        mapView.onCreate(savedInstanceState)
//        mapView.getMapAsync(this)
        locationDataText = view.findViewById(R.id.tvLocationData)
        cameraPermissionButton = view.findViewById(R.id.btnCameraPermission)
        locationPermissionButton = view.findViewById(R.id.btnLocationPermission)
        cameraStatusText = view.findViewById(R.id.tvCameraStatus)
        locationStatusText = view.findViewById(R.id.tvLocationStatus)
        cameraPreview = view.findViewById(R.id.cameraPreview)
        updatePermissionStatuses()
        cameraPermissionButton.setOnClickListener { handleCameraPermission() }
        locationPermissionButton.setOnClickListener { handleLocationPermission() }


        cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())

        // Load saved statuses
        updatePermissionStatuses()

        cameraPermissionButton.setOnClickListener { handleCameraPermission() }
        locationPermissionButton.setOnClickListener { handleLocationPermission() }

        return view
    }



    private fun showLocationOnStaticMap() {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            locationDataText.text = "Location permission not granted"
            return
        }

        fusedLocationClient.getCurrentLocation(
            com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener { location: Location? ->
            if (location != null) {
                locationDataText.text = "Lat: ${location.latitude}, Lon: ${location.longitude}"
            } else {
                locationDataText.text = "Unable to fetch location"
            }
        }.addOnFailureListener {
            locationDataText.text = "Unable to fetch location"
        }
    }


    private fun updatePermissionStatuses() {
        val prefs = requireContext().getSharedPreferences("PermissionPrefs", Context.MODE_PRIVATE)

        val cameraAllowed = prefs.getBoolean("cameraAllowed", false)
        val locationAllowed = prefs.getBoolean("locationAllowed", false)

        cameraStatusText.text = if (cameraAllowed) "Allowed" else "Not Allowed"
        cameraStatusText.setTextColor(
            ContextCompat.getColor(requireContext(),
                if (cameraAllowed) android.R.color.holo_green_dark else android.R.color.holo_red_dark)
        )

        locationStatusText.text = if (locationAllowed) "Allowed" else "Not Allowed"
        locationStatusText.setTextColor(
            ContextCompat.getColor(requireContext(),
                if (locationAllowed) android.R.color.holo_green_dark else android.R.color.holo_red_dark)
        )
    }

    private fun handleCameraPermission() {
        val prefs = requireContext().getSharedPreferences("PermissionPrefs", Context.MODE_PRIVATE)
        val cameraAllowed = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

        if (cameraAllowed) {
            prefs.edit().putBoolean("cameraAllowed", true).apply()
            updatePermissionStatuses()
            toggleCameraPreview()
        } else {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), CAMERA_REQUEST)
        }
    }

    private fun handleLocationPermission() {
        val prefs = requireContext().getSharedPreferences("PermissionPrefs", Context.MODE_PRIVATE)
        val locationAllowed = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (locationAllowed) {
            prefs.edit().putBoolean("locationAllowed", true).apply()
            updatePermissionStatuses()
            showLocationOnStaticMap()
        } else {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_REQUEST)
        }
    }

    private fun toggleCameraPreview() {
        if (cameraPreview.visibility == View.VISIBLE) {
            cameraPreview.visibility = View.GONE
        } else {
            cameraPreview.visibility = View.VISIBLE
            startCamera()
        }
    }
    private fun startCamera() {
        // Clear previous preview if exists
        (cameraPreview as ViewGroup).removeAllViews()

        // Create a CameraX PreviewView dynamically
        val previewView = PreviewView(requireContext())
        previewView.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        (cameraPreview as ViewGroup).addView(previewView)

        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(this, cameraSelector, preview)
        }, ContextCompat.getMainExecutor(requireContext()))
    }


    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        val prefs = requireContext().getSharedPreferences("PermissionPrefs", Context.MODE_PRIVATE)

        when (requestCode) {
            CAMERA_REQUEST -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    prefs.edit().putBoolean("cameraAllowed", true).apply()
                    updatePermissionStatuses()
                    Toast.makeText(requireContext(), "Camera permission granted", Toast.LENGTH_SHORT).show()
                } else {
                    prefs.edit().putBoolean("cameraAllowed", false).apply()
                    updatePermissionStatuses()
                }
            }
            LOCATION_REQUEST -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    prefs.edit().putBoolean("locationAllowed", true).apply()
                    updatePermissionStatuses()
                    showLocationOnStaticMap()
                } else {
                    prefs.edit().putBoolean("locationAllowed", false).apply()
                    updatePermissionStatuses()
                }
            }
        }
    }
}
