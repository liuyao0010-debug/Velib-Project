package fr.epf.sin2.application.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteStation(
    @PrimaryKey val stationId: String,
    val name: String,
    val lat: Double,
    val lon: Double,
    val capacity: Int = 0,
    var cachedAvailableBikes: Int = 0,
    var cachedAvailableDocks: Int = 0,
    var lastCacheUpdate: Long = System.currentTimeMillis()
)