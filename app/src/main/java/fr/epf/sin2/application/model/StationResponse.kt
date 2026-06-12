package fr.epf.sin2.application.model

data class StationResponse(
    val data: StationData
)

data class StationData(
    val stations: List<StationInfo>
)