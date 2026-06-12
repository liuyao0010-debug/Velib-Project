package fr.epf.sin2.application.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import fr.epf.sin2.application.R
import fr.epf.sin2.application.api.RetrofitInstance
import fr.epf.sin2.application.model.Station
import fr.epf.sin2.application.model.StationStatus
import kotlinx.coroutines.launch

class MapFragment : Fragment(R.layout.fragment_map), OnMapReadyCallback {

    private var googleMap: GoogleMap? = null
    private val markers = mutableMapOf<String, Marker>()
    private var userLocation: android.location.Location? = null

    companion object {
        private const val LOCATION_PERMISSION_REQUEST = 1001
        private const val PARIS_LAT = 48.8566
        private const val PARIS_LON = 2.3522
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mapFragment = childFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment

        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        setupMap()

        // Force show Paris
        val paris = LatLng(PARIS_LAT, PARIS_LON)
        googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(paris, 12f))

        checkLocationPermission()
        loadStationsWithStatus()
    }

    private fun setupMap() {
        googleMap?.apply {
            uiSettings.isZoomControlsEnabled = true
            uiSettings.isCompassEnabled = true
            uiSettings.isMyLocationButtonEnabled = true

            setOnMarkerClickListener { marker ->
                val station = marker.tag as? Station
                station?.let {
                    marker.showInfoWindow()
                }
                false
            }
        }
    }

    private fun checkLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED -> {
                enableMyLocation()
                getCurrentLocation()
            }
            else -> {
                requestPermissions(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                    LOCATION_PERMISSION_REQUEST
                )
            }
        }
    }

    private fun enableMyLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) {
            googleMap?.isMyLocationEnabled = true
        }
    }

    private fun getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) return

        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                userLocation = location
                // Do not move camera, keep Paris
            }
        }
    }

    private fun loadStationsWithStatus() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val infoResponse = RetrofitInstance.api.getStations()
                val statusResponse = RetrofitInstance.api.getStatus()

                val stationsInfo = infoResponse.body()?.data?.stations ?: emptyList()
                val statusMap = statusResponse.body()?.data?.stations
                    ?.associateBy { it.station_id } ?: emptyMap()

                addMarkersWithColors(stationsInfo, statusMap)

            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Erreur de chargement: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun addMarkersWithColors(
        stations: List<fr.epf.sin2.application.model.StationInfo>,
        statusMap: Map<String, StationStatus>
    ) {
        googleMap?.clear()
        markers.clear()

        stations.forEach { stationInfo ->
            val status = statusMap[stationInfo.station_id]
            val bikes = status?.num_bikes_available ?: 0

            val color = when {
                bikes >= 10 -> BitmapDescriptorFactory.HUE_GREEN
                bikes >= 3 -> BitmapDescriptorFactory.HUE_YELLOW
                else -> BitmapDescriptorFactory.HUE_RED
            }

            val position = LatLng(stationInfo.lat, stationInfo.lon)

            val marker = googleMap?.addMarker(
                MarkerOptions()
                    .position(position)
                    .title(stationInfo.name)
                    .snippet("Vélos: $bikes | Capacité: ${stationInfo.capacity}")
                    .icon(BitmapDescriptorFactory.defaultMarker(color))
            )

            val station = Station(
                station_id = stationInfo.station_id,
                name = stationInfo.name,
                lat = stationInfo.lat,
                lon = stationInfo.lon,
                capacity = stationInfo.capacity,
                availableBikes = bikes,
                availableDocks = status?.num_docks_available ?: 0,
                isFavorite = false
            )
            marker?.tag = station
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            LOCATION_PERMISSION_REQUEST -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    enableMyLocation()
                    getCurrentLocation()
                }
            }
        }
    }
}