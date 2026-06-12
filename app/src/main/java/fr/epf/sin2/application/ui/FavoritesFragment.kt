package fr.epf.sin2.application.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import fr.epf.sin2.application.R
import fr.epf.sin2.application.adapter.StationAdapter
import fr.epf.sin2.application.db.AppDatabase
import fr.epf.sin2.application.db.FavoriteStation
import fr.epf.sin2.application.model.Station
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {

    private lateinit var adapter: StationAdapter
    private lateinit var emptyText: TextView
    private lateinit var recyclerView: RecyclerView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        emptyText = view.findViewById(R.id.emptyText)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = StationAdapter(
            emptyList(),
            emptySet(),
            onClick = { station ->
                startActivity(Intent(requireContext(), StationDetailActivity::class.java).apply {
                    putExtra("station_id", station.station_id)
                    putExtra("name", station.name)
                    putExtra("capacity", station.capacity)
                    putExtra("lat", station.lat)
                    putExtra("lon", station.lon)
                })
            },
            onFavorite = { station, isFav ->
                lifecycleScope.launch {
                    val dao = AppDatabase.getDatabase(requireContext()).favoriteDao()
                    val fav = FavoriteStation(
                        stationId = station.station_id,
                        name = station.name,
                        lat = station.lat,
                        lon = station.lon,
                        capacity = station.capacity
                    )
                    dao.delete(fav)
                    loadFavorites()
                }
            }
        )
        recyclerView.adapter = adapter

        loadFavorites()
    }

    override fun onResume() {
        super.onResume()
        loadFavorites()
    }

    private fun loadFavorites() {
        lifecycleScope.launch {
            val dao = AppDatabase.getDatabase(requireContext()).favoriteDao()
            val favoriteStations = dao.getAllFavorites().firstOrNull() ?: emptyList()

            android.util.Log.d("TEST", "=== LOADING FAVORITES ===")
            android.util.Log.d("TEST", "Count: ${favoriteStations.size}")
            favoriteStations.forEach { fav ->
                android.util.Log.d("TEST", "StationId: ${fav.stationId}, Name: ${fav.name}, Capacity: ${fav.capacity}, Bikes: ${fav.cachedAvailableBikes}, Docks: ${fav.cachedAvailableDocks}")
            }

            val stations = favoriteStations.map { fav ->
                Station(
                    station_id = fav.stationId,
                    name = fav.name,
                    lat = fav.lat,
                    lon = fav.lon,
                    capacity = fav.capacity,
                    availableBikes = fav.cachedAvailableBikes,
                    availableDocks = fav.cachedAvailableDocks,
                    isFavorite = true
                )
            }

            val favoriteIds = favoriteStations.map { it.stationId }.toSet()

            if (stations.isEmpty()) {
                recyclerView.visibility = View.GONE
                emptyText.visibility = View.VISIBLE
            } else {
                recyclerView.visibility = View.VISIBLE
                emptyText.visibility = View.GONE
                adapter.updateData(stations, favoriteIds)
            }
        }
    }
}