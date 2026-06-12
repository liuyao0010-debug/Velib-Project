package fr.epf.sin2.application.model


data class StationInfo(
    val station_id: String,
    val name: String,
    val lat: Double,
    val lon: Double,
    val capacity: Int
)