package fr.epf.sin2.application.utils

import android.location.Location
import fr.epf.sin2.application.model.Station

object LocationUtils {

    fun distance(lat: Double, lon: Double, station: Station): Float {
        val result = FloatArray(1)

        Location.distanceBetween(
            lat,
            lon,
            station.lat,
            station.lon,
            result
        )

        return result[0]
    }

    fun sortByDistance(
        userLat: Double,
        userLon: Double,
        stations: List<Station>
    ): List<Station> {
        return stations.sortedBy {
            distance(userLat, userLon, it)
        }
    }
}