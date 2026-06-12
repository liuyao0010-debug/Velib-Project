package fr.epf.sin2.application.repository

import fr.epf.sin2.application.api.RetrofitInstance
import fr.epf.sin2.application.db.FavoriteDao
import fr.epf.sin2.application.db.FavoriteStation

class FavoriteRepository(
    private val dao: FavoriteDao
) {


    suspend fun getStations() =
        RetrofitInstance.api.getStations()
            .body()?.data?.stations ?: emptyList()


    fun getFavoritesFlow() =
        dao.getAllFavorites()

    suspend fun addFavorite(station: FavoriteStation) =
        dao.insert(station)

    suspend fun removeFavorite(station: FavoriteStation) =
        dao.delete(station)
}