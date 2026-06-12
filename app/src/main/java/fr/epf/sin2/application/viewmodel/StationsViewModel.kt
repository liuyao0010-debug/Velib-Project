package fr.epf.sin2.application.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import fr.epf.sin2.application.db.AppDatabase
import fr.epf.sin2.application.db.FavoriteStation
import fr.epf.sin2.application.model.Station
import fr.epf.sin2.application.repository.FavoriteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StationsViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).favoriteDao()
    private val repository = FavoriteRepository(dao)

    private val _stations = MutableStateFlow<List<Station>>(emptyList())
    val stations: StateFlow<List<Station>> = _stations.asStateFlow()

    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    init {
        observeFavorites()
    }

    fun loadStations(apiCall: suspend () -> List<Station>) {
        viewModelScope.launch {
            try {
                Log.d("StationsViewModel", "loadStations: calling API")
                val stationsList = apiCall()
                Log.d("StationsViewModel", "loadStations: got ${stationsList.size} stations")
                val currentFavorites = _favorites.value
                val stationsWithFav = stationsList.map { station ->
                    station.copy(isFavorite = currentFavorites.contains(station.station_id))
                }
                _stations.value = stationsWithFav
                Log.d("StationsViewModel", "loadStations: updated _stations with ${_stations.value.size}")
            } catch (e: Exception) {
                Log.e("StationsViewModel", "Error: ${e.message}", e)
            }
        }
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            repository.getFavoritesFlow().collect { favoriteList ->
                val favoriteIds = favoriteList.map { it.stationId }.toSet()
                Log.d("StationsViewModel", "observeFavorites: favoriteIds = $favoriteIds")
                _favorites.value = favoriteIds

                val currentStations = _stations.value
                if (currentStations.isNotEmpty()) {
                    val updatedStations = currentStations.map { station ->
                        station.copy(isFavorite = favoriteIds.contains(station.station_id))
                    }
                    _stations.value = updatedStations
                    Log.d("StationsViewModel", "observeFavorites: updated _stations with favorite status")
                }
            }
        }
    }

    fun toggleFavorite(station: Station, isCurrentlyFav: Boolean) {
        viewModelScope.launch {
            Log.d("StationsViewModel", "toggleFavorite: ${station.name}, isCurrentlyFav=$isCurrentlyFav")

            if (isCurrentlyFav) {
                val fav = FavoriteStation(
                    stationId = station.station_id,
                    name = station.name,
                    lat = station.lat,
                    lon = station.lon,
                    capacity = station.capacity
                )
                repository.removeFavorite(fav)
            } else {
                val fav = FavoriteStation(
                    stationId = station.station_id,
                    name = station.name,
                    lat = station.lat,
                    lon = station.lon,
                    capacity = station.capacity,
                    cachedAvailableBikes = station.availableBikes,
                    cachedAvailableDocks = station.availableDocks
                )
                repository.addFavorite(fav)
            }
        }
    }
}