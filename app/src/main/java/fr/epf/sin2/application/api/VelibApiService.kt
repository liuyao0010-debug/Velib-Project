package fr.epf.sin2.application.api

import fr.epf.sin2.application.model.StationResponse
import fr.epf.sin2.application.model.StationStatusResponse
import retrofit2.Response
import retrofit2.http.GET

interface VelibApiService {

    @GET("station_information.json")
    suspend fun getStations(): Response<StationResponse>

    @GET("station_status.json")
    suspend fun getStatus(): Response<StationStatusResponse>
}