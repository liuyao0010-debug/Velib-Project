package fr.epf.sin2.application.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorites")
    fun getAllFavorites(): Flow<List<FavoriteStation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(station: FavoriteStation)

    @Delete
    suspend fun delete(station: FavoriteStation)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE stationId = :stationId)")
    suspend fun isFavorite(stationId: String): Boolean

    @Query("SELECT * FROM favorites WHERE stationId = :stationId")
    suspend fun getFavoriteById(stationId: String): FavoriteStation?
}