package fr.epf.sin2.application.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.snackbar.Snackbar
import fr.epf.sin2.application.R
import fr.epf.sin2.application.adapter.StationAdapter
import fr.epf.sin2.application.api.RetrofitInstance
import fr.epf.sin2.application.model.Station
import fr.epf.sin2.application.viewmodel.StationsViewModel
import kotlinx.coroutines.launch

class StationsFragment : Fragment(R.layout.fragment_stations) {

    private val viewModel: StationsViewModel by viewModels()
    private lateinit var adapter: StationAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyText: TextView
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var searchView: SearchView

    companion object {
        private const val TAG = "StationsFragment"
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        progressBar = view.findViewById(R.id.progressBar)
        emptyText = view.findViewById(R.id.emptyText)
        swipeRefresh = view.findViewById(R.id.swipeRefresh)
        searchView = view.findViewById(R.id.searchView)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = StationAdapter(
            emptyList(),
            emptySet(),
            onClick = { station ->
                Log.d(TAG, "Station cliquée: ${station.name}")
                startActivity(Intent(requireContext(), StationDetailActivity::class.java).apply {
                    putExtra("station_id", station.station_id)
                    putExtra("name", station.name)
                    putExtra("capacity", station.capacity)
                    putExtra("lat", station.lat)
                    putExtra("lon", station.lon)
                })
            },
            onFavorite = { station, isFav ->
                Log.d(TAG, "Favori basculé: ${station.name}, état actuel=$isFav")
                viewModel.toggleFavorite(station, isFav)
                Snackbar.make(
                    recyclerView,
                    if (isFav) "Retiré des favoris" else "Ajouté aux favoris",
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        )
        recyclerView.adapter = adapter

        swipeRefresh.setOnRefreshListener {
            loadStations()
        }

        setupSearch()
        loadStations()
        observeData()
    }

    private fun setupSearch() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String): Boolean {
                adapter.filter(newText)
                return true
            }
        })
    }

    private fun loadStations() {
        progressBar.visibility = View.VISIBLE
        emptyText.visibility = View.GONE

        viewModel.loadStations {
            try {
                val response = RetrofitInstance.api.getStations()
                if (!response.isSuccessful) {
                    Log.e(TAG, "Erreur API: ${response.code()}")
                    return@loadStations emptyList()
                }

                val stationsInfo = response.body()?.data?.stations ?: emptyList()
                Log.d(TAG, "${stationsInfo.size} stations récupérées")

                val statusResponse = RetrofitInstance.api.getStatus()
                val statusMap = statusResponse.body()?.data?.stations
                    ?.associateBy { it.station_id } ?: emptyMap()

                val favorites = viewModel.favorites.value

                stationsInfo.map { info ->
                    val status = statusMap[info.station_id]
                    Station(
                        station_id = info.station_id,
                        name = info.name,
                        lat = info.lat,
                        lon = info.lon,
                        capacity = info.capacity,
                        availableBikes = status?.num_bikes_available ?: 0,
                        availableDocks = status?.num_docks_available ?: 0,
                        isFavorite = favorites.contains(info.name)
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Échec du chargement: ${e.message}")
                emptyList()
            }
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.stations.collect { stationsList ->
                progressBar.visibility = View.GONE
                swipeRefresh.isRefreshing = false

                if (stationsList.isEmpty()) {
                    emptyText.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    emptyText.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                    adapter.setData(stationsList, viewModel.favorites.value)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.favorites.collect { favoriteNames ->
                val currentStations = viewModel.stations.value
                if (currentStations.isNotEmpty()) {
                    adapter.setData(currentStations, favoriteNames)
                }
            }
        }
    }
}