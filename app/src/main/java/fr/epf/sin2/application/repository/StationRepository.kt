package fr.epf.sin2.application.repository

import android.content.Context
import fr.epf.sin2.application.api.RetrofitInstance
import fr.epf.sin2.application.db.AppDatabase
import fr.epf.sin2.application.model.Station
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class StationRepository(private val context: Context) {

    private val api = RetrofitInstance.api
    private val database = AppDatabase.getDatabase(context)
    private val favoriteDao = database.favoriteDao()

    suspend fun getAllStationsWithStatus(): List<Station> = withContext(Dispatchers.IO) {
        try {
            val infoResponse = api.getStations()
            val statusResponse = api.getStatus()

            val stationsInfo = infoResponse.body()?.data?.stations ?: emptyList()
            val stationsStatus =
                statusResponse.body()?.data?.stations?.associateBy { it.station_id } ?: emptyMap()

            val favorites = favoriteDao.getAllFavorites().firstOrNull() ?: emptyList()
            val favoriteIds = favorites.map { it.stationId }.toSet()

            stationsInfo.map { info ->
                val status = stationsStatus[info.station_id]
                Station(
                    station_id = info.station_id,
                    name = info.name,
                    lat = info.lat,
                    lon = info.lon,
                    capacity = info.capacity,
                    availableBikes = status?.num_bikes_available ?: 0,
                    availableDocks = status?.num_docks_available ?: 0,
                    isFavorite = favoriteIds.contains(info.station_id)
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getNearbyStations(lat: Double, lon: Double, radiusMeters: Int): List<Station> {
        val allStations = getAllStationsWithStatus()
        return allStations.filter { station ->
            val distance = calculateDistance(lat, lon, station.lat, station.lon)
            distance <= radiusMeters
        }.sortedBy { calculateDistance(lat, lon, it.lat, it.lon) }
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371e3
        val φ1 = Math.toRadians(lat1)
        val φ2 = Math.toRadians(lat2)
        val Δφ = Math.toRadians(lat2 - lat1)
        val Δλ = Math.toRadians(lon2 - lon1)

        val a = Math.sin(Δφ / 2) * Math.sin(Δφ / 2) +
                Math.cos(φ1) * Math.cos(φ2) *
                Math.sin(Δλ / 2) * Math.sin(Δλ / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))

        return R * c
    }
}