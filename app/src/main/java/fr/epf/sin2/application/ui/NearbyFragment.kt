package fr.epf.sin2.application.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import fr.epf.sin2.application.R
import fr.epf.sin2.application.adapter.StationAdapter
import fr.epf.sin2.application.repository.StationRepository
import kotlinx.coroutines.launch

class NearbyFragment : Fragment(R.layout.fragment_nearby) {

    private lateinit var repository: StationRepository
    private lateinit var adapter: StationAdapter
    private lateinit var radiusSpinner: Spinner
    private lateinit var loadingText: TextView
    private lateinit var recyclerView: RecyclerView

    private var currentLocation: android.location.Location? = null

    companion object {
        private const val LOCATION_PERMISSION_REQUEST = 1001
        private const val PARIS_LAT = 48.8566
        private const val PARIS_LON = 2.3522
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = StationRepository(requireContext())

        recyclerView = view.findViewById(R.id.recyclerView)
        loadingText = view.findViewById(R.id.loadingText)
        radiusSpinner = view.findViewById(R.id.radiusSpinner)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = StationAdapter(
            emptyList(),
            emptySet(),
            onClick = { station ->
                val intent = Intent(requireContext(), StationDetailActivity::class.java).apply {
                    putExtra("station_id", station.station_id)
                    putExtra("name", station.name)
                    putExtra("capacity", station.capacity)
                    putExtra("lat", station.lat)
                    putExtra("lon", station.lon)
                }
                startActivity(intent)
            },
            onFavorite = { station, isFav ->
                if (currentLocation != null) {
                    loadNearbyStations(currentLocation!!.latitude, currentLocation!!.longitude, getCurrentRadius())
                }
            }
        )
        recyclerView.adapter = adapter

        setupRadiusSpinner()

        // Force use Paris
        loadingText.text = "Position: Paris"
        val parisLocation = android.location.Location("").apply {
            latitude = PARIS_LAT
            longitude = PARIS_LON
        }
        currentLocation = parisLocation
        loadNearbyStations(PARIS_LAT, PARIS_LON, 500)
    }

    private fun getCurrentRadius(): Int {
        val radii = listOf(200, 500, 1000, 2000, Int.MAX_VALUE)
        val position = radiusSpinner.selectedItemPosition
        return if (position >= 0) radii[position] else 500
    }

    private fun setupRadiusSpinner() {
        val radii = listOf(200, 500, 1000, 2000, Int.MAX_VALUE)
        val radiusLabels = listOf("200m", "500m", "1km", "2km", "Tous")

        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, radiusLabels)
        radiusSpinner.adapter = spinnerAdapter

        radiusSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (currentLocation != null) {
                    loadNearbyStations(currentLocation!!.latitude, currentLocation!!.longitude, radii[position])
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun loadNearbyStations(lat: Double, lon: Double, radiusMeters: Int) {
        loadingText.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val stations = if (radiusMeters == Int.MAX_VALUE) {
                    repository.getAllStationsWithStatus()
                } else {
                    repository.getNearbyStations(lat, lon, radiusMeters)
                }

                loadingText.visibility = View.GONE

                if (stations.isEmpty()) {
                    loadingText.text = "Aucune station trouvée"
                    loadingText.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    recyclerView.visibility = View.VISIBLE
                    adapter.updateData(stations, emptySet())
                }
            } catch (e: Exception) {
                loadingText.text = "Erreur de chargement: ${e.message}"
                loadingText.visibility = View.VISIBLE
            }
        }
    }
}