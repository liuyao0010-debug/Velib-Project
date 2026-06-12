package fr.epf.sin2.application.model

data class Station(
    val station_id: String,
    val name: String,
    val lat: Double,
    val lon: Double,
    val capacity: Int,
    var availableBikes: Int = 0,
    var availableDocks: Int = 0,
    var isFavorite: Boolean = false
)